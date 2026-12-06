#!/usr/bin/env python3
"""Resolve the fork's release version, including upstream CI version overrides."""

import json
import os
import pathlib
import re
import subprocess

UPSTREAM = "MiaM1ku/uu-enhance-android"


def release_at(repository, suffix):
    response = subprocess.run(
        ["gh", "api", f"repos/{repository}/releases/{suffix}"],
        capture_output=True, text=True, encoding="utf-8", check=False,
    )
    if response.returncode == 0:
        return json.loads(response.stdout)
    if "HTTP 404" in response.stderr:
        return None
    raise RuntimeError(response.stderr)


def main():
    source = pathlib.Path("app/build.gradle").read_text(encoding="utf-8")
    code = int(re.search(r"def modVersionCode\b[^\n]*\?:\s*['\"](\d+)['\"]", source).group(1))
    name = re.search(r"def modVersionName\b[^\n]*\?:\s*['\"]([^'\"]+)['\"]", source).group(1)
    upstream = release_at(UPSTREAM, "latest")
    if upstream:
        match = re.fullmatch(r"(\d+)-(\d+\.\d+\.\d+)", upstream["tag_name"])
        if not match:
            raise RuntimeError(f"Unrecognized upstream tag: {upstream['tag_name']}")
        upstream_code, upstream_name = int(match[1]), match[2]
        if upstream_code >= code:
            # Never assign a newer upstream release's version to unsynchronized code.
            subprocess.run(
                ["git", "fetch", "--no-tags", f"https://github.com/{UPSTREAM}.git", f"refs/tags/{upstream['tag_name']}"],
                check=True,
            )
            subprocess.run(["git", "merge-base", "--is-ancestor", "FETCH_HEAD", "HEAD"], check=True)
            code, name = upstream_code, upstream_name
    if code <= 0 or not re.fullmatch(r"\d+\.\d+\.\d+", name):
        raise RuntimeError(f"Invalid release version: {code}-{name}")
    tag = f"{code}-{name}"
    existing = release_at(os.environ["GITHUB_REPOSITORY"], f"tags/{tag}")
    publish = True
    if existing:
        names = {asset["name"] for asset in existing["assets"]}
        publish = existing["draft"] or not (
            f"io.github.miam1ku.uuunlocker-{tag}.apk" in names
            and f"io.github.miam1ku.uuunlocker-{tag}-modern.apk" in names
            and "SHA256SUMS.txt" in names
            and any(re.fullmatch(rf"uuyc-.+-enhanced-{re.escape(name)}\.apk", asset) for asset in names)
        )
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        for key, value in {"code": code, "name": name, "tag": tag, "publish": str(publish).lower()}.items():
            print(f"{key}={value}", file=output)
    with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as summary:
        print(f"版本：{tag}。" + ("构建并发布。" if publish else "已完整发布，跳过重复构建。"), file=summary)


if __name__ == "__main__":
    main()
