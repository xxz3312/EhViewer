#!/usr/bin/env python3
"""Fail the release build if the APK is not ARM64-only or any ELF LOAD segment is not 16 KiB aligned."""

import struct
import sys
import zipfile
from pathlib import Path

PAGE_SIZE = 16384
PT_LOAD = 1
ABI = "arm64-v8a"
EM_AARCH64 = 183


def verify_elf(data):
    if len(data) < 64 or data[:4] != b"\x7fELF" or data[4] != 2 or data[5] not in (1, 2):
        raise ValueError("expected a 64-bit ELF")
    endian = "<" if data[5] == 1 else ">"
    if struct.unpack_from(endian + "H", data, 18)[0] != EM_AARCH64:
        raise ValueError("expected AArch64 ELF machine type")
    phoff = struct.unpack_from(endian + "Q", data, 32)[0]
    phentsize, phnum = struct.unpack_from(endian + "HH", data, 54)
    if phentsize < 56 or phnum == 0 or phoff + phentsize * phnum > len(data):
        raise ValueError("invalid program header table")
    count = 0
    for i in range(phnum):
        p_type, _, offset, vaddr, _, _, _, align = struct.unpack_from(
            endian + "IIQQQQQQ", data, phoff + i * phentsize
        )
        if p_type != PT_LOAD:
            continue
        count += 1
        if align < PAGE_SIZE or align & (align - 1) or (vaddr - offset) % PAGE_SIZE:
            raise ValueError(f"LOAD {i}: p_align={align:#x}, offset={offset:#x}, vaddr={vaddr:#x}")
    if not count:
        raise ValueError("no LOAD segments")
    return count


def verify_apk(path):
    checked = 0
    with zipfile.ZipFile(path) as apk:
        for entry in apk.infolist():
            parts = entry.filename.split("/")
            if len(parts) != 3 or parts[0] != "lib" or not parts[2].endswith(".so"):
                continue
            if parts[1] != ABI:
                raise ValueError(f"{path.name}: unexpected native ABI: {parts[1]}")
            try:
                count = verify_elf(apk.read(entry))
            except ValueError as error:
                raise ValueError(f"{path.name}: {entry.filename}: {error}") from error
            print(f"{path.name}: {entry.filename}: {count} LOAD segments aligned")
            checked += 1
    if not checked:
        raise ValueError(f"{path.name}: no ARM64 native libraries found")
    return checked


def main():
    if len(sys.argv) < 2:
        sys.exit("usage: verify_16k.py APK [APK ...]")
    try:
        total = sum(verify_apk(Path(arg)) for arg in sys.argv[1:])
        if total == 0:
            raise ValueError("no 64-bit libraries verified across APKs")
    except (OSError, ValueError, zipfile.BadZipFile, struct.error) as error:
        sys.exit(str(error))
    print(f"Verified {total} 64-bit shared libraries")


if __name__ == "__main__":
    main()
