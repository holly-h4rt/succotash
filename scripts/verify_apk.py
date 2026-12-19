#!/usr/bin/env python3
"""Validate release APKs before CI uploads or publishes them."""

import argparse
import os
import re
import subprocess
import sys
from pathlib import Path

COMPONENT_TAGS = {"activity", "activity-alias", "service", "receiver"}
LEGACY_PACKAGE = "acr.browser.lightning"


def version_key(path: Path) -> tuple[int, ...]:
    return tuple(int(part) if part.isdigit() else 0 for part in re.split(r"[.-]", path.name))


def find_build_tools() -> Path:
    for env in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        root = os.environ.get(env)
        if not root:
            continue
        build_tools = Path(root) / "build-tools"
        if not build_tools.is_dir():
            continue
        for candidate in sorted(build_tools.iterdir(), key=version_key, reverse=True):
            if (candidate / "aapt2").exists() and (candidate / "apksigner").exists():
                return candidate
    raise SystemExit("Android build-tools not found; set ANDROID_HOME")


def run(command: list[str]) -> str:
    result = subprocess.run(command, capture_output=True, text=True)
    if result.returncode != 0:
        raise SystemExit(f"command failed: {' '.join(command)}\n{result.stdout}{result.stderr}")
    return result.stdout


def parse_manifest(xmltree: str) -> list[dict]:
    nodes: list[dict] = []
    stack: list[dict] = []
    for line in xmltree.splitlines():
        element = re.match(r"^(\s*)E: (\S+)", line)
        if element:
            indent, tag = len(element.group(1)), element.group(2)
            while stack and stack[-1]["indent"] >= indent:
                stack.pop()
            if stack and tag == "intent-filter":
                stack[-1]["has_filter"] = True
            node = {"indent": indent, "tag": tag, "attrs": {}, "has_filter": False}
            stack.append(node)
            nodes.append(node)
            continue
        attribute = re.match(r"^\s*A: .*?:(\w+)\(0x[0-9a-f]+\)=(.*)$", line)
        if attribute and stack:
            raw = attribute.group(2).strip()
            quoted = re.match(r'^"([^"]*)"', raw)
            stack[-1]["attrs"][attribute.group(1)] = quoted.group(1) if quoted else raw
    return nodes


def check_apk(
    apk: Path,
    build_tools: Path,
    expect_name: str | None = None,
    expect_code: int | None = None,
) -> list[str]:
    errors: list[str] = []
    nodes = parse_manifest(
        run([str(build_tools / "aapt2"), "dump", "xmltree", "--file", "AndroidManifest.xml", str(apk)])
    )

    activities = {node["attrs"].get("name") for node in nodes if node["tag"] == "activity"}
    for node in nodes:
        name = node["attrs"].get("name")
        if node["tag"] == "activity-alias":
            target = node["attrs"].get("targetActivity")
            if not target:
                errors.append(f"{name}: activity-alias has no android:targetActivity")
            elif target not in activities:
                errors.append(f"{name}: targetActivity {target} is not declared as an <activity>")
        if node["tag"] in COMPONENT_TAGS and node["has_filter"] and "exported" not in node["attrs"]:
            errors.append(f"{name}: has an <intent-filter> but no android:exported")
        if name and name.startswith(LEGACY_PACKAGE):
            errors.append(f"{name}: component still uses the {LEGACY_PACKAGE} package")

    badging = run([str(build_tools / "aapt2"), "dump", "badging", str(apk)])
    package_line = next((line for line in badging.splitlines() if line.startswith("package:")), "")
    name_match = re.search(r"versionName='([^']*)'", package_line)
    code_match = re.search(r"versionCode='(\d+)'", package_line)
    if expect_name is not None and (name_match is None or name_match.group(1) != expect_name):
        errors.append(f"versionName is {name_match.group(1) if name_match else 'missing'}, expected {expect_name}")
    if expect_code is not None and (code_match is None or int(code_match.group(1)) != expect_code):
        errors.append(f"versionCode is {code_match.group(1) if code_match else 'missing'}, expected {expect_code}")
    native_code = [line for line in badging.splitlines() if line.startswith("native-code")]
    if native_code != ["native-code: 'arm64-v8a'"]:
        errors.append(f"unexpected native code: {native_code or 'none'}")

    run([str(build_tools / "apksigner"), "verify", "--min-sdk-version", "24", str(apk)])
    run([str(build_tools / "zipalign"), "-c", "-P", "16", "4", str(apk)])
    return errors


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--expect-version-name", help="fail unless every APK reports this versionName")
    parser.add_argument("--expect-version-code", type=int, help="fail unless every APK reports this versionCode")
    parser.add_argument("apks", nargs="+", type=Path)
    args = parser.parse_args()

    build_tools = find_build_tools()
    failed = False
    for apk in args.apks:
        errors = check_apk(apk, build_tools, args.expect_version_name, args.expect_version_code)
        if errors:
            failed = True
            print(f"{apk}: FAIL")
            for error in errors:
                print(f"  - {error}")
        else:
            print(f"{apk}: OK")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
