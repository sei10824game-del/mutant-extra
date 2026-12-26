"""Tiny box-model DSL: one definition -> Java LayerDefinition + auto-packed, painted texture (and glow map)."""
import zlib, numpy as np
from PIL import Image

FACES = ('top', 'bottom', 'right', 'front', 'left', 'back')
LIGHT = dict(top=.16, bottom=-.24, right=-.04, front=.04, left=-.04, back=-.08)

def ramp(s):
    return [tuple(int(c[i:i + 2], 16) for i in (0, 2, 4)) for c in s.split()]

def smooth(rng, h, w, cell):
    g = rng.random((h // cell + 2, w // cell + 2))
    y, x = np.mgrid[0:h, 0:w] / cell
    yi, xi = y.astype(int), x.astype(int); fy, fx = y - yi, x - xi
    fy, fx = fy * fy * (3 - 2 * fy), fx * fx * (3 - 2 * fx)
    return (g[yi, xi] * (1 - fx) + g[yi, xi + 1] * fx) * (1 - fy) + (g[yi + 1, xi] * (1 - fx) + g[yi + 1, xi + 1] * fx) * fy

def quant(v, r, alpha=255):
    idx = np.clip((v * len(r)).astype(int), 0, len(r) - 1)
    rgb = np.array(r, np.uint8)[idx]
    return np.dstack([rgb, np.full(v.shape, alpha, np.uint8)])

def mat(r, style='flesh', alpha=255, cell=3, contrast=.55, spots=None, tear=0, strips=False, edge=.13, glow=False):
    """Material -> paint(face, w, h, rng) returning (rgba, glowmask)."""
    r = ramp(r) if isinstance(r, str) else r
    sp = ramp(spots) if spots else None
    def paint(face, w, h, rng):
        n = smooth(rng, h, w, cell) * .7 + smooth(rng, h, w, 1) * .3
        y, x = np.mgrid[0:h, 0:w]
        v = .5 + (n - .5) * contrast + LIGHT[face]
        if face not in ('top', 'bottom') and h > 3:
            v += .12 - .26 * y / (h - 1)
        if style == 'fur':
            v += (rng.random(w)[None, :] - .5) * .22 + (rng.random((h, w)) > .85) * .12
        elif style == 'chitin':
            v += np.where((y + (x % 7 == 3)) % 5 == 0, -.18, 0) + np.where((y + (x % 7 == 3)) % 5 == 1, .1, 0)
        elif style == 'cloth':
            v += np.sin(x * 1.25 + rng.random() * 6) * .1 + (rng.random((h, w)) > .93) * -.15
        elif style == 'metal':
            v += np.where((x + y) % 9 == 0, .1, 0) + (rng.random((h, w)) > .9) * -.16
        if edge and w > 2 and h > 2:
            v[0] += edge; v[-1] -= edge * 1.3; v[:, 0] -= edge * .6; v[:, -1] -= edge * .6
        if style == 'metal' and w > 5 and h > 5:
            for a, b in ((1, 1), (1, -2), (-2, 1), (-2, -2)): v[a, b] += .3
        img = quant(np.clip(v, 0, .999), r, alpha)
        if style == 'slime' and w > 6 and h > 6:
            img[0], img[-1] = [np.append(r[-1], min(255, alpha + 60))] * 2
            img[:, 0], img[:, -1] = [np.append(r[-2], min(255, alpha + 45))] * 2
            for _ in range(w * h // 70):
                a, b = rng.integers(2, h - 2), rng.integers(2, w - 2)
                img[a, b] = np.append(r[-1], min(255, alpha + 70))
        if sp is not None:
            for _ in range(max(1, w * h // 34)):
                a, b, c = rng.integers(0, h), rng.integers(0, w), sp[rng.integers(0, len(sp))]
                img[a, b, :3] = c
                if rng.random() > .4: img[min(a + 1, h - 1), b, :3] = np.array(c) * .8
                if rng.random() > .5: img[a, min(b + 1, w - 1), :3] = c
        if face not in ('top', 'bottom'):
            for c in range(w):
                if tear: img[h - int(rng.integers(0, tear + 1)):, c, 3] = 0
                if strips and (c % 3 == 2 or rng.random() > .8): img[:, c, 3] = 0
                elif strips: img[h - int(rng.integers(0, h // 2 + 1)):, c, 3] = 0
        elif strips and face == 'bottom' or tear and face == 'bottom':
            img[..., 3] = 0
        return img, np.full((h, w), bool(glow))
    return paint

class Box:
    def __init__(s, o, size, paint, decor=None, inflate=0., mirror=False, share=None):
        s.o, s.size, s.paint, s.decor, s.inflate, s.mirror, s.share = o, size, paint, decor or {}, inflate, mirror, share

class Part:
    def __init__(s, model, name, pivot, rot, parent):
        s.model, s.name, s.pivot, s.rot, s.parent, s.boxes = model, name, pivot, rot, parent, []
        model.parts.append(s)
    def box(s, o, size, paint, **k):
        s.boxes.append(Box(o, size, paint, **k)); return s
    def part(s, name, pivot=(0, 0, 0), rot=(0, 0, 0)):
        return Part(s.model, name, pivot, rot, s)

class Model:
    def __init__(s, name, colors=None):
        s.name, s.parts, s.colors = name, [], colors or {}
        s.root = Part(s, 'body_root', (0, 24, 0), (0, 0, 0), None)

    def pack(s):
        uniq, seen = [], {}
        for p in s.parts:
            for b in p.boxes:
                if b.share and b.share in seen: b.src = seen[b.share]; continue
                b.src = b; uniq.append(b)
                if b.share: seen[b.share] = b
        for W, H in ((64, 32), (64, 64), (128, 64), (128, 128), (256, 128), (256, 256), (512, 256), (512, 512)):
            x = y = row = 0; ok = True
            for b in sorted(uniq, key=lambda b: -(b.size[1] + b.size[2])):
                w, h, d = b.size; bw, bh = 2 * (w + d), h + d
                if x + bw > W: x, y, row = 0, y + row, 0
                if bw > W or y + bh > H: ok = False; break
                b.uv = (x, y); x += bw; row = max(row, bh)
            if ok: s.W, s.H, s.uniq = W, H, uniq; return
        raise SystemExit(f'{s.name}: texture does not fit')

    def texture(s):
        img, glow = np.zeros((s.H, s.W, 4), np.uint8), np.zeros((s.H, s.W), bool)
        for i, b in enumerate(s.uniq):
            (u, v), (w, h, d) = b.uv, b.size
            rect = dict(top=(u + d, v, w, d), bottom=(u + d + w, v, w, d), right=(u, v + d, d, h), front=(u + d, v + d, w, h),
                        left=(u + d + w, v + d, d, h), back=(u + 2 * d + w, v + d, w, h))
            for f in FACES:
                x, y, fw, fh = rect[f]
                rng = np.random.default_rng(zlib.crc32(f'{s.name}{i}{f}'.encode()))
                px, gl = b.paint(f, fw, fh, rng)
                art = b.decor.get(f) or (b.decor.get('sides') if f in ('left', 'right') else None)
                for j, line in enumerate(art or ()):
                    for k, ch in enumerate(line):
                        if ch in '. ' or j >= fh or k >= fw: continue
                        if ch == '_': px[j, k, 3] = 0; gl[j, k] = False; continue
                        c = s.colors[ch]; g = c.endswith('*')
                        px[j, k] = (*ramp(c.rstrip('*'))[0], 255); gl[j, k] = g
                img[y:y + fh, x:x + fw] = px; glow[y:y + fh, x:x + fw] = gl
        g = img.copy(); g[~glow] = 0
        return Image.fromarray(img), (Image.fromarray(g) if glow.any() else None)

    def java(s):
        out = [f'    public static LayerDefinition {s.name}() {{', '        MeshDefinition mesh = new MeshDefinition();']
        var = {None: 'mesh.getRoot()'}
        f = lambda v: f'{v:g}F' if v % 1 else f'{int(v)}'
        for i, p in enumerate(s.parts):
            var[p] = f'p{i}'
            cubes = 'CubeListBuilder.create()'
            for b in p.boxes:
                u, v = b.src.uv
                cubes += f'.texOffs({u}, {v})' + (f'.mirror({str(b.mirror).lower()})' if any(q.mirror for q in p.boxes) else '')
                cubes += '.addBox(' + ', '.join(map(f, (*b.o, *b.size))) + (f', new CubeDeformation({f(b.inflate)})' if b.inflate else '') + ')'
            pose = 'PartPose.offsetAndRotation(' + ', '.join(map(f, (*p.pivot, *p.rot))) + ')' if any(p.rot) else 'PartPose.offset(' + ', '.join(map(f, p.pivot)) + ')'
            leaf = not any(q.parent is p for q in s.parts)
            out.append(f'        {"" if leaf else "PartDefinition " + var[p] + " = "}{var[p.parent]}.addOrReplaceChild("{p.name}", {cubes}, {pose});')
        out += [f'        return LayerDefinition.create(mesh, {s.W}, {s.H});', '    }']
        names = [p.name for p in s.parts]; assert len(set(names)) == len(names), f'duplicate part in {s.name}'
        return '\n'.join(out)
