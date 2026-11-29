import sys
import zipfile
import re
import shutil
import zlib
import hashlib
import struct

def patch_dex_bytes(dex_raw: bytes) -> bytes:
    dex = bytearray(dex_raw)

    old1 = b'Lkotlinx/coroutines/CoroutineExceptionHandler;'
    new1 = b'Lkotlinx/coroutine0/CoroutineExceptionHandler;'

    old2 = b'Lkotlinx/coroutines/internal/MainDispatcherFactory;'
    new2 = b'Lkotlinx/coroutine1/internal/MainDispatcherFactory;'

    idx1 = dex.find(old1)
    if idx1 != -1:
        dex[idx1:idx1+len(old1)] = new1

    idx2 = dex.find(old2)
    if idx2 != -1:
        dex[idx2:idx2+len(old2)] = new2

    # Recalculate SHA-1
    sig = hashlib.sha1(dex[32:]).digest()
    dex[12:32] = sig

    # Recalculate Adler32
    cs = zlib.adler32(dex[12:]) & 0xffffffff
    dex[8:12] = struct.pack('<I', cs)

    return bytes(dex)

def main():
    if len(sys.argv) < 3:
        print("Usage: tools_inject_engine.py <apk_path> <classes_dex_path>")
        sys.exit(1)

    apk = sys.argv[1]
    src_dex = sys.argv[2]

    with open(src_dex, 'rb') as f:
        raw_dex_data = f.read()

    patched_dex_data = patch_dex_bytes(raw_dex_data)

    zin = zipfile.ZipFile(apk, 'r')
    entries = []
    dex_names = []
    for item in zin.infolist():
        entries.append((item, zin.read(item.filename)))
        if re.match(r'^classes\d*\.dex$', item.filename):
            dex_names.append(item.filename)
    zin.close()

    indices = [1 if x == 'classes.dex' else int(re.search(r'\d+', x).group()) for x in dex_names]
    next_name = f'classes{max(indices) + 1}.dex'

    tmp = apk + '.tmp'
    zout = zipfile.ZipFile(tmp, 'w')
    for item, content in entries:
        zout.writestr(item, content)

    zout.writestr(next_name, patched_dex_data)
    zout.close()
    shutil.move(tmp, apk)
    print(f"Successfully injected patched backend engine as {next_name}!")

if __name__ == "__main__":
    main()
