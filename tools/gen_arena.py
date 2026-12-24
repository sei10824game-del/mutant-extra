"""Writes the walled 21x10x21 game test arena as a structure file."""
import gzip, pathlib, struct
def s(t): b = t.encode(); return struct.pack('>H', len(b)) + b
def tag(i, n, p): return bytes([i]) + s(n) + p
def ilist(v): return b'\x03' + struct.pack('>i', len(v)) + b''.join(struct.pack('>i', x) for x in v)
W, H = 21, 10
blocks = [tag(3, 'state', struct.pack('>i', 0 if y == 0 or x in (0, W - 1) or z in (0, W - 1) else 1)) + tag(9, 'pos', ilist((x, y, z))) + b'\0'
          for y in range(H) for x in range(W) for z in range(W)]
palette = [tag(8, 'Name', s('minecraft:' + n)) + b'\0' for n in ('smooth_stone', 'air')]
body = (tag(3, 'DataVersion', struct.pack('>i', 3465)) + tag(9, 'size', ilist((W, H, W))) + tag(9, 'entities', b'\0' + struct.pack('>i', 0))
        + tag(9, 'palette', b'\x0a' + struct.pack('>i', 2) + b''.join(palette)) + tag(9, 'blocks', b'\x0a' + struct.pack('>i', len(blocks)) + b''.join(blocks)) + b'\0')
out = pathlib.Path(__file__).resolve().parent.parent / 'src/harness/resources/data/mutantextra/structures/arena.nbt'
out.write_bytes(gzip.compress(b'\x0a' + s('') + body, mtime=0))
