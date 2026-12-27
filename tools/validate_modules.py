#!/usr/bin/env python3
"""Validate community module submissions without executing their contents."""

import hashlib
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULES = ROOT / "modules"
ID_RE = re.compile(r"^[a-z][a-z0-9]*(\\.[a-z0-9-]+){1,5}$")
VERSION_RE = re.compile(r"^[0-9]+\\.[0-9]+\\.[0-9]+([+-][A-Za-z0-9.-]+)?$")
MAX_ARTIFACT = 90_000_000


def fail(message):
    raise SystemExit(f"ERROR: {message}")


def main():
    if not MODULES.exists():
        print("No modules submitted yet.")
        return
    seen = set()
    count = 0
    for folder in sorted(p for p in MODULES.iterdir() if p.is_dir()):
        manifest_path = folder / "manifest.json"
        if not manifest_path.is_file():
            fail(f"{folder.name}: missing manifest.json")
        try:
            data = json.loads(manifest_path.read_text(encoding="utf-8"))
        except Exception as exc:
            fail(f"{manifest_path}: invalid JSON: {exc}")

        module_id = data.get("id", "")
        if not ID_RE.fullmatch(folder.name) or module_id != folder.name:
            fail(f"{folder.name}: folder name and manifest id must match a valid module ID")
        if module_id in seen:
            fail(f"duplicate module ID: {module_id}")
        seen.add(module_id)

        required = ["schemaVersion", "id", "name", "version", "description",
                    "componentType", "publisher", "compatibility", "artifacts", "android"]
        missing = [key for key in required if key not in data]
        if missing:
            fail(f"{module_id}: missing fields: {', '.join(missing)}")
        if data["schemaVersion"] != 1 or data["componentType"] != "android_app":
            fail(f"{module_id}: unsupported schema or component type")
        if not VERSION_RE.fullmatch(str(data["version"])):
            fail(f"{module_id}: invalid semantic version")
        if "signature" in data:
            fail(f"{module_id}: do not submit a signature")

        for key in ("name", "description"):
            if not isinstance(data[key], str) or not data[key].strip():
                fail(f"{module_id}: {key} must be non-empty")
        if not isinstance(data["publisher"], dict) or not str(data["publisher"].get("displayName", "")).strip():
            fail(f"{module_id}: publisher.displayName is required")

        compatibility = data["compatibility"]
        if int(compatibility.get("minRustiteVersionCode", 0)) < 1 or int(compatibility.get("minAndroidApi", 0)) < 23:
            fail(f"{module_id}: invalid compatibility requirements")

        android = data["android"]
        for key in ("packageName", "versionCode", "signingCertificateSha256"):
            if key not in android:
                fail(f"{module_id}: android.{key} is required")
        if not re.fullmatch(r"[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+", android["packageName"]):
            fail(f"{module_id}: invalid Android package name")
        if int(android["versionCode"]) < 1 or not re.fullmatch(r"[a-fA-F0-9]{64}", android["signingCertificateSha256"]):
            fail(f"{module_id}: invalid Android version or certificate fingerprint")

        full = data["artifacts"]["full"]
        rel = Path(full.get("path", ""))
        if rel.is_absolute() or ".." in rel.parts or not str(rel).startswith("releases/"):
            fail(f"{module_id}: artifact path must stay inside releases/")
        artifact = (folder / rel).resolve()
        if not artifact.is_relative_to(folder.resolve()) or not artifact.is_file():
            fail(f"{module_id}: artifact missing or outside module folder")
        size = artifact.stat().st_size
        if size < 1 or size > MAX_ARTIFACT or size != int(full.get("sizeBytes", -1)):
            fail(f"{module_id}: artifact size mismatch or exceeds 90 MB")
        digest = hashlib.sha256(artifact.read_bytes()).hexdigest()
        if digest.lower() != str(full.get("sha256", "")).lower():
            fail(f"{module_id}: artifact SHA-256 mismatch")
        count += 1
        print(f"Validated {module_id} {data['version']} ({size} bytes)")
    print(f"Validated {count} module(s).")


if __name__ == "__main__":
    main()
