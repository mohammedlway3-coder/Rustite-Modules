#!/usr/bin/env python3
"""Sign module manifests and produce the signed Rustite Marketplace index."""
import base64
import hashlib
import json
import os
from pathlib import Path

from cryptography.hazmat.primitives import serialization

ROOT = Path(__file__).resolve().parents[1]
OWNER, REPO, BRANCH = "mohammedlway3-coder", "Rustite-Modules", "main"
KEY_ID = "rustite-marketplace-2026-12"


def canonical(value):
    return json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(",", ":"))


def sign_and_verify(document, key):
    document.pop("signature", None)
    payload = canonical(document).encode("utf-8")
    signature = key.sign(payload)
    key.public_key().verify(signature, payload)
    document["signature"] = {
        "algorithm": "Ed25519",
        "keyId": KEY_ID,
        "value": base64.b64encode(signature).decode("ascii"),
    }
    return document


def main():
    pem = os.environ.get("RUSTITE_MARKETPLACE_PRIVATE_KEY_PEM", "").encode()
    if not pem:
        raise SystemExit("Missing RUSTITE_MARKETPLACE_PRIVATE_KEY_PEM Actions secret")
    key = serialization.load_pem_private_key(pem, password=None)
    entries = []
    modules = ROOT / "modules"
    folders = sorted(p for p in modules.iterdir() if p.is_dir()) if modules.exists() else []
    for folder in folders:
        manifest_path = folder / "manifest.json"
        data = json.loads(manifest_path.read_text(encoding="utf-8"))
        data.pop("signature", None)
        full = data["artifacts"]["full"]
        rel = Path(full["path"])
        artifact = (folder / rel).resolve()
        if not artifact.is_relative_to(folder.resolve()) or not artifact.is_file():
            raise SystemExit(f"Invalid artifact path for {folder.name}")
        full["url"] = (
            f"https://raw.githubusercontent.com/{OWNER}/{REPO}/{BRANCH}/"
            f"modules/{folder.name}/{rel.as_posix()}"
        )
        sign_and_verify(data, key)
        manifest_path.write_text(
            json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
        )
        raw = manifest_path.read_bytes()
        entries.append({
            "id": data["id"],
            "manifestUrl": (
                f"https://raw.githubusercontent.com/{OWNER}/{REPO}/{BRANCH}/"
                f"modules/{folder.name}/manifest.json"
            ),
            "manifestSha256": hashlib.sha256(raw).hexdigest(),
        })
    index = sign_and_verify({"schemaVersion": 1, "components": entries}, key)
    (ROOT / "index.json").write_text(
        json.dumps(index, ensure_ascii=False, indent=2) + "\n", encoding="utf-8"
    )
    print(f"Signed and verified {len(entries)} module manifest(s) and generated index.json")


if __name__ == "__main__":
    main()
