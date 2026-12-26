#!/usr/bin/env python3
"""Regenerate the offline APK notices from the locked Android dependency trees."""
import collections
import json
import pathlib
import subprocess

ROOT = pathlib.Path(__file__).resolve().parents[1]
ASSET = ROOT / "app/src/main/assets/third-party.txt"
HEADER = """VTuber Now & Music · Android
Third-party software notices

These are dependency licenses, not a license grant for the application, the
metadata, the images or any recordings. No third-party music is distributed.

Android runtime and build components under Apache License 2.0
  AndroidX, Jetpack Compose, Material 3, Material Icons, Accompanist
  https://developer.android.com/jetpack/androidx
  https://github.com/google/accompanist
  Android Gradle Plugin, Gradle wrapper and Android NDK
  https://developer.android.com/studio  https://github.com/gradle/gradle
  Kotlin, Kotlin coroutines and Kotlin serialization by JetBrains
  https://github.com/JetBrains/kotlin  https://github.com/Kotlin/kotlinx.coroutines
  https://github.com/Kotlin/kotlinx.serialization
  Coil 2.7.0 by Coil contributors (https://github.com/coil-kt/coil)
  OkHttp 4.12.0 and Okio 3.9.0 by Square (https://square.github.io/okhttp/)
  Guava ListenableFuture and JSpecify (https://github.com/jspecify/jspecify)
  Rust standard library (Apache 2.0 option), https://github.com/rust-lang/rust

For exact Gradle versions see app/build.gradle.kts and run
./gradlew :app:dependencies --configuration previewRuntimeClasspath.
See also AndroidX license files and OkHttp public suffix notices in the APK.

Rust packages used to build the Android libraries (including build dependencies)
The links identify source releases. Unmodified MPL 2.0 sources are available
from the corresponding version links below via Download crate, and directly at
https://crates.io/api/v1/crates/NAME/VERSION/download. The MPL applies to
the covered files. Cargo.lock provides exact release checksums.
For dual-licensed dependencies the Apache 2.0 or MIT option may be used.
The Apache 2.0 and MPL 2.0 texts below also cover packages that omit the
full license from their crate archive. Source files in the referenced archives
retain their notices.
"""


def cargo(*args):
    return subprocess.check_output(["cargo", *args], cwd=ROOT / "core", text=True)


def main():
    resolved = {}
    for target in ["aarch64-linux-android", "x86_64-linux-android"]:
        tree = cargo("tree", "--locked", "--target", target, "-e", "normal,build",
                     "--prefix", "none", "--format", "{p}")
        active = {" ".join(s.split()[:2]) for s in tree.splitlines()}
        metadata = cargo("metadata", "--format-version", "1", "--filter-platform", target, "--locked")
        for package in json.loads(metadata)["packages"]:
            name, version = package["name"], package["version"]
            if f"{name} v{version}" in active and package["source"]:
                resolved[name, version] = package
    links, texts = [], collections.defaultdict(list)
    for (name, version), pkg in sorted(resolved.items()):
        label = f"{name} {version}"
        links.append(f"{label}  {pkg['license']}  https://crates.io/crates/{name}/{version}")
        folder = pathlib.Path(pkg["manifest_path"]).parent
        for item in sorted(folder.iterdir()):
            if item.is_file() and item.name.upper().startswith(("LICENCE", "LICENSE", "COPYING", "NOTICE")):
                text = "\n".join(s.rstrip() for s in item.read_text(encoding="utf-8-sig").strip().splitlines())
                if text:
                    texts[text].append(f"{label} {item.name}")
    rendered = HEADER + "\n" + "\n".join(links) + "\n"
    for text, origins in texts.items():
        rendered += "\n" + "=" * 76 + "\n" + "\n".join(origins) + "\n\n" + text + "\n"
    ASSET.parent.mkdir(parents=True, exist_ok=True)
    ASSET.write_text(rendered, encoding="utf-8")
    print(f"{len(resolved)} Rust packages, {len(texts)} distinct notice files")


if __name__ == "__main__":
    main()
