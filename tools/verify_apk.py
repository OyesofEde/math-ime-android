"""Verify a packaged Math IME debug APK and write a machine-readable report.

This complements JVM unit tests by inspecting the actual built APK:
  * archive integrity and compiled classes
  * package/version/minSdk/targetSdk and IME component via aapt2
  * zero requested permissions (the v0.0.1 privacy boundary)
  * APK Signature Scheme v2 verification with apksigner
  * recorded unit-test results from Gradle's XML output

Run from the project root after `gradlew.bat testDebugUnitTest assembleDebug`.
"""
from __future__ import annotations

import argparse
import datetime as dt
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]


def android_sdk() -> Path:
    env = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if env and Path(env).exists():
        return Path(env)
    local = ROOT / "local.properties"
    if local.exists():
        for line in local.read_text(encoding="utf-8").splitlines():
            if line.startswith("sdk.dir="):
                # Java properties escaping: C\:\\Users\\... -> C:\Users\...
                value = line.split("=", 1)[1].replace("\\:", ":").replace("\\\\", "\\")
                path = Path(value)
                if path.exists():
                    return path
    raise SystemExit("Android SDK not found; set ANDROID_HOME or sdk.dir in local.properties")


def run(cmd: list[str]) -> subprocess.CompletedProcess:
    return subprocess.run(cmd, cwd=ROOT, stdout=subprocess.PIPE, stderr=subprocess.PIPE, text=True, encoding="utf-8", errors="replace")


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--label", default="v0.2.0")
    parser.add_argument("--version-name", default="0.2.0")
    parser.add_argument("--version-code", type=int, default=4)
    parser.add_argument("--input", default=str(ROOT / "app/build/outputs/apk/debug/app-debug.apk"))
    parser.add_argument("--no-copy", action="store_true")
    args = parser.parse_args()

    sdk = android_sdk()
    build_tools = sorted((sdk / "build-tools").iterdir(), key=lambda p: [int(x) for x in re.findall(r"\d+", p.name)])[-1]
    aapt2 = build_tools / "aapt2.exe"
    apksigner = build_tools / "apksigner.bat"
    apk_in = Path(args.input).resolve()
    if not apk_in.exists():
        raise SystemExit(f"APK not found: {apk_in}")

    artifacts = ROOT / "artifacts"
    artifacts.mkdir(exist_ok=True)
    apk = artifacts / f"math-ime-{args.label}-debug.apk"
    if not args.no_copy or not apk.exists():
        shutil.copy2(apk_in, apk)
    size = apk.stat().st_size
    sha256 = hashlib.sha256(apk.read_bytes()).hexdigest()

    errors: list[str] = []

    # 1. Archive integrity + compiled classes.
    descriptors = [
        "Lcom/mathime/keyboard/ime/MathImeService;",
        "Lcom/mathime/keyboard/ime/AndroidTextEditor;",
        "Lcom/mathime/keyboard/ime/EditorInfoMapper;",
        "Lcom/mathime/keyboard/setup/SetupActivity;",
        "Lcom/mathime/keyboard/ui/KeyboardRootView;",
        "Lcom/mathime/keyboard/core/KeyboardController;",
        "Lcom/mathime/keyboard/core/TextKeymaps;",
        "Lcom/mathime/keyboard/core/MathCatalog;",
        "Lcom/mathime/keyboard/catalog/GeneratedMathCatalog;",
        "Lcom/mathime/keyboard/catalog/GeneratedPalette;",
    ]
    with zipfile.ZipFile(apk) as z:
        bad = z.testzip()
        if bad:
            errors.append(f"corrupt zip entry: {bad}")
        names = z.namelist()
        for required in ["AndroidManifest.xml", "classes.dex", "resources.arsc", "res/xml/method.xml"]:
            if required not in names:
                errors.append(f"missing APK entry: {required}")
        dex = b"".join(z.read(n) for n in names if n.endswith(".dex"))
    descriptors_present = {d: d.encode("utf-8") in dex for d in descriptors}
    for d, present in descriptors_present.items():
        if not present:
            errors.append(f"compiled class missing from DEX: {d}")

    # 2. Badging.
    badging_proc = run([str(aapt2), "dump", "badging", str(apk)])
    badging = badging_proc.stdout
    if badging_proc.returncode != 0:
        errors.append("aapt2 dump badging failed: " + badging_proc.stderr[-500:])
    pkg = re.search(r"package: name='([^']+)' versionCode='([^']+)' versionName='([^']+)'", badging)
    package = {"name": pkg.group(1), "version_code": int(pkg.group(2)), "version_name": pkg.group(3)} if pkg else {}
    if package.get("name") != "com.mathime.keyboard" or package.get("version_code") != args.version_code or package.get("version_name") != args.version_name:
        errors.append(f"unexpected package/version: {package}")
    min_sdk = re.search(r"minSdkVersion:'(\d+)'", badging)
    target_sdk = re.search(r"targetSdkVersion:'(\d+)'", badging)
    label = re.search(r"application-label:'([^']+)'", badging)
    has_ime = "provides-component:'ime'" in badging
    if not has_ime:
        errors.append("aapt2 badging does not report provides-component:'ime'")
    if not min_sdk or min_sdk.group(1) != "26":
        errors.append(f"unexpected minSdk: {min_sdk.group(1) if min_sdk else None}")

    # 3. Permission surface from actual packaged manifest.
    perms_proc = run([str(aapt2), "dump", "permissions", str(apk)])
    perms_lines = [x.strip() for x in perms_proc.stdout.splitlines() if x.strip()]
    if perms_proc.returncode != 0:
        errors.append("aapt2 dump permissions failed: " + perms_proc.stderr[-500:])
    requested = [x.split(":", 1)[1].strip() for x in perms_lines if x.startswith("uses-permission:")]
    requested += [x.split(":", 1)[1].strip() for x in perms_lines if x.startswith("uses-permission-sdk-23:")]
    if requested:
        errors.append("unexpected requested permissions: " + ", ".join(requested))
    if perms_lines and perms_lines[0] != "package: com.mathime.keyboard":
        errors.append("unexpected aapt2 permissions output: " + " | ".join(perms_lines[:3]))

    # 4. Packaged manifest tree: verify service system-binding declaration.
    tree_proc = run([str(aapt2), "dump", "xmltree", "--file", "AndroidManifest.xml", str(apk)])
    tree = tree_proc.stdout
    if tree_proc.returncode != 0:
        errors.append("aapt2 dump xmltree failed: " + tree_proc.stderr[-500:])
    ime_decl = {
        "service_element_present": "E: service" in tree,
        "bind_input_method_permission_referenced": "android.permission.BIND_INPUT_METHOD" in tree,
        "android_view_InputMethod_action_referenced": "android.view.InputMethod" in tree,
        "android_view_im_metadata_referenced": "android.view.im" in tree,
        "internet_permission_absent_from_tree": "android.permission.INTERNET" not in tree,
    }
    for key, val in ime_decl.items():
        if not val:
            errors.append(f"packaged manifest check failed: {key}")

    # 5. Signature.
    sig_proc = run([str(apksigner), "verify", "--verbose", "--print-certs", str(apk)])
    sig_text = sig_proc.stdout + "\n" + sig_proc.stderr
    verifies = "Verifies" in sig_text
    v2 = "Verified using v2 scheme (APK Signature Scheme v2): true" in sig_text
    cert = re.search(r"(?:Signer #1|V\d+ Signer:) certificate SHA-256 digest: ([0-9a-f]+)", sig_text)
    if not (verifies and v2):
        errors.append(f"APK signature verification failed (exit {sig_proc.returncode})")

    # 6. JVM tests.
    test_results = []
    for xml_file in sorted((ROOT / "app/build/test-results/testDebugUnitTest").glob("TEST-*.xml")):
        root = ET.parse(xml_file).getroot()
        test_results.append({"suite": root.attrib["name"], "tests": int(root.attrib["tests"]), "failures": int(root.attrib["failures"]), "errors": int(root.attrib["errors"]), "skipped": int(root.attrib["skipped"])})
    if not test_results or any(x["failures"] or x["errors"] or x["tests"] == 0 for x in test_results):
        errors.append("JVM unit tests missing or failing")
    total_tests = sum(x["tests"] for x in test_results)
    total_bad = sum(x["failures"] + x["errors"] for x in test_results)

    report = {
        "status": "pass" if not errors else "fail",
        "label": args.label,
        "verified_at_utc": dt.datetime.now(dt.timezone.utc).isoformat(timespec="seconds"),
        "artifact": {"path": str(apk.relative_to(ROOT)).replace("\\", "/"), "bytes": size, "sha256": sha256},
        "package": {**package, "min_sdk": int(min_sdk.group(1)) if min_sdk else None, "target_sdk": int(target_sdk.group(1)) if target_sdk else None, "application_label": label.group(1) if label else None},
        "ime_component_reported_by_aapt2": has_ime,
        "requested_permissions": requested,
        "packaged_manifest_ime_contract": ime_decl,
        "compiled_dex_descriptors": descriptors_present,
        "apk_entries_checked": ["AndroidManifest.xml", "classes.dex", "resources.arsc", "res/xml/method.xml"],
        "signature": {"verified": verifies, "scheme": "APK Signature Scheme v2", "signer_certificate_sha256": cert.group(1) if cert else None, "debug_signed": "CN=Android Debug" in sig_text},
        "jvm_tests": {"total": total_tests, "failed_or_errored": total_bad, "suites": test_results},
        "build_tools": build_tools.name,
        "errors": errors,
        "not_verified_here": ["installation on a physical Android device", "visual rendering on a physical device", "third-party app compatibility", "browser/IME picker interaction"],
    }
    report_path = artifacts / f"verification-{args.label}.json"
    report_path.write_text(json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(report, ensure_ascii=False, indent=2))
    return 0 if not errors else 1


if __name__ == "__main__":
    sys.exit(main())
