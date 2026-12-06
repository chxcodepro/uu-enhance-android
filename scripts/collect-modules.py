#!/usr/bin/env python3
"""Validate isolated Xposed entry points and collect both signed release APKs."""

import json
import pathlib
import shutil
import zipfile


def main():
    output = pathlib.Path("dist")
    output.mkdir(exist_ok=True)
    versions = []
    for flavor in ("legacy", "modern"):
        directory = pathlib.Path(f"app/build/outputs/apk/{flavor}/release")
        meta = json.loads((directory / "output-metadata.json").read_text(encoding="utf-8"))["elements"][0]
        version = (meta["versionCode"], meta["versionName"])
        versions.append(version)
        source = directory / meta["outputFile"]
        with zipfile.ZipFile(source) as apk:
            assert apk.testzip() is None, f"Corrupt {flavor} APK"
            entries = set(apk.namelist())
            if flavor == "legacy":
                assert apk.read("assets/xposed_init").strip() == b"io.github.miam1ku.uuunlocker.LegacyModule"
                assert not any(name.startswith("META-INF/xposed/") for name in entries)
            else:
                assert "assets/xposed_init" not in entries
                assert apk.read("META-INF/xposed/java_init.list").strip() == b"io.github.miam1ku.uuunlocker.ModuleMain"
                assert apk.read("META-INF/xposed/scope.list").strip() == b"com.netease.uuremote"
                assert b"minApiVersion=102" in apk.read("META-INF/xposed/module.prop")
        suffix = "-modern" if flavor == "modern" else ""
        target = output / f"io.github.miam1ku.uuunlocker-{version[0]}-{version[1]}{suffix}.apk"
        shutil.copyfile(source, target)
        print(f"{flavor}: {target}")
    assert versions[0] == versions[1], "Module flavors must have identical versions"


if __name__ == "__main__":
    main()
