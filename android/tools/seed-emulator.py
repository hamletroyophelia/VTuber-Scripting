#!/usr/bin/env python3
"""Copy the Rust examples' public metadata to a dedicated, debuggable emulator."""
import argparse
import pathlib
import re
import subprocess
import tarfile
import tempfile

APP = "dev.roy.vtuber"
PUBLIC = re.compile(
    r"v1/org-0/(?:audience|live|channels/UC[A-Za-z0-9_-]{22})\.json|art/[a-f0-9]{16}\.img"
)


def main():
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("serial", help="dedicated emulator only, for example emulator-5554")
    p.add_argument("directory", type=pathlib.Path, help="public_cache output")
    args = p.parse_args()
    if not re.fullmatch(r"emulator-[0-9]+", args.serial):
        p.error("Choose a dedicated Android emulator")
    adb = ["adb", "-s", args.serial, "shell", "-T"]
    sandbox = [*adb, "run-as", APP]
    uid = int(subprocess.check_output([*sandbox, "id", "-u"], text=True).strip())
    files = sorted(
        (f, f.relative_to(args.directory).as_posix())
        for f in args.directory.rglob("*")
        if not f.is_symlink() and f.is_file() and PUBLIC.fullmatch(f.relative_to(args.directory).as_posix())
    )
    if not any(name == "v1/org-0/audience.json" for _, name in files):
        p.error("Collect public metadata first")
    with tempfile.TemporaryFile() as output:
        with tarfile.open(fileobj=output, mode="w", format=tarfile.USTAR_FORMAT) as archive:
            for source, name in files:
                with source.open("rb") as content:
                    info = tarfile.TarInfo(name)
                    info.size = source.stat().st_size
                    info.uid = info.gid = uid
                    info.mode = 0o600
                    info.mtime = int(source.stat().st_mtime)
                    archive.addfile(info, content)
        output.seek(0)
        subprocess.run([*adb, "am", "force-stop", APP], check=True)
        subprocess.run([*sandbox, "mkdir", "-p", "files"], check=True)
        subprocess.run([*sandbox, "tar", "-xf", "-", "-C", "files"], stdin=output, check=True)
    print(f"Copied {len(files)} public cache files to {args.serial}. No preferences imported.")


if __name__ == "__main__":
    main()
