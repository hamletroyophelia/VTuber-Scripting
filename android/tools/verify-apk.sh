#!/usr/bin/env bash
# Inspect one installable APK. Requires the Android build-tools, NDK and Python 3.
set -euo pipefail
apk=$1
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}"
tools="${ANDROID_BUILD_TOOLS:-$sdk/build-tools/35.0.0}"
ndk="${ANDROID_NDK_HOME:-$sdk/ndk/28.2.13676358}"
case "$(uname -s)" in
  Linux) host=linux-x86_64 ;;
  Darwin) host=darwin-x86_64 ;;
  *) echo "Linux or macOS required." >&2; exit 2 ;;
esac
reader="$ndk/toolchains/llvm/prebuilt/$host/bin/llvm-readelf"
"$tools/apksigner" verify --verbose --print-certs "$apk"
"$tools/zipalign" -c -P 16 4 "$apk"
echo "zipalign -c -P 16 4 passed"
python3 - "$apk" "$reader" "$tools/aapt" <<'PY'
import hashlib, pathlib, struct, subprocess, sys, tempfile, zipfile
apk, reader, aapt = sys.argv[1:]
meta = subprocess.check_output([aapt, "dump", "badging", apk], text=True)
required = ["package: name='dev.roy.vtuber'", "sdkVersion:'26'", "targetSdkVersion:'35'",
            "launchable-activity: name='dev.roy.vtuber.MainActivity'"]
for field in required:
    if field not in meta:
        raise SystemExit("Unexpected manifest. Expected " + field)
for line in meta.splitlines():
    if line.startswith(("package:", "sdkVersion:", "targetSdk", "native-code:",
                        "application-label:", "application-debuggable", "uses-permission:")):
        print(line)
if "application-debuggable" in meta:
    raise SystemExit("Public preview must not be debuggable")
with zipfile.ZipFile(apk) as z, open(apk, "rb") as raw, tempfile.TemporaryDirectory() as tmp:
    names = set(z.namelist())
    if len(names) != len(z.infolist()):
        raise SystemExit("Duplicate APK entries")
    machines = {"arm64-v8a": 183, "x86_64": 62}  # EM_AARCH64, EM_X86_64
    for abi in machines:
        filename = "lib/" + abi + "/libvtuber.so"
        if filename not in names:
            raise SystemExit("Missing " + filename)
    for name in sorted(names):
        if name.lower().endswith((".mp3", ".mp4", ".ogg", ".m4a", ".wav", ".flac", ".aac", ".opus", ".webm",
                                 ".keystore", ".jks", ".pem", ".p12", ".pfx")):
            raise SystemExit("Unexpected asset " + name)
        if not name.endswith(".so"):
            continue
        entry = z.getinfo(name)
        raw.seek(entry.header_offset + 26)
        lengths = struct.unpack("<HH", raw.read(4))
        offset = entry.header_offset + 30 + sum(lengths)
        if entry.compress_type != zipfile.ZIP_STORED or offset % 16384:
            raise SystemExit("Compressed or unaligned library " + name)
        # Check the actual ELF header as well as the advertised directory.
        data = z.read(entry)
        parts = name.split("/")
        if (len(parts) != 3 or parts[0] != "lib" or parts[1] not in machines
                or len(data) < 64 or data[:6] != b"\x7fELF\x02\x01"
                or struct.unpack_from("<HH", data, 16) != (3, machines[parts[1]])):
            raise SystemExit("Not a 64-bit shared object for this ABI: " + name)
        lib = pathlib.Path(tmp) / "lib.so"
        lib.write_bytes(data)
        elf = subprocess.check_output([reader, "-lW", str(lib)], text=True)
        segments = [int(row.split()[-1], 16) for row in elf.splitlines() if row.strip().startswith("LOAD ")]
        if not segments or min(segments) < 16384:
            raise SystemExit("Unaligned ELF LOAD segment in " + name)
        if name.endswith("/libvtuber.so"):
            exports = subprocess.check_output([reader, "--dyn-syms", "--wide", str(lib)], text=True)
            for method in ("dispatch", "work", "artwork"):
                if "Java_dev_roy_vtuber_NativeBridge_" + method not in exports:
                    raise SystemExit("Missing JNI export " + method)
        print(name, "offset", offset, "ELF LOAD", segments)
print(hashlib.sha256(pathlib.Path(apk).read_bytes()).hexdigest(), pathlib.Path(apk).name)
PY
