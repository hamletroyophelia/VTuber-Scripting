#!/usr/bin/env bash
# Called from Gradle. The generated .so files live under app/build, never src.
set -euo pipefail
cd "$(dirname "$0")/../core"
ndk="${ANDROID_NDK_HOME:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}/ndk/28.2.13676358}"
case "$(uname -s)" in
  Linux) host=linux-x86_64 ;;
  Darwin) host=darwin-x86_64 ;;
  *) echo 'Use Linux or macOS for the Android NDK build.' >&2; exit 2 ;;
esac
bin="$ndk/toolchains/llvm/prebuilt/$host/bin"
[[ -x "$bin/llvm-ar" ]] || { echo "Set ANDROID_NDK_HOME to an installed NDK r28c ($ndk)." >&2; exit 1; }
export CARGO_TARGET_DIR="$PWD/target"
for abi in arm64-v8a x86_64; do
  case "$abi" in
    arm64-v8a) target=aarch64-linux-android ;;
    x86_64) target=x86_64-linux-android ;;
  esac
  key="${target//-/_}"
  upper="$(printf '%s' "$key" | tr '[:lower:]' '[:upper:]')"
  cc="$bin/${target}26-clang"
  export "CC_$key=$cc" "AR_$key=$bin/llvm-ar"
  export "CARGO_TARGET_${upper}_LINKER=$cc"
  export "CARGO_TARGET_${upper}_RUSTFLAGS=-C link-arg=-Wl,-z,max-page-size=16384"
  cargo build --lib --release --locked --target "$target"
  out="../app/build/generated/rust/$abi"
  mkdir -p "$out"
  cp "target/$target/release/libvtuber.so" "$out/"
done
