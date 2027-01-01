#!/usr/bin/env python3
"""Unit tests for tools/validate_modules.py security and schema guards."""
import base64
import hashlib
import json
import os
import tempfile
import unittest
import zipfile
from pathlib import Path
import validate_modules as vm


def write_module(root, module_id, payload=b"APKDATA", **overrides):
    folder = root / module_id
    rel = Path("releases/1.0.0/app-1.0.0.apk")
    artifact = folder / rel
    artifact.parent.mkdir(parents=True, exist_ok=True)
    artifact.write_bytes(payload)
    manifest = {
        "schemaVersion": 1, "id": module_id, "name": "Example App",
        "version": "1.0.0", "description": "A test module.", "license": "GPL-3.0-only",
        "componentType": "android_app", "publisher": {"displayName": "Test"},
        "compatibility": {"minRustiteVersionCode": 22, "minAndroidApi": 26},
        "artifacts": {"full": {
            "path": rel.as_posix(),
            "sizeBytes": len(payload),
            "sha256": hashlib.sha256(payload).hexdigest(),
            "url": f"https://raw.githubusercontent.com/{vm.OWNER}/{vm.REPO}/{vm.BRANCH}/modules/{module_id}/{rel.as_posix()}",
        }},
        "android": {"packageName": f"dev.test.{module_id.split('.')[-1]}",
                    "versionCode": 1, "signingCertificateSha256": "a" * 64},
    }
    manifest.update(overrides)
    (folder / "manifest.json").write_text(json.dumps(manifest), encoding="utf-8")
    return folder, manifest


class ValidateModulesTests(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.TemporaryDirectory()
        self.modules = Path(self.tmp.name)

    def tearDown(self):
        self.tmp.cleanup()

    def test_valid_module_passes(self):
        write_module(self.modules, "dev.example.tool")
        self.assertEqual(vm.validate_all(self.modules), 1)

    def test_valid_web_component_passes(self):
        folder, manifest = write_module(self.modules, "dev.example.webtool")
        rel = Path("releases/1.0.0/webtool-1.0.0.zip")
        artifact = folder / rel
        artifact.unlink()
        with zipfile.ZipFile(artifact, "w", compression=zipfile.ZIP_DEFLATED) as bundle:
            bundle.writestr("index.html", "<!doctype html><title>Test</title>")
        manifest["componentType"] = "web_component"
        manifest.pop("android")
        raw = artifact.read_bytes()
        manifest["artifacts"]["full"].update({
            "path": rel.as_posix(),
            "sizeBytes": len(raw),
            "sha256": hashlib.sha256(raw).hexdigest(),
            "url": f"https://raw.githubusercontent.com/{vm.OWNER}/{vm.REPO}/{vm.BRANCH}/modules/dev.example.webtool/{rel.as_posix()}",
        })
        (folder / "manifest.json").write_text(json.dumps(manifest), encoding="utf-8")
        self.assertEqual(vm.validate_all(self.modules), 1)

    def test_web_component_rejects_android_metadata(self):
        write_module(self.modules, "dev.example.webandroid", componentType="web_component")
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)
    def test_rejects_bool_and_float_integers(self):
        write_module(self.modules, "dev.example.badint",
                     compatibility={"minRustiteVersionCode": True, "minAndroidApi": 26})
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_rejects_extra_top_level_field(self):
        write_module(self.modules, "dev.example.extra", unexpectedField="nope")
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_rejects_duplicate_android_package_name(self):
        write_module(self.modules, "dev.example.one",
                     android={"packageName":"dev.shared.app","versionCode":1,"signingCertificateSha256":"a"*64})
        write_module(self.modules, "dev.example.two",
                     android={"packageName":"dev.shared.app","versionCode":1,"signingCertificateSha256":"a"*64})
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_rejects_untrusted_artifact_url(self):
        folder, manifest = write_module(self.modules, "dev.example.badurl")
        manifest["artifacts"]["full"]["url"] = "https://evil.example/app.apk"
        (folder / "manifest.json").write_text(json.dumps(manifest), encoding="utf-8")
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_rejects_missing_artifact_url(self):
        folder, manifest = write_module(self.modules, "dev.example.nourl")
        del manifest["artifacts"]["full"]["url"]
        (folder / "manifest.json").write_text(json.dumps(manifest), encoding="utf-8")
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_rejects_short_signature(self):
        write_module(self.modules, "dev.example.badsig", signature={
            "algorithm": "Ed25519", "keyId": vm.EXPECTED_KEY_ID,
            "value": base64.b64encode(b"short").decode("ascii"),
        })
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_rejects_symlink_inside_module(self):
        folder, _ = write_module(self.modules, "dev.example.link")
        outside = self.modules.parent / "secret.txt"
        outside.write_text("secret", encoding="utf-8")
        try:
            os.symlink(outside, folder / "releases/1.0.0/leak.txt")
        except OSError:
            self.skipTest("Symlinks unavailable on this filesystem")
        with self.assertRaises(SystemExit):
            vm.validate_all(self.modules)

    def test_module_schema_allows_signed_manifests(self):
        schema = json.loads((vm.ROOT / "module.schema.json").read_text(encoding="utf-8"))
        self.assertEqual(schema["properties"]["componentType"]["enum"], ["android_app", "web_component"])
        signature = schema["properties"]["signature"]
        self.assertEqual(signature["type"], "object")
        self.assertEqual(set(signature["required"]), {"algorithm", "keyId", "value"})
        self.assertEqual(signature["properties"]["algorithm"]["const"], "Ed25519")
        self.assertEqual(signature["properties"]["keyId"]["const"], vm.EXPECTED_KEY_ID)
        self.assertEqual(signature["properties"]["value"]["contentEncoding"], "base64")
        index_schema = json.loads((vm.ROOT / "index.schema.json").read_text(encoding="utf-8"))
        index_signature = index_schema["properties"]["signature"]
        self.assertEqual(index_signature["properties"]["value"]["minLength"], 88)
        self.assertEqual(index_signature["properties"]["value"]["maxLength"], 88)

    def test_publisher_public_key_is_valid_base64_with_real_newline(self):
        exported = (vm.ROOT / "publisher-public-key.txt").read_text(encoding="ascii")
        self.assertTrue(exported.endswith("\n"))
        self.assertFalse(exported.endswith("\\n"))
        decoded = base64.b64decode(exported.strip(), validate=True)
        self.assertEqual(len(decoded), 44)


if __name__ == "__main__":
    unittest.main()
