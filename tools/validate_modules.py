#!/usr/bin/env python3
"""Validate community module submissions without executing their contents."""
import base64
import hashlib
import json
import re
import stat
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
MODULES = ROOT / "modules"
OWNER = "mohammedlway3-coder"
REPO = "Rustite-Modules"
BRANCH = "main"
ID_RE = re.compile(r"^[a-z][a-z0-9]*(\.[a-z0-9-]+){1,5}$")
VERSION_RE = re.compile(r"^[0-9]+\.[0-9]+\.[0-9]+([+-][A-Za-z0-9.-]+)?$")
PACKAGE_RE = re.compile(r"^[A-Za-z][A-Za-z0-9_]*(\.[A-Za-z][A-Za-z0-9_]*)+$")
HEX64_RE = re.compile(r"^[a-fA-F0-9]{64}$")
ARTIFACT_PATH_RE = re.compile(r"^releases/[0-9]+\.[0-9]+\.[0-9]+[^/]*/[A-Za-z0-9._-]+$")
EXPECTED_KEY_ID = "rustite-marketplace-2026-12"
MAX_ARTIFACT = 90_000_000
TOP_KEYS = {"schemaVersion", "id", "name", "version", "description", "license",
            "componentType", "publisher", "compatibility", "artifacts", "android", "signature"}
REQUIRED_TOP_KEYS = TOP_KEYS - {"signature", "android"}


def fail(message):
    raise SystemExit(f"ERROR: {message}")


def strict_int(value):
    return isinstance(value, int) and not isinstance(value, bool)


def check_no_symlinks(folder: Path, module_id: str):
    if folder.is_symlink():
        fail(f"{module_id}: module folder must not be a symlink")
    for entry in folder.rglob("*"):
        if entry.is_symlink():
            fail(f"{module_id}: symlinks are not allowed ({entry.relative_to(folder)})")


def validate_all(modules_dir: Path = MODULES):
    if not modules_dir.exists():
        print("No modules submitted yet.")
        return 0
    seen_ids, seen_packages = set(), {}
    count = 0
    for folder in sorted(p for p in modules_dir.iterdir() if p.is_dir() or p.is_symlink()):
        check_no_symlinks(folder, folder.name)
        manifest_path = folder / "manifest.json"
        if not manifest_path.is_file():
            fail(f"{folder.name}: missing manifest.json")
        try:
            data = json.loads(manifest_path.read_text(encoding="utf-8"))
        except Exception as exc:
            fail(f"{manifest_path}: invalid JSON: {exc}")
        if not isinstance(data, dict):
            fail(f"{folder.name}: manifest must be a JSON object")
        module_id = data.get("id", "")
        if not isinstance(module_id, str) or not ID_RE.fullmatch(folder.name) or module_id != folder.name:
            fail(f"{folder.name}: folder name and manifest id must match a valid module ID")
        if module_id in seen_ids:
            fail(f"duplicate module ID: {module_id}")
        seen_ids.add(module_id)
        extra = set(data) - TOP_KEYS
        if extra:
            fail(f"{module_id}: unexpected manifest field(s): {', '.join(sorted(extra))}")
        missing = sorted(REQUIRED_TOP_KEYS - set(data))
        if missing:
            fail(f"{module_id}: missing fields: {', '.join(missing)}")
        if not strict_int(data["schemaVersion"]) or data["schemaVersion"] != 1:
            fail(f"{module_id}: unsupported schemaVersion")
        component_type = data["componentType"]
        if not isinstance(component_type, str) or component_type not in {"android_app", "web_component"}:
            fail(f"{module_id}: unsupported component type")
        if component_type == "android_app" and "android" not in data:
            fail(f"{module_id}: android metadata is required for android_app")
        if component_type == "web_component" and "android" in data:
            fail(f"{module_id}: web_component must not contain Android APK metadata")
        if not isinstance(data["version"], str) or not VERSION_RE.fullmatch(data["version"]):
            fail(f"{module_id}: invalid semantic version")
        for key, limit in (("name", 80), ("description", 500), ("license", 80)):
            value = data[key]
            if not isinstance(value, str) or not value.strip() or len(value) > limit:
                fail(f"{module_id}: {key} must be a non-empty string (<= {limit} chars)")
        publisher = data["publisher"]
        if not isinstance(publisher, dict) or set(publisher) != {"displayName"}:
            fail(f"{module_id}: publisher must contain only displayName")
        display_name = publisher["displayName"]
        if not isinstance(display_name, str) or not display_name.strip() or len(display_name) > 80:
            fail(f"{module_id}: publisher.displayName is required (<= 80 chars)")
        compatibility = data["compatibility"]
        if not isinstance(compatibility, dict) or set(compatibility) != {"minRustiteVersionCode", "minAndroidApi"}:
            fail(f"{module_id}: compatibility must contain only minRustiteVersionCode and minAndroidApi")
        if not strict_int(compatibility["minRustiteVersionCode"]) or compatibility["minRustiteVersionCode"] < 1:
            fail(f"{module_id}: invalid minRustiteVersionCode")
        if not strict_int(compatibility["minAndroidApi"]) or compatibility["minAndroidApi"] < 23:
            fail(f"{module_id}: invalid minAndroidApi")
        if component_type == "android_app":
            android = data["android"]
            if not isinstance(android, dict) or set(android) != {"packageName", "versionCode", "signingCertificateSha256"}:
                fail(f"{module_id}: android must contain only packageName, versionCode, and signingCertificateSha256")
            package = android["packageName"]
            if not isinstance(package, str) or not PACKAGE_RE.fullmatch(package):
                fail(f"{module_id}: invalid Android package name")
            if package in seen_packages:
                fail(f"{module_id}: duplicate Android package name '{package}' (already used by {seen_packages[package]})")
            seen_packages[package] = module_id
            if not strict_int(android["versionCode"]) or android["versionCode"] < 1:
                fail(f"{module_id}: invalid Android versionCode")
            cert = android["signingCertificateSha256"]
            if not isinstance(cert, str) or not HEX64_RE.fullmatch(cert):
                fail(f"{module_id}: invalid Android signingCertificateSha256")
        artifacts = data["artifacts"]
        if not isinstance(artifacts, dict) or set(artifacts) != {"full"}:
            fail(f"{module_id}: artifacts must contain only full")
        full = artifacts["full"]
        if not isinstance(full, dict) or not {"path", "sizeBytes", "sha256"}.issubset(full):
            fail(f"{module_id}: artifacts.full requires path, sizeBytes, and sha256")
        extra_full = set(full) - {"path", "sizeBytes", "sha256", "url"}
        if extra_full:
            fail(f"{module_id}: unexpected artifacts.full field(s): {', '.join(sorted(extra_full))}")
        rel_str = full["path"]
        if not isinstance(rel_str, str) or not ARTIFACT_PATH_RE.fullmatch(rel_str):
            fail(f"{module_id}: artifact path must match releases/<version>/<filename>")
        rel = Path(rel_str)
        if rel.is_absolute() or ".." in rel.parts:
            fail(f"{module_id}: artifact path must stay inside releases/")
        artifact = (folder / rel).resolve()
        if not artifact.is_relative_to(folder.resolve()) or not artifact.is_file():
            fail(f"{module_id}: artifact missing or outside module folder")
        declared_size = full["sizeBytes"]
        if not strict_int(declared_size) or not 1 <= declared_size <= MAX_ARTIFACT:
            fail(f"{module_id}: artifact sizeBytes must be an integer between 1 and {MAX_ARTIFACT}")
        size = artifact.stat().st_size
        if size != declared_size:
            fail(f"{module_id}: artifact size mismatch (actual {size}, manifest {declared_size})")
        declared_sha = full["sha256"]
        if not isinstance(declared_sha, str) or not HEX64_RE.fullmatch(declared_sha):
            fail(f"{module_id}: invalid artifact sha256")
        if hashlib.sha256(artifact.read_bytes()).hexdigest() != declared_sha.lower():
            fail(f"{module_id}: artifact SHA-256 mismatch")
        if component_type == "web_component":
            try:
                with zipfile.ZipFile(artifact) as bundle:
                    entries = bundle.infolist()
                    if len(entries) > 120:
                        fail(f"{module_id}: HTML bundle has too many entries")
                    total_uncompressed = 0
                    names = set()
                    for entry in entries:
                        name = entry.filename
                        parts = name.rstrip("/").split("/")
                        if (name.startswith("/") or "\\" in name or
                                any(part in {"", ".", ".."} for part in parts)):
                            fail(f"{module_id}: unsafe HTML bundle path")
                        if stat.S_ISLNK(entry.external_attr >> 16):
                            fail(f"{module_id}: HTML bundle symlinks are not allowed")
                        total_uncompressed += entry.file_size
                        if total_uncompressed > 20 * 1024 * 1024:
                            fail(f"{module_id}: HTML bundle expands beyond 20 MiB")
                        names.add(name)
                    if "index.html" not in names:
                        fail(f"{module_id}: HTML bundle requires a root index.html")
            except zipfile.BadZipFile:
                fail(f"{module_id}: web_component artifact must be a ZIP archive")
        expected_url = f"https://raw.githubusercontent.com/{OWNER}/{REPO}/{BRANCH}/modules/{module_id}/{rel.as_posix()}"
        artifact_url = full.get("url")
        if not isinstance(artifact_url, str) or artifact_url != expected_url:
            fail(f"{module_id}: artifacts.full.url must equal {expected_url}")
        if "signature" in data:
            sig = data["signature"]
            if not isinstance(sig, dict) or set(sig) != {"algorithm", "keyId", "value"}:
                fail(f"{module_id}: malformed signature object")
            if sig["algorithm"] != "Ed25519" or sig["keyId"] != EXPECTED_KEY_ID:
                fail(f"{module_id}: unsupported signature algorithm or keyId")
            try:
                sig_bytes = base64.b64decode(sig["value"], validate=True)
            except Exception:
                fail(f"{module_id}: signature value is not valid base64")
            if len(sig_bytes) != 64:
                fail(f"{module_id}: Ed25519 signature must be 64 bytes")
        count += 1
        print(f"Validated {module_id} {data['version']} ({size} bytes)")
    print(f"Validated {count} module(s).")
    return count


def main():
    validate_all(MODULES)


if __name__ == "__main__":
    main()
