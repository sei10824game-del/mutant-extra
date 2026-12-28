"""The mutants (and their projectiles) described with modelgen."""
import math
from modelgen import Model, mat

def side(name, s): return f'{name}_{"r" if s < 0 else "l"}'

def draw(w, h, *layers):
    """Rows of decor from (character, condition(x, y)) pairs; later layers win."""
    return [''.join(next((c for c, f in reversed(layers) if f(x, y)), '.') for x in range(w)) for y in range(h)]

def oval(cx, cy, rx, ry): return lambda x, y: ((x + .5 - cx) / rx) ** 2 + ((y + .5 - cy) / ry) ** 2 <= 1

# ------------------------------------------------------------------ spider
def spider():
    m = Model('spider', dict(r='ff2418*', R='a80d0d*', w='ffd0b0*', k='0d0908', g='a6ff3a*', G='4f9a16*', b='e8dcc0', B='b8a484', c='8c1518', d='c4262a'))
    hide = mat('120d0c 1f1715 2c211d 3a2c26 4b3a31 5f4b3f', 'fur')
    plate = mat('17100f 281b19 3b2825 523731 6d4a40 8a6353', 'chitin')
    blade = mat('3a0b0c 5c1213 841d1a ab3426 cf5c3b eb9a63', 'metal', edge=.2)
    bone = mat('6e5f49 94836a b8a788 d8caa9 efe5c9', contrast=.35)
    sac = mat('2c5a0c 46830f 69b01c 95d934 c6f56a', 'slime', glow=True)
    body = m.root.part('body', (0, -17, 0))
    body.box((-7, -5, -9), (14, 10, 17), hide).box((-5, -8, -7), (10, 4, 13), plate)
    for i, (x, z, r) in enumerate(((-3, -3, -.3), (3, 0, .3), (-2, 4, -.2))):
        body.part(f'spike{i}', (x, -7, z), (-.35, 0, r)).box((-1, -7, -1), (2, 8, 2), bone, share='spk')
    head = body.part('head', (0, -1, -9))
    head.box((-6, -6, -10), (12, 11, 10), hide, decor=dict(front=[
        '............', '.rr......rr.', '.rrr....rrr.', '..kk.rr.kk..', '.....wr.....', 'rr.r....r.rr', 'rw........wr', '....kkkk....', '..cc.kk.cc..', '.ccc....ccc.'],
        right=['', '', '.......rr.', '....r..rw.', '.......kk.', '..r.......'], left=['', '', '.rr.......', '.wr..r....', '.kk.......', '.......r..']))
    head.box((-7, -8, -8), (14, 4, 8), plate)
    head.part('bigeye', (4, -4, -10), (0, -.2, .2)).box((-3, -3, -2), (6, 6, 4), mat('4c0605 7d0b08 b81610 ee3420', 'slime', glow=True),
        decor=dict(front=['.rrrr.', 'rwwrrr', 'rwkkrr', 'rrkkrr', 'rrkkrr', '.rrrr.']))
    for s in (-1, 1):
        f = head.part(side('fang', s), (3.5 * s, 4, -9), (-.15, 0, -.12 * s)).box((-2, 0, -2), (4, 6, 4), plate, share='fang', mirror=s > 0)
        f.part(side('fang_tip', s), (0, 6, 0), (.45, 0, 0)).box((-1, -1, -1), (2, 7, 2), blade, share='fangt', mirror=s > 0)
        head.part(side('palp', s), (6 * s, 3, -7), (.35, -.25 * s, 0)).box((-1, -1, -8), (2, 2, 8), hide, share='palp', mirror=s > 0)
    ab = body.part('abdomen', (0, -3, 7), (.42, 0, 0))
    ab.box((-5, -4, 0), (10, 8, 5), plate)
    ab.box((-11, -10, 4), (22, 17, 22), hide, decor=dict(top=[''] * 3 + [
        '......cc......cc......', '......dcc....ccd......', '.......dcc..ccd.......', '........dccccd........', '.........dccd.........', '..........cc..........',
        '.........dccd.........', '........dccccd........', '.......dcc..ccd.......', '......dcc....ccd......', '......cc......cc......'],
        back=[''] * 4 + ['........cccccc........', '.........dccd.........', '..........cc..........', '.........dccd.........', '........cccccc........']))
    ab.box((-8, -13, 8), (16, 4, 14), plate)
    for i, (o, sz) in enumerate((((9, -12, 9), (6, 7, 6)), ((-14, -4, 15), (5, 6, 6)), ((-5, -16, 14), (6, 5, 6)), ((-13, -11, 7), (4, 5, 5)), ((3, -15, 20), (5, 5, 5)))):
        ab.part(f'sac{i}', (o[0] + sz[0] / 2, o[1] + sz[1] / 2, o[2] + sz[2] / 2)).box(tuple(-q / 2 for q in sz), sz, sac)
    ab.part('spinneret', (0, 1, 26), (-.3, 0, 0)).box((-3, -2, 0), (6, 4, 4), plate).box((-1, -1, 4), (2, 2, 3), bone)
    for s in (-1, 1):
        for i, (z, yaw, lift) in enumerate(((-6, -.8, .74), (-2, -.28, .62), (2, .28, .62), (6, .75, .67))):
            x = lambda a, w: a if s > 0 else -a - w
            up = m.root.part(side(f'leg{i}', s), (7 * s, -16, z), (0, -yaw * s, -lift * s))
            up.box((x(-1, 17), -2.5, -2.5), (17, 5, 5), hide, share='legu', mirror=s > 0)
            low = up.part(side(f'shin{i}', s), (15 * s, 0, 0), (0, 0, 1.75 * s))
            low.box((x(-1, 19), -2, -2), (19, 4, 4), plate, share='legl', mirror=s > 0)
            low.part(side(f'thorn{i}', s), (5 * s, -1, 0), (0, 0, -.5 * s)).box((x(-1, 2), -5, -1), (2, 5, 2), bone, share='thorn', mirror=s > 0)
            tip = low.part(side(f'tip{i}', s), (17 * s, 0, 0), (0, 0, .22 * s))
            if i == 0: tip.box((x(-1, 13), -2.5, -1), (13, 5, 2), blade, share='scythe', mirror=s > 0)
            else: tip.box((x(-1, 11), -1, -1), (11, 2, 2), blade, share='tip', mirror=s > 0)
    return m

# ------------------------------------------------------------------ drowned
def drowned():
    m = Model('drowned', dict(c='5dfff0*', C='1fb5b0*', k='06201f', t='d9d3b0', T='a89f7c', m='5a1f2a', M='32111a', r='8a4a2c', b='cfc7a2', B='978f6f', s='2f5a34', S='4b8a45', n='8b8f94', N='54585e'))
    skin = mat('1f4a45 2b5f57 3a776b 4c9081 62a897 80c1ae', spots='2d5c3a 3f7a48 245049')
    dark = mat('16332f 1f4540 2b5952 386d64 478077', spots='34633a 274d30')
    pants = mat('1a2136 232c47 2f3a5a 3c4a6e 4c5c82', 'cloth', tear=3)
    shirt = mat('0f3b40 16505a 1f6670 2a7d86 3b959b', 'cloth', tear=5)
    coral = mat('7a1f3c a62c4e cf4568 ee6d8a ffa3b4', spots='ffd0d8 ffe6ea', contrast=.7)
    coral2 = mat('8a4a10 b8671a dd8a2a f5b04c ffd488', spots='fff0c4', contrast=.7)
    rust = mat('2b2320 40302a 5c4034 7a4e38 6f6a66 8f8b88', 'metal', spots='9a5128 7c3b1c 3d6b40')
    weed = mat('16351c 21502a 2f6d37 459048 66b35c', strips=True)
    shell = mat('6b604f 8d8069 b0a287 cfc3a5 e8dfc6', 'chitin')
    hips = m.root.part('hips', (0, -18, 1)).box((-7, -4, -4), (14, 7, 9), pants)
    for s in (-1, 1):
        leg = m.root.part(side('leg', s), (4.5 * s, -17, 1), (-.32, 0, -.06 * s)).box((-3.5, -1, -3.5), (7, 10, 7), pants, share='thigh', mirror=s > 0)
        shin = leg.part(side('shin', s), (0, 8, -.5), (.5, 0, 0)).box((-3, 0, -2.5), (6, 9, 6), skin, share='shin', mirror=s > 0)
        shin.part(side('foot', s), (0, 8, 0), (-.18, 0, 0)).box((-3.5, -1, -6), (7, 2, 10), dark, share='foot', mirror=s > 0)
    belly = m.root.part('belly', (0, -20, 1), (.3, 0, 0)).box((-8, -10, -5), (16, 11, 10), skin, decor=dict(front=[
        '', '', '..mm............', '.mMMm...........', '.mMbMm..........', '..mbbm..........', '...mMm..........']))
    chest = belly.part('chest', (0, -8, 0), (.32, 0, 0)).box((-12, -14, -7), (24, 15, 14), skin, decor=dict(front=[
        '', '', '', '....BBBBB..mmmm.........', '...Bbbbbbm.MMMMm........', '.........mbbbbMm........', '...BBBBB.mMMMMMm........', '..Bbbbbbbmbbbbmm........', '..........MMMMm.........', '...BBBB...mbbm..........', '..Bbbbbb...mm...........']))
    chest.box((-12, -14, -7), (24, 15, 14), shirt, inflate=.45, decor=dict(front=['_' * 17] * 15))
    for i, (p, r, sz, c) in enumerate((((-6, -13, 4), (-.5, 0, -.35), (5, 11, 5), coral), ((1, -13, 5), (-.7, 0, .1), (4, 14, 4), coral2), ((6, -10, 5), (-.9, 0, .4), (6, 8, 6), coral), ((-3, -6, 7), (-1.2, 0, -.2), (7, 6, 7), shell), ((-9, -12, 2), (-.2, 0, -.7), (3, 8, 3), coral2))):
        chest.part(f'coral{i}', p, r).box((-sz[0] / 2, -sz[1], -sz[2] / 2), sz, c)
    head = chest.part('head', (0, -12, -6), (-.6, 0, 0))
    head.box((-5, -9, -8), (10, 10, 10), skin, decor=dict(front=['', '', '', '.kkk..kkk.', '.kck..kCk.', '.kkk..kkk.', '....MM....', '...m..m...', 'tMtMttMtMt', 'MMMMMMMMMM']))
    head.box((-5, -9, -8), (10, 13, 10), weed, inflate=.5, decor=dict(front=[''] * 2 + ['_' * 10] * 11))
    head.part('jaw', (0, 1, 1), (.32, 0, 0)).box((-4.5, 0, -8.5), (9, 4, 9), dark, decor=dict(front=['tMtttMttt', 'MtMMtMtMM'], top=['MMMMMMMMM'] * 9))
    ar = chest.part('arm_r', (-13, -9, 0), (-.25, 0, .22)).box((-9, -5, -5), (10, 16, 11), skin).box((-11, -8, -4), (9, 8, 9), shell)
    ar.part('barn0', (-9, -7, 0), (0, 0, -.6)).box((-2, -7, -2), (4, 8, 4), coral)
    ar.part('barn1', (-5, -7, 3), (-.4, 0, -.1)).box((-1.5, -8, -1.5), (3, 9, 3), coral2)
    fr = ar.part('forearm_r', (-4, 10, 0), (-.45, 0, 0)).box((-6, -1, -6), (12, 16, 12), skin, decor=dict(right=['', '', '.bBb........', '.BkB..bBb...', '.bBb..BkB...', '......bBb...', '', '...bBb......', '...BkB......', '...bBb......']))
    fr.box((-7, 6, -4), (4, 6, 6), shell).part('fist_r', (0, 15, 0)).box((-5, 0, -5), (11, 7, 10), dark)
    an = fr.part('anchor', (0, 19, 0), (.12, 0, 0)).box((-1.5, -1.5, -28), (3, 3, 38), rust)
    an.box((-8, -1.5, 5), (16, 3, 3), rust).box((-3, -.5, 10), (6, 1, 6), rust, decor=dict(top=['', '', '.____.', '.____.'], bottom=['', '', '.____.', '.____.']))
    an.box((-10, -2, -31), (20, 4, 5), rust).box((-14, -2, -28), (5, 4, 9), rust).box((9, -2, -28), (5, 4, 9), rust)
    an.box((-15, -1, -20), (7, 2, 5), rust).box((8, -1, -20), (7, 2, 5), rust)
    an.part('weed0', (-9, 1, -29)).box((-3, 0, 0), (7, 9, 0), weed)
    an.part('weed1', (0, 1, -14), (0, 1.4, 0)).box((-5, 0, 0), (10, 7, 0), weed)
    al = chest.part('arm_l', (12, -9, 0), (-.3, 0, -.2)).box((-1, -3, -3), (7, 15, 7), skin)
    fl = al.part('forearm_l', (2.5, 11, .5), (-.5, 0, 0)).box((-3, -1, -3), (6, 14, 6), skin)
    for i, x in enumerate((-2.5, 0, 2.5)):
        fl.part(f'claw{i}', (x, 12, -1.5), (-.25, 0, -.12 * x)).box((-1, 0, -1), (2, 6, 2), shell, share='claw')
    fl.part('thumb_l', (0, 12, 2), (.4, 0, 0)).box((-1, 0, -1), (2, 5, 2), shell, share='claw2')
    return m

# ------------------------------------------------------------------ slime
def slime():
    m = Model('slime', dict(k='10240c', y='f4ff8a*', Y='b9e02c*', w='ffffff*', t='eef0d0', T='b9bd92', M='0b1a08', b='e3dcc4', B='a69d80'))
    gel = mat('2f7a24 3f9a2e 55b83c 6fd14e 93e76c b8f58f', 'slime', alpha=105, contrast=.4, edge=0)
    core = mat('1d4a16 28631c 357c24 45962d 5aae3a', contrast=.6, spots='2a6b1a 6cc443')
    bone = mat('8a8168 aba287 c9c1a5 e3dcc4 f5f1e0', contrast=.4)
    iron = mat('6c7278 8c9298 b0b6bb d2d7da f0f3f4', 'metal')
    wood = mat('3b2814 553a1d 6f4e29 8a6536')
    body = m.root.part('body', (0, 0, 0))
    c = body.part('core', (0, -15, 0))
    c.box((-11, -10, -11), (22, 21, 22), core)
    c.part('eye0', (-5, -2, -11), (0, 0, .1)).box((-4, -4, -2), (8, 8, 4), core, decor=dict(front=['kkkkkkkk', 'kyyyyyyk', 'kywYYyyk', 'kyYkkYyk', 'kyYkkYyk', 'kyyYYyyk', 'kyyyyyyk', 'kkkkkkkk']))
    c.part('eye1', (6, -3, -11), (0, 0, -.12)).box((-2.5, -2.5, -2), (5, 5, 4), core, decor=dict(front=['kkkkk', 'kywyk', 'kykyk', 'kyyyk', 'kkkkk']))
    c.part('eye2', (1, -8, -11), (0, 0, .3)).box((-1.5, -1.5, -1.5), (3, 3, 3), core, decor=dict(front=['kkk', 'kyk', 'kkk']))
    c.part('mouth', (0, 5, -11)).box((-8, -2, -1.5), (16, 6, 3), core, decor=dict(front=['kkkkkkkkkkkkkkkk', 'ktTkttMktTMttkTk', 'kMtMMtMMtMMtMMtk', 'kMMMMMMMMMMMMMMk', 'ktMttMMtkttMtTMk', 'kkkkkkkkkkkkkkkk']))
    sk = body.part('skull', (12, -23, 7), (.3, -.7, .4)).box((-3, -3, -3), (6, 6, 6), bone, decor=dict(front=['', '', '.kk.kk', '.kk.kk', '...k..', '.kbkbk']))
    body.part('femur', (-13, -20, 9), (.4, .5, 1.1)).box((-1, -5, -1), (2, 10, 2), bone).box((-2, -6, -1), (4, 2, 2), bone).box((-2, 4, -1), (4, 2, 2), bone)
    body.part('sword', (13, -9, -5), (.5, .3, -.6)).box((-1.5, -11, -.5), (3, 12, 1), iron).box((-3, 1, -1), (6, 1, 2), wood).box((-1, 2, -.5), (2, 4, 1), wood)
    body.box((-18, -28, -18), (36, 28, 36), gel).box((-12, -35, -9), (21, 7, 19), gel)
    body.part('lump_l', (16, -8, 2)).box((0, -9, -8), (7, 14, 17), gel)
    body.part('lump_r', (-16, -7, 6)).box((-6, -6, -7), (6, 12, 13), gel)
    body.part('lump_b', (0, -12, 17)).box((-9, -8, 0), (16, 16, 6), gel)
    for s in (-1, 1):
        a = body.part(side('arm', s), (17 * s, -17, -5), (-.35, 0, -.45 * s)).box((-4.5, -3, -4.5), (9, 15, 9), gel, share='arm', mirror=s > 0)
        a.part(side('fist', s), (0, 11, 0), (-.5, 0, .3 * s)).box((-6, -1, -6), (12, 13, 12), gel, share='fist', mirror=s > 0)
    return m

# ------------------------------------------------------------------ witch
def witch():
    m = Model('witch', dict(k='120a16', g='7dff4a*', G='2f9c1e*', p='e07bff*', P='9a35d0*', w='ffffff*', t='d9cf9a', M='3a0f1c', b='5c3a4c', o='f0c23a', O='a87a14', e='3cff8c*', E='0f8a48*', s='7b8f5e', h='2a2030'))
    skin = mat('4d5a3c 62724a 798a5b 90a06d a9b783 c2cd9d', spots='58683f 86643f', contrast=.5)
    robe = mat('1c0f28 291738 38204b 482a5f 5a3774 6d4689', 'cloth')
    hem = mat('170c22 221330 301b41 3f2454 4f2f67', 'cloth', tear=6)
    hat = mat('100a18 1b1226 281b36 372648 48335c', 'cloth')
    iron = mat('0f0f13 1a1a20 272730 373742 4a4a57 60606e', 'metal')
    brew = mat('1f7a16 33a81f 57d633 8bff57 c4ff9a', 'slime', glow=True, contrast=.8)
    hair = mat('2a2a2c 3b3b3f 505055 68686e 828289', strips=True)
    glass = lambda r: mat(r, 'slime', glow=True, contrast=.5)
    cork = mat('4a321c 65462a 80593a')
    sk = m.root.part('skirt', (0, -20, 1))
    sk.box((-6, -1, -4), (12, 9, 9), robe, decor=dict(front=['OoOoOeOoOoOo', 'oOoOeEeOoOoO', 'OoOoOeOoOoOo']))
    sk.part('robe_mid', (0, 7, 0)).box((-8, 0, -6), (16, 7, 13), robe).part('hem', (0, 6, 0)).box((-10, 0, -8), (20, 7, 17), hem).box((-9, 0, -7), (18, 5, 15), hem)
    t = m.root.part('torso', (0, -20, 1), (.42, 0, 0)).box((-6, -13, -4), (12, 14, 9), robe).box((-8, -15, -6), (16, 7, 13), hem, inflate=.1)
    c = t.part('cauldron', (0, -7, 5), (-.2, 0, .12)).box((-8, -7, 0), (16, 13, 13), iron).box((-9, -10, -1), (18, 3, 15), iron, decor=dict(top=['..................'] * 2 + ['..______________..'] * 11))
    c.part('brew', (0, -8.5, 6.5)).box((-7, 0, -5.5), (14, 1, 11), brew)
    for i, (x, z, q) in enumerate(((-3, 4, 4), (3, 8, 3), (0, 10, 2))): c.part(f'bubble{i}', (x, -9, z)).box((-q / 2, -q / 2, -q / 2), (q, q, q), brew)
    c.part('drip', (9, -8, 4)).box((-.5, 0, -2), (1, 9, 4), brew)
    h = t.part('head', (0, -13, -4), (-.38, 0, 0)).box((-5, -9, -7), (10, 11, 10), skin, decor=dict(front=['', '', '', '.bbb..bbb.', '.kgk..kkkk', '.kGk..kpwk', '.bkb..kPpk', '......bkkb', '..MMMMMM..', '.MtM.MtMM.', '..M.MM.M..']))
    h.box((-5, -9, -7), (10, 16, 10), hair, inflate=.45, decor=dict(front=['_' * 10] * 16))
    n = h.part('nose', (0, -2, -7), (-.35, 0, 0)).box((-1.5, -1, -3), (3, 7, 4), skin).box((.5, 3, -4), (2, 2, 2), mat('5a2a22 7a3a2c 9a5038'))
    h.part('chin', (0, 2, -5), (-.4, 0, 0)).box((-2, -1, -2), (4, 5, 3), skin)
    b = h.part('hat', (0, -8, -2), (-.14, 0, .07)).box((-12, -1, -11), (24, 2, 23), hat).box((-6, -9, -5), (12, 8, 11), hat, decor={f: [''] * 5 + ['pPpPpPpPpPpP', 'PpPpPpPpPpPp'] for f in ('front', 'back', 'left', 'right')})
    b.part('buckle', (0, -4.5, -5.5)).box((-2.5, -2.5, -.5), (5, 5, 1), mat('a87a14 d09c22 f0c23a'), decor=dict(front=['oooOo', 'oeeeO', 'oeEeo', 'Oeeeo', 'oOooo']))
    b2 = b.part('hat2', (0, -8, 0), (-.32, 0, .22)).box((-4, -7, -4), (8, 8, 8), hat)
    b3 = b2.part('hat3', (0, -6, 0), (-.5, 0, .4)).box((-2.5, -6, -2.5), (5, 7, 5), hat)
    b3.part('hat4', (0, -5, 0), (-.7, 0, .5)).box((-1, -5, -1), (2, 6, 2), hat).box((-1.5, -6, -1.5), (3, 3, 3), glass('5a1f8a 8a35c8 b85cf0 e0a0ff'))
    flasks = (('8a1020 c01c30 f04050 ff9098', '2f7a10 4cb01a 7ee03a c0ff80'), ('1f3f9a 2c62d0 4a90ff 9cc8ff', '7a1fa0 a83ad8 d470ff f0b8ff'))
    for lvl, (nm, piv, rx, rz, w) in enumerate((('arm', (6.5, -12, -1), -.75, .5, 5), ('low', (5.5, -6, -2), -.45, .28, 4))):
        for s in (-1, 1):
            a = t.part(side(nm, s), (piv[0] * s, piv[1], piv[2]), (rx, 0, -rz * s)).box((-w / 2, -2, -w / 2), (w, 10, w), robe, share=nm, mirror=s > 0)
            f = a.part(side(nm + '_fore', s), (0, 7, 0), (-.85, 0, rz * .7 * s)).box((-1.5, 0, -1.5), (3, 10, 3), skin, share=nm + 'f', mirror=s > 0).box((-w / 2 - .5, -1, -w / 2 - .5), (w + 1, 4, w + 1), hem, share=nm + 'c', mirror=s > 0)
            f.box((-2, 9, -2), (4, 3, 4), skin, share=nm + 'h', mirror=s > 0)
            fl = f.part(side(nm + '_flask', s), (0, 12, -2.5), (.9, 0, 0)).box((-2.5, 0, -2.5), (5, 5, 5), glass(flasks[lvl][s > 0])).box((-1, -2, -1), (2, 2, 2), mat('9ab0b8 c0d4da e4f2f5'), share='neck').box((-1.5, -3, -1.5), (3, 1, 3), cork, share='cork')
    return m

# ------------------------------------------------------------------ piglin
def piglin():
    m = Model('piglin', dict(k='1c0d0a', w='fff4d8*', y='ffd23a*', r='ff5a28*', n='7a3a34', N='4f211f', t='f2e6c4', o='ffe15a', O='c98a1a', b='3a2416', M='4a1518', s='c86a5a', S='9a4a40', x='8a3030'))
    skin = mat('7e3f36 9c5245 b86757 cf7f6b e09a84 eeb8a0', spots='a5574a 8a453a', contrast=.5)
    gold = mat('8a5a10 b57a18 dca028 f7c93c ffe56a fff6b0', 'metal', contrast=.6, edge=.2)
    hide = mat('2a1810 3c2417 51321f 684229 815536', 'fur')
    cloth = mat('43121a 5e1a23 7c242d 9a3038', 'cloth', tear=4)
    ivory = mat('a8936a c9b68a e4d5ac f5ebcb', contrast=.35)
    bristle = mat('24120e 38201a 4e2f26 684236', 'fur', tear=4)
    iron = mat('2a2624 3c3734 524c48 6a635e', 'metal')
    hips = m.root.part('hips', (0, -16, 1)).box((-9, -5, -6), (18, 7, 12), hide, decor=dict(front=['.......oOOo.......', 'OoOoOoOoOooOoOoOoO', 'oOoOoOoooooooOoOoO', '......OkooOkO.....', '......oookooo.....', '.......ObOb.......']))
    hips.part('flap_f', (0, 1, -6)).box((-5, 0, -.5), (10, 11, 1), cloth)
    hips.part('flap_b', (0, 1, 6)).box((-6, 0, -.5), (12, 12, 1), cloth)
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (5.5 * s, -15, 1), (-.25, 0, -.08 * s)).box((-4, -1, -4), (8, 9, 9), hide, share='thigh', mirror=s > 0)
        k = l.part(side('shin', s), (0, 7, 0), (.4, 0, 0)).box((-3, 0, -3), (7, 7, 7), skin, share='shin', mirror=s > 0)
        k.part(side('hoof', s), (0, 6, 0), (-.15, 0, 0)).box((-3.5, -1, -4), (8, 3, 9), iron, share='hoof', mirror=s > 0)
    belly = m.root.part('belly', (0, -19, 1), (.22, 0, 0)).box((-11, -9, -8), (22, 11, 15), skin, decor=dict(front=['', '', '.....x................', '......xx..............', '........xx............', '..........x...........']))
    chest = belly.part('chest', (0, -8, 0), (.28, 0, 0)).box((-14, -14, -8), (28, 15, 16), skin)
    chest.box((-14, -14, -8), (28, 15, 16), hide, inflate=.4, decor=dict(front=['_' * 4 + '....' + '_' * 12 + '....' + '_' * 4] * 15, back=[('_' * (4 + j)) + '.....' + '_' * (19 - j) for j in range(15)], right=['_' * 16] * 15, left=['_' * 16] * 15, top=['____....____________....____'] * 16))
    chest.box((-8, -10, -10), (16, 10, 3), gold, decor=dict(front=['', '......kkkk......', '.....koookk.....', '.....kokkok.....', '......kookk.....', '.......kk.......', '......k..k......']))
    chest.part('mane', (0, -13, 0), (-.25, 0, 0)).box((-1.5, -6, -5), (3, 9, 14), bristle)
    head = chest.part('head', (0, -11, -7), (-.5, 0, 0)).box((-7, -9, -9), (14, 13, 11), skin, decor=dict(front=['', '', '.NNNN....NNNN.', '..kkkN..Nkkk..', '..krwk..kwrk..', '...kk....kk...', '.x............', '..x...........', '...x..........', '.kMMMMMMMMMMk.', '..tM.tM.Mt.t..']))
    head.box((-4.5, -2, -12), (9, 6, 4), skin, decor=dict(front=['', '.NN...NN.', '.NkN.NkN.', '.NN...NN.', '....O....', '...OoO...']))
    head.part('ring', (0, 3, -12.5)).box((-2, 0, 0), (4, 4, 1), gold, decor={f: ['', '.__.', '.__.'] for f in ('front', 'back')})
    head.part('jaw', (0, 3, -2), (.12, 0, 0)).box((-6, 0, -8), (12, 4, 9), skin)
    for s, L in ((-1, 9), (1, 5)):
        tu = head.part(side('tusk', s), (5.5 * s, 3, -9), (.25, 0, -.25 * s)).box((-1.5, -1.5, -3), (3, 3, 4), ivory)
        tu.part(side('tusk_tip', s), (0, 0, -2), (.15, 0, .2 * s)).box((-1, -L, -1), (2, L, 2), ivory)
        head.part(side('ear', s), (7 * s, -6, -3), (0, 0, -.55 * s)).box((-1 if s > 0 else -1, 0, -3), (2, 10, 6), skin, share='ear', mirror=s > 0)
    head.part('mohawk', (0, -9, -5), (-.2, 0, 0)).box((-1.5, -5, -3), (3, 6, 11), bristle)
    head.part('crown', (0, -8.5, -4)).box((-7.5, -3, -5.5), (15, 4, 12), gold, decor={f: ['.__.___.___.__.', '...o_..r..o_...', '..OoO.rRr.OoO..'.replace('R', 'r')] if f in ('front', 'back') else ['.__.__.__.__'] for f in ('front', 'back', 'left', 'right')} | dict(top=['_' * 15] * 12, bottom=['_' * 15] * 12))
    al = chest.part('arm_l', (14, -9, 0), (-.2, 0, -.2)).box((-1, -4, -5), (10, 15, 10), skin)
    al.part('pauldron', (4, -4, 0), (0, 0, .12)).box((-5, -5, -7), (13, 10, 14), gold).box((-1, -10, -1.5), (3, 6, 3), ivory).box((5, -8, -1.5), (3, 4, 3), ivory)
    fl = al.part('forearm_l', (4, 10, 0), (-.4, 0, 0)).box((-5, -1, -5), (10, 14, 10), skin).box((-5, 2, -5), (10, 6, 10), gold, inflate=.6)
    fl.part('fist_l', (0, 13, 0)).box((-5, 0, -5), (10, 6, 10), skin)
    ar = chest.part('arm_r', (-14, -9, 0), (-.2, 0, .2)).box((-9, -5, -5), (10, 16, 10), skin).box((-10, -6, -6), (7, 6, 12), hide)
    fr = ar.part('forearm_r', (-4, 10, 0), (-.5, 0, 0)).box((-5, -1, -5), (10, 14, 10), skin).box((-5, 7, -5), (10, 4, 10), iron, inflate=.5)
    fr.part('fist_r', (0, 13, 0)).box((-5, 0, -5), (10, 6, 10), skin)
    cl = fr.part('cleaver', (0, 16, 0), (.12, 0, 0)).box((-1.5, -1.5, -14), (3, 3, 24), hide).box((-2, -2, 9), (4, 4, 3), gold).box((-2.5, -3, -16), (5, 6, 3), gold)
    notch = lambda flip: [('..........................' if i < 15 else '.._....__......_...___..')[:24][::1 if not flip else -1] for i in range(17)]
    cl.box((-1, -5, -39), (2, 17, 24), gold, decor=dict(right=notch(0), left=notch(1)))
    return m

# ------------------------------------------------------------------ ghast
def ghast():
    m = Model('ghast', dict(k='2a2630', K='4a4552', t='8f8a99', T='b4b0bd', o='ff8a24*', y='ffe07a*', r='e0401a*', w='fff8e0*', s='a59fae', m='1a0f12'))
    skin = mat('b4afbc cac6d0 dbd8df e9e7ec f4f3f6 ffffff', contrast=.35, cell=7)
    under = mat('6e6878 837d8d 9a94a3 b1acb9 c6c2cc', contrast=.5, cell=4)
    limb = mat('877f92 9d96a7 b3adbb c8c3ce dcd9e0', 'chitin', contrast=.4)
    tip = mat('2c2733 3f3947 554e5f 6d6577', contrast=.5)
    ember = mat('7a1606 b8300a ea6212 ffa02e ffe07a', 'slime', glow=True, contrast=.9)
    ivory = mat('9a917c b9b098 d8d0b8 efe9d6', contrast=.4)
    weep = lambda cx, y0: lambda x, y: y > y0 and abs(x - cx - math.sin(y * .5 + cx) * .8) < 1.4 and (x * 7 + y * 3) % 11 > 1
    crack = lambda x, y: abs(x - 28 - 5 * math.sin(y * .55)) < .8 and y < 12 or abs(y - 5 - (x - 30) * .35 - math.sin(x) * 1.3) < .7 and 30 < x < 46 or abs(y - 8 + (x - 8) * .3 + math.sin(x * 1.3)) < .7 and 10 < x < 25
    eye = lambda cx: (('s', oval(cx, 18, 9.5, 7.5)), ('k', oval(cx, 18, 7.8, 5.8)), ('r', oval(cx, 18.5, 5, 4.2)), ('o', oval(cx, 18.5, 3.8, 3.2)), ('y', oval(cx, 18.5, 2, 2)))
    face = draw(56, 34, ('t', weep(12, 23)), ('t', weep(17, 23)), ('t', weep(39, 23)), ('t', weep(44, 23)), ('o', crack), *eye(14), *eye(42), ('K', lambda x, y: y > 31 and x % 9 < 7))
    small = draw(22, 20, ('t', weep(6, 9)), ('t', weep(15, 9)), ('k', lambda x, y: y in (8, 9) and (3 <= x <= 8 or 13 <= x <= 18) and not (y == 8 and x in (3, 8, 13, 18))), ('k', oval(11, 15, 3.4, 2.6)), ('r', oval(11, 15.4, 1.8, 1.4)))
    tiny = draw(16, 14, ('t', weep(4, 6)), ('t', weep(11, 6)), ('k', lambda x, y: y == 5 and (2 <= x <= 5 or 10 <= x <= 13)), ('k', lambda x, y: 9 <= y <= 11 and 6 <= x <= 9))
    body = m.root.part('body', (0, -48, 0))
    head = body.part('head', (0, 0, 0)).box((-28, -26, -26), (56, 34, 52), skin, decor=dict(front=face))
    head.box((-24, 6, -23), (48, 7, 38), ember)
    head.box((-20, -30, -18), (38, 5, 36), skin)
    for i, x in enumerate((-22, -13, 6, 16)): head.part(f'fang{i}', (x + 2, 7, -24)).box((-2, 0, -2), (4, 5 + i % 2 * 3, 4), ivory, share=f'fang{i % 2}')
    for s in (-1, 1): head.part(side('lid', s), (14 * s, -8, -26.4)).box((-8, -6, -.5), (16, 12, 1), skin, share='lid', mirror=s > 0, decor=dict(front=draw(16, 12, ('s', lambda x, y: y in (5, 9)), ('k', lambda x, y: abs(y - 7 - ((x - 7.5) / 6) ** 2 * -1.6) < 1 and 1 <= x <= 14), ('t', lambda x, y: y > 8 and x in (4, 5, 10)))))
    jaw = head.part('jaw', (0, 8, 22)).box((-27, 0, -47), (54, 10, 48), under)
    for i, x in enumerate((-17, -7, 2, 13, 21)): jaw.part(f'tooth{i}', (x, 1, -45)).box((-2, -6, -2), (4, 6, 4), ivory, share='tooth')
    head.part('lump0', (20, -24, 4), (.1, -.25, .22)).box((-11, -14, -14), (22, 20, 24), skin, decor=dict(front=small))
    head.part('lump1', (-23, -18, 14), (-.1, .7, -.25)).box((-10, -9, -8), (16, 14, 16), skin, decor=dict(front=tiny))
    head.part('lump2', (-13, -28, -8), (.1, .2, -.15)).box((-6, -6, -6), (12, 9, 12), under)
    for i, (x, z, L) in enumerate(((-16, -8, 13), (-4, -13, 11), (13, -9, 13), (-14, 12, 12), (2, 4, 14), (16, 13, 11), (3, 17, 12))):
        a = body.part(f'tent{i}', (x, 15, z), (.06 * (z > 0) - .06, 0, 0)).box((-3, 0, -3), (6, L, 6), limb, share=f'ta{L}')
        b = a.part(f'tent{i}b', (0, L - 1, 0)).box((-2.5, 0, -2.5), (5, L, 5), limb, share=f'tb{L}')
        b.part(f'tent{i}c', (0, L - 1, 0)).box((-1.5, 0, -1.5), (3, L, 3), tip, share=f'tc{L}')
    for s in (-1, 1):
        a = body.part(side('arm', s), (25 * s, 12, -12), (-.25, 0, -.3 * s)).box((-5, -3, -5), (10, 20, 10), limb, share='arma', mirror=s > 0)
        b = a.part(side('arm2', s), (0, 16, 0), (-.35, 0, .3 * s)).box((-4, 0, -4), (8, 20, 8), limb, share='armb', mirror=s > 0)
        c = b.part(side('arm3', s), (0, 19, 0), (-.35, 0, .15 * s)).box((-3, 0, -3), (6, 14, 6), tip, share='armc', mirror=s > 0)
        c.part(side('hook', s), (0, 13, 0), (-.7, 0, 0)).box((-1.5, 0, -1.5), (3, 9, 3), ivory, share='hook', mirror=s > 0)
    return m

# ------------------------------------------------------------------ guardian
def guardian():
    m = Model('guardian', dict(k='14090c', r='e0342e*', R='8a1420*', p='ff8a6a*', w='fff2d8*', W='d8cfae', v='9a6a72', g='bfffe6*', G='5fd6b4*', o='f08a3c', d='16302c', b='c9bfa0'))
    scale = mat('1c3a36 28544c 387264 4f9480 6fb89c 9ad9bc', 'chitin', spots='2c6a78 3f8a94', contrast=.55)
    plate = mat('3e5a4e 5a7a66 7a9a7e 9db898 c2d3b2 dfe6c8', 'metal', edge=.18, contrast=.5)
    thorn = mat('7a2a14 a8431c d2662a f08f42 ffbf74', contrast=.4)
    fin = mat('1f4f58 2c7078 419896 63bfae 98e2c6', strips=False, contrast=.6, cell=2)
    lantern = mat('7fc4b0 a8e4d0 d0fbe8 f4fff8', 'slime', glow=True, contrast=.7)
    coral = mat('7a1f5c a62c84 cf45a8 ee6dc8', spots='ffd0f0', contrast=.7)
    lid = mat('24423c 34605a 477f74 5d9f8e', 'chitin')
    head = m.root.part('head', (0, -23, 0)).box((-16, -16, -16), (32, 32, 32), scale)
    head.box((-19, -12, -13), (38, 24, 26), scale).box((-12, -19, -13), (24, 38, 26), scale)
    head.box((-13, -13, -18), (26, 26, 36), scale, decor=dict(front=draw(26, 26, ('d', oval(13, 13, 11.5, 11.5)), ('v', oval(13, 13, 10, 10)))))
    for i, (o, sz, r) in enumerate((((0, -18, -2), (22, 5, 24), 0), ((-17, -10, 2), (5, 16, 20), .1), ((17, -10, 2), (5, 16, 20), -.1))):
        head.part(f'plate{i}', o, (0, 0, r)).box(tuple(-q / 2 for q in sz), sz, plate)
    e = head.part('eye', (0, 0, -18)).box((-8, -7, -2), (16, 14, 9), mat('b8ae8e d8cfae efe8cc fffbe8', contrast=.3), decor=dict(front=draw(16, 14, ('v', lambda x, y: (x * 5 + y * 3) % 13 == 0))))
    e.part('pupil', (0, 0, -2)).box((-5, -5, -1), (10, 10, 1), mat('8a1420 b82226 e0342e ff6a4a', 'slime', glow=True), decor=dict(front=draw(10, 10, ('r', lambda x, y: 1), ('p', oval(5, 5, 4, 4)), ('R', oval(5, 5, 3, 3.6)), ('k', oval(5, 5, 1.3, 3.4)), ('w', lambda x, y: x in (2, 3) and y in (2,)), ('_', lambda x, y: x in (0, 9) and y in (0, 1, 8, 9) or y in (0, 9) and x in (0, 1, 8, 9)))))
    head.part('lid_u', (0, -7, -18)).box((-10, -9, -4), (20, 9, 6), lid)
    head.part('lid_d', (0, 8, -18)).box((-10, 0, -4), (20, 6, 6), lid)
    for i, (x, y, q) in enumerate(((-11, -12, 4), (12, -11, 5), (-13, 9, 3), (13, 8, 4))):
        head.part(f'mini{i}', (x, y, -16.5)).box((-q / 2, -q / 2, -1.5), (q, q, 3), mat('8a1420 b82226 e0342e ff6a4a', 'slime', glow=True), decor=dict(front=draw(q, q, ('k', oval(q / 2, q / 2, .8, q / 3)))))
    jaw = head.part('jaw', (0, 14, -8), (.15, 0, 0)).box((-11, 0, -12), (22, 5, 14), plate)
    for i in range(5): jaw.part(f'tooth{i}', (i * 4.4 - 8.8, 0, -10.5), (.1, 0, 0)).box((-1, -5 - i % 2 * 2, -1), (2, 6 + i % 2 * 2, 2), thorn, share=f'tooth{i % 2}')
    n = 0
    for d in [(x, y, z) for x in (-1, 1) for y in (-1, 1) for z in (-.75, .75)] + [(0, -1, -.25), (0, -1, .7), (0, 1, .5), (-1, .05, -.55), (1, .05, -.55), (-.5, -1, .2), (.5, -1, .2)]:
        L = math.hypot(*d); x, y, z = (q / L for q in d)
        head.part(f'spine{n}', (x * 17, y * 17, z * 17), (math.asin(-z), 0, math.atan2(x, -y))).box((-2, -9, -2), (4, 10, 4), thorn, share='spine').box((-1, -17, -1), (2, 9, 2), thorn, share='spinet'); n += 1
    for s in (-1, 1):
        f = head.part(side('fin', s), (17 * s, 6, 2), (.1, -.35 * s, .3 * s))
        x = lambda a, w: a if s > 0 else -a - w
        f.box((x(0, 16), -1, -5), (16, 3, 5), plate, share='fina', mirror=s > 0).box((x(0, 17), 0, 0), (17, 1, 13), fin, share='finb', mirror=s > 0)
        f.part(side('fin2', s), (15 * s, 0, -3), (0, -.3 * s, .25 * s)).box((x(0, 14), -1, -1), (14, 2, 3), thorn, share='finc', mirror=s > 0).box((x(0, 13), 0, 2), (13, 1, 10), fin, share='find', mirror=s > 0)
    t = head.part('tail0', (0, 0, 16)).box((-9, -9, 0), (18, 18, 13), scale).box((-10, -6, 3), (20, 12, 6), plate)
    t2 = t.part('tail1', (0, 0, 12)).box((-6, -6, 0), (12, 12, 14), scale)
    t2.part('ridge0', (0, -6, 6), (-.5, 0, 0)).box((-1, -8, -2), (2, 9, 4), thorn, share='ridge')
    t.part('ridge1', (0, -9, 6), (-.5, 0, 0)).box((-1, -8, -2), (2, 9, 4), thorn, share='ridge')
    t3 = t2.part('tail2', (0, 0, 13)).box((-4, -4, 0), (8, 8, 12), scale)
    t3.part('fluke', (0, 0, 10)).box((-1, -5, -1), (2, 10, 10), plate)
    for s in (-1, 1): t3.part('fluke_u' if s < 0 else 'fluke_d', (0, 3 * s, 12), (-.55 * s, 0, 0)).box((-.5, -18 if s < 0 else 0, -3), (1, 18, 13), fin, share=f'fl{s}').box((-1, -20 if s < 0 else 0, -5), (2, 20, 3), thorn, share='flt')
    for i, (x, y, z, q) in enumerate(((-8, -18, 9, 7), (10, -15, 13, 6), (15, 11, 10, 6), (-14, 13, 8, 5))): head.part(f'lamp{i}', (x, y, z), (.3, .4, .2)).box((-q / 2,) * 3, (q,) * 3, lantern)
    for i, (x, z, h) in enumerate(((-7, -9, 6), (-4, -7, 9), (-9, -5, 4))): head.part(f'coral{i}', (x, -20, z), (-.1, 0, -.2 + i * .2)).box((-1, -h, -1), (2, h, 2), coral)
    return m

# ------------------------------------------------------------------ stray
def stray():
    m = Model('stray', dict(k='0c1418', c='7df3ff*', C='2fa8d8*', w='ffffff*', b='8d9aa3', B='5f6d78', i='a3d8f5', I='e8fbff', s='3a4652'))
    bone = mat('8794a0 a0adb7 b9c5cc d0dadf e4ecef f6fafb', contrast=.45)
    frost = mat('5c8fb4 7cb2d4 a0d2ee c6ebfb eefbff', 'slime', contrast=.8, edge=.2)
    glow = mat('1a78b8 2fa8d8 5cd6f5 b0f6ff', 'slime', glow=True, contrast=.9)
    cloth = mat('28323c 35424e 455462 576878 6b7d8d', 'cloth', tear=5)
    hood = mat('222b34 2e3944 3c4955 4c5b69 5d6e7d', 'cloth')
    wrap = mat('2c2018 40301f 5a4430 755b41', 'cloth')
    wood = mat('2a4a66 3a6a8c 5593b8 82c0e0 baeafc', 'metal', edge=.22)
    ribs = lambda w, h, mid: draw(w, h, ('_', lambda x, y: y % 4 in (2, 3) and 0 < x < w - 1 and not (mid and abs(x - w / 2 + .5) < 1.6) and y < h - 1), ('b', lambda x, y: y % 4 == 1 and not (mid and abs(x - w / 2 + .5) < 1.6)))
    hips = m.root.part('hips', (0, -25, 1)).box((-6, -3, -3), (12, 5, 6), bone).box((-7, -2, -4), (14, 3, 8), wrap)
    hips.part('flap_f', (0, 0, -4)).box((-4, 0, -.5), (8, 15, 1), cloth); hips.part('flap_b', (0, 0, 4)).box((-6, 0, -.5), (12, 17, 1), cloth)
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (4.5 * s, -24, 1), (-.16, 0, -.05 * s)).box((-2.5, -1, -2.5), (5, 13, 5), bone, share='leg', mirror=s > 0)
        k = l.part(side('shin', s), (0, 12, 0), (.28, 0, 0)).box((-2, 0, -2), (4, 11, 4), bone, share='shin', mirror=s > 0).box((-3, -2, -3), (6, 5, 5), frost, share='knee', mirror=s > 0)
        k.part(side('foot', s), (0, 11, 0), (-.12, 0, 0)).box((-3, -1, -7), (6, 2, 9), bone, share='foot', mirror=s > 0)
    belly = m.root.part('belly', (0, -27, 1), (.12, 0, 0)).box((-2, -10, -2), (4, 11, 4), bone).box((-4, -5, -3), (8, 2, 5), bone)
    chest = belly.part('chest', (0, -9, 0), (.2, 0, 0)).box((-9, -14, -5), (18, 14, 10), bone, decor=dict(front=ribs(18, 14, 1), back=ribs(18, 14, 1), sides=ribs(10, 14, 0)))
    chest.part('heart', (1, -7, -1)).box((-3, -3, -2.5), (6, 6, 5), glow)
    chest.box((-12, -17, -7), (24, 8, 14), cloth)
    chest.part('cape', (0, -14, 6.5), (.1, 0, 0)).box((-11, 0, 0), (22, 18, 1), cloth).part('cape2', (0, 14, .4), (.06, 0, 0)).box((-10, 0, 0), (20, 18, 1), cloth)
    q = chest.part('quiver', (-5, -8, 9), (.12, 0, .5)).box((-3.5, -8, -3), (7, 18, 6), wrap, decor={f: ['iiIiiIi', 'IiiIiiI'] for f in ('front', 'back', 'left', 'right')})
    for i, (x, z) in enumerate(((-2, -1), (0, 1), (2, -1), (1.5, 1.5))): q.part(f'arrow{i}', (x, -8, z), (.08 * z, 0, .06 * x)).box((-.5, -7, -.5), (1, 8, 1), wrap, share='shaft').box((-1.5, -9, -.5), (3, 4, 1), frost, share='fletch')
    head = chest.part('head', (0, -15, -2), (-.3, 0, 0)).box((-5, -10, -7), (10, 9, 10), bone, decor=dict(front=['', '...b......', '....b.....', '.kkkb.kkk.', '.kCck.kcCk', '.kCwk.kwCk', '.kkk..kkk.', '....kk....', '.b.bkkb.b.']))
    head.box((-6, -12, -6), (12, 13, 11), hood, inflate=.6, decor=dict(front=[''] + ['..' + '_' * 8 + '..'] * 12, bottom=['_' * 12] * 11))
    head.part('peak', (0, -11, 3), (-.7, 0, 0)).box((-4, -1, 0), (8, 7, 8), hood)
    head.part('jaw', (0, -1, -1), (.12, 0, 0)).box((-4, 0, -5.5), (8, 3, 7), bone, decor=dict(front=['kbkbkbkb', 'b.b.b.b.']))
    for i, (x, h, r) in enumerate(((-6, 4, -.75), (-3.5, 7, -.4), (0, 9, .03), (3.5, 6, .42), (6, 4, .8))): head.part(f'ice{i}', (x, -12, -5), (.1, 0, r)).box((-1.5, -h, -1.5), (3, h, 3), frost).box((-.5, -h - 4, -.5), (1, 5, 1), frost, share='itip')
    for s in (-1, 1):
        a = chest.part(side('arm', s), (11.5 * s, -12, 0), (-.3, 0, -.14 * s)).box((-2.5, -2, -2.5), (5, 14, 5), bone, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (0, 11, 0), (-.5, 0, 0)).box((-2, 0, -2), (4, 13, 4), bone, share='fore', mirror=s > 0).box((-3, 2, -3), (6, 7, 6), wrap, share='bracer', mirror=s > 0)
        f.part(side('hand', s), (0, 12, 0)).box((-2.5, 0, -3), (5, 4, 6), bone, share='hand', mirror=s > 0)
        if s < 0:
            for i, (x, y, r, h) in enumerate(((-1, -1, -.9, 12), (-2, 1, -1.5, 9), (1, -2, -.35, 9))): a.part(f'shard{i}', (x, y, 0), (0.1, 0, r)).box((-2, -h, -2), (4, h, 4), frost).box((-1, -h - 5, -1), (2, 6, 2), frost, share='stip')
    bow = m.parts[[p.name for p in m.parts].index('forearm_l')].part('bow', (-2, 14, 0)).box((-1.5, -1.5, -6), (3, 4, 12), wrap)
    for s, n in ((-1, 'u'), (1, 'd')):
        z = lambda a, L: a if s > 0 else -a - L
        l1 = bow.part(f'limb_{n}', (0, 0, 5 * s), (.35 * s, 0, 0)).box((-1.5, -1.5, z(0, 15)), (3, 4, 15), wood, share=f'limb{s}')
        l2 = l1.part(f'limb_{n}2', (0, 0, 14 * s), (.4 * s, 0, 0)).box((-1, -1, z(0, 10)), (2, 3, 10), wood, share=f'limbt{s}')
        l2.part(f'barb_{n}', (0, 1, 6 * s), (-.5 * s, 0, 0)).box((-.5, 0, z(0, 7)), (1, 2, 7), frost, share=f'barb{s}')
        bow.part(f'string_{n}', (0, -11, 24.5 * s)).box((-.5, -.5, -25 if s > 0 else 0), (1, 1, 25), mat('b0eaff e8fbff ffffff', glow=True), share='string')
    bow.part('nock', (0, 0, 0)).box((-.5, -12, -.5), (1, 24, 1), wrap).box((-1.5, 11, -1.5), (3, 6, 3), glow).box((-.5, 16, -.5), (1, 4, 1), glow)
    return m

# ------------------------------------------------------------------ silverfish
def silverfish():
    m = Model('silverfish', dict(k='131518', e='ffe27a*', E='e08a1e*', c='3d4043', C='55595d', g='5d7a3a'))
    hide = mat('2b2f34 41474d 5a6168 777f86 969ea4 b6bdc1', 'chitin', contrast=.5)
    under = mat('4b4438 655c4c 827763 a0947c bbb096', contrast=.45)
    brick = mat('4d4d4d 656565 7d7d7d 949494 ababab', 'metal', edge=.22, contrast=.45, spots='5d7a3a 4a6630')
    pale = mat('8f979d b3bbc0 d4dadd eef1f2', contrast=.4)
    fang = mat('2a2420 4a3c30 6d5a46 97805f c7ae82', contrast=.4)
    wall = lambda w, h: draw(w, h, ('c', lambda x, y: y % 6 == 5 or (x + y // 6 % 2 * 5) % 10 == 9), ('C', lambda x, y: y % 6 == 0 and (x + y // 6 % 2 * 5) % 10 != 9))
    def shell(part, name, w, h, d, y, z, tilt=-.1):
        part.part(name, (0, y, z), (tilt, 0, 0)).box((-w / 2, -h, 0), (w, h, d), brick, decor=dict(top=wall(w, d), back=wall(w, h), left=wall(d, h), right=wall(d, h))).box((-w / 2 + 3, -h - 3, d - 5), (w - 6, 3, 4), brick)
    body = m.root.part('body', (0, -9, 0)).box((-11, -6, -8), (22, 12, 16), hide).box((-9, 5, -8), (18, 2, 16), under)
    shell(body, 'plate0', 26, 6, 15, -4, -8)
    head = body.part('head', (0, 1, -8)).box((-9, -6, -11), (18, 11, 12), hide, decor=dict(front=['', '', '...ee........ee...', '..eEEe..ee..eEEe..', '..eEke..Ee..ekEe..', '...ee........ee...', '', '....kkkkkkkkkk....', '...kkkkkkkkkkkk...', '....kk.kkkk.kk....']))
    shell(head, 'plate_h', 21, 5, 9, -4, -10, .12)
    for s in (-1, 1):
        j = head.part(side('jaw', s), (6 * s, 3, -10), (.1, .35 * s, 0)).box((-2, -2, -7), (4, 4, 8), fang, share='jaw', mirror=s > 0)
        j.part(side('jaw_tip', s), (0, 0, -6), (0, .7 * s, 0)).box((-1.5, -1.5, -8), (3, 3, 8), fang, share='jawt', mirror=s > 0)
        a = head.part(side('ant', s), (5 * s, -6, -9), (-.55, -.45 * s, 0)).box((-1, -1, -14), (2, 2, 14), pale, share='ant', mirror=s > 0)
        a.part(side('ant2', s), (0, 0, -13), (.5, -.2 * s, 0)).box((-.5, -.5, -14), (1, 1, 14), pale, share='ant2', mirror=s > 0)
    prev = body
    for i, (w, h, d, z) in enumerate(((19, 11, 13, 8), (15, 9, 12, 12), (10, 7, 11, 11))):
        prev = prev.part(f'seg{i + 1}', (0, .6, z)).box((-w / 2, -h / 2, 0), (w, h, d), hide).box((-w / 2 + 1, h / 2 - 1, 0), (w - 2, 2, d), under)
        shell(prev, f'plate{i + 1}', w + 4, 5, d, -h / 2 + 2, 0)
    for i, yaw in enumerate((-.45, 0, .45)): prev.part(f'cerci{i}', (yaw * 7, -1, 10), (.18, yaw, 0)).box((-1, -1, 0), (2, 2, 13), pale, share='cer').box((-.5, -.5, 13), (1, 1, 10), pale, share='cer2')
    segs = {p.name: p for p in m.parts}
    for i, (seg, w, z) in enumerate((('body', 10, -5), ('body', 10, 4), ('seg1', 9, 6), ('seg2', 7, 6))):
        for s in (-1, 1):
            x = lambda a, n: a if s > 0 else -a - n
            l = segs[seg].part(side(f'leg{i}', s), (w * s, 3, z), (0, (.35 - i * .3) * s, -.35 * s)).box((x(0, 11), -1.5, -1.5), (11, 3, 3), hide, share='leg', mirror=s > 0)
            l.part(side(f'shin{i}', s), (10 * s, 0, 0), (0, 0, 1.45 * s)).box((x(0, 9), -1, -1), (9, 2, 2), fang, share='shin', mirror=s > 0)
    return m

# ------------------------------------------------------------------ endermite
def endermite():
    m = Model('endermite', dict(k='0c0612', p='e58cff*', P='a83aff*', w='ffffff*', v='2a1340'))
    shell = mat('160c22 251537 382050 4e2f6c 684289 875da8', 'chitin', spots='7a35b8 9a50d8', contrast=.55)
    flesh = mat('2b1a38 3f2850 56386b 704d88 8d68a6', contrast=.5)
    blade = mat('3a1457 63268c 8a3bb8 b968e2 efb8ff', 'metal', edge=.25)
    rift = mat('5a12a8 8a2be2 c060ff f0b8ff', 'slime', glow=True, contrast=.9)
    stone = mat('8f8d5e b5b27c d6d49a efeebf', spots='a9a66e 9b985f', contrast=.5)
    body = m.root.part('body', (0, -12, 4)).box((-9, -6, -8), (18, 12, 16), shell).box((-10, -9, -6), (20, 5, 12), stone)
    prev = body
    for i, (w, h, d, z, r) in enumerate(((16, 11, 11, 7, .4), (12, 9, 10, 10, .65), (8, 7, 9, 9, .7))):
        prev = prev.part(f'seg{i + 1}', (0, -.5, z), (r, 0, 0)).box((-w / 2, -h / 2, 0), (w, h, d), shell).box((-w / 2 - 1, -h / 2 - 2, 2), (w + 2, 4, d - 3), stone if i < 2 else blade)
    for s in (-1, 1): prev.part(side('horn', s), (3 * s, 0, 8), (0, .5 * s, 0)).box((-1, -1, 0), (2, 2, 8), blade, share='horn', mirror=s > 0).part(side('horn2', s), (0, 0, 7), (0, -1.0 * s, 0)).box((-.5, -.5, 0), (1, 1, 8), blade, share='horn2', mirror=s > 0)
    prev.part('orb', (0, 0, 15)).box((-3.5, -3.5, -3.5), (7, 7, 7), rift, decor={f: draw(7, 7, ('w', oval(3.5, 3.5, 1.6, 1.6))) for f in ('front', 'back', 'left', 'right', 'top', 'bottom')})
    th = body.part('thorax', (0, -3, -6), (.34, 0, 0)).box((-7, -15, -5), (14, 18, 11), flesh, decor=dict(front=draw(14, 18, ('P', lambda x, y: y % 4 == 1 and 4 <= x <= 9), ('p', lambda x, y: y % 4 == 1 and 6 <= x <= 7))))
    th.box((-8, -16, -1), (16, 14, 8), shell)
    head = th.part('head', (0, -14, -2), (-.34, 0, 0)).box((-8, -9, -9), (16, 11, 12), shell, decor=dict(front=['', '', '.PPPP......PPPP.', '.PppPP....PPppP.', '..PpwP....PwpP..', '...PPP....PPP...', '', '.....vkkkkv.....', '....vkkkkkkv....', '.....k.kk.k.....']))
    head.box((-6, -12, -6), (12, 4, 9), stone)
    for i, (x, r, h) in enumerate(((-4, -.3, 8), (0, 0, 11), (4, .3, 8))): head.part(f'spike{i}', (x, -11, 0), (-.4, 0, r)).box((-1, -h, -1), (2, h, 2), blade)
    for s in (-1, 1):
        head.part(side('jaw', s), (4 * s, 1, -8), (.3, 0, -.1 * s)).box((-1, 0, -1), (2, 6, 2), blade, share='jaw', mirror=s > 0)
        c = th.part(side('claw', s), (8 * s, -11, -1), (-.75, 0, -.4 * s)).box((-2, -1, -2), (4, 14, 4), flesh, share='claw', mirror=s > 0).box((-3, -2, -3), (6, 6, 6), shell, share='shoulder', mirror=s > 0)
        b = c.part(side('scythe', s), (0, 12, 0), (-1.75, 0, .2 * s)).box((-1.5, -1, -3), (3, 17, 5), blade, share='scythe', mirror=s > 0)
        b.part(side('scythe_tip', s), (0, 15, -1), (.45, 0, 0)).box((-.5, 0, -1.5), (1, 10, 3), blade, share='scythet', mirror=s > 0)
        for i, (z, yaw) in enumerate(((-5, .5), (1, 0), (6, -.5))):
            x = lambda a, n: a if s > 0 else -a - n
            l = body.part(side(f'leg{i}', s), (8 * s, 2, z), (0, yaw * s, -.55 * s)).box((x(0, 13), -1.5, -1.5), (13, 3, 3), shell, share='leg', mirror=s > 0)
            l.part(side(f'shin{i}', s), (12 * s, 0, 0), (0, 0, 1.75 * s)).box((x(0, 16), -1, -1), (16, 2, 2), blade, share='shin', mirror=s > 0)
    return m

# ------------------------------------------------------------------ magma cube
def magma_cube():
    m = Model('magma_cube', dict(k='140806', o='ff8a1e*', y='ffe45a*', r='d83a08*', w='fff6c8*'))
    crust = mat('1c0e0b 2e1813 42241c 5a332a 734838 8f6049', 'metal', contrast=.6, edge=.2, cell=4)
    basalt = mat('1f1d20 302d31 434045 58545a 706b72', 'chitin', contrast=.55)
    ember = mat('8a1c04 c83c08 f0701a ffa632 ffe45a', 'slime', glow=True, contrast=.9)
    ivory = mat('4a2f26 6b483a 8f6a55 b89478', contrast=.4)
    def vein(k): # cracks run where two cells of a jittered grid meet
        cells = [(cx * 11 + (cx * 37 + cy * 61 + k * 17) % 9, cy * 9 + (cx * 53 + cy * 29 + k * 23) % 7) for cx in range(-1, 5) for cy in range(-1, 3)]
        def gap(x, y):
            near = sorted(math.hypot(x - a, (y - b) * 1.2) for a, b in cells)
            return near[1] - near[0]
        return ('r', lambda x, y: gap(x, y) < 1.3 and (x * 5 + y * 3 + k) % 11 > 1), ('o', lambda x, y: gap(x, y) < .55 and (x * 5 + y * 3 + k) % 11 > 3)
    prev, sizes = m.root, ((32, 9), (38, 9), (40, 9), (37, 11), (29, 7))
    for i, (w, h) in enumerate(sizes):
        prev = prev.part(f'lay{i}', (0, 0 if i == 0 else -sizes[i - 1][1], 0))
        front = [] if i == 3 else [*vein(i)] # a dark brow lets the eyes burn
        if i == 3: # eyes, slanted and angry
            for s in (-1, 1): front += [('k', lambda x, y, s=s: abs(x + .5 - 18.5 - 9 * s) < 6.5 and 2 + (6 - abs(x + .5 - 18.5 - 9 * s + 3 * s)) * -.1 - s * (x + .5 - 18.5 - 9 * s) * .28 < y < 9.5), ('r', lambda x, y, s=s: abs(x + .5 - 18.5 - 9 * s) < 5 and 3.4 - s * (x + .5 - 18.5 - 9 * s) * .28 < y < 8.6), ('o', lambda x, y, s=s: abs(x + .5 - 18.5 - 9 * s) < 3.6 and 4 - s * (x + .5 - 18.5 - 9 * s) * .28 < y < 8), ('y', lambda x, y, s=s: abs(x + .5 - 18.5 - 8 * s) < 1.6 and 4 < y < 8)]
        prev.box((-w / 2, -h, -w / 2), (w, h, w), crust, decor=dict(front=draw(w, h, *front), back=draw(w, h, *vein(i + 7)), left=draw(w, h, *vein(i + 3)), right=draw(w, h, *vein(i + 11))))
    lay = {p.name: p for p in m.parts}
    lay['lay0'].part('core', (0, -3, 0)).box((-14, -36, -14), (28, 36, 28), ember)
    for i, x in enumerate((-13, -7, 0, 7, 13)):
        lay['lay1'].part(f'tooth{i}', (x, -8, -19.5), (.08, 0, 0)).box((-2, -5 - i % 2 * 2, -1.5), (4, 7 + i % 2 * 2, 3), ivory, share=f'tooth{i % 2}')
        if i < 4: lay['lay2'].part(f'fang{i}', (x + 3, 0, -20.5), (-.08, 0, 0)).box((-1.5, -2, -1), (3, 6, 3), ivory, share='fang')
    top = lay['lay4']
    for i, (o, sz) in enumerate((((-13, -11, -13), (26, 5, 5)), ((-13, -11, 8), (26, 5, 5)), ((-13, -11, -8), (5, 5, 16)), ((8, -11, -8), (5, 5, 16)))): top.box(o, sz, basalt, share=f'rim{i // 2}')
    top.part('lava', (0, -7, 0)).box((-8, -3, -8), (16, 3, 16), ember)
    for i, (x, z, h, rx, rz) in enumerate(((-12, 11, 15, -.2, -.3), (11, 12, 18, -.25, .25), (-5, 14, 10, -.35, -.05), (15, 3, 9, 0, .45))): top.part(f'pillar{i}', (x, -6, z), (rx, 0, rz)).box((-3, -h, -3), (6, h, 6), basalt).box((-2, -h - 1, -2), (4, 1, 4), ember, share='vent')
    for s in (-1, 1):
        a = lay['lay2'].part(side('arm', s), (20 * s, -3, -3), (-.3, 0, -.3 * s)).box((-5, -4, -5), (10, 17, 10), basalt, share='arm', mirror=s > 0)
        f = a.part(side('fist', s), (0, 12, 0), (-.5, 0, .25 * s)).box((-7, 0, -7), (14, 13, 14), crust, share='fist', mirror=s > 0, decor={f: draw(14, 13, *vein(4)) for f in ('front', 'back', 'left', 'right', 'bottom')})
        for i in range(3): f.part(side(f'knuckle{i}', s), (-4 + i * 4, 12, -5), (.3, 0, 0)).box((-1.5, -1, -2), (3, 5, 3), basalt, share='knuckle')
    return m

# ------------------------------------------------------------------ wolf
def wolf():
    m = Model('wolf', dict(k='0d0b0c', K='2a2426', r='ff3b2a*', y='ffd23a*', w='e9e3d6', p='a8565c', s='8a4a4a'))
    coat = mat('3b3d44 565961 757982 969aa2 b7bac0 d8dadd', 'fur', contrast=.5)
    mane = mat('1b1c22 2b2d35 3f424c 585c67 757a86', 'fur', contrast=.6, strips=False)
    fluff = mat('1b1c22 2b2d35 3f424c 585c67 757a86', 'fur', contrast=.6, tear=4)
    pale = mat('8d8a86 aba8a3 c8c5bf e2dfd9 f3f1ec', 'fur', contrast=.4)
    claw = mat('17130f 2c251e 463b30 675847', contrast=.4)
    tooth = mat('9a8f78 c4b99d e4dcc4 f7f2e2', contrast=.3)
    b = m.root.part('trunk', (0, -21, 0))
    b.part('belly', (0, 0, 2)).box((-7, -8, 0), (14, 14, 17), coat).box((-5, 5, 0), (10, 2, 15), pale)
    c = b.part('chest', (0, -1, 3)).box((-10, -11, -17), (20, 19, 18), coat).box((-7, 7, -15), (14, 3, 14), pale)
    c.part('mane', (0, -9, -9), (-.12, 0, 0)).box((-12, -5, -9), (24, 20, 13), fluff).box((-8, -9, -6), (16, 6, 16), mane)
    for i, (y, z, h, r) in enumerate(((-10, -8, 9, -.5), (-11, -2, 11, -.65), (-10, 5, 9, -.8), (-9, 11, 7, -.9))): c.part(f'spike{i}', (0, y, z), (r, 0, 0)).box((-1.5, -h, -1.5), (3, h, 3), tooth).box((-1, -h - 3, -1), (2, 4, 2), tooth)
    n = c.part('neck', (0, -5, -15), (-.35, 0, 0)).box((-6, -7, -8), (12, 13, 11), mane)
    n.part('collar', (0, 0, -4)).box((-6.5, -7.5, -1.5), (13, 14, 3), mat('5e1210 8c1c18 b82a22 dc4636', contrast=.4), inflate=.3).box((-1.5, 5.5, -2.5), (3, 4, 1), mat('8a5a14 c98f1e f7c93c ffe88a', contrast=.4))
    h = n.part('head', (0, -4, -7), (.35, 0, 0)).box((-7, -8, -10), (14, 13, 12), coat, decor=dict(front=['', '', '..kk......kk..', '.KkrrK..KrrkK.', '..KkyrKKrykK..', '...KKK..KKK...', '', '....s.........', '...s..........', '..s...........']))
    h.box((-4, -2, -18), (8, 6, 9), coat, decor=dict(front=['..kkkk..', '..kkkk..', '...kk...', 'w.w..w.w', 'w.w..w.w'], left=['', '', '', '.kkkkkkk.', 'w..w.w.w.'], right=['', '', '', '.kkkkkkk.', '.w.w.w..w'])).box((-5, -4, -11), (10, 3, 4), mane)
    j = h.part('jaw', (0, 3, -8)).box((-3.5, 0, -9), (7, 3, 9), pale, decor=dict(top=draw(7, 9, ('p', lambda x, y: 2 <= x <= 4), ('K', lambda x, y: x in (1, 5)))))
    for x in (-3.4, 2.4):
        j.part(f'fang_{"r" if x < 0 else "l"}', (x, 0, -8.4)).box((0, -3, 0), (1, 3, 1), tooth, share='fang')
        h.part(f'tusk_{"r" if x < 0 else "l"}', (x + .1, 3.6, -17.6)).box((0, 0, 0), (1, 4, 1), tooth, share='tusk')
    for s in (-1, 1):
        e = h.part(side('ear', s), (4.5 * s, -7, -2), (-.15, -.2 * s, .22 * s)).box((-2.5, -6, -1), (5, 7, 2), mane, share='ear', mirror=s > 0, decor=dict(front=['', '..p..', '.ppp.', '.ppp.', '.ppp.', '.ppp.']))
        e.part(side('ear_tip', s), (0, -6, 0)).box((-1.5, -4, -.5), (3, 4, 1), mane, share='eart', mirror=s > 0)
        f = c.part(side('fore', s), (8.5 * s, 2, -9)).box((-4, -4, -4), (8, 15, 8), coat, share='fore', mirror=s > 0)
        f = f.part(side('foreshin', s), (0, 10, 0)).box((-2.5, 0, -2.5), (5, 9, 5), coat, share='fshin', mirror=s > 0).box((-3.5, 7, -5), (7, 3, 8), pale, share='paw', mirror=s > 0)
        for i in range(3): f.part(side(f'fclaw{i}', s), (-2 + 2 * i, 8.6, -5), (.35, 0, 0)).box((-.5, -.5, -3), (1, 2, 3), claw, share='claw')
        g = b.part(side('hind', s), (6 * s, 1, 15), (-.22, 0, 0)).box((-3.5, -4, -4), (7, 13, 9), coat, share='hind', mirror=s > 0)
        g = g.part(side('hindshin', s), (0, 8, 2), (.52, 0, 0)).box((-2.5, -1, -2.5), (5, 9, 5), coat, share='hshin', mirror=s > 0)
        g = g.part(side('hindfoot', s), (0, 7, 0), (-.3, 0, 0)).box((-2, -1, -2), (4, 5, 4), coat, share='hfoot', mirror=s > 0).box((-3, 2.6, -5), (6, 3, 7), pale, share='hpaw', mirror=s > 0)
        for i in range(3): g.part(side(f'hclaw{i}', s), (-2 + 2 * i, 4, -5), (.35, 0, 0)).box((-.5, -.5, -2), (1, 2, 2), claw, share='claw2')
    t = b.part('tail1', (0, -5, 18), (-.55, 0, 0)).box((-2, -2, 0), (4, 4, 9), coat)
    t.part('tail2', (0, 0, 8), (.25, 0, 0)).box((-3.5, -3.5, 0), (7, 7, 12), mane).part('tail3', (0, 0, 11), (.2, 0, 0)).box((-2.5, -2.5, 0), (5, 5, 7), pale)
    return m

# ------------------------------------------------------------------ chicken
def chicken():
    m = Model('chicken', dict(k='120a08', r='ff3a1e*', y='ffe04a*', o='ff9a1e*'))
    plume = mat('a59c8e c4bcae dfd8cb f1ede4 fffdf8', 'chitin', contrast=.45)
    down = mat('8f8476 b0a698 cec6b8 e6e0d4', 'fur', contrast=.5, tear=3)
    quill = mat('3a2320 5a3530 8a4a3c c8b8a4 f1ede4', 'cloth', contrast=.5, tear=4)
    comb = mat('5e0c0c 8c1414 bb1f1c de3a2e f2665a', contrast=.5)
    beak = mat('8a4a0a b86a12 e0901e f7b83c ffd878', contrast=.4)
    scale = mat('7a4a0c a8691a cf8d28 eab04a', 'chitin', contrast=.5)
    talon = mat('17130f 2c251e 463b30 675847', contrast=.4)
    b = m.root.part('trunk', (0, -24, 0))
    c = b.part('belly', (0, 0, 0), (-.18, 0, 0)).box((-8, -10, -9), (16, 16, 20), plume).box((-9, -8, -11), (18, 12, 10), down).box((-6, 5, -5), (12, 3, 12), down)
    for i in range(5): c.part(f'fan{i}', ((i - 2) * 2.4, -7, 9), (abs(i - 2) * .14 - .85, 0, (i - 2) * .3)).box((-2, -16 + abs(i - 2) * 2, -.5), (4, 17 - abs(i - 2) * 2, 1), quill, share=f'fan{abs(i - 2)}')
    n = c.part('neck', (0, -7, -7), (.3, 0, 0)).box((-5, -8, -5), (10, 12, 10), down)
    n = n.part('neck2', (0, -7, 0), (-.12, 0, 0)).box((-4, -9, -4), (8, 10, 8), plume).box((-5, -3, -5), (10, 5, 10), down)
    h = n.part('head', (0, -8, 0)).box((-5, -9, -7), (10, 10, 11), plume, decor=dict(front=['', 'kk......kk', '.kkk..kkk.', '.krykkyrk.', '..kr..rk..', '...k..k...'], left=['', '......kkk..', '....kkkkkk.', '.....kryrk.', '......krk..', '.......k...'], right=['', '..kkk......', '.kkkkkk....', '.kryrk.....', '..krk......', '...k.......']))
    h.box((-3, -5, -14), (6, 4, 8), beak).box((-2, -3, -16), (4, 4, 3), beak)
    h.part('jaw', (0, -1, -6)).box((-2.5, 0, -7), (5, 2, 8), beak)
    h.part('wattle', (0, 0, -7)).box((-3, 0, -1), (2, 7, 2), comb, share='wattle').box((1, 0, -1), (2, 7, 2), comb, share='wattle')
    for i, (z, hh, r) in enumerate(((-6, 5, .3), (-3, 8, .1), (0, 9, -.15), (3, 6, -.4))): h.part(f'comb{i}', (0, -8.5, z), (r, 0, 0)).box((-1, -hh, -1.5), (2, hh, 3), comb)
    for s in (-1, 1):
        w = c.part(side('wing', s), (8.5 * s, -7, -4), (.12, 0, -.08 * s)).box((-1.5, -2, -3), (3, 13, 14), plume, share='wing', mirror=s > 0)
        w2 = w.part(side('wing2', s), (0, 8, 6), (.35, 0, 0)).box((-1, 0, -7), (2, 8, 14), plume, share='wing2', mirror=s > 0)
        for i in range(4): w2.part(side(f'feather{i}', s), (.3 * s, 5, -5 + i * 3.6), (.18 * i, 0, 0)).box((-.5, 0, -1.5), (1, 13 - i, 3), quill, share=f'feather{i}', mirror=s > 0)
        l = b.part(side('leg', s), (4.5 * s, 4, 2), (-.3, 0, -.06 * s)).box((-3.5, -3, -4), (7, 11, 8), down, share='leg', mirror=s > 0)
        l = l.part(side('shin', s), (0, 7, 1), (.55, 0, 0)).box((-1.5, 0, -1.5), (3, 13, 3), scale, share='shin', mirror=s > 0)
        f = l.part(side('foot', s), (0, 12.4, 0), (-.25, 0, 0)).box((-2, -1, -2), (4, 2, 4), scale, share='foot', mirror=s > 0)
        for i, yaw in enumerate((.45, 0, -.45)): f.part(side(f'toe{i}', s), (0, 0, -1), (0, yaw, 0)).box((-1, -1, -7), (2, 2, 7), scale, share='toe').box((-.5, -1, -10), (1, 2, 3), talon, share='talon')
        f.part(side('spur', s), (0, -2, 1), (.5, 0, 0)).box((-.5, -.5, 0), (1, 1, 5), talon, share='spur')
    return m

# ------------------------------------------------------------------ sheep
def sheep():
    m = Model('sheep', dict(k='140f10', y='ffe96a*', b='7ad8ff*', w='ffffff*', K='3a2c2c', n='6a4a4a'))
    wool = mat('8d8b93 aeacb4 cccad0 e4e3e8 f7f7fb', 'fur', contrast=.75, cell=4)
    skin = mat('7a5a54 9a746c b88f85 d2aca0 e6c8bd', contrast=.45)
    face = mat('2a2224 40363a 5a4d52 776a70 978a90', 'fur', contrast=.45)
    horn = mat('4a3a22 6e5834 94794a b99c66 d8c08c', 'chitin', contrast=.6)
    hoof = mat('14110f 26211d 3b342e 544a41', contrast=.4)
    spark = lambda k: [('b', lambda x, y: (x * 5 + y * 11 + k) % 97 in (0, 5, 16)), ('y', lambda x, y: (x * 7 + y * 3 + k) % 131 in (0, 7))]
    arc = lambda w, h, k: draw(w, h, *spark(k))
    b = m.root.part('trunk', (0, -21, 0))
    c = b.part('belly', (0, 0, 0)).box((-9, -9, -13), (18, 16, 27), skin)
    f = c.part('wool', (0, 0, 0)).box((-13, -14, -15), (26, 23, 30), wool, decor=dict(left=arc(30, 23, 1), right=arc(30, 23, 9), top=arc(26, 30, 5), back=arc(26, 23, 3)))
    for i, (x, y, z, w, h, d) in enumerate(((-11, -18, -13, 12, 6, 13), (0, -19, -9, 12, 7, 12), (-9, -18, 1, 13, 6, 13), (3, -17, 4, 9, 5, 10), (-15, -9, -9, 4, 12, 12), (11, -10, -4, 4, 13, 13), (-15, -8, 5, 4, 10, 9), (-10, -9, 14, 19, 14, 4))): f.box((x, y, z), (w, h, d), wool, decor=dict(top=arc(w, d, i * 7), left=arc(d, h, i * 5), right=arc(d, h, i * 3)))
    n = c.part('neck', (0, -5, -12), (-.2, 0, 0)).box((-5, -5, -7), (10, 11, 9), skin)
    n.part('ruff', (0, 0, -2)).box((-9, -9, -4), (18, 18, 8), wool, decor=dict(front=arc(18, 18, 2)))
    h = n.part('head', (0, -3, -6), (.2, 0, 0)).box((-5, -6, -11), (10, 11, 12), face, decor=dict(front=['', '', '.kkk..kkk.', '.kyyk.yyk.', '..kkk.kkk.', '', '', '....nn....'], left=['', '......kkkk..', '......kyyk..', '.......kk...'], right=['', '..kkkk......', '..kyyk......', '...kk.......']))
    h.box((-3.5, -1, -16), (7, 6, 6), face, decor=dict(front=['', '.kk.kk.', '..k.k..', '', '.kkkkk.']))
    h.part('jaw', (0, 4, -7)).box((-3, 0, -8), (6, 3, 8), face)
    h.part('puff', (0, -5, -3)).box((-6, -5, -5), (12, 6, 9), wool, decor=dict(front=arc(12, 6, 4), top=arc(12, 9, 6)))
    for s in (-1, 1):
        h.part(side('ear', s), (5 * s, -2, -2), (0, .2 * s, .35 * s)).box(((0 if s > 0 else -7), -1, -1.5), (7, 2, 3), face, share='ear', mirror=s > 0)
        p = h.part(side('horn', s), (4 * s, -5, -6), (.9, .62 * s, 0))
        for i in range(6):
            w = (7, 6, 6, 5, 4, 2)[i]
            p.box(((-1 if s > 0 else 1 - w), -w / 2, 0), (w, w, 7 - i // 2), horn, share=f'horn{i}', mirror=s > 0)
            if i < 5: p = p.part(side(f'horn{i + 1}', s), (.6 * s, 0, 6 - i // 2), (-1.0, .1 * s, 0))
        for k, z, up in (('fore', -8, 0), ('hind', 9, 0)):
            l = b.part(side(k, s), (6.5 * s, 5, z)).box((-4, -4, -4), (8, 11, 8), skin, share='thigh', mirror=s > 0)
            l.part(side(k + 'wool', s), (0, 0, 0)).box((-5, -4, -5), (10, 9, 10), wool, share='cuff', mirror=s > 0)
            l.part(side(k + 'shin', s), (0, 6, 0)).box((-2.5, 0, -2.5), (5, 9, 5), face, share='shin', mirror=s > 0).box((-3.5, 6.6, -4), (7, 4, 7), hoof, share='hoof', mirror=s > 0)
    b.part('tail1', (0, -6, 14), (-.5, 0, 0)).box((-2, -2, 0), (4, 4, 8), skin).part('tail_wool', (0, 0, 3)).box((-3.5, -3.5, 0), (7, 7, 8), wool)
    return m

# ------------------------------------------------------------------ cow
def cow():
    m = Model('cow', dict(k='120806', r='ff5a1e*', y='ffd24a*', w='efe6d6', W='d2c4ae', n='7a4a44', N='4a2824'))
    hide = mat('26160f 3a2418 503325 684533 805a45', 'fur', contrast=.6)
    mane = mat('160c08 24150e 342016 472d20', 'fur', contrast=.7, tear=4)
    white = mat('b0a28c cabda8 e2d8c6 f4eee2', 'fur', contrast=.5)
    nose = mat('8a5650 aa726a c89088 e2b0a6', contrast=.4)
    horn = mat('3a3026 6a5a46 a08c6c d0be98 f0e6cc', 'chitin', contrast=.5)
    hoof = mat('100c0a 201a16 342b25 4c4038', contrast=.4)
    strap = mat('4a0e0c 701814 962420 b83c34', 'cloth', contrast=.4)
    brass = mat('6a3e0a 9a6414 cc922a f0c04e ffe890', 'metal', edge=.2)
    patch = lambda w, h, *spots: draw(w, h, *(q for cx, cy, rx, ry in spots for q in (('W', oval(cx, cy + .6, rx, ry)), ('w', oval(cx, cy, rx - .3, ry - .5)))))
    b = m.root.part('trunk', (0, -24, 0))
    c = b.part('belly', (0, 0, 0)).box((-10, -10, 0), (20, 19, 20), hide, decor=dict(left=patch(20, 19, (8, 8, 6, 5), (15, 15, 4, 4)), right=patch(20, 19, (11, 10, 7, 5)), top=patch(20, 20, (12, 9, 5, 7)), back=patch(20, 19, (5, 6, 4, 5)))).box((-8, 8, 0), (16, 3, 14), white)
    f = c.part('chest', (0, 0, 0)).box((-12, -14, -16), (24, 24, 18), hide, decor=dict(left=patch(18, 24, (13, 17, 5, 5)), right=patch(18, 24, (5, 9, 4, 6))))
    f.box((-9, -19, -13), (18, 7, 15), mane).box((-10, -12, -18), (20, 20, 4), mane)
    u = c.part('udder', (0, 10, 13)).box((-5, 0, -4), (10, 4, 9), nose)
    for i, (x, z) in enumerate(((-3, -2), (2, -2), (-3, 2), (2, 2))): u.box((x, 4, z), (1, 2, 1), nose, share='teat')
    n = f.part('neck', (0, -5, -15), (.12, 0, 0)).box((-7, -8, -9), (14, 15, 11), mane)
    n.box((-7.5, -8.5, -5), (15, 16, 3), strap)
    n.part('bell', (0, 7, -3.5)).box((-3, 0, -3), (6, 6, 6), brass).box((-1.5, -1.5, -1.5), (3, 2, 3), brass).box((-1, 6, -1), (2, 2, 2), hoof)
    h = n.part('head', (0, -4, -8)).box((-6.5, -7, -10), (13, 13, 11), hide, decor=dict(front=['....wwwww....', '....wwwww....', '.....www.....', '.kkk.www.kkk.', '.kryk.w.kyrk.', '..krk.w.krk..', '...kk.w.kk...', '.....www.....'], left=['', '', '.......kk..', '......kyrk.', '.......krk.', '........k..'], right=['', '', '..kk.......', '.kryk......', '.krk.......', '..k........']))
    h.box((-6, -9, -7), (12, 4, 7), mane)
    h.box((-5, -1, -16), (10, 7, 7), nose, decor=dict(front=['', '.NN....NN.', '.kN....Nk.', '.N......N.', '', '..kkkkkk..']))
    h.part('ring', (0, 4, -16.5), (-.2, 0, 0)).box((-2.5, 0, 0), (1, 4, 1), brass, share='ringside').box((1.5, 0, 0), (1, 4, 1), brass, share='ringside').box((-2.5, 4, 0), (5, 1, 1), brass)
    h.part('jaw', (0, 5, -7)).box((-4, 0, -8), (8, 3, 9), hide)
    for s in (-1, 1):
        h.part(side('ear', s), (6 * s, -3.5, -2), (0, -.25 * s, .3 * s)).box(((0 if s > 0 else -8), -1.5, -1), (8, 4, 2), hide, share='ear', mirror=s > 0)
        q = h.part(side('horn', s), (5 * s, -7, -4), (0, .15 * s, -.12 * s))
        for i, (w, l) in enumerate(((6, 7), (5, 8), (4, 7), (2, 6))):
            q.box(((-1 if s > 0 else 1 - l), -w / 2, -w / 2), (l, w, w), horn, share=f'horn{i}', mirror=s > 0)
            if i < 3: q = q.part(side(f'horn{i + 1}', s), ((l - 2) * s, 0, 0), (0, .32 * s, -.42 * s))
        for k, z in (('fore', -9), ('hind', 14)):
            l = b.part(side(k, s), (7.5 * s, 5, z)).box((-4.5, -4, -4.5), (9, 13, 9), hide, share='thigh', mirror=s > 0)
            l.part(side(k + 'shin', s), (0, 8, 0)).box((-3, 0, -3), (6, 8, 6), white, share='shin', mirror=s > 0).box((-4, 7, -5), (8, 4, 9), hoof, share='hoof', mirror=s > 0)
    b.part('tail1', (0, -8, 19), (-1.15, 0, 0)).box((-1.5, -1.5, 0), (3, 3, 13), hide).part('tail2', (0, 0, 12), (-.1, 0, 0)).box((-2.5, -2.5, 0), (5, 5, 9), mane)
    return m

# ------------------------------------------------------------------ bee
def bee():
    m = Model('bee', dict(k='140c04', r='ff3a1e*', o='ff8a1e*', y='ffd84a*', K='2a1c0a', h='c87a10'))
    fuzz = mat('8a5a14 b47a1e d99c2c f2bf46 ffdc78', 'fur', contrast=.7, tear=0)
    gold = mat('a8660c cc8a18 ecb02c ffd050', 'chitin', contrast=.45)
    dark = mat('120c08 20160e 32231a 463326', 'chitin', contrast=.5)
    glass = mat('5a7a8a 8ab0c0 b8d8e4 e4f6fc', 'slime', alpha=120, contrast=.5, edge=.25)
    wax = mat('8a5208 b87414 e09a24 f6c04a', 'chitin', contrast=.4)
    blade = mat('1a1210 38261c 6a4630 a87850 e8c090', 'metal', edge=.2)
    pollen = mat('c88a08 f0b81a ffe04a fff29a', 'fur', contrast=.7)
    eye = lambda w, h: draw(w, h, ('r', lambda x, y: (x + y) % 2 == 0), ('o', lambda x, y: (x + y) % 4 == 0), ('y', oval(w * .35, h * .25, 1.2, 1.2)))
    cells = lambda w, h: draw(w, h, ('y', lambda x, y: x % 3 != 2 and (y + (x // 3) % 2) % 3 != 2), ('o', lambda x, y: x % 3 == 1 and (y + (x // 3) % 2) % 3 == 1))
    b = m.root.part('trunk', (0, -17, 0)).box((-8, -8, -7), (16, 15, 13), fuzz).box((-9, -7, -9), (18, 13, 5), fuzz)
    b.part('hive', (0, -7, 0), (.08, 0, 0)).box((-5, -6, -4), (10, 7, 9), wax, decor=dict(front=cells(10, 7), back=cells(10, 7), left=cells(9, 7), right=cells(9, 7), top=cells(10, 9))).box((-3, -9, -2), (6, 4, 6), wax, decor=dict(front=cells(6, 4), back=cells(6, 4), left=cells(6, 4), right=cells(6, 4)))
    h = b.part('head', (0, 0, -8), (.1, 0, 0)).box((-6, -6, -8), (12, 12, 8), gold, decor=dict(front=['', '.kkk....kkk.', '...kk..kk...', '', '....KKKK....', '...KhhhhK...', '....KKKK....'])).box((-4, 3, -9), (8, 4, 6), dark)
    a = b.part('abdomen', (0, -1, 5), (-.3, 0, 0)).box((-7, -7, 0), (14, 14, 6), gold).box((-8, -8, 3), (16, 16, 5), dark)
    a = a.part('abdomen2', (0, 0, 7), (-.28, 0, 0)).box((-8.5, -8.5, 0), (17, 17, 6), gold).box((-8, -8, 5), (16, 16, 5), dark)
    a = a.part('abdomen3', (0, 0, 9), (-.28, 0, 0)).box((-7, -7, 0), (14, 14, 5), gold).box((-5.5, -5.5, 4), (11, 11, 4), dark)
    a.part('stinger', (0, 1, 7), (-.15, 0, 0)).box((-2, -2, 0), (4, 4, 4), dark).box((-1.5, -1.5, 3), (3, 3, 6), blade).box((-.5, -.5, 8), (1, 1, 7), blade)
    for s in (-1, 1):
        h.part(side('eye', s), (5.5 * s, -2, -4), (0, -.25 * s, 0)).box((-2.5, -4.5, -4), (5, 9, 7), dark, decor={f: eye(w, 9) for f, w in (('front', 5), ('left', 7), ('right', 7))}, share='eye', mirror=s > 0)
        h.part(side('mandible', s), (3 * s, 6, -7), (.35, .2 * s, 0)).box((-1, -1, -5), (2, 3, 6), blade, share='mand', mirror=s > 0)
        q = h.part(side('antenna', s), (2.5 * s, -6, -6), (.35, 0, .3 * s)).box((-.5, -9, -.5), (1, 9, 1), dark, share='ant').part(side('antenna2', s), (0, -8.5, 0), (1.0, 0, 0)).box((-.5, -7, -.5), (1, 7, 1), dark, share='ant2').box((-1, -9, -1), (2, 3, 2), pollen, share='knob')
        for i, (z, yaw, up, l, d) in enumerate(((-2, -.15, -.35, 28, 11), (3, -.65, -.2, 20, 9))):
            w = b.part(side('wing' if i == 0 else 'wing2', s), (5 * s, -7, z), (0, yaw * s, up * s))
            w.box(((0 if s > 0 else -l), -.5, -d / 2), (l, 1, d), glass, share=f'wing{i}', mirror=s > 0).box(((0 if s > 0 else -l + 4), -1, -d / 2 - .5), (l - 4, 2, 2), dark, share=f'vein{i}', mirror=s > 0)
        for i in range(3):
            l = b.part(side(f'leg{i}', s), (6 * s, 5, -5 + 5 * i), (-.35 + .4 * i, 0, -.45 * s)).box((-1.5, 0, -1.5), (3, 8, 3), dark, share='leg', mirror=s > 0)
            q = l.part(side(f'shin{i}', s), (0, 7, 0), (.35, 0, .55 * s)).box((-1, 0, -1), (2, 9, 2), dark, share='shin', mirror=s > 0)
            if i == 2: q.box((-2.5, 1, -2.5), (5, 5, 5), pollen, share='basket')
    return m

# ------------------------------------------------------------------ rabbit
def rabbit():
    m = Model('rabbit', dict(k='160d0a', r='ff1e1e*', o='ff9a8a*', p='c8787a', P='a85a60', s='8a2a2a'))
    fur = mat('7a6a5c 9a8876 b8a690 d2c2ac e6dac6', 'fur', contrast=.7)
    pale = mat('b8aea0 d2cabe e8e2d8 faf7f0', 'fur', contrast=.6, tear=3)
    dark = mat('4a3a30 645042 7e6856 98806c', 'fur', contrast=.6)
    pink = mat('9a5a5a ba7676 d89696 f0b8b4', contrast=.4)
    tooth = mat('a89a78 cfc4a4 ece4cc fffaf0', contrast=.3)
    claw = mat('17130f 2c251e 463b30 675847', contrast=.4)
    leather = mat('3a2010 56321a 744826 926038', 'cloth', contrast=.5)
    root = mat('a84a0a d0660e f08424 ffa84a', 'chitin', contrast=.5)
    leaf = mat('1e4a10 2f6e1a 48922a 70b848', strips=True)
    b = m.root.part('trunk', (0, -17, 3)).box((-7.5, -6, -6), (15, 12, 12), fur).box((-5.5, -5, -7), (11, 10, 3), pale)
    b.part('tail1', (0, -1, 5), (.3, 0, 0)).box((-3.5, -3.5, 0), (7, 7, 6), pale).box((-2.5, -2.5, 5), (5, 5, 2), pale)
    c = b.part('belly', (0, -5, 0), (.22, 0, 0)).box((-8, -14, -6), (16, 15, 12), fur).box((-6.5, -13, -7.5), (13, 12, 4), pale)
    c.box((-8.5, -5, -6.5), (17, 3, 13), leather)
    q = c.part('quiver', (3, -9, 6), (.1, 0, .4)).box((-3.5, -4, 0), (7, 14, 6), leather)
    for i, (x, z, r) in enumerate(((-1.8, 1.8, -.12), (1.6, 2, .15), (0, 4, .02))): q.part(f'carrot{i}', (x, -3, z), (0, 0, r)).box((-1, -4, -1), (2, 5, 2), root, share='carrot').box((-1.5, -8, 0), (3, 4, 1), leaf, share='leafa').box((0, -8, -1), (1, 4, 3), leaf, share='leafb')
    h = c.part('head', (0, -13, -2), (-.15, 0, 0)).box((-6, -10, -7), (12, 11, 12), fur, decor=dict(front=['', '......s.....', '.kk..s..kk..', '.krkk.kkrk..', '.krok.korrk.', '..kk...kk...'], left=['', '', '......kkk...', '.....krrok..', '......kkk...'], right=['', '', '...kkk......', '..korrk.....', '...kkk......']))
    h.box((-4, -4, -11), (8, 5, 5), pale, decor=dict(front=['..pPPp..', '...PP...', '...kk...', '..k..k..', '.k....k.'])).box((-5.5, -3, -9), (11, 4, 4), pale)
    h.part('teeth', (0, .5, -10.5)).box((-2, 0, 0), (2, 5, 1), tooth, share='tooth').box((0, 0, 0), (2, 5, 1), tooth, share='tooth')
    h.part('jaw', (0, 1, -5)).box((-3, 0, -4), (6, 2, 6), pale)
    for s in (-1, 1):
        inner = dict(front=['', '.PpP.', '.ppp.'] + ['.ppp.'] * 8 + ['.PpP.'])
        e = h.part(side('ear', s), (3.2 * s, -9, 1), (-.12, 0, .16 * s)).box((-2.5, -13, -1), (5, 14, 2), fur, share='ear', mirror=s > 0, decor=inner)
        e.part(side('ear_tip', s), (0, -13, 0), ((-.1, 0, 0) if s < 0 else (1.35, 0, .15))).box((-2, -8, -1), (4, 9, 2), fur, share='eart', mirror=s > 0, decor=dict(front=['', '.pp.', '.pp.', '.pp.', '.pp.', '.PP.']))
        a = c.part(side('arm', s), (8.5 * s, -11, -1), (-.45, 0, -.18 * s)).box((-2.5, -2.5, -2.5), (5, 11, 5), fur, share='arm', mirror=s > 0)
        a = a.part(side('fist', s), (0, 7.5, 0), (-.85, 0, 0)).box((-3, 0, -3), (6, 10, 6), dark, share='fore', mirror=s > 0)
        for i in range(3): a.part(side(f'claw{i}', s), (-2 + 2 * i, 9.5, -2), (.25, 0, 0)).box((-.5, 0, -.5), (1, 4, 1), claw, share='claw')
        l = b.part(side('leg', s), (6.5 * s, 1, 0), (-.7, -.12 * s, 0)).box((-3.5, -5, -5), (7, 14, 10), fur, share='thigh', mirror=s > 0)
        l = l.part(side('shin', s), (0, 7.5, 1), (1.3, 0, 0)).box((-2.5, -1, -2.5), (5, 11, 5), dark, share='shin', mirror=s > 0)
        l = l.part(side('foot', s), (0, 9, 0), (-.6, 0, 0)).box((-3, 0, -11), (6, 3, 14), pale, share='foot', mirror=s > 0)
        for i in range(3): l.part(side(f'toe{i}', s), (-2 + 2 * i, 1.5, -11)).box((-.5, -.5, -2), (1, 2, 2), claw, share='toe')
    return m

# ------------------------------------------------------------------ villager
def villager():
    m = Model('villager', dict(k='2a1a14', b='4a2c1e', w='f4efe4', g='4cff6a*', G='1f9a38', n='a8705a', N='7a4a3a', o='f0c23a', O='a87a14', L='7ad8ff*', M='6a2f2a', a='7a5230', A='5a3a20', s='c9b27a', e='3cff8c*', E='0f8a48', r='8a2a24', p='4a6ab0', t='e8dcc0', i='8a8f98'))
    skin = mat('8a5644 a86e58 c0876e d39c82 e4b49a f0cbb4', spots='a86e58 95604c', contrast=.45)
    robe = mat('24140e 34201a 473026 5a3e32 6e4e3f 82604e', 'cloth')
    apron = mat('3a2412 543618 6e4a24 886034 a07848', 'fur', contrast=.45)
    trousers = mat('1e1a1c 2c2628 3c3436 4c4244', 'cloth')
    straw = mat('9a7420 b89030 d4b04a e8ca6c f6e29a', 'chitin', contrast=.6)
    wood = mat('3a2412 50341c 6a4828 846038 9a744a', 'fur', contrast=.5)
    iron = mat('26282c 36393f 484c54 5c616a 747a84', 'metal')
    brass = mat('8a5a10 b57a18 dca028 f7c93c ffe88a', 'metal', edge=.2)
    boot = mat('17110e 241a15 33261e 43332a')
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (5.5 * s, -15, 1), (-.18, 0, -.06 * s)).box((-4, -1, -4), (8, 9, 8), trousers, share='thigh', mirror=s > 0)
        k = l.part(side('shin', s), (0, 7, 0), (.3, 0, 0)).box((-3.5, 0, -3.5), (7, 8, 7), trousers, share='shin', mirror=s > 0)
        k.box((-4, 4, -5), (8, 4, 9), boot, share='boot', mirror=s > 0)
    belly = m.root.part('belly', (0, -16, 1), (.16, 0, 0)).box((-9, -9, -6), (18, 12, 12), robe, decor=dict(front=['', '', '', '', '', '', '', 'OOOOOOOOOOOOOOOOOO', 'oOoOoOoooooOoOoOoO']))
    belly.part('apron', (0, 1, -6.2), (.04, 0, 0)).box((-7, -10, -.5), (14, 21, 1), apron, decor=dict(front=['', '', '', '', '', '', '..AAAAAAAAAA..', '..A..i..e..A..', '..A..i.eEe.A..', '..A.iii.e..A..', '..AAAAAAAAAA..']))
    chest = belly.part('chest', (0, -8, 0), (.22, 0, 0)).box((-13, -14, -7), (26, 15, 14), robe)
    chest.box((-7, -13, -8), (14, 14, 2), apron, decor=dict(front=['A............A', '.A..........A.', '..AAAAAAAAAA..']))
    pack = chest.part('pack', (0, -7, 7), (-.12, 0, 0)).box((-10, -11, 0), (20, 20, 10), wood, decor=dict(back=['A' * 20] + ['A' + ''.join('rrpptteeMMGGrpptMM'[(i + j // 6 * 5) % 18] if j % 6 in (1, 2, 3, 4) else 'A' for i in range(18)) + 'A' for j in range(18)] + ['A' * 20]))
    pack.box((-11, -1, -1), (22, 2, 12), apron)
    pack.box((-12, -14, 3), (24, 5, 5), mat('b0a078 c8ba92 ded2ac f0e8cc', 'cloth', contrast=.35), decor=dict(right=['.MMM.', 'M...M', 'M.M.M', 'M...M', '.MMM.'], left=['.MMM.', 'M...M', 'M.M.M', 'M...M', '.MMM.']))
    fr = pack.part('frame', (0, -14, 5)).box((-6, -13, -1), (2, 13, 2), wood, share='post').box((4, -13, -1), (2, 13, 2), wood, share='post').box((-7, -14, -1.5), (14, 2, 3), wood)
    fr.part('bell', (0, -12, 0)).box((-2.5, 0, -2.5), (5, 2, 5), brass).box((-3.5, 2, -3.5), (7, 5, 7), brass).box((-4.5, 7, -4.5), (9, 2, 9), brass).box((-1, 8, -1), (2, 3, 2), iron)
    head = chest.part('head', (0, -13, -5), (-.36, 0, 0)).box((-6, -13, -8), (12, 14, 12), skin, decor=dict(front=['', '', '', '', '.bbbbbbbbbb.', '.bbbbbbbbbb.', '.kwgk..owgo.', '.kwGk..owGo.', '.nnn...oooo.', '.........O..', '.........O..']))
    head.part('nose', (0, -5, -8), (-.12, 0, 0)).box((-2, -1, -4), (4, 9, 4), skin, decor=dict(front=['', '', '', '', '', '', 'nnnn', 'nNNn']))
    head.part('jaw', (0, 1, 0), (.06, 0, 0)).box((-5, 0, -7), (10, 3, 10), skin, decor=dict(front=['MMMMMMMMMM'], top=['M' * 10] * 8))
    hat = head.part('hat', (0, -12, -2), (-.1, 0, .05)).box((-13, -1, -12), (26, 2, 25), straw).box((-7, -6, -6), (14, 6, 13), straw, decor={f: [''] * 3 + ['rrrrrrrrrrrrrr'] * 2 for f in ('front', 'back', 'left', 'right')})
    hat.part('quill', (6, -4, 2), (-.3, 0, .5)).box((0, -12, -2), (1, 13, 4), mat('b8c4d0 dbe4ec ffffff', strips=True), decor=dict(front=['p']))
    for s in (-1, 1):
        a = chest.part(side('arm', s), (13 * s, -10, 0), (-.25, 0, -.16 * s)).box((-1 if s > 0 else -9, -4, -5), (10, 15, 10), robe, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (4 * s, 9, 0), (-.5, 0, 0)).box((-4.5, 0, -4.5), (9, 13, 9), skin, share='fore', mirror=s > 0).box((-5, -1, -5), (10, 5, 10), robe, inflate=.4, share='cuff', mirror=s > 0)
        f.part(side('fist', s), (0, 12, 0)).box((-4.5, 0, -5), (9, 7, 10), skin, share='fist', mirror=s > 0)
    ham = f_r(m, 'fist_r').part('hammer', (0, 4, 0), (.1, 0, 0)).box((-1.5, -1.5, -24), (3, 3, 38), wood).box((-2, -2, 12), (4, 4, 3), iron)
    ham.part('anvil', (0, 0, -23), (0, 0, 0)).box((-4, -14, -5), (8, 8, 10), iron).box((-3, -6, -3.5), (6, 9, 7), iron).box((-6, 3, -6), (12, 5, 12), iron)
    return m

def f_r(m, name): return next(p for p in m.parts if p.name == name)

# ------------------------------------------------------------------ iron golem
def golem():
    m = Model('golem', dict(k='1c1a18', b='4a3a2c', r='ff4a2a*', R='ffb090*', v='3f6a24', V='2c4e18', w='6a9a3a', y='ffd23a*', d='8a847a', D='6a645c', m='7a4a2a', h='ff7a4a*', H='ffe0b0*', o='c04020'))
    iron = mat('a09a92 bab4aa cec8be e0dad0 eee9e0 fcf9f2', 'metal', contrast=.5, edge=.18)
    dark = mat('3a3632 4e4944 635d56 7a736a 90887e', 'metal', contrast=.6)
    vine = mat('24401a 335a22 44742c 5a9038 78ae50', strips=True)
    moss = mat('3a5222 4c6a2c 60823a 7a9c4c', 'fur')
    vines = lambda w, h, seed: draw(w, h, ('v', lambda x, y: (x * 7 + y // 3 * 3 + seed) % 11 == 0 and y < h * .85), ('V', lambda x, y: (x * 7 + y // 3 * 3 + seed) % 11 == 1 and y % 3 != 1), ('w', lambda x, y: (x * 5 + y * 3 + seed) % 23 == 4 and y < h * .7))
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (8 * s, -21, 0), (-.12, 0, -.03 * s)).box((-5, -1, -5), (10, 12, 10), dark, share='thigh', mirror=s > 0)
        l.part(side('shin', s), (0, 10, 0), (.16, 0, 0)).box((-6, 0, -6.5), (12, 11, 12), iron, share='shin', mirror=s > 0, decor=dict(front=vines(12, 11, 3)))
    belly = m.root.part('belly', (0, -21, 0), (.04, 0, 0)).box((-10, -9, -6), (20, 11, 12), dark, decor=dict(front=['', '', 'D' * 20, '', '', 'D' * 20]))
    chest = belly.part('chest', (0, -8, 0), (.12, 0, 0)).box((-18, -21, -10), (36, 22, 19), iron, decor=dict(front=vines(36, 22, 0), back=vines(36, 22, 5), left=vines(19, 22, 2), right=vines(19, 22, 7)))
    chest.box((-13, -22.5, -8), (26, 3, 15), moss)
    chest.part('core', (0, -9, -10)).box((-5, -5, -1.5), (10, 10, 3), dark, decor=dict(front=['..kkkkkk..', '.koohhook.', 'kohhrrhhok', 'kohrrrrhok', 'khrrHHrrhk', 'khrrHHrrhk', 'kohrrrrhok', 'kohhrrhhok', '.koohhook.', '..kkkkkk..']))
    head = chest.part('head', (0, -19, -8), (-.12, 0, 0)).box((-7, -14, -9), (14, 16, 13), iron, decor=dict(front=['', '', '', '..vv......w...', '...v..........', '.bbbbbbbbbbbb.', '.bbbbbbbbbbbb.', '.kkrRk..kRrkk.', '.kkrrk..krrkk.', '.dddd....dddd.'], left=vines(13, 16, 4), top=['', '..www...', '..wwvv..', '...wv...']))
    head.part('nose', (0, -6, -9), (-.08, 0, 0)).box((-2, -1, -4), (4, 9, 4), iron, decor=dict(front=['', '', '', '', '', '', '', 'dddd', 'dDDd']))
    head.part('jaw', (0, 1, 0), (.03, 0, 0)).box((-7.5, 0, -9.5), (15, 5, 13), dark, decor=dict(front=['kkkkkkkkkkkkkkk', '.D.D.D.D.D.D.D.']))
    head.part('poppy', (5, -14, -3), (.1, 0, .2)).box((-.5, -7, -.5), (1, 7, 1), mat('2c4e18 3f6a24')).box((-2.5, -10, -2.5), (5, 4, 5), mat('8a1a10 c02a1a ea4a34 ff8a70'), decor=dict(top=['', '', '..k']))
    for s in (-1, 1):
        a = chest.part(side('arm', s), (18 * s, -14, 0), (-.1, 0, -.1 * s)).box((0 if s > 0 else -13, -6, -7), (13, 16, 14), iron, share='arm', mirror=s > 0, decor=dict(front=vines(13, 16, 1)))
        a.box((3 if s > 0 else -10, -7.5, -5), (7, 3, 10), moss, share='tuft', mirror=s > 0)
        f = a.part(side('forearm', s), (6.5 * s, 9, 0), (-.22, 0, .05 * s)).box((-4, 0, -4), (8, 8, 8), dark, share='elbow', mirror=s > 0).box((-6, 6, -6), (12, 14, 12), iron, share='fore', mirror=s > 0, decor=dict(front=vines(12, 14, 6)))
        f.part(side('fist', s), (0, 20, 0)).box((-7, 0, -7), (14, 12, 14), iron, share='fist', mirror=s > 0, decor=dict(front=['', '', '', '', '', '', 'DDDDDDDDDDDDDD', '...D...D..D...', '...D...D..D...', '...D...D..D...', '...D...D..D...', '...D...D..D...'], bottom=['...D...D..D...'] * 14))
        f.part(side('vine', s), (0, 6, 6.2)).box((-5, 0, 0), (10, 15, 1), vine, share='hang', mirror=s > 0)
    return m

# ------------------------------------------------------------------ evoker
def evoker():
    m = Model('evoker', dict(k='141416', b='2a2c30', o='f0c23a', O='a87a14', g='a8ff5a*', G='4a9a1a', n='7a8284', N='5a6264', w='ffffff*', M='3a2a30', e='3cff8c*', E='0f8a48', p='d8b0ff*', P='8a4ae0*', t='e8dcc0', y='ffe27a*', Y='c98a1a', r='8a2a24'))
    skin = mat('5e6668 788082 929a9b a8b0b0 bcc4c3 d0d8d6', spots='788082 6a7274', contrast=.45)
    robe = mat('0a0a0c 131316 1d1c20 29272c 37343b 47434c', 'cloth')
    hem = mat('08080a 100f13 1a181d 252228', 'cloth', tear=7)
    lining = mat('2a0c10 46141a 641e26 822c34', 'cloth')
    gold = mat('7a5210 a87418 d49c28 f4c640 ffe88a', 'metal', edge=.2)
    bone = mat('a09a90 beb8ac d8d3c8 eeeae0', contrast=.4)
    trim = lambda w, h: {f: [''] * (h - 3) + [('oO' * w)[:w], ('Oo' * w)[:w]] for f in ('front', 'back', 'left', 'right')}
    sk = m.root.part('skirt', (0, -23, 0)).box((-7, -1, -5), (14, 12, 10), robe, decor=dict(front=['', 'oooooooooooooo', '.....OooO.....', '......OO......'] + ['......oO......'] * 8))
    sk.part('robe_mid', (0, 10, 0)).box((-9, 0, -7), (18, 7, 14), robe, decor=dict(front=['........oO........'] * 7)).part('hem', (0, 6, 0)).box((-11, 0, -9), (22, 8, 18), hem)
    t = m.root.part('torso', (0, -23, 0), (.1, 0, 0)).box((-7, -16, -5), (14, 17, 10), robe, decor=dict(front=['ooo........ooo', '.oOo......oOo.', '..oOo....oOo..', '...oOo..oOo...', '....oOooOo....', '.....oOOo.....'] + ['......oO......'] * 11))
    t.box((-9, -18, -4), (18, 6, 9), robe, inflate=.3, decor=trim(18, 6))
    t.part('collar', (0, -15, 3), (-.18, 0, 0)).box((-9, -10, -1), (18, 11, 3), lining, decor=dict(back=['O' * 18] + ['k' * 18] * 10, front=['o' * 18])).box((-9, -10, -7), (2, 11, 6), lining, decor=dict(right=['oooooo'] + ['kkkkkk'] * 10)).box((7, -10, -7), (2, 11, 6), lining, decor=dict(left=['oooooo'] + ['kkkkkk'] * 10))
    t.part('cape', (0, -14, 5.5), (.14, 0, 0)).box((-10, 0, 0), (20, 30, 1), mat('0a0a0c 131316 1d1c20 29272c', 'cloth', tear=9), decor=dict(front=['r' * 20] * 22))
    head = t.part('head', (0, -16, -1), (-.08, 0, 0)).box((-5, -13, -6), (10, 14, 10), skin, decor=dict(front=['', '....pp....', '...pPPp...', '....pp....', 'bb......bb', '.bbb..bbb.', '.kggk.kggk'.replace('.kggk.kggk', '.kgk..kgk.'), '.kgk..kgk.', '.nnn..nnn.', '', '', '..MMMMMM..', '', '...n..n...']))
    head.part('nose', (0, -6, -6), (-.14, 0, 0)).box((-1.5, -1, -4), (3, 8, 4), skin, decor=dict(front=['', '', '', '', '', 'nnn', 'nNn']))
    head.part('circlet', (0, -9, -1)).box((-5.5, -2, -5.5), (11, 3, 11), gold, decor=dict(front=['....OeO....', 'ooooeEeoooo', '....OeO....'], top=['_' * 11] * 11, bottom=['_' * 11] * 11))
    for s in (-1, 1):
        a = t.part(side('arm', s), (8 * s, -14, 0), (-.35, 0, -.35 * s)).box((-3, -2, -3), (6, 13, 6), robe, share='arm', mirror=s > 0)
        f = a.part(side('sleeve', s), (0, 9, 0), (-.8, 0, .25 * s)).box((-2, 0, -2), (4, 13, 4), skin, share='fore', mirror=s > 0).box((-4.5, -1, -4.5), (9, 10, 9), robe, share='sleeve', mirror=s > 0, decor=trim(9, 10) | dict(bottom=['r' * 9] * 9))
        h = f.part(side('hand', s), (0, 12, 0), (.2, 0, 0)).box((-2.5, 0, -2.5), (5, 4, 5), skin, share='hand', mirror=s > 0)
        for i in range(3): h.part(f'finger{i}_{"r" if s < 0 else "l"}', ((i - 1) * 1.8, 3.5, -1), (-.2, 0, (i - 1) * -.2)).box((-.5, 0, -.5), (1, 6, 1), skin, share='finger')
        h.part(side('spell', s), (0, 6, -2)).box((-2, -2, -2), (4, 4, 4), mat('6a2ac0 8a4ae0 b47aff e4ccff', 'slime', glow=True, contrast=.8), share='spell')
    halo = t.part('halo', (0, -18, 10))
    for i in range(6):
        q = halo.part(f'fang{i}', (0, 0, 0), (0, 0, i * math.pi / 3)).part(f'tooth{i}', (0, -17, 0)).box((-2, -2, -1.5), (4, 5, 3), bone, share='gum').box((-1, -7, -1), (2, 6, 2), bone, share='tip')
    to = m.root.part('totem', (0, -58, 2)).box((-3, -9, -2), (6, 5, 4), gold, decor=dict(front=['', '.e..e.', '......', '..YY..'])).box((-2, -4, -1.5), (4, 5, 3), gold, decor=dict(front=['', '.ee.'])).box((-6, -3.5, -1), (12, 3, 2), gold).box((-1.5, 1, -1), (3, 2, 2), gold)
    return m

# ------------------------------------------------------------------ missiles of the village
def emerald():
    m = Model('emerald'); m.root.pivot = (0, 0, 0)
    g = mat('0f7a38 17a84c 2ce070 8affb0 e0ffe8', 'metal', contrast=.8, edge=.2)
    m.root.box((-1.5, -2.5, -2.5), (3, 5, 5), g).box((-1, -1.5, -5), (2, 3, 10), g)
    return m

def anvil():
    m = Model('anvil'); m.root.pivot = (0, 0, 0)
    i = mat('26282c 36393f 484c54 5c616a 747a84', 'metal')
    m.root.box((-4, -6, -7), (8, 5, 14), i).box((-2, -1, -4), (4, 4, 8), i).box((-5, 3, -5), (10, 3, 10), i)
    return m

def iron_fist():
    m = Model('iron_fist', dict(D='6a645c', h='ff7a4a*', H='ffe0b0*')); m.root.pivot = (0, 0, 0)
    iron, dark = mat('847e76 a29c92 bcb6ac d2ccc2 e4dfd6 f4f1ea', 'metal', contrast=.5, edge=.18), mat('3a3632 4e4944 635d56 7a736a 90887e', 'metal', contrast=.6)
    m.root.box((-7, -7, -7), (14, 14, 12), iron, decor=dict(front=['DDDDDDDDDDDDDD' if j in (0, 13) else '...D...D..D...' for j in range(14)])).box((-5, -5, 5), (10, 10, 4), dark).box((-3, -3, 9), (6, 6, 2), dark, decor=dict(back=['hhhhhh', 'hHHHHh', 'hHHHHh', 'hHHHHh', 'hHHHHh', 'hhhhhh']))
    return m

# ------------------------------------------------------------------ vindicator
def illager_skin(): return mat('5e6668 788082 929a9b a8b0b0 bcc4c3 d0d8d6', spots='788082 6a7274', contrast=.45)

def vindicator():
    m = Model('vindicator', dict(k='141416', b='2a2c30', r='ff3a22*', R='ffb0a0*', n='7a8284', N='5a6264', M='3a2a30', w='e8e8e4', s='a03a34', S='6a1e1c', d='2a1a0c', D='1c1108', h='8a8f98', H='c4c9d0', o='c8a24a'))
    skin = illager_skin()
    shirt = mat('3e484a 505c5f 647073 788588 8c999b', 'cloth')
    vest = mat('16191b 22272a 2f363a 3e474b 4e585d', 'cloth')
    trousers = mat('14161c 1e222b 2a303c 38404e', 'cloth')
    boot = mat('0c0b0a 171513 24211e 34302b')
    belt = mat('2a180c 40260f 5a3818 744c24', contrast=.4)
    oak = mat('24160a 38220f 4c3118 634222 7c5630', 'fur', contrast=.5)
    iron = mat('34383e 4a5058 666d76 868e98 a8b0ba', 'metal')
    edge = mat('9aa2ac c0c7cf e2e7ec ffffff', 'metal', edge=.2)
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (5.5 * s, -17, 1), (-.2, 0, -.07 * s)).box((-4, -1, -4), (8, 10, 8), trousers, share='thigh', mirror=s > 0)
        k = l.part(side('shin', s), (0, 8, 0), (.3, 0, 0)).box((-3.5, 0, -3.5), (7, 9, 7), trousers, share='shin', mirror=s > 0)
        k.box((-4, 4, -5), (8, 5, 9), boot, share='boot', mirror=s > 0)
    belly = m.root.part('belly', (0, -18, 1), (.18, 0, 0)).box((-8, -9, -5), (16, 12, 10), vest).box((-8.5, 0, -5.5), (17, 3, 11), belt, decor=dict(front=['......ooooo......', '......o...o......', '......ooooo......']))
    chest = belly.part('chest', (0, -8, 0), (.26, 0, 0)).box((-14, -15, -7), (28, 16, 14), shirt, decor=dict(front=['.' * 9 + 'nnnnnnnnnn' + '.' * 9] * 3 + ['.' * 10 + 'nnnnnnnn' + '.' * 10] * 3))
    chest.box((-14.5, -15.5, -7.5), (9, 17, 15), vest, share='vest').box((5.5, -15.5, -7.5), (9, 17, 15), vest, share='vest', mirror=True)
    chest.box((-12, -4, -8), (24, 3, 16), belt)
    # three hatchets on the back
    for i in range(3):
        q = chest.part(f'spare{i}', ((i - 1) * 7, -9, 7.5), (-.1, 0, (i - 1) * -.35)).box((-.5, -7, 0), (1, 17, 1), oak, share='shaft').box((-3, -8, -.5), (6, 5, 2), iron, share='sparehead')
    head = chest.part('head', (0, -14, -6), (-.44, 0, 0)).box((-5, -12, -8), (10, 14, 10), skin, decor=dict(front=['', '.....s....', '.....Ss...', 'bb....s.bb', '.bbb..bbb.', '..bbbbbb..', '.krrk.krrk'.replace('.krrk.krrk', '.krk..krk.'), '.kRk..kRk.', '.nnn..nnn.', '', '', '.kwwkwwkk.', '.kkkkkkkk.', '...n..n...']))
    head.part('nose', (0, -4, -8), (-.12, 0, 0)).box((-1.5, -1, -4), (3, 8, 4), skin, decor=dict(front=['', '', '', '', '', 'nnn', 'nNn']))
    head.part('jaw', (0, 1, -1), (.08, 0, 0)).box((-4.5, 0, -6.5), (9, 3, 8), skin, decor=dict(front=['kwkwwkwwk'], top=['M' * 9] * 7))
    # the door it came through, and never took off
    door = chest.part('door', (0, -14, -11), (-.2, 0, .06))
    pan = lambda w, h: draw(w, h, ('d', lambda x, y: x in (0, w - 1) or y in (0, h - 1)), ('D', lambda x, y: 2 <= x <= w - 3 and 2 <= y <= h - 3 and (x in (2, w - 3) or y in (2, h - 3))))
    door.box((-11, -15, -1), (5, 34, 3), oak, share='stile', decor=dict(front=['ddddd'] + ['hhhh.'] * 2 + ['d...d'] * 22 + ['hhhh.'] * 2 + ['d...d'] * 6 + ['ddddd'])).box((6, -15, -1), (5, 34, 3), oak, decor=dict(front=['ddddd'] + ['d...d'] * 17 + ['d.HHd', 'd.hhd'] + ['d...d'] * 13 + ['ddddd']))
    door.box((-6, 6, -1), (12, 13, 3), oak, decor=dict(front=pan(12, 13))).box((-6, -15, -1), (12, 3, 3), oak, decor=dict(front=['d' * 12]))
    for x, y, w, h in ((-6, -12, 2, 4), (-3, -12, 1, 2), (3, -12, 3, 3), (-6, 1, 2, 5), (-4, 3, 2, 3), (4, 2, 2, 4), (2, 4, 2, 2), (-6, -7, 1, 5), (5, -6, 1, 4)): door.box((x, y, -.5), (w, h, 2), oak)
    for s in (-1, 1):
        a = chest.part(side('arm', s), (14 * s, -11, 0), (-.2, 0, -.18 * s)).box((-1 if s > 0 else -9, -4, -5), (10, 14, 10), shirt, share='arm', mirror=s > 0, decor=dict(front=[''] * 11 + ['n.nn..n.nn', 'nnnn.nnnnn', 'nnnnnnnnnn'], back=[''] * 12 + ['nn.nnn.n.n', 'nnnnnnnnnn']))
        f = a.part(side('forearm', s), (4 * s, 9, 0), (-.55, 0, 0)).box((-4, 0, -4), (8, 13, 8), skin, share='fore', mirror=s > 0).box((-4.5, 7, -4.5), (9, 4, 9), belt, share='wrap', mirror=s > 0)
        f.part(side('fist', s), (0, 12, 0)).box((-4.5, 0, -4.5), (9, 7, 9), skin, share='fist', mirror=s > 0)
    axe = f_r(m, 'fist_r').part('axe', (0, 4, 0), (.12, 0, 0)).box((-1.5, -1.5, -30), (3, 3, 46), oak).box((-2, -2, 14), (4, 4, 3), iron).box((-2, -2, -6), (4, 4, 5), belt)
    axe.box((-2.5, -4, -29), (5, 8, 8), iron)
    for s in (-1, 1): # one blade up, one down
        o = lambda a, b: (min(a * s, b * s))
        axe.box((-1.5, o(3, 8), -28), (3, 5, 6), iron, share='cheek', mirror=s > 0).box((-1, o(7, 12), -30), (2, 5, 10), iron, share='blade', mirror=s > 0).box((-1, o(11, 15), -33), (2, 4, 16), iron, share='flare', mirror=s > 0).box((-.5, o(14, 17), -35), (1, 3, 20), edge, share='edge', mirror=s > 0)
    axe.box((-1, -1, -34), (2, 2, 5), edge)
    ha = f_r(m, 'fist_l').part('hatchet', (0, 4, 0), (.2, 0, 0)).box((-1, -1, -14), (2, 2, 20), oak).box((-1.5, -2, -15), (3, 4, 5), iron).box((-1, 2, -16), (2, 4, 7), iron).box((-.5, 6, -17), (1, 2, 9), edge)
    return m

# ------------------------------------------------------------------ pillager
def pillager():
    m = Model('pillager', dict(k='141416', b='2a2c30', g='3cff8c*', G='1a8a4a*', n='7a8284', N='5a6264', M='3a2a30', w='e8e8e4', o='f0c23a', O='a87a14', c='b8c0bf', C='7d8786', e='2aa6a0', E='176b68', L='7ad8ff*', r='c23a2a', R='ff8a5a*', t='e8e4da', h='8a8f98', H='c4c9d0', y='e6b450'))
    skin = illager_skin()
    coat = mat('16201f 22302e 2f413e 3d5450 4f6964', 'cloth')
    tail = mat('16201f 22302e 2f413e 3d5450', 'cloth', tear=6)
    shirt = mat('2a201a 3e3026 544234 6a5544', 'cloth')
    trousers = mat('1a1714 28231f 38312b 494138', 'cloth')
    boot = mat('100d0a 1d1813 2c241d 3d332a')
    belt = mat('2e1b0d 472b13 63401e 7e562c', contrast=.4)
    wood = mat('3a2412 50341c 6a4828 846038 9a744a', 'fur', contrast=.5)
    iron = mat('2c3036 40464e 5a616a 78808a 98a0aa', 'metal')
    brass = mat('7a5210 a87418 d49c28 f4c640 ffe88a', 'metal', edge=.2)
    cord = mat('b8ae96 d6ceb8 f0ead8', contrast=.3)
    flag = mat('b4b0a6 cac6bc dedad0 efece4', 'cloth', contrast=.35)
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (4.5 * s, -20, 1), (-.14, 0, -.05 * s)).box((-3.5, -1, -3.5), (7, 11, 7), trousers, share='thigh', mirror=s > 0)
        k = l.part(side('shin', s), (0, 9, 0), (.22, 0, 0)).box((-3, 0, -3), (6, 11, 6), boot, share='shin', mirror=s > 0).box((-3.5, 8, -5), (7, 3, 9), boot, share='boot', mirror=s > 0).box((-3.5, 1, -3.5), (7, 3, 7), belt, share='cuff', mirror=s > 0)
    belly = m.root.part('belly', (0, -21, 1), (.1, 0, 0)).box((-7, -10, -5), (14, 13, 10), coat, decor=dict(front=['....tttttt....'] * 10)).box((-7.5, -1, -5.5), (15, 3, 11), belt, decor=dict(front=['.....ooooo.....', '.....o...o.....', '.....ooooo.....']))
    belly.part('coat', (0, 1, 3), (.12, 0, 0)).box((-8, 0, 0), (16, 17, 3), tail)
    qv = belly.part('quiver', (8, 0, 1), (.35, 0, -.2)).box((-2, -3, -3), (6, 12, 6), belt, decor=dict(front=['', 'oooooo'], left=['', 'oooooo']))
    for i, (x, z) in enumerate(((-1, -2), (1, 0), (2, -2), (-1, 1))): qv.box((x, -7, z), (1, 4, 1), cord, share='fletch')
    chest = belly.part('chest', (0, -9, 0), (.18, 0, 0)).box((-11, -14, -6), (22, 15, 12), coat, decor=dict(front=['.......tttttttt.......'] * 3 + ['........tttttt........'] * 12))
    chest.box((-11.5, -12, -6.5), (23, 3, 13), belt, decor=dict(front=['.oRo...oRo...oRo...oRo.', '.rrr...rrr...rrr...rrr.', '.rrr...rrr...rrr...rrr.']))
    chest.box((-7, -16, -5), (14, 3, 11), shirt)
    head = chest.part('head', (0, -14, -3), (-.24, 0, 0)).box((-5, -13, -6), (10, 14, 10), skin, decor=dict(front=['', '', '', '', 'bbb....bbb', '..bb..bb..', '.kgk..kgk.', '.kGk..kGk.', '.nnn..nnn.', '', '', '..MMMMMM..', '', '...n..n...']))
    head.part('nose', (0, -5, -6), (-.12, 0, 0)).box((-1.5, -1, -4), (3, 8, 4), skin, decor=dict(front=['', '', '', '', '', 'nnn', 'nNn']))
    head.part('jaw', (0, 1, 0), (.02, 0, 0)).box((-4, 0, -5), (8, 2, 8), skin, decor=dict(front=['MMMMMMMM'], top=['M' * 8] * 7))
    head.box((-5.5, -13.5, -6.5), (11, 5, 11), belt, decor=dict(front=['', '.ooo...ooo.', '.oLo...oLo.', '.ooo...ooo.'])).box((-6, -15, -4), (12, 2, 9), shirt)
    scope = head.part('scope', (2.5, -6.5, -6)).box((-1.5, -1.5, -4), (3, 3, 4), brass, decor=dict(front=['ooo', 'oLo', 'ooo']))
    # the banner, with the face on it
    pole = chest.part('banner', (0, -4, 7), (-.1, 0, 0)).box((-1, -38, -1), (2, 46, 2), wood).box((-12, -37, -1.5), (24, 2, 3), wood).box((-1.5, -41, -1.5), (3, 3, 3), brass)
    face = draw(22, 30, ('C', lambda x, y: x in (0, 21) or y in (0,)), ('c', lambda x, y: 4 <= x <= 17 and 5 <= y <= 24), ('C', lambda x, y: 4 <= x <= 17 and y in (5, 24) or x in (4, 17) and 5 <= y <= 24), ('k', lambda x, y: y in (10, 11) and (6 <= x <= 9 or 12 <= x <= 15)),
                ('e', lambda x, y: y in (12, 13) and (7 <= x <= 9 or 12 <= x <= 14)), ('E', lambda x, y: y == 13 and x in (8, 13)), ('C', lambda x, y: 9 <= x <= 12 and 13 <= y <= 19), ('N', lambda x, y: 10 <= x <= 11 and 14 <= y <= 20), ('k', lambda x, y: y in (21, 22) and 7 <= x <= 14), ('C', lambda x, y: y > 26 and (x + y) % 5 == 0))
    pole.part('cloth', (0, -35, 1.6), (.06, 0, 0)).box((-11, 0, 0), (22, 30, 1), mat('b4b0a6 cac6bc dedad0 efece4', 'cloth', contrast=.35, tear=3), decor=dict(front=face, back=face))
    for s in (-1, 1):
        a = chest.part(side('arm', s), (11 * s, -10, 0), (-.5 if s < 0 else -.75, 0, (-.12 if s < 0 else .28) * s)).box((-1 if s > 0 else -7, -4, -4), (8, 13, 8), coat, share='arm', mirror=s > 0).box((-1.5 if s > 0 else -7.5, -5, -4.5), (9, 4, 9), belt, share='pad', mirror=s > 0)
        f = a.part(side('forearm', s), (3 * s, 8, 0), (-.75, 0, 0)).box((-3, 0, -3), (6, 13, 6), coat, share='fore', mirror=s > 0).box((-3.5, 8, -3.5), (7, 4, 7), belt, share='glove', mirror=s > 0)
        f.part(side('fist', s), (0, 12, 0)).box((-3.5, 0, -3.5), (7, 6, 7), skin, share='fist', mirror=s > 0)
    bow = f_r(m, 'fist_r').part('bow', (0, 4, 0), (.75, 0, 0)).box((-2, -3, -30), (4, 5, 44), wood).box((-2.5, -3.5, -30), (5, 6, 5), iron).box((-2.5, -3.5, -4), (5, 6, 6), iron).box((-1.5, 2, 5), (3, 6, 3), wood).box((-2.5, -4, 12), (5, 8, 4), wood)
    bow.part('crank', (3, 0, 2)).box((0, -1, -1), (2, 2, 2), iron).box((1.5, -1, -1), (1, 8, 2), iron).box((1.5, 6, -1), (4, 2, 2), wood)
    bow.part('sight', (0, -4, -6)).box((-1, -4, -1), (2, 5, 2), brass).box((-1.5, -6, -4), (3, 3, 8), brass, decor=dict(front=['ooo', 'oLo', 'ooo']))
    bow.part('bolt', (0, -4, -10)).box((-1, -1, -26), (2, 2, 32), cord).box((-2, -2, -30), (4, 4, 5), iron).box((-1, -1, -34), (2, 2, 4), iron)
    for s in (-1, 1): # swept back; the string runs from the tip to the nut
        q = bow.part(side('limb', s), (2 * s, -1, -27), (0, -.32 * s, 0)).box((0 if s > 0 else -15, -2, -1.5), (15, 4, 3), iron, share='limb', mirror=s > 0)
        t = q.part(side('tip', s), (14 * s, 0, 0), (0, -.45 * s, 0)).box((0 if s > 0 else -9, -1.5, -1), (9, 3, 2), iron, share='tip', mirror=s > 0)
        t.part(side('string', s), (8 * s, 0, 0), (0, (.77 - .72) * s, 0)).box((-23 if s > 0 else 0, -.5, 0), (23, 1, 1), cord, share='string', mirror=s > 0)
    return m

# ------------------------------------------------------------------ ravager
def ravager():
    m = Model('ravager', dict(k='120e0c', r='ff5a2a*', y='ffd24a*', w='efe6d6', W='c8bca6', n='6a4a44', N='3e2824', M='5a1c20', o='f0c23a', O='a87a14', c='b8c0bf', C='7d8786', h='8a8f98', H='c4c9d0', e='2aa6a0', s='8a2a24'))
    hide = mat('2e2a28 443e3b 5b534f 736a65 8b827c', 'fur', contrast=.55)
    mane = mat('14110f 221d1a 332c28 463d38', 'fur', contrast=.7, tear=5)
    pale = mat('6a5e56 85786e a09287 b8ab9f', 'fur', contrast=.4)
    horn = mat('3a3026 6a5a46 a08c6c d0be98 f0e6cc', 'chitin', contrast=.5)
    claw = mat('100c0a 201a16 342b25 4c4038', contrast=.4)
    iron = mat('2c3036 40464e 5a616a 78808a 98a0aa', 'metal')
    leather = mat('2e1b0d 472b13 63401e 7e562c', contrast=.4)
    wood = mat('24160a 38220f 4c3118 634222 7c5630', 'fur', contrast=.5)
    red = mat('3a0c0c 5a1614 7a221e 9a322a', 'cloth')
    brass = mat('7a5210 a87418 d49c28 f4c640 ffe88a', 'metal', edge=.2)
    b = m.root.part('trunk', (0, -30, 0))
    c = b.part('belly', (0, 0, 0)).box((-12, -12, 0), (24, 22, 24), hide).box((-10, 9, 2), (20, 3, 20), pale)
    f = c.part('chest', (0, 0, 0)).box((-15, -17, -18), (30, 29, 20), hide).box((-11, -22, -15), (22, 7, 17), mane).box((-12, 10, -16), (24, 4, 16), pale)
    f.box((-15.5, -17.5, -8), (31, 30, 4), leather, decor=dict(front=['o' if x in (0, 30) else 'C' for x in range(0)]))
    # saddle with a parapet for whoever rides along
    sd = c.part('saddle', (0, -12, 11)).box((-13, -2, -11), (26, 3, 22), red, decor={f_: ['o' * 26, '', 'o' * 26] for f_ in ('front', 'back')} | {f_: ['o' * 22, '', 'o' * 22] for f_ in ('left', 'right')}).box((-9, -5, -8), (18, 3, 17), leather)
    sd.box((-10, -11, 8), (20, 7, 3), wood, decor=dict(back=['.' * 20, '..kk..........kk....'[:20]])).box((-12, -8, -9), (3, 4, 20), wood, share='rail').box((9, -8, -9), (3, 4, 20), wood, share='rail', mirror=True)
    for s in (-1, 1): sd.box((9.5 * s - 1, -26, 9), (2, 24, 2), wood, share='mast')
    for s in (-1, 1):
        sd.part(side('flag', s), (9.5 * s, -25, 11)).box((-5, 0, 0), (10, 15, 1), mat('b4b0a6 cac6bc dedad0 efece4', 'cloth', contrast=.35, tear=4), share='flag', decor=dict(back=['CCCCCCCCCC', 'C........C', 'C.cccccc.C', 'C.ckkkkc.C', 'C.cecc.c.C'.replace('.c.C', 'ec.C')[:10], 'C.ccNNcc.C', 'C.ccNNcc.C', 'C.ckkkkc.C', 'C........C'], front=['CCCCCCCCCC', 'C........C', 'C.cccccc.C', 'C.ckkkkc.C', 'C.cecccecC'[:10], 'C.ccNNcc.C', 'C.ccNNcc.C', 'C.ckkkkc.C', 'C........C']))
        c.box((12 * s - (0 if s > 0 else 3), -10, 3), (3, 18, 16), red, share='skirt', mirror=s > 0, decor=dict(left=['o' * 16] + [''] * 15 + ['o' * 16], right=['o' * 16] + [''] * 15 + ['o' * 16]))
    n = f.part('neck', (0, -5, -16), (.1, 0, 0)).box((-10, -10, -10), (20, 21, 13), mane).box((-10.5, -10.5, -6), (21, 22, 4), iron, decor=dict(front=['.' * 21] * 9 + ['..h....h......h....h.'[:21]]))
    n.part('ring', (0, 11, -4), (.1, 0, 0)).box((-2, 0, -1), (4, 5, 2), iron)
    h = n.part('head', (0, -3, -9), (.06, 0, 0)).box((-9, -11, -14), (18, 16, 16), hide, decor=dict(front=['..................', '..................', '..kkkk......kkkk..', '...kkkk....kkkk...', '...krykk..kkyrk...', '....krrk..krrk....', '.....kk....kk.....', '......nnnnnn......', '......nnnnnn......']))
    h.box((-9.5, -12, -12), (19, 6, 10), iron, decor=dict(front=['...................', '..h....h...h....h..', '...................', '', 'hhhhhhhhhhhhhhhhhhh']))
    h.part('nose', (0, -3, -14), (-.06, 0, 0)).box((-3, -2, -7), (6, 11, 8), hide, decor=dict(front=['', '', '', '', '', '', '', 'nNNnNN'.replace('nNNnNN', 'NNnnNN'), 'NkNNkN', 'nNNNNn']))
    j = h.part('jaw', (0, 4, -2), (.1, 0, 0)).box((-8, 0, -13), (16, 6, 15), hide, decor=dict(top=['MMMMMMMMMMMMMMMM'] * 14, front=['kkkkkkkkkkkkkkkk']))
    for x in (-7, -4, 2, 5): j.box((x, -2, -12.5), (2, 3, 2), horn, share='tooth')
    for s in (-1, 1):
        j.box((8 * s - (1 if s > 0 else 2), -6, -13), (3, 8, 3), horn, share='tusk', mirror=s > 0)
        h.part(side('ear', s), (9 * s, -7, 0), (0, -.35 * s, .5 * s)).box(((0 if s > 0 else -7), -1.5, -1), (7, 4, 2), hide, share='ear', mirror=s > 0)
        q = h.part(side('horn', s), (8 * s, -9, -7), (0, .35 * s, -.1 * s))
        for i, (w, l) in enumerate(((8, 9), (7, 10), (5, 9), (3, 8))):
            q.box(((-1 if s > 0 else 1 - l), -w / 2, -w / 2), (l, w, w), horn, share=f'horn{i}', mirror=s > 0)
            if i == 1: q.box((((2 if s > 0 else -5)), -w / 2 - .5, -w / 2 - .5), (3, w + 1, w + 1), brass, share='hornring', mirror=s > 0)
            if i < 3: q = q.part(side(f'horn{i + 1}', s), ((l - 2) * s, 0, 0), (0, .5 * s, -.3 * s))
        for k, z in (('fore', -9), ('hind', 17)):
            l = b.part(side(k, s), (10 * s, 5, z)).box((-6, -6, -6), (12, 17, 12), hide, share='thigh', mirror=s > 0)
            g = l.part(side(k + 'shin', s), (0, 10, 0)).box((-4.5, 0, -4.5), (9, 12, 9), hide, share='shin', mirror=s > 0).box((-5.5, 10, -7), (11, 5, 12), hide, share='paw', mirror=s > 0)
            if k == 'fore': g.box((-5, 1, -5.5), (10, 7, 10), iron, share='greave', mirror=s > 0, decor=dict(front=['h........h', '', '', '', '', '', 'h........h']))
            for i in range(3): g.box((i * 3.5 - 4.5, 12, -9), (2, 3, 3), claw, share='claw')
    b.part('tail1', (0, -9, 23), (-1.05, 0, 0)).box((-2, -2, 0), (4, 4, 13), hide).part('tail2', (0, 0, 12), (-.1, 0, 0)).box((-3, -3, 0), (6, 6, 9), mane)
    return m

# ------------------------------------------------------------------ missiles of the raiders
def hatchet():
    m = Model('hatchet'); m.root.pivot = (0, 0, 0)
    oak, iron, edge = mat('24160a 38220f 4c3118 634222', 'fur'), mat('34383e 4a5058 666d76 868e98 a8b0ba', 'metal'), mat('9aa2ac c0c7cf e2e7ec ffffff', 'metal', edge=.2)
    m.root.box((-1, -1, -8), (2, 2, 18), oak).box((-1.5, -3, -9), (3, 5, 5), iron).box((-1, -7, -10), (2, 4, 7), iron).box((-.5, -9, -11), (1, 2, 9), edge)
    return m

def ballista_bolt():
    m = Model('ballista_bolt'); m.root.pivot = (0, 0, 0)
    wood, iron, cord = mat('b8ae96 d6ceb8 f0ead8', contrast=.3), mat('2c3036 40464e 5a616a 78808a 98a0aa', 'metal'), mat('6a1612 8a241e aa342c', strips=False)
    m.root.box((-1, -1, -12), (2, 2, 26), wood).box((-2, -2, -16), (4, 4, 5), iron).box((-1, -1, -20), (2, 2, 4), iron).box((-3, -.5, 9), (6, 1, 5), cord).box((-.5, -3, 9), (1, 6, 5), cord)
    return m

def quarrel():
    m = Model('quarrel'); m.root.pivot = (0, 0, 0)
    m.root.box((-.5, -.5, -5), (1, 1, 11), mat('b8ae96 d6ceb8 f0ead8', contrast=.3)).box((-1, -1, -8), (2, 2, 3), mat('40464e 5a616a 78808a 98a0aa', 'metal')).box((-1.5, -.5, 3), (3, 1, 3), mat('6a1612 8a241e aa342c')).box((-.5, -1.5, 3), (1, 3, 3), mat('6a1612 8a241e aa342c'))
    return m

def rocket():
    m = Model('rocket', dict(o='f0c23a', R='ffb070*', r='ff5a2a*')); m.root.pivot = (0, 0, 0)
    red, white, wood = mat('6a1612 8a241e aa342c c84a3e', 'cloth'), mat('c8c4ba dedad0 efece4'), mat('50341c 6a4828 846038')
    m.root.box((-2.5, -2.5, -5), (5, 5, 11), red, decor={f_: ['ooooo'] for f_ in ('front',)} | dict(back=['.....', '.rRr.', '.RRR.', '.rRr.'])).box((-2, -2, -7), (4, 4, 2), white).box((-1, -1, -9), (2, 2, 2), white).box((2.5, -.5, -2), (1, 1, 18), wood)
    return m

def boulder():
    m = Model('boulder'); m.root.pivot = (0, 0, 0)
    dirt, rock, grass = mat('3a2818 523a24 6a4d32 836342', 'fur', contrast=.7), mat('4a4a4a 5e5e5e 747474 8a8a8a', contrast=.7), mat('3f5a26 527332 688d42 7fa556', 'fur')
    m.root.box((-7, -6, -7), (14, 12, 14), dirt).box((-6, -8, -6), (12, 3, 12), grass).box((-9, -3, -5), (4, 8, 9), rock).box((4, -4, -8), (6, 8, 7), rock).box((-4, 4, -4), (9, 5, 9), rock)
    return m

# ------------------------------------------------------------------ projectiles
def wave():
    m = Model('wave', dict(w='ffffff'))
    sea = mat('0f4a86 1a69ac 2a8ccc 4db2e4 8fdcf6 e6fbff', 'slime', alpha=190, contrast=.7)
    foam = mat('9fdcf0 c4eefa e6fbff ffffff', alpha=225, contrast=.8)
    m.root.box((-20, -14, 0), (40, 14, 9), sea).box((-16, -22, -3), (32, 9, 9), sea).box((-13, -26, -8), (26, 5, 9), foam).box((-22, -3, 8), (44, 3, 8), foam)
    return m

def hex_bolt():
    m = Model('hex_bolt', dict(k='16041f', w='ffffff*', g='8bff57*'))
    p = mat('4a1070 7a22b0 b04cf0 d890ff f6dcff', 'slime', glow=True, contrast=.8)
    m.root.pivot = (0, 0, 0)
    m.root.box((-3, -3, -3), (6, 6, 6), p, decor=dict(front=['', '.kk.kk', '.kg.gk', '...k..', '.kwkwk']))
    m.root.part('tail', (0, 0, 3)).box((-2, -2, 0), (4, 4, 4), p).box((-1, -1, 4), (2, 2, 4), p)
    return m

def spine():
    m = Model('spine'); m.root.pivot = (0, 0, 0)
    thorn = mat('7a2a14 a8431c d2662a f08f42 ffbf74', contrast=.4)
    m.root.box((-1.5, -1.5, 2), (3, 3, 4), mat('1c3a36 28544c 387264 4f9480 6fb89c')).box((-1, -1, -6), (2, 2, 9), thorn).box((-.5, -.5, -10), (1, 1, 5), thorn)
    return m

def tear():
    m = Model('tear'); m.root.pivot = (0, 0, 0)
    drop = mat('5ab4d8 8ad8f0 c0f4ff ffffff', 'slime', contrast=.8)
    m.root.box((-2, -2, -4), (4, 4, 5), drop).box((-1, -1, 1), (2, 2, 3), drop).box((-.5, -.5, 4), (1, 1, 3), drop)
    return m

def ice_spike():
    m = Model('ice_spike')
    ice = mat('4a86b4 6cacd8 98d2f2 c8eefd f6feff', 'slime', alpha=235, contrast=.8, edge=.2)
    m.root.box((-3.5, -15, -3.5), (7, 15, 7), ice).box((-2.5, -22, -2.5), (5, 8, 5), ice).box((-1, -28, -1), (2, 7, 2), ice)
    for i, (x, z, rx, rz, h) in enumerate(((-3, -1, .1, -.45, 13), (3, 1, -.15, .5, 11), (0, 3, -.5, .1, 10), (1, -3, .5, -.05, 9))):
        m.root.part(f'shard{i}', (x, 0, z), (rx, 0, rz)).box((-1.5, -h, -1.5), (3, h, 3), ice).box((-.5, -h - 4, -.5), (1, 5, 1), ice, share='tip')
    return m

def scale():
    m = Model('scale'); m.root.pivot = (0, 0, 0)
    m.root.box((-3, -1, -4), (6, 2, 7), mat('4d4d4d 656565 7d7d7d 949494 ababab', 'metal', edge=.22, spots='5d7a3a')).box((-2, -.5, -7), (4, 1, 4), mat('777f86 969ea4 b6bdc1 d8dde0'))
    return m

def rift_orb():
    m = Model('rift_orb', dict(k='12051f', w='ffffff*')); m.root.pivot = (0, 0, 0)
    p = mat('5a12a8 8a2be2 c060ff f0b8ff', 'slime', glow=True, contrast=.9)
    m.root.box((-2.5, -2.5, -2.5), (5, 5, 5), p, decor=dict(front=draw(5, 5, ('k', oval(2.5, 2.5, 1.6, 1.6)))))
    m.root.part('ring', (0, 0, 0), (.6, .5, .3)).box((-4.5, -.5, -.5), (9, 1, 1), p).box((-.5, -4.5, -.5), (1, 9, 1), p)
    return m

def magma_bomb():
    m = Model('magma_bomb', dict(o='ff8a1e*')); m.root.pivot = (0, 0, 0)
    m.root.box((-3.5, -3.5, -3.5), (7, 7, 7), mat('2e1813 42241c 5a332a 734838', 'metal', contrast=.6), decor={f: draw(7, 7, ('o', lambda x, y: (x * 3 + y * 5) % 7 == 1)) for f in ('front', 'back', 'left', 'right', 'top', 'bottom')}).box((-2, -2, 3), (4, 4, 4), mat('c83c08 f0701a ffa632 ffe45a', glow=True))
    return m

def spikes(name, mats, alpha=255):
    m = Model(name); a, b = (mat(c, 'slime', alpha=alpha, contrast=.8, edge=.2) for c in mats)
    m.root.box((-3.5, -13, -3.5), (7, 13, 7), a).box((-2.5, -21, -2.5), (5, 9, 5), b).box((-1, -28, -1), (2, 8, 2), b)
    for i, (x, z, rx, rz, h) in enumerate(((-3, -1, .15, -.55, 12), (3, 1, -.2, .6, 10), (0, 3, -.6, .1, 9), (1, -3, .6, -.05, 11))): m.root.part(f'shard{i}', (x, 0, z), (rx, 0, rz)).box((-1.5, -h, -1.5), (3, h, 3), a).box((-.5, -h - 4, -.5), (1, 5, 1), b, share='tip')
    return m

def magma_spike(): return spikes('magma_spike', ('2e1813 5a2a18 c83c08 f0701a ffa632', 'e85a10 ff9a2a ffd24a fff2a0'))
def rift_spike(): return spikes('rift_spike', ('1a0a2a 3a1a5a 6a2fa0 a050e0 d8a0ff', '7a30c0 b060f0 e0a8ff ffffff'), 230)

def egg():
    m = Model('egg', dict(r='ff5a2a*', y='ffd84a*')); m.root.pivot = (0, 0, 0)
    shell = mat('b8a88c d6c9ae ece2cc fbf6e8', contrast=.3)
    crack = lambda w, h: draw(w, h, ('r', lambda x, y: (x * 3 + y * 5) % 11 == 2), ('y', lambda x, y: (x * 3 + y * 5) % 22 == 13))
    m.root.box((-2.5, -3, -2.5), (5, 6, 5), shell, decor={f: crack(5, 6) for f in ('front', 'back', 'left', 'right')}).box((-1.5, -4.5, -1.5), (3, 2, 3), shell).box((-2, 2.5, -2), (4, 1, 4), shell)
    return m

def feather():
    m = Model('feather'); m.root.pivot = (0, 0, 0)
    m.root.box((-1.5, -.5, -5), (3, 1, 9), mat('a59c8e dfd8cb f1ede4 fffdf8', 'chitin')).box((-.5, -.5, -8), (1, 1, 14), mat('5a3530 8a4a3c c8b8a4'))
    return m

def wool_ball():
    m = Model('wool_ball', dict(b='7ad8ff*', y='ffe96a*')); m.root.pivot = (0, 0, 0)
    w = mat('aeacb4 cccad0 e4e3e8 f7f7fb', 'fur', contrast=.7)
    dots = lambda a, b: draw(a, b, ('b', lambda x, y: (x * 5 + y * 3) % 13 == 4), ('y', lambda x, y: (x * 5 + y * 3) % 17 == 9))
    m.root.box((-3.5, -3.5, -3.5), (7, 7, 7), w, decor={f: dots(7, 7) for f in ('front', 'back', 'left', 'right', 'top')}).box((-4.5, -2, -2), (9, 4, 4), w).box((-2, -4.5, -2), (4, 9, 4), w).box((-2, -2, -4.5), (4, 4, 9), w)
    return m

def stinger():
    m = Model('stinger', dict(g='8aff3a*')); m.root.pivot = (0, 0, 0)
    m.root.box((-1.5, -1.5, 1), (3, 3, 4), mat('120c08 20160e 32231a 463326', 'chitin'), decor=dict(back=['ggg', 'ggg', 'ggg'])).box((-1, -1, -5), (2, 2, 7), mat('38261c 6a4630 a87850 e8c090', 'metal', edge=.2)).box((-.5, -.5, -10), (1, 1, 6), mat('a87850 e8c090 fff0d8'))
    return m

def honey_glob():
    m = Model('honey_glob'); m.root.pivot = (0, 0, 0)
    h = mat('c86a08 e88e14 ffb42c ffd868', 'slime', contrast=.8)
    m.root.box((-3, -3, -3), (6, 6, 6), h).box((-4, -1.5, -2), (8, 4, 4), h).box((-1.5, -4, -1.5), (3, 8, 3), h).box((-1.5, -1.5, 2), (3, 3, 4), h)
    return m

def carrot():
    m = Model('carrot'); m.root.pivot = (0, 0, 0)
    r, l = mat('a84a0a d0660e f08424 ffa84a', 'chitin', contrast=.5), mat('1e4a10 2f6e1a 48922a 70b848', strips=True)
    m.root.box((-2, -2, 0), (4, 4, 5), r).box((-1.5, -1.5, -5), (3, 3, 6), r).box((-.5, -.5, -9), (1, 1, 5), r).box((-2, 0, 5), (4, 1, 4), l).box((0, -2, 5), (1, 4, 4), l)
    return m

def zombified_piglin():
    m = Model('zombified_piglin', dict(k='140a08', r='ff4a2a*', y='ffd84a*', w='fff4d8*', N='4a2020', n='7a3a3a', t='e8dcb8', x='8a2c28', X='5a1a18', o='ffe15a', O='c98a1a', b='3a332a', B='8a7f66', g='5f8a4a'))
    skin = mat('8a5248 a8685a c48272 d99a88 ecb4a0', spots='6f8a4e 4f6e3c 86a05a', contrast=.5)
    rot = mat('34502c 4a6c3a 62884a 7ea25e 98b878', spots='8a4a3c 5a2a24', contrast=.6)
    bone = mat('8a7f66 b0a486 d2c8aa ece4cc f8f4e4', contrast=.4)
    gore = mat('2a0c0c 4a1616 6e2420 8c362e', contrast=.6)
    gold = mat('6f460c 9a6414 c98f22 eebb38 ffe05c fff4a8', 'metal', contrast=.7, edge=.2, spots='6f8a4e 4f6e3c')
    cloth = mat('2a1a16 40281f 57382b 6d4a39', 'cloth', tear=5)
    hips = m.root.part('hips', (0, -19, 1)).box((-8, -4, -5), (16, 7, 10), cloth, decor={f: ['OoOoOooOoOoOoOoO', 'oOoOokkoOoOoOoOo'] for f in ('front', 'back')})
    hips.part('flap_f', (0, 2, -5)).box((-5, 0, -.5), (10, 11, 1), cloth)
    hips.part('flap_b', (0, 2, 5)).box((-6, 0, -.5), (12, 13, 1), cloth)
    l = m.root.part('leg_l', (4.5, -18, 1), (-.2, 0, -.08)).box((-4, -1, -4), (8, 10, 8), skin)
    l.part('shin_l', (0, 8, 0), (.35, 0, 0)).box((-3, 0, -3), (6, 9, 6), rot).box((-3.5, 8, -4.5), (7, 3, 8), mat('241c18 3a2e28 50423a'))
    r = m.root.part('leg_r', (-4.5, -18, 1), (-.2, 0, .08)).box((-1.5, -1, -1.5), (3, 10, 3), bone).box((-3.5, -1, -3), (6, 5, 6), skin)
    r.part('shin_r', (0, 8, 0), (.35, 0, 0)).box((-1.5, 0, -1.5), (3, 9, 3), bone).box((-2, -1, -2), (4, 3, 4), bone).box((-3, 8, -4.5), (6, 3, 7), bone, decor=dict(front=['', '.b.b..', '.b.b..']))
    belly = m.root.part('belly', (0, -22, 1), (.25, 0, 0)).box((0, -10, -5), (9, 11, 10), skin, decor=dict(front=['', '', '..x......', '..xx.....', '...x.....'])).box((-2, -10, 0), (4, 11, 4), bone, decor=dict(back=['', '.bb.', '', '.bb.', '', '.bb.', '', '.bb.'])).box((-6, -9, -3), (7, 9, 6), gore)
    chest = belly.part('chest', (0, -9, 0), (.3, 0, 0)).box((0, -15, -7), (14, 16, 14), skin, decor=dict(front=['', '', '.....x........', '....xx........', '...xx.........', 'XX.x..........', 'xXX...........', 'XX............', 'xXx...........', 'XX............', 'xX............', 'xXX...........']))
    chest.box((-3, -15, 2), (4, 16, 4), bone, decor=dict(back=['', '.bb.', '', '', '.bb.', '', '', '.bb.', '', '', '.bb.'])).box((-9, -13, -4), (9, 13, 8), gore)
    for i in range(4):
        w = 13 - i
        chest.box((-w, -14 + i * 4, -7), (w, 2, 1), bone).box((-w, -14 + i * 4, -7), (1, 2, 13), bone).box((-w, -14 + i * 4, 5), (w - 2, 2, 1), bone)
    chest.box((-1.5, -15.5, -7.5), (16, 5, 15), gold, inflate=.1, decor=dict(front=['.' * 16, '..o....kk....o..', '......kook......', '..o....kk....o..']))
    head = chest.part('head', (1, -13, -5), (-.5, 0, .06)).box((-7, -10, -9), (14, 13, 12), skin, decor=dict(front=['', '', '', '........NNNNN.', '........kkkkk.', '........kwyk..', '.........kk...', '', '', '..............', '..NkNkNkNkNk..'], left=['', '', '...xx.......', '....xx......']))
    head.box((-7, -10, -9), (7, 13, 12), bone, inflate=.35, decor=dict(front=['...b...', '....b..', '...b...', '.kkkk..', '.krrk..', '.kryk..', '.kkkk..', '..kk...', '.......', '.......', 'tktktk.'], right=['', '....b.......', '...b........', '....b.......', '', '......kkkk..', '......kkkk..', '.......kk...']))
    head.box((-4.5, -3, -13), (9, 7, 5), skin, decor=dict(front=['', '.........', '.NN...NN.', '.Nk...kN.', '.NN...NN.', '....x....'], right=['bB...', '.....'])).box((-5, -3.4, -13.3), (4, 5, 5), bone, decor=dict(front=['', '..kk', '.kkk', '..k.']))
    head.part('jaw', (0, 3, -1), (.16, 0, 0)).box((-6, 0, -8), (12, 4, 9), skin).box((-6, 0, -8), (5, 4, 9), bone, inflate=.3).box((-5, -2, -8), (2, 3, 2), bone, share='tooth').box((3, -4, -8), (2, 5, 2), bone, share='tusk')
    head.part('ear_l', (7, -7, -2), (0, 0, -.6)).box((-1, 0, -3), (2, 10, 6), skin)
    head.box((-7.5, -11, -6), (15, 3, 8), gold, decor={f: ['.__..___..__..'[:14] + '.', '..kk..r..kk....'] for f in ('front', 'back')} | dict(top=['_' * 15] * 8, bottom=['_' * 15] * 8))
    al = chest.part('arm_l', (13, -11, 0), (-.25, 0, -.25)).box((-1, -4, -5), (10, 14, 10), skin).box((-2, -6, -6), (12, 8, 12), gold, decor=dict(front=['', '..k......k..', '', '', '..k......k..']))
    fl = al.part('forearm_l', (4, 9, 0), (-.55, 0, 0)).box((-4, -1, -4), (8, 13, 8), rot).box((-4, 2, -4), (8, 5, 8), cloth, inflate=.4)
    sl = fl.part('fist_l', (0, 12, 0)).box((-4.5, 0, -4.5), (9, 6, 9), skin)
    sw = sl.part('sword', (0, 3, 0), (.35, 0, 0)).box((-1.5, -1.5, -8), (3, 3, 16), cloth).box((-2, -2, 8), (4, 4, 3), gold).box((-2, -7, -11), (4, 14, 3), gold)
    notch = ['................________', '...............________.', '........................', '...._...........__......', '........................', '.......__...............', '___.........____......__']
    sw.box((-1, -4, -35), (2, 8, 24), gold, decor=dict(right=[q[::-1].replace('.', '.') for q in notch], left=notch)).box((-1, -2, -40), (2, 5, 5), gold)
    ar = chest.part('arm_r', (-12, -12, 0), (-.2, 0, .3)).box((-2, -2, -2), (4, 16, 4), bone).box((-3.5, -4, -3.5), (7, 6, 7), bone).box((-4, -3, -4), (8, 4, 8), skin, decor={f: ['', '', '__.__.._', '_______.'] for f in ('front', 'back', 'left', 'right')})
    fr = ar.part('forearm_r', (0, 14, 0), (-.45, 0, 0)).box((-2.5, -1, -2.5), (5, 3, 5), bone).box((-2.5, 1, -1), (2, 15, 2), bone).box((.5, 1, -1), (2, 15, 2), bone)
    h = fr.part('fist_r', (0, 16, 0), (-.2, 0, 0)).box((-3.5, -1, -3), (7, 5, 6), bone, decor=dict(front=['', '.b.b.b.', '.b.b.b.']))
    for i, (x, z) in enumerate(((-3, -2), (-.7, -2.4), (1.6, -2), (-1, 1.6))): h.part(f'claw{i}', (x + .8, 3, z), (-.35 if i < 3 else .4, 0, (x + .7) * -.06)).box((-1, 0, -1), (2, 7, 2), bone, share='claw').box((-.5, 6, -.5), (1, 4, 1), bone, share='tip')
    return m

def piglin_brute():
    m = Model('piglin_brute', dict(k='120c0a', w='fff6e0*', r='ff3a1a*', N='4a2018', n='7e3f36', t='f2e6c4', o='ffe15a', O='b87c18', b='2a1c14', x='c88a78', X='6a2c26', g='f7c93c*', h='4a4450', H='767080', s='1a171c'))
    skin = mat('6a3028 82402f a0563e b86c50 cc8566 dca082', spots='8a4636 6e3428', contrast=.5)
    gold = mat('7a4a0c a86c14 d69a24 f4c238 ffe05c fff6b0', 'metal', contrast=.65, edge=.22)
    black = mat('17151a 26232b 37333e 4a4552 5e5868', contrast=.7, spots='f7c93c d69a24 a86c14')
    hide = mat('1e1512 30231d 453429 5a4636', 'fur', contrast=.6)
    cloth = mat('1c1a20 2c2932 3e3a46 504b5a', 'cloth', tear=4)
    iron = mat('242228 38353e 4e4a56 686371 868090', 'metal')
    ivory = mat('a8936a c9b68a e4d5ac f5ebcb', contrast=.35)
    hips = m.root.part('hips', (0, -17, 1)).box((-10, -5, -7), (20, 8, 13), hide, decor=dict(front=['O' * 20, 'oOoOoOo.oooo.oOoOoOo', 'O' * 8 + 'okko' + 'O' * 8, '........oooo........']))
    hips.part('flap_f', (0, 2, -7)).box((-6, 0, -.5), (12, 11, 1), cloth, decor=dict(front=['', '....oooo....', '...oO..Oo...', '...o.oo.o...', '...oO..Oo...', '....oooo....']))
    hips.part('flap_b', (0, 2, 6)).box((-7, 0, -.5), (14, 12, 1), cloth)
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (6 * s, -16, 1), (-.25, 0, -.08 * s)).box((-4.5, -1, -4.5), (9, 10, 9), hide, share='thigh', mirror=s > 0)
        k = l.part(side('shin', s), (0, 8, 0), (.4, 0, 0)).box((-3.5, 0, -3.5), (7, 7, 7), skin, share='shin', mirror=s > 0).box((-4, 0, -4.5), (8, 6, 4), gold, share='greave', mirror=s > 0)
        k.part(side('hoof', s), (0, 6, 0), (-.15, 0, 0)).box((-4, -1, -5), (8, 3, 10), iron, share='hoof', mirror=s > 0)
    belly = m.root.part('belly', (0, -20, 1), (.2, 0, 0)).box((-12, -10, -8), (24, 12, 16), skin, decor=dict(front=['', '', '....X...........x.......', '.....XX........x........', '.......X......x.........']))
    chest = belly.part('chest', (0, -9, 0), (.3, 0, 0)).box((-15, -16, -9), (30, 17, 18), skin, decor=dict(front=['', '', '', '', '', '', '.....x..................X.....', '......x................X......', '.......xx.............X.......', '.........x............X.......']))
    chest.part('breast', (0, 0, 0)).box((-13, -15, -11), (26, 13, 3), gold, decor=dict(front=['..o....................o..', '.........kkkkkkkk.........', '........kkoookokkk........'.replace('kkoookokkk', 'kkooookokk')[:26], '........kokkkkokok........', '........kokoookokk........'[:26], '........kokokkkokk........'[:26], '........kokookoook........'[:26], '........kkoooookkk........'[:26], '.........kkkkkkkk.........', '', '..o....................o..'])).box((-13, -15, 7), (26, 12, 3), gold).box((-15.5, -10, -9.5), (31, 4, 19), hide)
    head = chest.part('head', (0, -13, -8), (-.5, 0, 0)).box((-7.5, -10, -9), (15, 14, 12), skin, decor=dict(front=['', '', '.NNNNN...NNNNN.', '..kkkk...kkkk..', '..kwrk...krwk..'.replace('krwk', 'xkkx'), '...kk.....xx...', '..........x....', '.........x.....', '', '.kXXXXXXXXXXXk.'.replace('X', 'k'), '..tk.tk.kt.kt..']))
    head.box((-5, -2, -13), (10, 7, 5), skin, decor=dict(front=['', '.NN....NN.', '.NkN..NkN.', '.NN....NN.', '....OO....', '...O..O...', '....OO....']))
    head.part('jaw', (0, 4, -2), (.12, 0, 0)).box((-6.5, 0, -8), (13, 4, 10), skin)
    for s in (-1, 1):
        head.part(side('tusk', s), (6 * s, 4, -9), (.2, 0, -.2 * s)).box((-1.5, -7, -1.5), (3, 9, 3), ivory, share='tusk', mirror=s > 0)
        head.part(side('ear', s), (7.5 * s, -5, -2), (0, 0, -.5 * s)).box((-1, 0, -3), (2, 9, 6), skin, share='ear', mirror=s > 0)
    helm = head.part('helm', (0, -9, -3)).box((-8, -4, -7), (16, 7, 14), gold, decor=dict(front=['.......oo.......', '..k....oo....k..', '.......oo.......', '....kkkookkk....'.replace('kkk', '...'), '_____..oo.._____', '______.oo.______', '_______oo_______'], left=[''] * 5 + ['.............._', '______________'], right=[''] * 5 + ['', '______________'], bottom=['_' * 16] * 14)).box((-1.5, -9, -8), (3, 6, 15), mat('3a0c0c 5e1614 86221c a83226', 'fur', tear=0))
    for s in (-1, 1): helm.part(side('horn', s), (7.5 * s, -1, -2), (0, 0, .9 * s)).box((-2, -8, -2), (4, 9, 4), ivory, share='horn', mirror=s > 0).box((-1, -13, -1), (2, 6, 2), ivory, share='horntip')
    al = chest.part('arm_l', (15, -10, 0), (-.2, 0, -.2)).box((-1, -4, -5.5), (11, 16, 11), skin)
    al.part('pauldron_l', (4, -5, 0), (0, 0, .15)).box((-6, -6, -8), (15, 12, 16), black, decor=dict(front=['O' * 15] + [''] * 10 + ['O' * 15], left=['O' * 16] + [''] * 10 + ['O' * 16])).box((2, -11, -5), (4, 6, 10), black)
    fl = al.part('forearm_l', (4.5, 11, 0), (-.45, 0, 0)).box((-5.5, -1, -5.5), (11, 14, 11), skin).box((-5.5, 1, -5.5), (11, 8, 11), gold, inflate=.7, decor={f: ['', '.k.......k.', '', '', '', '', '.k.......k.'] for f in ('front', 'back', 'left', 'right')})
    fl.part('fist_l', (0, 13, 0)).box((-5.5, 0, -5.5), (11, 7, 11), skin, decor=dict(front=['oo.oo.oo.oo', 'OO.OO.OO.OO']))
    ar = chest.part('arm_r', (-15, -10, 0), (-.2, 0, .2)).box((-10, -4, -5.5), (11, 16, 11), skin)
    ar.part('pauldron_r', (-4, -5, 0), (0, 0, -.15)).box((-9, -6, -8), (15, 12, 16), black, decor=dict(front=['O' * 15] + [''] * 10 + ['O' * 15], right=['O' * 16] + [''] * 10 + ['O' * 16])).box((-6, -11, -5), (4, 6, 10), black)
    fr = ar.part('forearm_r', (-4.5, 11, 0), (-.7, 0, 0)).box((-5.5, -1, -5.5), (11, 14, 11), skin).box((-5.5, 6, -5.5), (11, 5, 11), iron, inflate=.6)
    f = fr.part('fist_r', (0, 13, 0)).box((-5.5, 0, -5.5), (11, 7, 11), skin)
    g = f.part('flail', (0, 3.5, 0), (-.4, 0, 0)).box((-1.5, -1.5, -16), (3, 3, 26), hide, decor=dict(right=['OO......................OO'] * 3, left=['OO......................OO'] * 3)).box((-2, -2, -18), (4, 4, 4), gold).box((-2, -2, 10), (4, 4, 3), gold)
    for i in range(3): g = g.part(f'chain{i}', (0, 0, -17) if i == 0 else (0, 4.5, 0), (.8, 0, 0) if i == 0 else (0, 0, 0)).box((-1.5 if i % 2 else -.5, 0, -.5 if i % 2 else -1.5), (3, 5, 1) if i % 2 else (1, 5, 3), iron, share=f'link{i % 2}', decor={q: ['...', '._.', '._.', '._.', '...'] for q in (('front', 'back') if i % 2 else ('left', 'right'))})
    b = g.part('ball', (0, 5, 0)).box((-5.5, 0, -5.5), (11, 11, 11), black, decor={q: ['OOo.....oOO', 'O.........O', 'o....g....o', '....ggg....', '...gg.gg...', '....ggg....', '.....g.....', '', 'o.........o', 'O.........O', 'OOo.....oOO'] for q in ('front', 'back', 'left', 'right')})
    for v in ((-1.5, 11, -1.5), (-1.5, 4, -9), (-1.5, 4, 5.5)): b.box(v, (3, 3, 3) if v[1] == 11 else (3, 3, 4), gold, share=f'spike{v[2]}')
    for x in (-9, 5.5): b.box((x, 4, -1.5), (4, 3, 3), gold, share='spikex')
    return m

def flail_ball():
    m = Model('flail_ball', dict(O='b87c18', o='ffe15a', g='f7c93c*')); m.root.pivot = (0, 0, 0)
    gold = mat('7a4a0c a86c14 d69a24 f4c238 ffe05c fff6b0', 'metal', contrast=.65, edge=.22)
    black = mat('17151a 26232b 37333e 4a4552 5e5868', contrast=.7, spots='f7c93c d69a24 a86c14')
    m.root.box((-5.5, -5.5, -5.5), (11, 11, 11), black, decor={q: ['OOo.....oOO', 'O.........O', 'o....g....o', '....ggg....', '...gg.gg...', '....ggg....', '.....g.....', '', 'o.........o', 'O.........O', 'OOo.....oOO'] for q in ('front', 'back', 'left', 'right', 'top', 'bottom')})
    for a in range(3):
        for q in (-9, 5.5):
            o, s = [-1.5] * 3, [3] * 3; o[a] = q; s[a] = 4 if q < 0 else 3
            m.root.box(tuple(o), tuple(s), gold)
    return m

def zoglin():
    m = Model('zoglin', dict(k='140a0a', w='fff6ea*', W='d8c8b8', y='ffe88a*', n='7a4a4a', N='4a2424', M='6a1c24', g='5f7a42', b='4a4034', x='8a2c2a', X='5a1618'))
    hide = mat('7a4a44 98625a b67c72 cc968a e0b0a4', spots='6f8248 536638 8a9a5a', contrast=.6)
    rot = mat('3a4a28 50663a 6a824c 86a062', spots='7a3a34 98625a', contrast=.6)
    mane = mat('2a1c18 40302a 5a463c 74604e', 'fur', contrast=.7, tear=5)
    bone = mat('8a7f66 b0a486 d2c8aa ece4cc f8f4e4', contrast=.4)
    gore = mat('260a0c 441416 661f20 86302c', contrast=.6)
    hoof = mat('1c1614 2e2622 443a34 5a5048', contrast=.4)
    t = m.root.part('trunk', (0, -26, 0))
    be = t.part('belly', (0, 0, 0)).box((-8, -9, 0), (16, 15, 12), gore).box((-2, -13, -2), (4, 5, 26), bone, decor=dict(top=['.bb.', '', ''] * 9))
    for i in range(3):
        z = 1 + i * 4
        for s in (-1, 1): be.box((11 * s - (1 if s > 0 else 0), -10, z), (1, 14, 2), bone, share='rib', mirror=s > 0).box(((2 if s > 0 else -11), -11, z), (9, 1, 2), bone, share='ribtop', mirror=s > 0)
    be.part('rump', (0, 0, 11)).box((-11, -11, 0), (22, 19, 13), hide, decor=dict(back=['', '', '....XX................', '...XxxX...............', '....XX................']))
    ch = be.part('chest', (0, 0, 0)).box((-14, -17, -17), (28, 28, 18), hide, decor=dict(right=['', '', '', '......XXXX........', '.....XxbbxX.......', '.....XbxxbX.......', '......XbbXX.......', '.......XX.........'])).box((-6, -23, -14), (12, 8, 17), mane).box((-14.5, -8, -10), (29, 12, 6), rot)
    for i in range(3): ch.box((-1.5, -27 + i * 1.5, -12 + i * 6), (3, 6, 3), bone, share='spine')
    nk = ch.part('neck', (0, -5, -15), (.12, 0, 0)).box((-10, -10, -7), (20, 20, 9), mane)
    h = nk.part('head', (0, -2, -6), (.3, 0, 0)).box((-10, -9, -20), (20, 13, 21), hide, decor=dict(top=['n....n........n....n'] * 0 + [''] * 9 + ['.......xXx..........', '......xX............'], left=['', '', '', '.....kkkk............', '.....kwwk............', '.....kywk............', '......kk.............'], right=['', '', '', '............kkkk.....'.rjust(21, '.')[:21], '............kwwk.....', '............kwyk.....', '.............kk......']))
    h.box((-10, -9.5, -12), (8, 6, 9), bone, inflate=.25, decor=dict(right=['', '..kkkk...', '..kyyk...', '..kkkk...']))
    h.box((-7, -5, -25), (14, 10, 6), hide, decor=dict(front=['', '..............', '..NN......NN..', '.NkkN....NkkN.', '.NkkN....NkkN.', '..NN......NN..']))
    j = h.part('jaw', (0, 4, -4), (.14, 0, 0)).box((-8, 0, -17), (16, 5, 18), hide, decor=dict(top=['MMMMMMMMMMMMMMMM'] * 17, front=['X.X..X...X..X.X.']))
    for x in (-7, -3, 2, 5.5): j.box((x, -2, -16.5), (2, 3, 2), bone, share='tooth')
    j.part('tusk_l', (8, 1, -15), (.15, -.25, .35)).box((-1.5, -11, -1.5), (4, 13, 4), bone).box((-1, -16, -1), (2, 6, 2), bone)
    j.part('tusk_r', (-8, 1, -15), (.1, .2, -.3)).box((-2.5, -6, -1.5), (4, 8, 4), bone, decor=dict(front=['_.__', '....'], back=['__._'], left=['.___'], right=['__._'], top=['____'] * 4))
    for s in (-1, 1): h.part(side('ear', s), (9 * s, -8, -3), (0, 0, .7 * s)).box(((0 if s > 0 else -9), -1, -3), (9, 2, 6), hide, share='ear', mirror=s > 0, decor=dict(top=['..__.....'] if s < 0 else []))
    for s in (-1, 1):
        for k, z in (('fore', -10), ('hind', 17)):
            l = t.part(side(k, s), (9.5 * s, 2, z)).box((-5, -5, -5), (10, 15, 10), hide, share='thigh' + k, mirror=s > 0)
            bare = (k, s) in (('fore', 1), ('hind', -1))
            g = l.part(side(k + 'shin', s), (0, 9, 0)).box((-2, 0, -2) if bare else (-4, 0, -4), (4, 13, 4) if bare else (8, 13, 8), bone if bare else rot).box((-4, 12, -5), (8, 3, 9), hoof, share='hoof')
    t.part('tail1', (0, -8, 23), (-1.1, 0, 0)).box((-1.5, -1.5, 0), (3, 3, 10), bone).part('tail2', (0, 0, 9), (-.1, 0, 0)).box((-2.5, -2.5, 0), (5, 5, 7), mane)
    return m

def strider():
    m = Model('strider', dict(k='1a0a0c', w='f0e0d8', W='c8b0a8', p='2a0e12', r='ff7a1a*', y='ffd24a*', n='5a1e22', m='3a0e10'))
    hide = mat('4a1a20 6a262c 8a343a a84448 c05a5a', spots='5a1e22 b04a4a', contrast=.5)
    dark = mat('2a1214 3e1a1e 54262a 6a3236', contrast=.6)
    hair = mat('2e2a30 454048 5e5862 7a7480', 'fur', contrast=.7, strips=True)
    crust = mat('201c20 322c32 484048 5e545c', 'chitin', contrast=.7, spots='ff7a1a c83c08')
    t = m.root.part('trunk', (0, -46, 0))
    b = t.part('chest', (0, 0, 0)).box((-14, -14, -13), (28, 24, 26), hide, decor=dict(front=['', '', '', '....nnnnn..........nnnnn....', '...kkkkkkk........kkkkkkk...', '...kwwppwk........kwppwwk...', '...kwwppwk........kwppwwk...', '...kkwwwkk........kkwwwkk...', '....nnnnn..........nnnnn....', '', '', '', '.......nnnnnnnnnnnnnn.......', '......mmmmmmmmmmmmmmmm......', '.....mmkkkkkkkkkkkkkkmm.....', '....nmk..............kmn....']))
    b.box((-14, 9, -13), (28, 3, 26), dark, decor={f: ['..r....rr......r.....rr..r..', '.ryr..ryyr....ryr...ryyr.ryr'[:28 if f in ('front', 'back') else 26]] for f in ('front', 'back', 'left', 'right')} | dict(bottom=['r..rr...r.....rr...r....r...', '.rr..rrr.rrrrr..rrr.rrrr.rrr'] * 13))
    b.part('jaw', (0, 6, -10), (.08, 0, 0)).box((-9, 0, -5), (18, 6, 10), dark, decor=dict(top=['m' * 18] * 10, front=['.r..r........r..r.']))
    b.box((-11, -18, -9), (22, 5, 19), crust).box((-7, -21, -4), (13, 4, 11), crust).box((2, -26, -1), (6, 7, 6), crust).box((-9, -24, 2), (5, 7, 5), crust)
    b.part('crest', (0, -14, -8), (-.35, 0, 0)).box((-6, -12, 0), (12, 13, 1), hair)
    for s in (-1, 1):
        for i in range(3): b.part(side(f'hair{i}', s), (14 * s, -9 + i * 6, -7 + i * 7), (0, 0, (-.9 + i * .2) * s)).box((-.5, 0, -4), (1, 15 - i * 2, 8), hair, share=f'hair{i}', mirror=s > 0)
        for k, z in (('fore', -8), ('hind', 9)):
            f = -1 if k == 'fore' else 1
            l = t.part(side(k, s), (10 * s, 9, z), (.3 * f, 0, -.32 * s)).box((-3.5, -3, -3.5), (7, 18, 7), hide, share='thigh', mirror=s > 0)
            g = l.part(side(k + 'shin', s), (0, 14, 0), (-.38 * f, 0, .36 * s)).box((-2.5, -2, -2.5), (5, 5, 5), crust, share='knee').box((-2, 2, -2), (4, 21, 4), dark, share='shin', mirror=s > 0, decor=dict(front=[''] * 14 + ['.rr.', 'ryyr', '.rr.', '.r..']))
            g.part(side(k + 'foot', s), (0, 22, 0), (.08 * f, 0, -.04 * s)).box((-4, -1, -5), (8, 3, 9), crust, share='foot', mirror=s > 0)
    return m

def blackstone_spike(): return spikes('blackstone_spike', ('17151a 26232b 37333e 4a4552 5e5868', '8a5a14 c98f22 f4c238 ffe88a'))

def lava_glob():
    m = Model('lava_glob', dict(y='ffe27a*')); m.root.pivot = (0, 0, 0)
    a, b = mat('8a1c08 c8400c f07a1a ffb03a ffe27a', 'slime', contrast=.9, glow=True), mat('3a1410 5e1e14 8a2c14', contrast=.6)
    m.root.box((-3.5, -3.5, -3.5), (7, 7, 7), a).box((-2, -2, 3), (4, 4, 5), a).box((-1, -1, 8), (2, 2, 4), a).box((-4, -1, -2), (8, 3, 3), b)
    return m

def ice_boulder():
    m = Model('ice_boulder', {}); m.root.pivot = (0, 0, 0)
    ice, tip = mat('2f6ea8 4e98d0 78bce8 aaddf8 e2f6ff', 'chitin', contrast=.6, edge=.25), mat('4e98d0 84c4ec b8e4fa ecfaff', contrast=.5)
    m.root.box((-5, -5, -5), (10, 10, 10), ice).box((-6, -3, -3), (12, 6, 7), ice).box((-3, -6, -4), (7, 12, 6), ice)
    for i, (r, l) in enumerate((((0, 0, .5), 5), ((0, 0, -2), 4), ((1.2, 0, .3), 5), ((-1.9, 0, .2), 4))): m.root.part(f'p{i}', rot=r).box((-1.5, -5 - l, -1.5), (3, l, 3), tip)
    return m

def bamboo_javelin():
    m = Model('bamboo_javelin', {}); m.root.pivot = (0, 0, 0)
    cane, knot, leaf = mat('2e5a18 447c24 62a034 86c44e b4e27c', 'chitin', contrast=.5, edge=.2), mat('244a12 38681c 52882c'), mat('1e5a14 2f7e20 4aa232 74c850', strips=True)
    for i in range(3): m.root.box((-1, -1, -8 + i * 7), (2, 2, 7), cane).box((-1.5, -1.5, -9 + i * 7), (3, 3, 1), knot)
    m.root.box((-.5, -.5, -12), (1, 1, 4), mat('86c44e b4e27c e0f8b8')).box((0, -4, 8), (1, 4, 4), leaf)
    return m

def foxfire():
    m = Model('foxfire', {}); m.root.pivot = (0, 0, 0)
    f = mat('1a6ab8 2a9ae0 5accf8 a8f0ff f0ffff', 'slime', contrast=.9, glow=True)
    m.root.box((-2.5, -2.5, -2.5), (5, 5, 5), f).box((-1.5, -1.5, 2), (3, 3, 4), f).box((-.5, -.5, 6), (1, 1, 3), f)
    return m

def eye_face(w, h, eyes, extra=()):
    """Rows for a face: eyes = (x, y, rows) pasted at that spot."""
    g = [['.'] * w for _ in range(h)]
    for x, y, rows in (*eyes, *extra):
        for j, r in enumerate(rows):
            for i, c in enumerate(r):
                if c != '.' and 0 <= y + j < h and 0 <= x + i < w: g[y + j][x + i] = c
    return [''.join(r) for r in g]

def polar_bear():
    m = Model('polar_bear', dict(k='0e1014', K='2a2c34', w='f4f8ff', b='5ad0ff*', B='2a88c0*', p='6a4a4e', r='9a3a40', R='5a2228'))
    fur = mat('8e979c b0b8ba ced4d3 e6e9e4 f8f8f2', 'fur', contrast=.55)
    shag = mat('7e8a92 a0acb2 c2cbcd e0e5e0', 'fur', contrast=.7, tear=5)
    ice = mat('2f6ea8 4e98d0 78bce8 aaddf8 e2f6ff', 'chitin', contrast=.6, edge=.25)
    icicle = mat('4e98d0 84c4ec b8e4fa ecfaff', contrast=.5)
    skin = mat('26262c 383840 4c4c56 62626c', contrast=.4)
    claw = mat('17181c 2c2f36 4a505a 727a86', contrast=.4)
    tooth = mat('9a8f78 c4b99d e4dcc4 f7f2e2', contrast=.3)
    t = m.root.part('trunk', (0, -28, 2))
    be = t.part('belly').box((-13, -11, -2), (26, 24, 18), fur).box((-11, 10, -2), (22, 5, 18), shag)
    be.part('rump', (0, 0, 15)).box((-12, -10, 0), (24, 21, 11), fur).box((-3, -5, 10), (6, 6, 4), fur)
    ch = be.part('chest', (0, -2, 0)).box((-15, -14, -18), (30, 27, 19), fur).box((-12, -18, -14), (24, 6, 16), fur).box((-13, 11, -17), (26, 6, 17), shag)
    a = ch.part('ice_back', (0, -15, -6)).box((-13, -6, -10), (26, 6, 14), ice).box((-9, -9, -7), (18, 4, 10), ice)
    for i, (x, z, h, rx, rz) in enumerate(((-8, -4, 12, -.3, -.25), (7, -5, 14, -.35, .2), (-2, 0, 17, -.45, -.04), (-7, 5, 9, -.6, -.2), (6, 6, 11, -.6, .22))): a.part(f'icicle{i}', (x, -7, z), (rx, 0, rz)).box((-2, -h, -2), (4, h, 4), icicle, share=f'ic{i}').box((-1, -h - 4, -1), (2, 5, 2), icicle, share='ict')
    r = be.part('ice_rump', (0, -10, 14)).box((-9, -5, 0), (18, 6, 11), ice)
    for i, (x, z, h) in enumerate(((-5, 3, 8), (4, 6, 9))): r.part(f'icicle{5 + i}', (x, -4, z), (-.7, 0, .06 * x)).box((-1.5, -h, -1.5), (3, h, 3), icicle, share='ic5')
    n = ch.part('neck', (0, -6, -16), (.12, 0, 0)).box((-10, -9, -8), (20, 20, 11), fur).box((-9, 9, -8), (18, 5, 10), shag)
    eye = ['KkkkK', 'kbwbk', '.kkk.']
    h = n.part('head', (0, -3, -7), (.05, 0, 0)).box((-9, -9, -13), (18, 16, 14), fur, decor=dict(front=eye_face(18, 16, ((2, 4, eye), (11, 4, eye)), ((14, 1, ['r', 'r', '', '', '', '', 'r', 'r']),))))
    h.box((-5, -3, -22), (10, 8, 10), fur, decor=dict(front=['..kkkkkk..', '..kkkkkk..', '...kkkk...', '....kk....', '....kk....', '..kk..kk..'], left=['', '', '', '', '', '..kkkkkkkk'], right=['', '', '', '', '', 'kkkkkkkk..']))
    h.part('ice_brow', (0, -9, -8)).box((-8, -3, -4), (16, 4, 9), ice).box((-2, -9, -2), (4, 7, 4), icicle).box((-6.5, -6, -2), (3, 4, 3), icicle).box((3.5, -6, -2), (3, 4, 3), icicle)
    j = h.part('jaw', (0, 4, -10), (.06, 0, 0)).box((-4, 0, -11), (8, 4, 13), skin, decor=dict(top=['.rrrrrr.'] * 12))
    for x in (-3.4, 1.4):
        j.box((x, -3, -10.6), (2, 3, 2), tooth, share='fang'); h.box((x * 1.06, 4, -21.4), (2, 4, 2), tooth, share='tusk')
    for i, x in enumerate((-3, 0, 2.4)): j.part(f'beard{i}', (x, 3, -7 + i)).box((-1, 0, -1), (2, 5 + i % 2 * 3, 2), icicle, share=f'beard{i % 2}')
    for s in (-1, 1):
        h.part(side('ear', s), (7 * s, -8, -3), (0, 0, .35 * s)).box((-2.5, -4, -1), (5, 5, 3), fur, share='ear', mirror=s > 0, decor=dict(front=['', '.ppp.', '.ppp.', '.ppp.']))
        for k, z in (('fore', -9), ('hind', 17)):
            l = t.part(side(k, s), (9.5 * s, 1, z)).box((-6, -6, -6), (12, 19, 12), fur, share='thigh' + k, mirror=s > 0)
            if k == 'fore': l.part(side('ice_arm', s), (6 * s, -5, 0), (0, 0, -.12 * s)).box((-1.5, -3, -5.5), (3, 11, 11), ice, share='icearm', mirror=s > 0).box((-1, -7, -1.5), (2, 5, 3), icicle, share='icearmt')
            g = l.part(side(k + 'shin', s), (0, 12, 0)).box((-5, 0, -5), (10, 11, 10), fur, share='shin' + k, mirror=s > 0).box((-6, 10, -8), (12, 5, 14), fur, share='paw', mirror=s > 0)
            for i in range(4): g.box((-5 + i * 2.9, 12, -11), (2, 3, 4), claw, share='claw')
    return m

def goat():
    m = Model('goat', dict(k='1a1512', y='ffc23a*', Y='c87a10*', w='f4efe2', p='9a6a62', n='8a7a68', N='6a5a4a'))
    wool = mat('9a9488 b8b2a4 d4cec0 eae5d8 faf7ee', 'fur', contrast=.6)
    shag = mat('8a8272 aaa292 c8c0b0 e2dccc', 'fur', contrast=.75, tear=7, strips=True)
    face = mat('6a5a4a 8a7a66 aa9a84 c8baa4', 'fur', contrast=.5)
    horn = mat('2e2620 4a3e34 6a5c4c 8c7c68 b0a08a', 'chitin', contrast=.55, edge=.2)
    tip = mat('8c7c68 b0a08a d0c4ae ece4d0', 'chitin', contrast=.45)
    hoof = mat('1a1614 2c2622 423a34', contrast=.4)
    t = m.root.part('trunk', (0, -27, 1))
    be = t.part('belly').box((-9, -9, -4), (18, 19, 20), wool).box((-9.5, 8, -4), (19, 9, 20), shag)
    be.part('rump', (0, 0, 15)).box((-8.5, -8, 0), (17, 17, 8), wool).box((-9, 6, 0), (18, 9, 8), shag)
    ch = be.part('chest', (0, -2, -2)).box((-11, -11, -14), (22, 23, 16), wool).box((-11.5, 9, -14), (23, 11, 16), shag).box((-7, -15, -10), (14, 6, 26), shag)
    n = ch.part('neck', (0, -7, -11), (-.25, 0, 0)).box((-7, -13, -7), (14, 19, 12), wool).box((-6, 3, -8), (12, 12, 8), shag)
    eye = ['kkkk', 'kyyk', 'kkkk', 'kYYk']
    h = n.part('head', (0, -12, -3), (.42, 0, 0)).box((-7, -8, -11), (14, 13, 14), face, decor=dict(front=eye_face(14, 13, (), ((5, 0, ['nnnn'] * 13),)), left=eye_face(14, 13, ((5, 4, eye),)), right=eye_face(14, 13, ((5, 4, eye),))))
    h.box((-4.5, -3, -19), (9, 8, 9), face, decor=dict(front=['', '..NNNNN..', '.kkNNNkk.', '..kN.Nk..', '...kkk...', '....k....', '..kkkkk..']))
    j = h.part('jaw', (0, 4, -9), (.05, 0, 0)).box((-3.5, 0, -8), (7, 4, 11), face, decor=dict(top=['.ppppp.'] * 9))
    j.part('beard', (0, 3, -5), (.15, 0, 0)).box((-3, 0, -3), (6, 12, 5), shag)
    for s in (-1, 1):
        h.part(side('ear', s), (7 * s, -4, 0), (0, .3 * s, .3 * s)).box(((0 if s > 0 else -9), -1.5, -2), (9, 3, 4), face, share='ear', mirror=s > 0, decor=dict(front=['', '.ppppppp.']))
        b = h.part(side('horn', s), (4 * s, -7, -3), (-.5, 0, .3 * s)).box((-3.5, -10, -4), (7, 11, 8), horn, share='h0', mirror=s > 0)
        q = b.part(side('horn1', s), (0, -9, 0), (-.85, 0, .22 * s)).box((-3, -10, -3.5), (6, 11, 7), horn, share='h1', mirror=s > 0)
        q = q.part(side('horn2', s), (0, -9, 0), (-.95, 0, .2 * s)).box((-2.5, -10, -3), (5, 11, 6), horn, share='h2', mirror=s > 0)
        q = q.part(side('horn3', s), (0, -9, 0), (-.95, 0, .1 * s)).box((-2, -9, -2.5), (4, 10, 5), horn, share='h3', mirror=s > 0)
        q.part(side('horn4', s), (0, -8, 0), (-.8, 0, -.1 * s)).box((-1.5, -9, -1.5), (3, 10, 3), tip, share='h4', mirror=s > 0)
        h.part(side('stump', s), (4 * s, -7, -3), (-.5, 0, .3 * s)).box((-3, -4, -3.5), (6, 5, 7), tip, share='stump', mirror=s > 0)
        for k, z in (('fore', -8), ('hind', 17)):
            l = t.part(side(k, s), (6.5 * s, 4, z)).box((-3.5, -4, -4), (7, 14, 8), wool, share='thigh' + k, mirror=s > 0).box((-4, 4, -4.5), (8, 8, 9), shag, share='shagleg', mirror=s > 0)
            l.part(side(k + 'shin', s), (0, 10, 0)).box((-2, 0, -2), (4, 10, 4), face, share='shin', mirror=s > 0).box((-3, 9, -3.5), (6, 4, 6), hoof, share='hoof', mirror=s > 0)
    t.part('tail1', (0, -5, 23), (.9, 0, 0)).box((-2, -2, 0), (4, 3, 7), shag)
    return m

def panda():
    m = Model('panda', dict(k='0e0c0e', w='f8f6ee', y='ffd24a*', p='8a4a52', r='c8443a', R='8a2820', g='d8b040', G='8a6a1c'))
    white = mat('a09a90 c0bab0 dcd7cc f0ece2 fbf9f2', 'fur', contrast=.55)
    black = mat('0e0d10 1a191e 28272e 383740 4c4a54', 'fur', contrast=.7)
    pad = mat('4a3a3c 66504e 846a66', contrast=.4)
    cane = mat('2e5a18 447c24 62a034 86c44e b4e27c', 'chitin', contrast=.5, edge=.2)
    knot = mat('244a12 38681c 52882c', contrast=.4)
    leaf = mat('1e5a14 2f7e20 4aa232 74c850', strips=True, contrast=.7)
    straw = mat('7a5a20 a07c30 c49e46 e0c06a f4dc94', 'cloth', contrast=.5)
    sash = mat('5a1410 84201a ac3228 d04c3c', 'cloth', contrast=.5)
    b = m.root
    hp = b.part('spin', (0, -21, 0)).part('hips', (0, 4, 0)).box((-12, -4, -9), (24, 10, 19), white).box((-12.5, -5, -9.5), (25, 4, 20), sash)
    hp.part('flap_f', (6, -2, -9.5), (-.08, 0, -.1)).box((-2, 0, -1), (4, 12, 1), sash)
    for s in (-1, 1):
        l = hp.part(side('leg', s), (8 * s, 3, 0), (0, -.15 * s, 0)).box((-6, -3, -6.5), (12, 12, 13), black, share='leg', mirror=s > 0)
        l.part(side('shin', s), (0, 7, 0)).box((-5.5, 0, -6), (11, 7, 12), black, share='shin', mirror=s > 0).box((-6, 4, -9), (12, 3, 15), black, share='foot', mirror=s > 0)
    be = hp.part('belly', (0, -3, 0)).box((-14, -17, -11), (28, 19, 22), white).box((-10, -14, -13), (20, 14, 4), white)
    c = be.part('chest', (0, -15, 0)).box((-14, -12, -10), (28, 14, 20), black).box((-9, -14, -8), (18, 4, 16), black)
    eye = ['kkkkk', 'kkkkkk', 'kkwykk', 'kkyykk', '.kkkkk', '..kkk']
    h = c.part('head', (0, -11, -4), (.02, 0, 0)).box((-11, -15, -11), (22, 17, 18), white, decor=dict(front=eye_face(22, 17, ((2, 5, eye), (14, 5, ['.kkkkk', 'kkkkkk', 'kkywkk', 'kkyykk', 'kkkkk.', '.kkk..'])))))
    h.box((-5, -6, -16), (10, 7, 6), white, decor=dict(front=['', '..kkkkkk..', '...kkkk...', '....kk....', '...k..k...']))
    h.part('jaw', (0, 1, -9)).box((-4, -1, -5), (8, 3, 8), white, decor=dict(top=['.pppppp.'] * 6))
    hat = h.part('hat', (0, -14, -2), (-.12, 0, .04)).box((-15, -1, -15), (30, 2, 30), straw).box((-11, -4, -11), (22, 3, 22), straw).box((-7, -7, -7), (14, 3, 14), straw).box((-3, -9, -3), (6, 2, 6), straw)
    for s in (-1, 1):
        h.part(side('ear', s), (9 * s, -14, -1), (0, 0, .5 * s)).box((-3.5, -6, -2), (7, 7, 4), black, share='ear', mirror=s > 0)
        a = c.part(side('arm', s), (14 * s, -7, 0), (-.25, 0, -.18 * s)).box((-5, -5, -5.5), (10, 17, 11), black, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (0, 11, 0), (-.7, 0, 0)).box((-5, 0, -5), (10, 13, 10), black, share='fore', mirror=s > 0).box((-5.5, 2, -5.5), (11, 4, 11), sash, share='wrist', mirror=s > 0)
        w = f.part(side('fist', s), (0, 13, 0)).box((-4.5, -1, -5), (9, 6, 10), black, share='fist', mirror=s > 0, decor=dict(bottom=['', '..rrrrr..', '..rrrrr..'][:0]))
        if s < 0:
            q = w.part('staff', (0, 2, -2), (-.55, 0, 0))
            for i in range(6): q.box((-2, -2, -39 + i * 11), (4, 4, 11), cane, share='cane').box((-2.5, -2.5, -40 + i * 11), (5, 5, 2), knot, share='knot')
            for i, (z, r) in enumerate(((-36, .5), (-34, -.8), (19, .7))): q.part(f'leaf{i}', (0, -2, z), (-.4, r, 0)).box((-2, -9, 0), (4, 9, 1), leaf, share='leaf')
    be.part('tail1', (0, -1, 10), (.3, 0, 0)).box((-4, -4, 0), (8, 7, 5), white)
    return m

def fox():
    m = Model('fox', dict(k='140c0a', w='fff6ea', b='6ae0ff*', B='2a9ae0*', r='e8402a', R='8a1c14', p='7a4038', c='e8f8ff*'))
    fur = mat('8a3a10 b4541a d8742a ee9444 fab468', 'fur', contrast=.55)
    pale = mat('b0a090 cec2b2 e8e0d2 fbf7ee', 'fur', contrast=.5)
    ruff = mat('b0a090 cec2b2 e8e0d2 fbf7ee', 'fur', contrast=.7, tear=5)
    sock = mat('140e0c 241a18 382a26 4e3c36', 'fur', contrast=.6)
    claw = mat('2c251e 463b30 675847 8a7a64', contrast=.4)
    flame = mat('1a6ab8 2a9ae0 5accf8 a8f0ff f0ffff', 'slime', contrast=.8, glow=True)
    tag = mat('6a1410 9a221a c83c2a e85a40', 'cloth', contrast=.4)
    t = m.root.part('trunk', (0, -20, 1))
    be = t.part('belly').box((-6, -7, -3), (12, 13, 17), fur).box((-5, 4, -3), (10, 4, 16), pale)
    r = be.part('rump', (0, 0, 13)).box((-6.5, -7, 0), (13, 14, 8), fur)
    ch = be.part('chest', (0, -1, -1)).box((-8, -9, -13), (16, 17, 14), fur).box((-6.5, 5, -14), (13, 6, 13), ruff).box((-7, -4, -15), (14, 11, 4), ruff)
    n = ch.part('neck', (0, -5, -11), (-.3, 0, 0)).box((-5, -8, -6), (10, 14, 10), fur).box((-5.5, 0, -7), (11, 9, 6), ruff)
    n.box((-6, -1, -6.6), (12, 3, 11), tag)
    eye = ['kkkk', 'kbck', '.kkk']
    h = n.part('head', (0, -8, -4), (.3, 0, 0)).box((-8, -7, -9), (16, 13, 12), fur, decor=dict(front=eye_face(16, 13, ((2, 5, eye), (10, 5, ['kkkk', 'kcbk', 'kkk.'])), ((7, 1, ['rr', 'RR', 'rr', '.r']), (0, 9, ['ww', 'www', 'wwww']), (12, 9, ['..ww', '.www', 'wwww'])))))
    h.box((-3.5, -1, -17), (7, 6, 9), fur, decor=dict(front=['..kkk..', '..kkk..', 'w..k..w', 'wwwkwww'], left=['', '', '', '....wwwww', '..wwwwwww'], right=['', '', '', 'wwwww....', 'wwwwwww..']))
    j = h.part('jaw', (0, 4.4, -8), (.03, 0, 0)).box((-3, 0, -8), (6, 2, 10), pale, decor=dict(top=['.pppp.'] * 9))
    for x in (-2.6, 1.6): h.box((x, 4.6, -16.4), (1, 3, 1), pale, share='fang')
    for s in (-1, 1):
        e = h.part(side('ear', s), (5.4 * s, -6, -1), (-.1, -.15 * s, .2 * s)).box((-3.5, -9, -1.5), (7, 10, 3), fur, share='ear', mirror=s > 0, decor=dict(front=['', '...w...', '..www..', '..www..', '.wwwww.', '.wwwww.', '.wwwww.', '.wwwww.']))
        e.part(side('ear_tip', s), (0, -9, 0)).box((-2, -5, -1), (4, 5, 2), sock, share='eart', mirror=s > 0)
        for k, z in (('fore', -8), ('hind', 16)):
            l = t.part(side(k, s), (5.4 * s, 2, z)).box((-3, -4, -3.5), (6, 13, 7), fur, share='thigh' + k, mirror=s > 0)
            l.part(side(k + 'shin', s), (0, 8, 0)).box((-2, 0, -2), (4, 10, 4), sock, share='shin', mirror=s > 0).box((-2.6, 8, -5), (5, 2, 8), sock, share='paw', mirror=s > 0)
    for i in range(9): # a whole fan of tails, each with its flame
        a = (i - 4) / 4
        q = r.part(f'tail{i}', (a * 3, -5 + abs(a) * 3, 7), (.95 - abs(a) * .55, a * .95, 0)).box((-1.5, -1.5, 0), (3, 3, 8), fur, share='ta')
        q = q.part(f'tailb{i}', (0, 0, 7), (.12 + .1 * (i % 2), a * .2, 0)).box((-3, -3, 0), (6, 6, 12), fur, share='tb')
        q = q.part(f'tailc{i}', (0, 0, 11), (.2, 0, 0)).box((-2.5, -2.5, 0), (5, 5, 6), pale, share='tc')
        q.part(f'flame{i}', (0, 0, 6)).box((-1.5, -1.5, 0), (3, 3, 4), flame, share='fl').box((-.5, -.5, 4), (1, 1, 3), flame, share='flt')
    return m

def tentacles(at, n, radius, mats, lengths, width, tilt, sucker=None, name='arm', skip=()):
    """A crown of jointed arms hanging from `at`; parts arm0 > armb0 > armc0 ..."""
    for i in range(n):
        a = 2 * math.pi * (i + .5) / n
        if i in skip: continue
        p = at.part(f'{name}{i}', (round(math.sin(a) * radius, 2), 0, round(-math.cos(a) * radius, 2)), (0, -a, 0)).part(f'{name}t{i}', (0, 0, 0), (-tilt, 0, 0))
        w = width
        for k, l in enumerate(lengths):
            if k: p = p.part(f'{name}{"abcd"[k]}{i}', (0, lengths[k - 1] - 1, 0), ((.2, .45, .6)[k - 1], 0, 0))
            p.box((-w / 2, 0, -w / 2), (w, l, w), mats[min(k, len(mats) - 1)], share=f'{name}{k}', decor=dict(back=sucker) if sucker else None)
            w = max(1, w - 1)

def squid():
    m = Model('squid', dict(k='0a0a12', y='ffc83a*', Y='c87a10*', w='fff0c0*', s='c09a9a', S='8a5a62', b='1a2a5a'))
    skin = mat('141c34 1e2a4c 2c3c66 3e5080 52669a', 'slime', contrast=.7, spots='1a2444 46588c')
    pale = mat('5a4a62 7a6680 9a86a0 b8a6bc', 'slime', contrast=.5)
    scar = mat('6a4450 8a5a64 aa7a80', contrast=.5)
    beak = mat('0e0c10 201c24 38323e 544c5c', 'chitin', contrast=.4, edge=.2)
    t = m.root.part('trunk', (0, -34, 0))
    mt = t.part('mantle').box((-12, -26, -11), (24, 26, 22), skin).box((-9, -36, -8), (18, 11, 16), skin).box((-5, -43, -5), (10, 8, 10), skin).box((-12.5, -8, -11.5), (25, 4, 23), pale)
    mt.box((-9, -18, -11.6), (3, 12, 1), scar).box((5, -30, -8.5), (2, 8, 1), scar)
    for s in (-1, 1): mt.part(side('fin', s), (8 * s, -32, 0), (0, 0, .35 * s)).box(((0 if s > 0 else -14), -8, -1), (14, 18, 2), skin, share='fin', mirror=s > 0)
    eye = ['.kkkkkk.', 'kyyyyyyk', 'kywkkyYk', 'kykkkkYk', 'kykkkkYk', 'kyYkkYYk', 'kYYYYYYk', '.kkkkkk.']
    h = t.part('head').box((-10, 0, -9), (20, 12, 18), skin).box((-8, 10, -7), (16, 4, 14), pale)
    for s in (-1, 1): h.part(side('eye', s), (9.5 * s, 4, -2), (0, 0, 0)).box((-2 if s > 0 else -3, -4, -4), (5, 8, 8), skin, share='eye', mirror=s > 0, decor=dict(left=eye, right=eye))
    h.part('jaw', (0, 13, 0)).box((-3, 0, -3), (6, 6, 6), beak).box((-2, 5, -2), (4, 3, 3), beak)
    sk = ['.ss.', 'sSSs', '.ss.', ''] * 5
    tentacles(h.part('crown', (0, 12, 0)), 8, 6.5, (skin, skin, pale), (14, 13, 12), 5, .5, sk)
    for s in (-1, 1): # two long feeders with a club at the end
        f = h.part(side('feeler', s), (8 * s, 11, -5), (-.5, 0, -.35 * s)).box((-1, 0, -1), (2, 20, 2), pale, share='fe1')
        f = f.part(side('feelerb', s), (0, 19, 0), (.9, 0, .2 * s)).box((-1, 0, -1), (2, 18, 2), pale, share='fe2')
        f.part(side('club', s), (0, 17, 0), (-.5, 0, 0)).box((-3, 0, -2), (6, 11, 3), skin, share='club', decor=dict(front=['.ssss.', 'sSSSSs', 'sSssSs', '.ssss.', 'sSSSSs', '.ssss.', 'sSssSs', '.ssss.', '.sSSs.', '..ss..'])).box((-1, 10, -4), (2, 2, 3), beak, share='hook')
    return m

def glow_squid():
    m = Model('glow_squid', dict(k='06181a', c='7affe8*', C='2ac8b0*', w='e8fffa*', p='ff8ad8*', g='1a8a80*'))
    skin = mat('0a3a40 12545a 1c7276 2c9492 46b8ac', 'slime', contrast=.7, spots='7affe8 2ac8b0', glow=False)
    web = mat('0c2a34 143c48 1e5260 2c6c78', 'slime', contrast=.6, alpha=235)
    lamp = mat('2ac8b0 5ae8d0 a8fff0 f0fffc', 'slime', contrast=.6, glow=True)
    stalk = mat('12545a 1c7276 2c9492', contrast=.5)
    dots = lambda w, h, k: [''.join('c' if (x * 7 + y * 13 + k) % 23 == 0 else 'C' if (x * 5 + y * 11 + k) % 31 == 0 else '.' for x in range(w)) for y in range(h)]
    t = m.root.part('trunk', (0, -32, 0))
    mt = t.part('mantle').box((-10, -22, -10), (20, 22, 20), skin, decor=dict(front=dots(20, 22, 0), back=dots(20, 22, 5), left=dots(20, 22, 9), right=dots(20, 22, 3))).box((-7, -30, -7), (14, 9, 14), skin, decor=dict(front=dots(14, 9, 2), back=dots(14, 9, 7), left=dots(14, 9, 4), right=dots(14, 9, 11)))
    for i, (y, w) in enumerate(((-6, 21), (-13, 21))): mt.box((-w / 2, y, -w / 2), (w, 2, w), lamp)
    for s in (-1, 1): mt.part(side('fin', s), (9 * s, -20, 0), (0, 0, -.3 * s)).box(((0 if s > 0 else -13), -3, -1), (13, 12, 1), web, share='fin', mirror=s > 0, decor=dict(front=['.' * 13, 'c.c.c.c.c.c.c']))
    l = mt.part('lure', (0, -28, -5), (.5, 0, 0)).box((-1, -14, -1), (2, 14, 2), stalk).part('lure2', (0, -13, 0), (1.5, 0, 0)).box((-1, -13, -1), (2, 13, 2), stalk)
    l.part('lamp', (0, -14, 0)).box((-4, -5, -4), (8, 8, 8), lamp)
    h = t.part('head').box((-9, 0, -9), (18, 9, 18), skin)
    eye = ['.kkkkk.', 'kwwCCCk', 'kwCkkCk', 'kCkkkkk', 'kCkkkkk', 'kCCkkCk', '.kkkkk.']
    for s in (-1, 1): h.part(side('eye', s), (6 * s, 3, -8.5), (0, -.35 * s, 0)).box((-3.5, -3.5, -2), (7, 7, 4), skin, share='eye', mirror=s > 0, decor=dict(front=eye))
    h.part('jaw', (0, 9, 0)).box((-2.5, 0, -2.5), (5, 5, 5), mat('06181a 0e2a2e 1a4448', 'chitin'))
    cr = h.part('crown', (0, 8, 0))
    tentacles(cr, 8, 7, (skin, skin, lamp), (12, 11, 6), 4, .75)
    for i in range(8): # the cloak between the arms
        a = 2 * math.pi * i / 8
        cr.part(f'web{i}', (round(math.sin(a) * 7, 2), 0, round(-math.cos(a) * 7, 2)), (0, -a, 0)).part(f'cloak{i}', (0, 0, 0), (-.7, 0, 0)).box((-5, 0, -.5), (10, 13, 1), web, share='cloak', decor=dict(front=['', '', '', '', '', '', '', '', '', '', 'c...c...c.', '.C.C.C.C.C'], back=['', '', '', '', '', '', '', '', '', '', 'c...c...c.', '.C.C.C.C.C']))
    return m

def dolphin():
    m = Model('dolphin', dict(k='0c1218', w='eaf4fa', c='6af0ff*', C='2ab0d8*', r='8a4a52', p='9a5a66', o='ff9a4a'))
    hide = mat('2e4458 40607a 567c98 7298b2 90b4ca', contrast=.4, spots='4a6c88')
    pale = mat('90a8b4 b0c6d0 cee0e6 e8f4f6', contrast=.35)
    coral = mat('8a2a3a c04a4e e87a6a ffb098', 'chitin', contrast=.6, spots='ffd2a8')
    barn = mat('7a766a 9e9a8c c2beb0 e2dfd4', contrast=.5)
    tooth = mat('c4b99d e4dcc4 f7f2e2', contrast=.3)
    ring = mat('1a90b8 3ac0e0 8af0ff e0ffff', 'slime', contrast=.6, glow=True)
    t = m.root.part('trunk', (0, -14, 0))
    be = t.part('belly').box((-9, -9, -8), (18, 17, 22), hide).box((-8, 6, -8), (16, 4, 22), pale)
    be.part('dorsal', (0, -8, 2), (-.45, 0, 0)).box((-1.5, -13, -4), (3, 14, 10), hide, decor=dict(left=['_____.....', '____......', '___......_', '...', '__________'[:0]], right=['.....____.'[:0], '', '_..', '', ''])).box((-1, -18, 0), (2, 6, 5), hide)
    ch = be.part('chest', (0, 0, -7)).box((-8.5, -8, -9), (17, 15, 10), hide).box((-7.5, 5, -9), (15, 3, 10), pale)
    h = ch.part('head', (0, -1, -8)).box((-7, -7, -11), (14, 13, 12), hide, decor=dict(left=['', '', '', '', '', '......kk....', '.....kcwk...', '......kk....', '', 'ww........ww', 'wwwwwwwwwwww'], right=['', '', '', '', '', '....kk......', '...kwck.....', '....kk......', '', 'ww........ww', 'wwwwwwwwwwww']))
    h.part('melon', (0, -4, -10)).box((-5, -5, -3), (10, 9, 5), hide).box((-3, -3, -3.6), (6, 6, 1), ring)
    h.box((-3, 0, -21), (6, 4, 11), hide, decor=dict(front=['.kkkk.', '', 'w.ww.w', 'w.ww.w']))
    for x in (-2.6, 1.6): h.box((x, 3.6, -20), (1, 2, 8), tooth, share='teeth')
    h.part('jaw', (0, 4, -9), (.04, 0, 0)).box((-2.5, 0, -10), (5, 3, 12), pale, decor=dict(top=['.ppp.'] * 11))
    for s in (-1, 1): ch.part(side('fin', s), (8 * s, 4, -3), (.1, -.4 * s, .45 * s)).box(((0 if s > 0 else -15), -1, -3), (15, 2, 7), hide, share='fin', mirror=s > 0)
    for i, (x, y, z, r) in enumerate(((5, -9, -4, .3), (-6, -8, 4, -.4), (3, -9, 10, .5))): be.part(f'coral{i}', (x, y, z), (0, i, r)).box((-1, -6, -1), (2, 7, 2), coral, share='co').box((0, -9, -1), (2, 5, 2), coral, share='cob').box((-3, -5, 0), (2, 4, 2), coral, share='coc')
    for x, y, z in ((8, 1, 2), (-10, -3, 8), (8, -5, 7), (-10, 3, -4)): be.box((x, y, z), (2, 3, 3), barn, share='barn')
    a = be.part('tail1', (0, -1, 13)).box((-7, -6, 0), (14, 12, 12), hide).box((-6, 4, 0), (12, 3, 12), pale)
    b = a.part('tail2', (0, 0, 11)).box((-4.5, -4, 0), (9, 8, 12), hide)
    b.part('fluke', (0, 0, 11)).box((-15, -1, 0), (30, 2, 9), hide, decor=dict(top=['........' + '_' * 0, '', '', '', '', '...........______...'[:0], '_____________....______________'[:0], '__...........____...........__', '____........______........____']))
    return m

def pufferfish():
    m = Model('pufferfish', dict(k='1a1408', w='fff8e0', y='ffe04a*', r='c84a2a', b='2a5a9a', p='a85a3a', o='d88a1a'))
    skin = mat('a86a10 d08e1c f0b42e ffd24a ffe88a', contrast=.5, spots='8a5210 b87818')
    pale = mat('b0a888 d2cba8 ece6cc fbf8e8', contrast=.4)
    fin = mat('a8480e d06a1a f0922e ffbc5a', strips=True, contrast=.6)
    spike = mat('6a4a1a 9a7a3a cab070 f4e6b8', contrast=.4)
    tooth = mat('c4b99d e4dcc4 f7f2e2', contrast=.3)
    t = m.root.part('trunk', (0, -20, 0))
    b = t.part('ball').box((-13, -13, -13), (26, 26, 26), skin, decor=dict(front=[''] * 7 + ['..kkkk..............kkkk..', '.kwwyyk............kyywwk.', '.kwkkyk............kykkwk.', '.kykkyk............kykkyk.', '.kyyyyk............kyyyyk.', '..kkkk..............kkkk..'], top=['...oo.....oooo......oo....', '..oooo...oooooo....oooo...', '...oo.....oooo......oo....', '', '....oooo........oooo......', '...oooooo......oooooo.....', '....oooo........oooo......'] * 3))
    b.box((-12, 6, -13.4), (24, 8, 26), pale)
    b.part('mouth', (0, 4, -13)).box((-4, -3, -3), (8, 5, 4), skin).box((-3, -1, -3.6), (6, 2, 1), tooth).part('jaw', (0, 2, -1)).box((-3.5, 0, -3), (7, 3, 4), skin).box((-2.5, -1, -2.6), (5, 2, 1), tooth)
    k = 0
    for nx, ny, nz in ((0, -1, 0), (0, 1, 0), (1, 0, 0), (-1, 0, 0), (0, 0, 1), (0, 0, -1)):
        for u, v in ((-8, -8), (8, -8), (0, 0), (-8, 8), (8, 8)):
            if nz == -1 and (u, v) != (0, 0): v = -11 if v < 0 else 11
            if (nx, ny, nz) == (0, 0, -1) and u == 0: v = -6
            p = (nx * 12.6 or u, ny * 12.6 or (v if nx or nz else 0), nz * 12.6 or (v if ny else (u if nx else 0)))
            if nx: p = (nx * 12.6, v, u)
            f = lambda q: (q[0] / 13, q[1] / 13, q[2] / 13)
            dx, dy, dz = p[0] / 16 + nx, p[1] / 16 + ny, p[2] / 16 + nz; n = math.sqrt(dx * dx + dy * dy + dz * dz)
            rot = (math.asin(max(-1, min(1, -dz / n))) * -1, 0, 0)
            # a spike along -y turned to (dx, dy, dz): first about x, then about z
            rx, rz = math.asin(-dz / n), math.atan2(dx, -dy)
            b.part(f'spk{k}', p, (rx, 0, rz)).box((-1, -8, -1), (2, 8, 2), spike, share='spk').box((-.5, -11, -.5), (1, 4, 1), spike, share='spkt'); k += 1
    b.part('dorsal', (0, -12, 6), (-.5, 0, 0)).box((-1, -9, -1), (2, 10, 8), fin)
    for s in (-1, 1): b.part(side('fin', s), (12 * s, 1, -2), (0, -.4 * s, 0)).box(((0 if s > 0 else -9), -4, -1), (9, 9, 2), fin, share='fin', mirror=s > 0)
    b.part('tail1', (0, 0, 12)).box((-3, -3, 0), (6, 6, 5), skin).part('fluke', (0, 0, 4)).box((-1, -7, 0), (2, 14, 9), fin)
    return m

def turtle():
    m = Model('turtle', dict(k='10140c', w='f0f4d8', y='ffd23a*', Y='c88a10*', g='2e5a24', G='1c3c18', l='8ac850', r='8a4a3a'))
    skin = mat('2e4a22 44682e 5e8a40 7aa858 98c474', 'chitin', contrast=.55, spots='38582a')
    pale = mat('8a8a5a aaaa76 c8c896 e2e2b8', contrast=.4)
    shell = mat('2a2a14 42401e 5e5a2a 7c7638 9c944c', 'chitin', contrast=.7, edge=.25)
    scute = mat('1e3a1a 2e5626 447838 5e9a4c 82bc68', 'chitin', contrast=.6, edge=.3)
    moss = mat('16380e 245618 367a26 50a03a', 'fur', contrast=.8, tear=4)
    beak = mat('3a3420 5a5232 7c7248 a09664', contrast=.4, edge=.2)
    claw = mat('2c251e 463b30 675847', contrast=.4)
    spike = mat('4a4628 6e683c 989056 c8c080', contrast=.4)
    t = m.root.part('trunk', (0, -13, 2))
    sh = t.part('shell').box((-18, -6, -17), (36, 8, 36), shell).box((-15, -13, -14), (30, 8, 30), scute, decor=dict(top=[('.' * 14 + 'GG' + '.' * 14) if y % 10 else 'G' * 30 for y in range(30)])).box((-10, -18, -9), (20, 6, 20), scute, decor=dict(top=['.........GG.........' if y % 7 else 'G' * 20 for y in range(20)]))
    sh.box((-13, -14.5, 4), (11, 3, 11), moss).box((4, -19, -6), (7, 3, 9), moss).box((8, -14.5, 6), (8, 4, 7), moss)
    for i, (z, h) in enumerate(((-9, 5), (-2, 8), (5, 9), (12, 6))): sh.part(f'ridge{i}', (0, -16 if 0 < i < 3 else -12, z), (-.35, 0, 0)).box((-1.5, -h, -2), (3, h, 5), spike, share=f'rd{i}')
    for i, (x, z, r) in enumerate(((-17, -12, -1), (-18, 0, -1), (-17, 12, -1), (17, -12, 1), (18, 0, 1), (17, 12, 1))): sh.part(f'edge{i}', (x, -3, z), (0, 0, 1.2 * r)).box((-1.5, -6, -1.5), (3, 6, 3), spike, share='edge')
    t.part('plastron', (0, 2, 0)).box((-15, -1, -15), (30, 5, 31), pale)
    n = t.part('neck', (0, -1, -15), (-.1, 0, 0)).box((-6, -5, -9), (12, 11, 12), skin)
    eye = ['kkkk', 'kyyk', 'kkYk', '.kk.']
    h = n.part('head', (0, -2, -8), (.05, 0, 0)).box((-8, -8, -13), (16, 13, 14), skin, decor=dict(left=eye_face(14, 13, ((5, 3, eye),)), right=eye_face(14, 13, ((5, 3, ['kkkk', 'kyyk', 'kYkk', '.kk.']),)), front=['', '..GGGG....GGGG..', '...kkkk..kkkk...', '...kyYk..kYyk...'])).box((-7, -9, -8), (14, 2, 8), scute)
    h.box((-5, -3, -17), (10, 8, 5), beak, decor=dict(front=['', '..k....k..', '', '', '....kk....'])).box((-2, 4, -17), (4, 3, 2), beak)
    h.part('jaw', (0, 4, -9), (.05, 0, 0)).box((-5.5, 0, -7), (11, 4, 14), beak, decor=dict(top=['.rrrrrrrrr.'] * 12))
    for s in (-1, 1):
        f = t.part(side('fore', s), (14 * s, 0, -11), (0, .35 * s, 0)).box((-5, -4, -5), (10, 11, 10), skin, share='fore', mirror=s > 0)
        f = f.part(side('foreshin', s), (2 * s, 6, 0), (0, 0, -.25 * s)).box((-4, 0, -6), (8, 7, 12), skin, share='fsh', mirror=s > 0).box((-4.5, 5, -8), (9, 3, 13), scute, share='fpaw', mirror=s > 0)
        for i in range(3): f.box((-4 + i * 3, 6, -10), (2, 2, 3), claw, share='claw')
        g = t.part(side('hind', s), (12 * s, 0, 13), (0, -.3 * s, 0)).box((-4, -3, -4), (8, 9, 9), skin, share='hind', mirror=s > 0)
        g.part(side('hindshin', s), (1 * s, 5, 1)).box((-3.5, 0, -4), (7, 8, 9), skin, share='hsh', mirror=s > 0).box((-4, 6, -6), (8, 2, 11), scute, share='hpaw', mirror=s > 0)
    t.part('tail1', (0, -1, 17), (-.35, 0, 0)).box((-3, -2, 0), (6, 5, 8), skin).part('tail2', (0, 0, 7)).box((-2, -1, 0), (4, 3, 7), skin)
    return m

def ink_bomb():
    m = Model('ink_bomb', {}); m.root.pivot = (0, 0, 0)
    a = mat('06070c 10121c 1c2032 2c324c', 'slime', contrast=.8)
    m.root.box((-3.5, -3.5, -3.5), (7, 7, 7), a).box((-2, -2, 3), (4, 4, 5), a).box((-1, -1, 7), (2, 2, 5), a).box((-4.5, -1.5, -2), (9, 3, 4), a)
    return m

def glow_orb():
    m = Model('glow_orb', {}); m.root.pivot = (0, 0, 0)
    a = mat('2ac8b0 5ae8d0 a8fff0 f0fffc', 'slime', contrast=.6, glow=True)
    m.root.box((-2.5, -2.5, -2.5), (5, 5, 5), a).box((-1, -1, 2), (2, 2, 5), a)
    return m

def puffer_spine():
    m = Model('puffer_spine', {}); m.root.pivot = (0, 0, 0)
    a, b = mat('6a4a1a 9a7a3a cab070 f4e6b8', contrast=.4), mat('5a8a1a 8ac83a c8f07a')
    m.root.box((-1, -1, -4), (2, 2, 9), a).box((-.5, -.5, -8), (1, 1, 4), b)
    return m

def thrown_scute():
    m = Model('thrown_scute', {}); m.root.pivot = (0, 0, 0)
    a = mat('1e3a1a 2e5626 447838 5e9a4c 82bc68', 'chitin', contrast=.6, edge=.3)
    m.root.box((-5, -1, -3), (10, 2, 6), a).box((-3, -1, -5), (6, 2, 10), a, inflate=.05).box((-2, -2, -2), (4, 1, 4), a)
    return m

def cod():
    m = Model('cod', dict(k='14100a', w='f4eedc', y='ffd84a*', g='c8981e', G='ffe07a', r='a83a34', b='2a4a5a'))
    skin = mat('5a4428 7a6038 9c7e4e bca06a d8c48e', 'chitin', contrast=.55, spots='4a3620 6a5230')
    pale = mat('a89a7a c6ba9a e0d6ba f4eedc', contrast=.4)
    fin = mat('5a4428 7a6038 a08450 c4aa74', strips=True, contrast=.6)
    gold = mat('8a5a10 c8901e f0c040 ffe88a', 'chitin', contrast=.6, glow=True)
    barn = mat('7a766a 9e9a8c c2beb0 e2dfd4', contrast=.5)
    t = m.root.part('trunk', (0, -17, 0))
    be = t.part('belly').box((-7, -12, -8), (14, 22, 18), skin).box((-6, 8, -8), (12, 4, 18), pale)
    be.part('dorsal', (0, -11, 0), (-.3, 0, 0)).box((-1, -10, -7), (2, 11, 16), fin)
    be.box((-1, 11, -4), (2, 7, 9), fin)
    for x, y, z in ((6, -6, 1), (-8, 2, 5), (6, 4, -4), (-8, -8, -3)): be.box((x, y, z), (2, 3, 3), barn, share='barn')
    h = be.part('head', (0, 0, -8)).box((-6.5, -11, -12), (13, 13, 13), skin, decor=dict(left=['', '', '', '...kkkk', '..kyyyyk', '..kykkyk', '..kykkyk', '...kkkk', '', 'kkkkkkkk'], right=['', '', '', '......kkkk', '.....kyyyyk', '.....kykkyk', '.....kykkyk', '......kkkk', '', '.....kkkkkkkk']))
    h.box((-5, -7, -16), (10, 8, 5), skin)
    h.part('jaw', (0, 2, -4), (.12, 0, 0)).box((-5.5, 0, -11), (11, 5, 14), pale, decor=dict(top=['.rrrrrrrrr.'] * 12)).box((-1, 4, -10), (2, 6, 2), skin)
    c = h.part('crown', (0, -11, -5)).box((-5, -2, -5), (10, 3, 10), gold)
    for i, (x, z) in enumerate(((-5, -5), (3, -5), (-5, 3), (3, 3), (-1, -5), (-1, 3))): c.box((x, -6 if i < 4 else -7, z), (2, 5, 2), gold, share='tip')
    for s in (-1, 1): be.part(side('fin', s), (6.5 * s, 3, -5), (0, -.5 * s, .2 * s)).box(((0 if s > 0 else -11), -4, -1), (11, 9, 2), fin, share='fin', mirror=s > 0)
    a = be.part('tail1', (0, -1, 9)).box((-5, -8, 0), (10, 15, 11), skin)
    b = a.part('tail2', (0, 0, 10)).box((-3, -5, 0), (6, 9, 8), skin)
    b.part('fluke', (0, 0, 7)).box((-1, -12, 0), (2, 11, 12), fin).box((-1, 0, 0), (2, 11, 12), fin).box((-1, -2, 0), (2, 4, 7), fin)
    for i in range(6): # the school that keeps circling round its king
        f = t.part(f'fish{i}', (0, -9 + (i * 7) % 20, 0), (0, i * math.pi / 3, 0)).part(f'fishb{i}', (0, 0, -21), (0, 0, 0))
        f.box((-4, -2, -1), (8, 4, 3), skin, share='small', decor=dict(front=['..k', '.k.'])).part(f'fisht{i}', (4, 0, .5)).box((0, -2, -.5), (4, 4, 1), fin, share='smallt')
    return m

def salmon():
    m = Model('salmon', dict(k='160c0a', w='f2e8dc', y='ffcc3a*', r='7a1a1a', c='6ae0ff*'))
    skin = mat('6a1c1c 8e2a28 b03e36 cc5a4a e08070', 'chitin', contrast=.55, spots='5a1416 7a2422')
    head = mat('26342a 38503e 4e6c54 6c8c70 90ac90', 'chitin', contrast=.55, spots='1e2a22')
    pale = mat('a88a7a c8ac9a e2ccba f4e6d8', contrast=.4)
    fin = mat('3a1414 5e201e 84302a a8483c', strips=True, contrast=.6)
    tooth = mat('c4b99d e4dcc4 f7f2e2', contrast=.3)
    t = m.root.part('trunk', (0, -15, 0))
    be = t.part('belly').box((-6, -10, -10), (12, 18, 20), skin).box((-5, 6, -10), (10, 4, 20), pale)
    be.part('hump', (0, -8, -3), (.12, 0, 0)).box((-4, -6, -7), (8, 7, 13), skin)
    be.part('dorsal', (0, -13, 0), (-.4, 0, 0)).box((-1, -9, -3), (2, 10, 10), fin)
    be.box((-1, 9, 3), (2, 6, 7), fin)
    h = be.part('head', (0, -1, -10)).box((-5, -8, -11), (10, 13, 12), head, decor=dict(left=['', '', '..kkkk', '.kyyyyk', '.kykkyk', '..kkkk', '', '', '', 'kkkkkkkkk'], right=['', '', '......kkkk', '.....kyyyyk', '.....kykkyk', '......kkkk', '', '', '', '...kkkkkkkkk']))
    h.box((-3, -4, -19), (6, 6, 9), head).part('hook', (0, 1, -18), (.5, 0, 0)).box((-2, -1, -4), (4, 7, 4), head)
    for x in (-2.8, 1.8): h.box((x, 1.6, -18), (1, 3, 9), tooth, share='teeth')
    j = h.part('jaw', (0, 4, -6), (.2, 0, 0)).box((-3.5, 0, -11), (7, 4, 14), pale, decor=dict(top=['.rrrrr.'] * 13)).part('kype', (0, 1, -10), (-.6, 0, 0)).box((-2, -6, -3), (4, 8, 4), head)
    for x in (-1.8, .8): j.box((x, -9, -2), (1, 4, 2), tooth, share='fang')
    for s in (-1, 1):
        be.part(side('fin', s), (5.5 * s, 4, -6), (0, -.5 * s, .35 * s)).box(((0 if s > 0 else -13), -1, -4), (13, 2, 8), fin, share='fin', mirror=s > 0)
        for i, (y, z) in enumerate(((-5, -4), (0, 2), (-4, 6))): be.box((5.4 * s - .5, y, z), (1, 2, 6), mat('2a90c0 6ae0ff c0f6ff', 'slime', glow=True), share='line')
    a = be.part('tail1', (0, -1, 9)).box((-4.5, -7, 0), (9, 14, 13), skin).part('tail2', (0, 0, 12)).box((-3, -5, 0), (6, 10, 11), skin)
    a.part('fluke', (0, 0, 10)).box((-1, -13, 0), (2, 26, 6), fin).box((-1, -13, 6), (2, 9, 6), fin, share='fk').box((-1, 4, 6), (2, 9, 6), fin, share='fk')
    return m

def tropical_fish(skin=''):
    base, band, frill = {'': ('b84a0e e0661a ff8a34 ffae5e', 'c8c0b4 e4ded4 f8f4ee ffffff', '8a2a0a c04a14 f07a30 ffa860'),
        '_blue': ('10348a 1c50c0 2f74ea 62a0ff', '0c0e1e 181c34 282e50 3c4470', 'c89a10 f0c020 ffe04a fff08a'),
        '_yellow': ('c09a0a e8c010 ffe030 fff07a', '3a1450 5a2478 7c3aa0 a45ac8', '5a2478 8a3ab0 b85ae0 dc90ff')}[skin]
    m = Model('tropical_fish', dict(k='0c0a10', w='ffffff', c='8affff*', r='8a2a3a'))
    a, b, f = mat(base, 'chitin', contrast=.4), mat(band, 'chitin', contrast=.35), mat(frill, strips=True, contrast=.6)
    thorn = mat(frill, 'slime', contrast=.6, glow=True)
    t = m.root.part('trunk', (0, -20, 0))
    be = t.part('belly').box((-5, -15, -5), (10, 30, 6), a).box((-5.5, -16, 1), (11, 32, 6), b).box((-4.5, -14, 7), (9, 28, 6), a)
    d = be.part('dorsal', (0, -14, 1), (-.25, 0, 0)).box((-1, -10, -5), (2, 11, 12), f)
    d.part('streamer', (0, -9, 4), (-.7, 0, 0)).box((-1, -16, -1), (2, 17, 4), f)
    e = be.part('anal', (0, 14, 1), (.25, 0, 0)).box((-1, 0, -5), (2, 11, 12), f)
    e.part('streamer2', (0, 9, 4), (.7, 0, 0)).box((-1, 0, -1), (2, 13, 4), f)
    for i, y in enumerate((-6, -9, -12)): be.box((-1.5, -22 + i, -5 + i * 4), (3, 6, 2), thorn, share='thorn')
    h = be.part('head', (0, 0, -5)).box((-4.5, -11, -8), (9, 22, 9), a, decor=dict(left=['', '', '', '.kkkkk', '.kcccck', '.kckkck', '.kckkck', '.kcccck', '..kkkk'], right=['', '', '', '...kkkkk', '..kcccck', '..kckkck', '..kckkck', '..kcccck', '...kkkk'])).box((-5, -12, -2), (10, 24, 2), b)
    h.box((-3, -3, -14), (6, 7, 7), a, decor=dict(front=['', '', '.wwww.', '.kkkk.']))
    h.part('jaw', (0, 4, -7), (.15, 0, 0)).box((-2.5, 0, -6), (5, 3, 8), b)
    for s in (-1, 1): be.part(side('fin', s), (5 * s, 2, 0), (0, -.6 * s, 0)).box(((0 if s > 0 else -11), -5, -1), (11, 11, 2), f, share='fin', mirror=s > 0)
    q = be.part('tail1', (0, 0, 12)).box((-3, -7, 0), (6, 14, 6), b)
    for s in (-1, 1): q.part(side('blade', s), (3 * s, 0, 2), (0, .5 * s, 0)).box((-.5 if s > 0 else -.5, -3, 0), (1, 6, 8), mat('9aa4b0 c8d2dc eef6ff', contrast=.4), share='blade')
    q.part('fluke', (0, 0, 5)).box((-1, -12, 0), (2, 24, 9), f).box((-1, -15, 7), (2, 7, 9), f, share='fk').box((-1, 8, 7), (2, 7, 9), f, share='fk')
    return m
tropical_fish.skins = ('', '_blue', '_yellow')

def axolotl():
    m = Model('axolotl', dict(k='1a1018', w='ffffff', p='ff7ab0', P='c84a86', c='ffd0ec*', r='a83a6a'))
    skin = mat('c06a92 dc8ab0 f0a8c8 fcc6dc ffe2ee', 'slime', contrast=.45, spots='d07aa0 b85a86')
    pale = mat('e0b0c4 f0ccd8 fae2ea fff4f8', contrast=.35)
    gill = mat('7a1a4a a82a66 d84a8a ff7ab4', 'fur', contrast=.7, tear=5)
    glow = mat('6a1a42 942c62 b8447e', 'slime', contrast=.6, glow=True)
    claw = mat('8a4a66 b06a88 d090a8', contrast=.4)
    t = m.root.part('trunk', (0, -12, 0))
    be = t.part('belly').box((-9, -6, -13), (18, 13, 28), skin).box((-8, 5, -13), (16, 4, 28), pale)
    be.part('crest', (0, -6, 2)).box((-1, -5, -12), (2, 6, 26), gill)
    n = be.part('neck', (0, 0, -12)).box((-8, -5, -4), (16, 11, 6), skin)
    h = n.part('head', (0, 0, -3)).box((-12, -8, -16), (24, 12, 17), skin, decor=dict(front=['', '', '.kkk................kkk.', 'kkwkk..............kkwkk', 'kkkkk..............kkkkk', '.kkk................kkk.', '', '', '..ppp..............ppp..', '....kkkkkkkkkkkkkkkk....'], left=['', '.kkkk', '.kwwk', '.kkkk', '.kkkk'], right=['', '............kkkk.', '............kwwk.', '............kkkk.', '............kkkk.']))
    h.part('jaw', (0, 4, -2), (.05, 0, 0)).box((-11, 0, -13), (22, 5, 15), pale, decor=dict(top=['.' + 'r' * 20 + '.'] * 14))
    for s in (-1, 1):
        for i, (y, z, r) in enumerate(((-6, 0, .75), (-1, 0, .15), (3, 0, -.45))):
            g = h.part(side(f'gill{i}', s), (11 * s, y, z), (0, -.5 * s, -r * s)).box(((0 if s > 0 else -15), -2, -1), (15, 4, 2), glow, share='gillb', mirror=s > 0)
            g.box(((3 if s > 0 else -15), -6, -.5), (12, 5, 1), gill, share='gillf', mirror=s > 0).box(((3 if s > 0 else -15), 1, -.5), (12, 5, 1), gill, share='gillf2', mirror=s > 0)
        f = be.part(side('fore', s), (8 * s, 4, -8), (.2, 0, -.25 * s)).box((-3, -2, -3), (6, 10, 6), skin, share='fore', mirror=s > 0)
        f = f.part(side('foreshin', s), (0, 7, 0), (-.2, 0, .25 * s)).box((-2.5, 0, -2.5), (5, 3, 5), skin, share='fsh').box((-4, 1, -8), (8, 2, 9), claw, share='paw')
        g = be.part(side('hind', s), (8 * s, 4, 10), (-.2, 0, -.25 * s)).box((-3, -2, -3), (6, 10, 7), skin, share='hind', mirror=s > 0)
        g.part(side('hindshin', s), (0, 7, 0), (.2, 0, .25 * s)).box((-2.5, 0, -2.5), (5, 3, 5), skin, share='fsh').box((-4, 1, -8), (8, 2, 9), claw, share='paw')
    a = be.part('tail1', (0, -1, 14)).box((-4, -4, 0), (8, 9, 14), skin).box((-1, -10, 0), (2, 7, 14), gill)
    a.part('tail2', (0, 0, 13)).box((-2, -3, 0), (4, 6, 14), skin).box((-1, -11, 0), (2, 9, 15), gill).box((-1, 2, 0), (2, 6, 15), gill)
    return m

def tadpole():
    m = Model('tadpole', dict(k='0c0a08', w='f4ead2', y='ffc84a*', o='8a5a1a', g='6ab04a'))
    skin = mat('2a2016 40301e 5a442a 76603c 927a50', 'slime', contrast=.6, spots='1e160e 6a5434')
    web = mat('3a2c1c 564226 766038', 'slime', contrast=.6, alpha=225)
    gut = mat('6a4a2a 9a7a44 c8a868 e8d096', 'slime', contrast=.5)
    t = m.root.part('trunk', (0, -11, 0))
    b = t.part('ball').box((-10, -10, -12), (20, 18, 20), skin, decor=dict(left=['', '', '', '..kkkkk', '.kkyyykk', '.kyykyyk', '.kykkkyk', '.kyykyyk', '.kkyyykk', '..kkkkk'], right=['', '', '', '.............kkkkk', '............kkyyykk', '............kyykyyk', '............kykkkyk', '............kyykyyk', '............kkyyykk', '.............kkkkk'])).box((-8, 4, -10), (16, 6, 16), gut).box((-7, -8, 7), (14, 14, 5), skin)
    b.part('mouth', (0, 2, -12)).box((-5, -2, -2), (10, 4, 3), skin, decor=dict(front=['', '.kkkkkkkk.', 'kwkwkwkwkw'])).part('jaw', (0, 2, 0), (.1, 0, 0)).box((-4.5, 0, -2), (9, 3, 4), gut)
    for s in (-1, 1): # the legs it is about to need
        l = b.part(side('leg', s), (7 * s, 5, 7), (.6, 0, -.7 * s)).box((-1.5, 0, -1.5), (3, 7, 3), skin, share='leg').part(side('foot', s), (0, 6, 0), (-1, 0, 0)).box((-1, 0, -1), (2, 6, 2), skin, share='shin').box((-2, 5, -2), (4, 1, 4), web, share='toes')
        b.part(side('gill', s), (9.5 * s, 1, 0), (0, -.4 * s, .3 * s)).box(((0 if s > 0 else -6), -3, 0), (6, 6, 1), web, share='gill', mirror=s > 0)
    a = b.part('tail1', (0, -1, 11)).box((-3, -4, 0), (6, 8, 13), skin).box((-1, -9, 0), (2, 6, 13), web).box((-1, 3, 0), (2, 6, 13), web)
    c = a.part('tail2', (0, 0, 12)).box((-2, -3, 0), (4, 6, 13), skin).box((-1, -9, 0), (2, 7, 13), web).box((-1, 2, 0), (2, 7, 13), web)
    c.part('tail3', (0, 0, 12)).box((-1, -6, 0), (2, 12, 11), web)
    return m

def frog(skin=''):
    hide, belly, spot = {'': ('6a3a14 8e521e b2702e d09048 e8b272', 'b0a07a cabc96 e2d8b6 f4eed6', '5a2e10 a86428'),
        '_cold': ('24401c 365c28 4c7a38 689a4c 8cb86a', '8a9a72 a8b88e c6d4ae e0eccc', '1c3216 5e8c44'),
        '_warm': ('86806c a8a28c c8c2ac e0dcca f4f2e6', '8a2a6a b04a8c d076ae eaa6cc', '9a7a90 b8b098')}[skin]
    m = Model('frog', dict(k='100c08', w='ffffff', y='ffb02a*', Y='c86a10*', r='c84a5a', p='e87a8a'))
    s0 = mat(hide, 'slime', contrast=.6, spots=spot)
    s1 = mat(belly, contrast=.4)
    sac = mat(belly, 'slime', contrast=.5)
    tong = mat('9a2a3e c8485a e87080 ffa0a8', 'slime', contrast=.5)
    t = m.root.part('trunk', (0, -13, 3))
    be = t.part('belly', (0, 0, 0), (-.18, 0, 0)).box((-12, -8, -13), (24, 14, 26), s0).box((-11, 4, -13), (22, 5, 25), s1)
    for i, (x, z) in enumerate(((-7, 6), (3, 2), (-2, 9), (6, 8), (-9, -2))): be.box((x, -9.5, z), (4, 2, 4), s0, share='wart')
    h = be.part('head', (0, -4, -12), (.18, 0, 0)).box((-13, -7, -15), (26, 9, 17), s0)
    eye = ['.yyyyyy.', 'yyyyyyyy', 'ykkkkkky', 'ykkkkkky', 'yyYYYYyy', '.yYYYYy.']
    for s in (-1, 1): h.part(side('eye', s), (8 * s, -7, -5)).box((-4, -6, -4), (8, 7, 8), s0, share='eye', mirror=s > 0, decor=dict(front=eye, left=eye, right=eye))
    h.part('jaw', (0, 2, 1), (.02, 0, 0)).box((-12.5, 0, -15), (25, 5, 16), s1, decor=dict(top=['.' + 'r' * 23 + '.'] * 15)).part('sac', (0, 4, -8)).box((-9, -1, -6), (18, 6, 12), sac)
    h.part('tongue', (0, 1, 1)).box((-3, -1, -13), (6, 2, 14), tong)
    h.part('tip', (0, 1, -10)).box((-4, -2, -4), (8, 3, 5), tong)
    for s in (-1, 1):
        f = be.part(side('fore', s), (11 * s, 2, -8), (.35, 0, -.3 * s)).box((-3, -2, -3), (6, 10, 6), s0, share='fore', mirror=s > 0)
        f.part(side('foreshin', s), (0, 7, 0), (-.35, 0, .3 * s)).box((-2.5, 0, -2.5), (5, 5, 5), s0, share='fsh').box((-5, 4, -9), (10, 1, 11), s1, share='hand')
        g = be.part(side('hind', s), (11 * s, 0, 9), (-.75, .35 * -s, 0)).box((-3.5, -3, -4), (8, 16, 9), s0, share='hind', mirror=s > 0)
        g = g.part(side('hindshin', s), (0, 11, 2), (1.75, 0, 0)).box((-3, 0, -3), (6, 14, 6), s0, share='hsh')
        g.part(side('foot', s), (0, 12, 0), (-.82, 0, 0)).box((-5, 0, -12), (10, 2, 14), s1, share='web')
    return m
frog.skins = ('', '_cold', '_warm')

def cod_dart():
    m = Model('cod_dart', dict(k='14100a', y='ffd84a')); m.root.pivot = (0, 0, 0)
    a, b = mat('5a4428 7a6038 9c7e4e bca06a d8c48e', 'chitin', contrast=.55), mat('5a4428 7a6038 a08450 c4aa74', strips=True, contrast=.6)
    m.root.box((-1.5, -2, -4), (3, 4, 9), a, decor=dict(left=['.kk', '.yk'], right=['......kk.', '......ky.'])).box((-.5, -3, 4), (1, 6, 4), b).box((-.5, -4, -1), (1, 2, 4), b)
    return m

def coral_thorn():
    m = Model('coral_thorn', {}); m.root.pivot = (0, 0, 0)
    a, b = mat('8a2a0a c04a14 f07a30 ffa860', contrast=.4), mat('ffa860 ffd8a8 fff4e0', 'slime', glow=True)
    m.root.box((-1, -1, -3), (2, 2, 8), a).box((-.5, -.5, -7), (1, 1, 4), b).box((-2, -.5, 1), (4, 1, 2), a)
    return m

def bubble():
    m = Model('bubble', {}); m.root.pivot = (0, 0, 0)
    a = mat('6aa8e0 9accf4 c8e8ff f4fcff', 'slime', contrast=.7, alpha=130)
    m.root.box((-5, -5, -5), (10, 10, 10), a).box((-3, -3, -6), (6, 6, 12), a).box((-6, -3, -3), (12, 6, 6), a).box((-3, -6, -3), (6, 12, 6), a)
    return m

def jelly_glob():
    m = Model('jelly_glob', {}); m.root.pivot = (0, 0, 0)
    a, b = mat('8aa08a a8bca4 c8d8c0 e6f0dc', 'slime', contrast=.5, alpha=170), mat('0c0a08 1e1a14 2e281e')
    m.root.box((-1, -1, -2), (2, 2, 2), b).box((1, 0, 1), (2, 2, 2), b).box((-3, 1, 1), (2, 2, 2), b)
    m.root.box((-4, -4, -4), (8, 8, 8), a).box((-3, -3, 3), (6, 6, 3), a)
    return m

EQ_EYE = ['kkkk', 'kyyk', 'kYkk', '.kk.']

def eq_legs(t, rows, hide, shank, hoof, w=7, up=12, low=14):
    """Legs from the trunk down to the floor: 4 + up + low long; rows: (name, x, z)."""
    for k, x, z in rows:
        for s in (-1, 1):
            l = t.part(side(k, s), (x * s, 4, z)).box((-w / 2, -3, -4), (w, up + 4, 8), hide, share='thigh' + k[:4], mirror=s > 0)
            q = l.part(side(k + 'shin', s), (0, up, 0)).box((-2.5, 0, -2.5), (5, low - 2, 5), shank, share='shank', mirror=s > 0).box((-3.5, low - 4, -4), (7, 4, 7), hoof, share='hoof', mirror=s > 0)
            q.box((-3, low - 8, -3), (6, 5, 6), hide, share='fetlock', mirror=s > 0)

def eq_head(at, sfx, hide, dark, mane, ear, x=0, yaw=0, tilt=.5, eye=None, long=0):
    n = at.part('neck' + sfx, (x, -5, -6), (tilt, yaw, 0)).box((-4.5, -20, -6), (9, 25, 12), hide)
    if mane: n.part('mane' + sfx, (0, -10, 5)).box((-1.5, -13, 0), (3, 26, 5), mane)
    e = eye or EQ_EYE
    h = n.part('head' + sfx, (0, -19, 0), (.12, 0, 0)).box((-5, -7, -16 - long), (10, 11, 20 + long), hide, decor=dict(left=eye_face(20 + long, 11, ((11 + long, 3, e),)), right=eye_face(20 + long, 11, ((5, 3, [r[::-1] for r in e]),))))
    h.box((-4, -5, -22 - long), (8, 9, 7), dark, decor=dict(front=['', '', '.kk..kk.', '.kk..kk.']))
    h.part('jaw' + sfx, (0, 4, -3), (.04, 0, 0)).box((-3.5, 0, -18 - long), (7, 4, 19 + long), dark, decor=dict(top=['.ppppp.'] * 17))
    if mane: h.box((-2.5, -9, -6), (5, 4, 9), mane)
    for s in (-1, 1): h.part(side('ear' + sfx, s), (3.5 * s, -6, 2), (-.2, 0, .25 * s)).box((-1.5, -ear, -1), (3, ear + 1, 2), hide, share='ear' + sfx, mirror=s > 0, decor=dict(front=['', *['.p.'] * (ear - 2)]))
    return n, h

def eq_body(m, hide, w=18):
    t = m.root.part('trunk', (0, -30, 1))
    be = t.part('belly').box((-w / 2, -9, -9), (w, 18, 22), hide)
    be.part('rump', (0, -1, 12)).box((-w / 2 - .5, -9, 0), (w + 1, 19, 11), hide)
    ch = be.part('chest', (0, -1, -8)).box((-w / 2 - 1, -10, -9), (w + 2, 20, 11), hide)
    return t, be, ch

def horse():
    m = Model('horse', dict(k='14100e', y='ffd45a*', Y='c88a20*', p='8a5a56', r='c8a040', R='f0d070'))
    hide = mat('4a2412 6a3820 8c4e2c ac683c c88650', 'fur', contrast=.5)
    mane = mat('120e0c 241c18 3a2e28 544438', 'fur', contrast=.8, tear=6, strips=True)
    dark = mat('241610 3a261c 52382a 6c4e3c', 'fur', contrast=.5)
    hoof = mat('6a4a10 a87c1e e0b83c ffe486', 'chitin', contrast=.6, glow=True)
    gold = mat('8a5a10 c8901e f0c040 ffe88a', contrast=.5, edge=.2)
    t, be, ch = eq_body(m, hide)
    eq_legs(t, (('fore', 7.5, -13), ('foreb', 6, -4), ('hindb', 6, 8), ('hind', 7.5, 17)), hide, dark, hoof)
    n, h = eq_head(ch, '', hide, dark, mane, 7)
    h.box((-5.5, -7.5, -7), (11, 12, 2), gold).box((-4.5, -5.5, -18), (9, 10, 2), gold) # a bridle that nobody took off again
    ch.box((-10.5, -4, -6), (21, 4, 3), gold)
    be.part('scar', (0, -9, 2)).box((-9.5, 2, -3), (19, 1, 9), mat('8a4a3e b06a58', contrast=.5))
    q = be.part('tail1', (0, -8, 22), (.45, 0, 0)).box((-2.5, -1, -2), (5, 14, 5), mane)
    q.part('tail2', (0, 12, 0), (-.2, 0, 0)).box((-3, 0, -2), (6, 16, 5), mane)
    for s in (-1, 1): h.part(side('rein', s), (5.2 * s, -1, -17), (1.1, 0, 0)).box((-.5, 0, -1), (1, 22, 2), dark, share='rein')
    return m

def donkey():
    m = Model('donkey', dict(k='14120f', y='ffd45a*', Y='c88a20*', p='a8766c', b='4a3018', B='6a4826', g='d8b050', w='f0ece0'))
    hide = mat('4a443e 665e56 847a70 a0968a bab0a4', 'fur', contrast=.5)
    pale = mat('a89e92 c2b8ac dad2c8 eee8e0', 'fur', contrast=.4)
    mane = mat('1c1816 302a26 463e38', 'fur', contrast=.8, tear=3, strips=True)
    hoof = mat('1a1614 2c2622 423a34', contrast=.4)
    crate = mat('4a2e14 6a4420 8c5e30 ac7a44', 'chitin', contrast=.55, edge=.25)
    rope = mat('8a7040 b0945a d0b67a', contrast=.6)
    iron = mat('4a4e54 6e747c 989fa8 c4cad0', contrast=.4, edge=.2)
    t, be, ch = eq_body(m, hide, 19)
    be.box((-8.5, 6, -9), (17, 4, 30), pale)
    eq_legs(t, (('fore', 7.5, -12), ('hind', 7.5, 17)), hide, pale, hoof, 8)
    n, h = eq_head(ch, '', hide, pale, mane, 15, tilt=.62, eye=['.kkk', 'kkkk', 'kyYk', '.kk.'])
    h.box((-5.5, -8, -9), (11, 2, 8), hide)
    be.box((-10, -10.5, -2), (20, 2, 14), mat('6a1e1e 8c2c28 ac4038 c86050', 'cloth', contrast=.5))
    for i, s in enumerate((-1, 1)):
        p = be.part(side('pack', s), (10 * s, -7, 5), (0, 0, -.06 * s)).box((0 if s > 0 else -11, -4, -9), (11, 16, 18), crate, share='pack', mirror=s > 0, decor=dict(left=['', '........gg........', '........gg........'], right=['', '........gg........', '........gg........']))
        p.box((-.5 if s > 0 else -11.5, 1, -9.5), (12, 2, 19), iron, share='band', mirror=s > 0).box((2 if s > 0 else -9, -9, -6), (7, 6, 12), mat('b0a07a cabc96 e2d8b6', 'cloth', contrast=.5), share='roll', mirror=s > 0)
        be.box((9.5 * s - .5, -9, 0), (1, 12, 2), rope, share='rope').box((9.5 * s - .5, -9, 9), (1, 12, 2), rope, share='rope')
    be.box((-10, -11, 0), (20, 1, 2), rope).box((-10, -11, 9), (20, 1, 2), rope)
    q = be.part('tail1', (0, -7, 22), (.35, 0, 0)).box((-1.5, -1, -1), (3, 14, 3), hide)
    q.part('tail2', (0, 12, 0), (-.1, 0, 0)).box((-2.5, 0, -2), (5, 8, 5), mane)
    return m

def mule():
    m = Model('mule', dict(k='14100e', y='ffd45a*', Y='c88a20*', c='9affd0*', C='2aa878*', p='8a5a56'))
    hide = mat('2a1810 42281a 5e3c28 7a5238 946a4a', 'fur', contrast=.5)
    grey = mat('4a443e 665e56 847a70 a0968a bab0a4', 'fur', contrast=.5)
    pale = mat('a89e92 c2b8ac dad2c8', 'fur', contrast=.4)
    dark = mat('1c120c 302018 463024', 'fur', contrast=.5)
    mane = mat('120e0c 241c18 3a2e28 544438', 'fur', contrast=.8, tear=5, strips=True)
    hoof = mat('1a1614 2c2622 423a34', contrast=.4)
    seam = mat('6a2a2a 8c4038 b06050', contrast=.6)
    t, be, ch = eq_body(m, hide, 21)
    ch.box((-1, -11, -10), (2, 22, 13), seam).box((-11.5, -6, -7), (9, 12, 8), grey)
    be.box((-1, -9.6, -9), (2, 1, 32), mane)
    eq_legs(t, (('fore', 8.5, -12), ('hind', 8.5, 17)), hide, dark, hoof, 8)
    eq_head(ch, '', hide, dark, mane, 8, x=6.5, yaw=-.3, tilt=.5)
    eq_head(ch, '2', grey, pale, mane, 15, x=-6.5, yaw=.3, tilt=.62, eye=['.kkk', 'kcck', 'kCkk', '.kk.'])
    q = be.part('tail1', (0, -7, 22), (.4, 0, 0)).box((-1.5, -1, -1), (3, 12, 3), hide)
    q.part('tail2', (0, 10, 0), (-.15, 0, 0)).box((-3, 0, -2), (6, 13, 5), mane)
    return m

def skeleton_horse():
    m = Model('skeleton_horse', dict(k='0a0c10', c='8af4ff*', C='3ab0e8*', w='ffffff*', p='3a3e46'))
    bone = mat('6e6c66 96948c bab8ae d8d6cc f0eee6', contrast=.45, edge=.16)
    dark = mat('2a2a2e 42424a 5c5c66', contrast=.5)
    glow = mat('2a80c8 5ac8f4 b0f4ff', 'slime', contrast=.7, glow=True)
    hoof = mat('1a2a4a 2a4a7a 4a80c0 9ad8ff', 'chitin', contrast=.6, glow=True)
    t = m.root.part('trunk', (0, -30, 1))
    be = t.part('belly').box((-2.5, -9, -9), (5, 5, 33), bone)
    for i in range(6): be.box((-1, -14 + abs(i - 2) // 2, -8 + i * 5), (2, 6, 2), bone, share=f'spine')
    be.box((-3, -3, -5), (6, 7, 14), glow)
    be.part('rump', (0, -4, 15)).box((-8, -4, 0), (16, 6, 9), bone).box((-6, 2, 2), (4, 6, 6), bone, share='hip').box((2, 2, 2), (4, 6, 6), bone, share='hip')
    ch = be.part('chest', (0, -1, -8)).box((-9, -10, -6), (18, 5, 9), bone).box((-2, 8, -8), (4, 3, 24), bone)
    for i in range(5):
        for s in (-1, 1):
            r = be.part(side(f'rib{i}', s), (2 * s, -7, -8 + i * 4.4), (0, 0, -.12 * s)).box((0 if s > 0 else -8, -1, -1), (8, 2, 2), bone, share='ribt', mirror=s > 0)
            r.box((6.5 if s > 0 else -8.5, 0, -1), (2, 15 - max(0, i - 2) * 3, 2), bone, share=f'ribs{max(0, i - 2)}', mirror=s > 0)
    for k, z in (('fore', -12), ('hind', 17)):
        for s in (-1, 1):
            l = t.part(side(k, s), (7 * s, 0, z)).box((-2, -1, -2), (4, 16, 4), bone, share='femur', mirror=s > 0).box((-3, 13, -3), (6, 4, 6), bone, share='knee')
            l.part(side(k + 'shin', s), (0, 16, 0)).box((-1.5, 0, -1.5), (3, 11, 3), bone, share='tibia').box((-3.5, 10, -4), (7, 4, 7), hoof, share='hoof')
    n = ch.part('neck', (0, -7, -5), (.5, 0, 0))
    for i in range(5): n.box((-2.5, -4 - i * 4, -2.5), (5, 3, 5), bone, share='vert').box((-1, -4 - i * 4, 2), (2, 2, 4), bone, share='vspine')
    n.part('mane', (0, -10, 5)).box((-1, -12, 0), (2, 22, 6), mat('2a80c8 5ac8f4 b0f4ff e8ffff', 'fur', contrast=.9, tear=6, strips=True, glow=True))
    e = ['kkkkk', 'kkCkk', 'kCwCk', 'kkCkk', 'kkkkk']
    h = n.part('head', (0, -19, 0), (.12, 0, 0)).box((-5, -7, -14), (10, 10, 18), bone, decor=dict(left=eye_face(18, 10, ((9, 2, e),)), right=eye_face(18, 10, ((4, 2, e),))))
    h.box((-3.5, -4, -22), (7, 7, 9), bone, decor=dict(front=['', '.kk.kk.', '.kk.kk.', '', 'k.k.k.k', 'k.k.k.k'], left=['', '', '', '', '', 'k.k.k.k.k', 'k.k.k.k.k'], right=['', '', '', '', '', 'k.k.k.k.k', 'k.k.k.k.k']))
    h.part('jaw', (0, 3, -2), (.1, 0, 0)).box((-3, 0, -19), (6, 3, 20), bone, decor=dict(left=['k.k.k.k.k.k'], right=['.........k.k.k.k.k.k'], front=['k.k.k.']))
    q = be.part('tail1', (0, -7, 23), (.5, 0, 0)).box((-1, 0, -1), (2, 11, 2), bone)
    q.part('tail2', (0, 10, 0), (-.2, 0, 0)).box((-1, 0, -1), (2, 10, 2), bone).box((-2, 6, -1), (4, 9, 2), glow)
    return m

def zombie_horse():
    m = Model('zombie_horse', dict(k='0c100c', r='8aff5a*', R='2a8a2a*', p='6a2a3a', b='d8d4c0', B='a8a490', g='5a1e22', G='8a3a34', m='7aff4a*'))
    hide = mat('2a4a2e 3c6440 528056 6c9a6c 88b284', 'fur', contrast=.6, spots='4a3a2a 6a2e2e')
    dark = mat('1c3020 2c4630 40603e', 'fur', contrast=.55)
    flesh = mat('4a1418 6e2428 923a3a b05a50', 'slime', contrast=.6)
    bone = mat('8a8672 b0ac96 d2ceb8 ece8d6', contrast=.4, edge=.15)
    mane = mat('10180e 1e2a18 2e3c24', 'fur', contrast=.9, tear=9, strips=True)
    ooze = mat('2a8a2a 5ad03a a8ff6a', 'slime', contrast=.7, glow=True)
    hoof = mat('16180f 282a1c 3c3e2c', contrast=.4)
    wound = ['..gGGGGg....', '.gGbbbbGg...', 'gGGBBBBGGg..', '.gGbbbbbGg..', 'gGGBBBBBGGg.', '.gGbbbbGg...', '..gGGGGg....']
    t = m.root.part('trunk', (0, -30, 1))
    be = t.part('belly').box((-9, -9, -9), (18, 18, 22), hide, decor=dict(left=['', '', '', *['....' + r for r in wound]], right=['', '', *['..' + r for r in wound]])).box((-7, 7, -2), (14, 4, 11), flesh)
    be.part('rump', (0, -1, 12)).box((-9.5, -9, 0), (19, 19, 11), hide, decor=dict(left=['', '', '', '..gGGg', '.gGmmGg', '..gGGg']))
    for i in range(5): be.box((-1, -12, -7 + i * 6), (2, 4, 3), bone, share='spine')
    ch = be.part('chest', (0, -1, -8)).box((-10, -10, -9), (20, 20, 11), hide, decor=dict(front=['', '', '', '', '....gGGg............', '...gGmmGg...........', '....gGGg............']))
    eq_legs(t, (('fore', 7.5, -12), ('hind', 7.5, 17)), hide, dark, hoof)
    t.part('sore', (7, 10, 17)).box((-4, 0, -4.5), (8, 6, 9), flesh)
    n = ch.part('neck', (0, -5, -6), (.5, 0, 0)).box((-4.5, -20, -6), (9, 25, 12), hide, decor=dict(left=['', '', '', '', '', '', '...gGGg', '..gGbbGg', '...gGGg']))
    n.part('mane', (0, -10, 5)).box((-1.5, -13, 0), (3, 26, 6), mane)
    n.part('stump', (0, -19, 0)).box((-3.5, -3, -4), (7, 5, 8), flesh).box((-1.5, -5, -1.5), (3, 4, 3), bone).box((-2.5, -4, -3), (2, 3, 2), ooze)
    e = ['.kkk', 'krrk', 'kRkk', '.kk.']
    h = n.part('head', (0, -19, 0), (.12, 0, 0)).box((-5, -7, -16), (10, 11, 20), hide, decor=dict(left=eye_face(20, 11, ((11, 3, e),), ((3, 5, ['gGGg', 'GbbG', 'gGGg']),)), right=eye_face(20, 11, ((5, 3, ['kkk.', 'krrk', 'kkRk', '.kk.']),))))
    h.box((-4, -5, -22), (8, 8, 7), flesh, decor=dict(front=['', '', '.kk..kk.', '.kk..kk.', '', 'bbkbbkbb'], left=['', '', '', '', '', 'bkbkbkb', 'bkbkbkb'], right=['', '', '', '', '', 'bkbkbkb', 'bkbkbkb']))
    h.part('jaw', (0, 4, -3), (.22, 0, 0)).box((-3.5, 0, -18), (7, 3, 19), bone, decor=dict(top=['.ppppp.'] * 17)).box((-2, 3, -14), (2, 6, 1), ooze).box((1, 3, -9), (1, 9, 1), ooze)
    h.box((-2.5, -9, -6), (5, 4, 9), mane)
    for s in (-1, 1): h.part(side('ear', s), (3.5 * s, -6, 2), (-.2, 0, (.25 if s > 0 else 1) * s)).box((-1.5, -7 if s > 0 else -4, -1), (3, 8 if s > 0 else 5, 2), hide)
    q = be.part('tail1', (0, -8, 22), (.45, 0, 0)).box((-2, -1, -1), (4, 12, 4), mane)
    q.part('tail2', (0, 10, 0), (-.2, 0, 0)).box((-2.5, 0, -2), (5, 14, 4), mane)
    return m

def crate():
    m = Model('crate', dict(g='d8b050')); m.root.pivot = (0, 0, 0)
    a, b = mat('4a2e14 6a4420 8c5e30 ac7a44', 'chitin', contrast=.55, edge=.25), mat('4a4e54 6e747c 989fa8 c4cad0', contrast=.4, edge=.2)
    m.root.box((-5, -5, -5), (10, 10, 10), a, decor=dict(front=['', '....gg....', '....gg....'])).box((-5.5, -1, -5.5), (11, 2, 11), b)
    return m

def rib():
    m = Model('rib', {}); m.root.pivot = (0, 0, 0)
    a, b = mat('6e6c66 96948c bab8ae d8d6cc f0eee6', contrast=.45, edge=.16), mat('2a80c8 5ac8f4 b0f4ff', 'slime', contrast=.7, glow=True)
    m.root.box((-1, -1, -4), (2, 2, 9), a).box((-1, 0, 4), (2, 4, 2), a).box((-.5, -.5, -7), (1, 1, 3), b)
    return m

def horse_head():
    m = Model('horse_head', dict(k='0c100c', r='8aff5a', R='2a8a2a', b='d8d4c0', g='5a1e22', G='8a3a34')); m.root.pivot = (0, 0, 0)
    a, f = mat('2a4a2e 3c6440 528056 6c9a6c 88b284', 'fur', contrast=.6, spots='4a3a2a 6a2e2e'), mat('4a1418 6e2428 923a3a b05a50', 'slime', contrast=.6)
    e = ['.kkk', 'krrk', 'kRkk', '.kk.']
    m.root.box((-5, -6, -10), (10, 11, 20), a, decor=dict(left=eye_face(20, 11, ((11, 3, e),)), right=eye_face(20, 11, ((5, 3, [r[::-1] for r in e]),))))
    m.root.box((-4, -4, -16), (8, 8, 7), f, decor=dict(front=['', '', '.kk..kk.', '.kk..kk.', '', 'bbkbbkbb'])).box((-3.5, 5, -13), (7, 3, 18), mat('8a8672 b0ac96 d2ceb8 ece8d6', contrast=.4)).box((-1.5, -9, -4), (3, 4, 14), mat('10180e 1e2a18 2e3c24', 'fur', contrast=.9))
    m.root.box((-3, -2, 9), (6, 5, 3), f)
    return m

def camel():
    m = Model('camel', dict(k='14100e', y='ffd45a*', Y='c88a20*', p='8a5a46', c='7ae0ff*', C='2a9ac8*', t='c8302a', o='f0c23a', w='f0e8d4'))
    hide = mat('7a5228 a0703a c08c4e d8aa6c ecc890', 'fur', contrast=.5)
    shag = mat('5a3818 7a4e24 986838 b48450', 'fur', contrast=.8, tear=5, strips=True)
    pale = mat('b08c5c ccaa78 e2c89a f4e2bc', 'fur', contrast=.4)
    pad = mat('4a3420 64482e 7e5e40', contrast=.4)
    cloth = mat('6a1a18 8e2622 b03a30 c85846', 'cloth', contrast=.5)
    water = mat('1a7aa8 3ab4dc 84e4ff', 'slime', contrast=.7, glow=True)
    t = m.root.part('trunk', (0, -38, 1))
    be = t.part('belly').box((-9, -8, -10), (18, 17, 24), hide).box((-8, 8, -8), (16, 5, 20), shag)
    be.part('rump', (0, -1, 13)).box((-9.5, -7, 0), (19, 17, 11), hide)
    ch = be.part('chest', (0, 0, -9)).box((-10, -9, -9), (20, 19, 12), hide).box((-6, 8, -10), (12, 7, 9), shag)
    eq_legs(t, (('fore', 7, -13), ('hind', 7, 17)), hide, hide, pad, 8, up=16, low=18)
    for i, z in enumerate((-5, 9)):
        h = be.part(f'hump{i}', (0, -8, z)).box((-6.5, -9, -6), (13, 10, 12), hide, share='hump').box((-4.5, -14, -4), (9, 6, 8), shag, share='humptop')
        h.box((-7, -6, -3), (14, 2, 2), water, share='vein').box((-7, -8, 1), (14, 3, 1), water, share='vein2').box((-1, -10, -6.5), (2, 9, 13), water, share='vein3')
    be.box((-9.8, -9, -1.5), (20, 13, 5), cloth, decor=dict(left=['ooooo', '.....', '..o..', '.ooo.', '..o..'], right=['ooooo', '.....', '..o..', '.ooo.', '..o..']))
    for s in (-1, 1): be.part(side('tassel', s), (9.8 * s, 3.5, 1)).box((-.5, 0, -2.5), (1, 6, 5), mat('a87a14 d49c28 f4c640', 'fur', tear=3), share='tassel')
    n = ch.part('neck', (0, 1, -7), (1.2, 0, 0)).box((-4.5, -17, -5), (9, 20, 10), hide).box((-3, -14, -9), (6, 14, 5), shag)
    u = n.part('nape', (0, -15, 1), (-1.05, 0, 0)).box((-4, -22, -4.5), (8, 24, 9), hide).box((-3, -20, -7), (6, 16, 3), shag)
    e = ['kkkk', 'kyyk', 'kkYk', '.kk.']
    h = u.part('head', (0, -21, 0), (.05, 0, 0)).box((-5, -7, -9), (10, 10, 13), hide, decor=dict(left=eye_face(13, 10, ((5, 2, e),)), right=eye_face(13, 10, ((4, 2, [r[::-1] for r in e]),))))
    h.box((-4, -4, -18), (8, 8, 10), pale, decor=dict(front=['', '.kk..kk.', '', '', '..kkkk..', '...kk...']))
    h.box((-4.5, -9, -4), (9, 3, 8), shag).box((-5.5, -8, -6), (11, 12, 2), cloth)
    h.part('jaw', (0, 3, -3), (.08, 0, 0)).box((-3.5, 0, -14), (7, 4, 15), pale, decor=dict(top=['.wpppw.'] * 13))
    for s in (-1, 1): h.part(side('ear', s), (4 * s, -6, 2), (-.3, 0, .8 * s)).box((-1.5, -5, -1), (3, 6, 2), hide, share='ear', mirror=s > 0, decor=dict(front=['', '.p.', '.p.', '.p.']))
    q = be.part('tail1', (0, -4, 23), (.3, 0, 0)).box((-1.5, 0, -1), (3, 14, 3), hide)
    q.part('tail2', (0, 13, 0), (-.1, 0, 0)).box((-2, 0, -1.5), (4, 8, 4), shag)
    return m

def llama_body(m, wool, face, dark):
    """What both llamas share; returns the trunk, belly, chest, neck and head."""
    t = m.root.part('trunk', (0, -26, 1))
    be = t.part('belly').box((-9, -10, -8), (18, 18, 21), wool).box((-9.5, 5, -7), (19, 6, 19), wool)
    be.part('rump', (0, -1, 12)).box((-10, -10, 0), (20, 19, 10), wool)
    ch = be.part('chest', (0, -1, -7)).box((-10, -11, -9), (20, 21, 11), wool)
    eq_legs(t, (('fore', 7, -11), ('hind', 7, 16)), wool, face, dark, 9, up=10, low=12)
    n = ch.part('neck', (0, -6, -5), (.12, 0, 0)).box((-5, -28, -5), (10, 32, 10), wool)
    n.part('pouch', (0, -12, -4.5)).box((-3.5, -6, -4), (7, 13, 5), mat('6a7a3a 8aa04e b0c874 d4e8a0', 'slime', contrast=.6, glow=True))
    e = ['kkkk', 'kyyk', 'kkYk', '.kk.']
    h = n.part('head', (0, -27, 0)).box((-5.5, -8, -7), (11, 10, 12), wool, decor=dict(left=eye_face(12, 10, ((4, 4, e),)), right=eye_face(12, 10, ((4, 4, [r[::-1] for r in e]),)), front=['', '', '', '', 'kkk.....kkk', 'yyk.....kyy', 'Ykk.....kkY'])).box((-6, -10, -5), (12, 4, 9), wool)
    h.box((-3.5, -3, -14), (7, 5, 8), face, decor=dict(front=['.k...k.', '..k.k..', '...k...', 'wwwwwww'], left=['', '', '', '.w.w.w.w'], right=['', '', '', '.w.w.w.w']))
    h.part('jaw', (0, 2, -3), (.06, 0, 0)).box((-4, 0, -12), (8, 3, 13), face, decor=dict(front=['w.w..w.w', '.w....w.'], top=['.pppppp.'] * 12)).box((-2, 2, -11.5), (1, 5, 1), mat('8aa04e b0c874 d4e8a0', 'slime', glow=True))
    for s in (-1, 1): h.part(side('ear', s), (3.5 * s, -9, 0), (0, 0, .12 * s)).box((-1.5, -9, -1), (3, 10, 2), wool, share='ear', mirror=s > 0, decor=dict(front=['', '.p.', '.p.', '.p.', '.p.', '.p.'])).box((-1.5 - s * 1, -10, -1), (3, 4, 2), wool, share='eartip', mirror=s > 0)
    be.part('tail1', (0, -6, 21), (.5, 0, 0)).box((-3, -2, -2), (6, 9, 5), wool).part('tail2', (0, 6, 0)).box((-2, 0, -1.5), (4, 5, 4), wool)
    return t, be, ch, n, h

LLAMAS = {'': ('9a7c4a bc9c62 d8bc84 ecd8a8 faf0cc', 'a08050 bc9c6a d4b888'), '_white': ('a8a8a8 c4c4c2 dcdcd8 f0f0ec ffffff', '8a7a6a a89686 c4b4a4'), '_brown': ('2c1a10 442a1a 5e3c26 7a5236 946a4a', '241610 38241a 4e3426'), '_gray': ('4a4e54 666a70 848a90 a2a8ae c0c6ca', '3a3a3e 505056 6a6a70')}

def llama(skin=''):
    m = Model('llama', dict(k='14100e', y='c8ff5a*', Y='7ab020*', p='b08070', w='f4ecd8'))
    wool, face = LLAMAS[skin]
    t, be, ch, n, h = llama_body(m, mat(wool, 'fur', contrast=.75), mat(face, 'fur', contrast=.4), mat('1a1614 2c2622 423a34', contrast=.4))
    long = mat(wool, 'fur', contrast=.9, tear=5, strips=True)
    be.box((-10, 8, -6), (20, 6, 17), long)
    ch.box((-8, 8, -10), (16, 6, 9), long).box((-7, -10, -11), (14, 12, 3), long)
    h.box((-4.5, -12, -7), (9, 5, 6), long)
    return m

llama.skins = ('', '_white', '_brown', '_gray')

def trader_llama():
    m = Model('trader_llama', dict(k='14100e', y='ffd45a*', Y='c88a20*', p='b08070', w='f4ecd8', o='f4c640', O='a87414', r='c8302a', b='3a6ad0', c='4ac8d8', l='ffe27a*'))
    wool = mat('a8927a c4b098 dccab4 f0e2d0 fcf4e8', 'fur', contrast=.6)
    t, be, ch, n, h = llama_body(m, wool, mat('8a745e a48c74 bea68c', 'fur', contrast=.4), mat('1a1614 2c2622 423a34', contrast=.4))
    rug = mat('14285a 1e3a80 2c52a8 4270c8', 'cloth', contrast=.5)
    gold = mat('7a5210 a87418 d49c28 f4c640 ffe88a', 'metal', edge=.2)
    wood = mat('3a2412 50341c 6a4828 846038', 'fur', contrast=.5)
    iron = mat('4a5058 666d76 868e98 b8c0c8 e2e7ec', 'metal', edge=.2)
    pat = ['o' * 19, 'r.c.r.c.r.c.r.c.r.c', '.' * 19, '...o.....o.....o...', '..oro...oco...oro..', '...o.....o.....o...', '.' * 19, 'c.r.c.r.c.r.c.r.c.r', 'o' * 19]
    be.part('rug', (0, -10.5, 3)).box((-10.5, -1, -9), (21, 13, 19), rug, decor=dict(left=['', *pat], right=['', *pat], top=['o' * 21, 'r.' * 10] + ['.' * 21] * 6 + ['.....ooo.ooo.ooo.....'] * 3 + ['.' * 21] * 6 + ['r.' * 10, 'o' * 21]))
    fr = mat('a87414 d49c28 f4c640', 'fur', tear=3)
    for s in (-1, 1):
        be.part(side('fringe', s), (10.6 * s, 1, 3)).box((-.5, 0, -9), (1, 5, 19), fr, share='fringe', mirror=s > 0)
        l = be.part(side('lance', s), (13 * s, -3, 6)).box((-1.5, -1.5, -30), (3, 3, 38), wood, share='shaft').box((-2.5, -2.5, -31), (5, 5, 3), gold, share='guard').box((-1.5, -1.5, -38), (3, 3, 7), iron, share='tip').box((-.5, -.5, -42), (1, 1, 4), iron, share='tip2')
        l.box((-1, 1, -26), (2, 9, 8), mat('8e2622 b03a30 c85846', 'cloth', tear=4), share='pennon')
        be.part(side('bag', s), (10.5 * s, -8, 10)).box((-4 if s < 0 else 0, 0, -4), (4, 10, 8), wood, share='bag', mirror=s > 0, decor=dict(left=['', '...oo...', '...oo...'], right=['', '...oo...', '...oo...']))
    be.box((-6, -19, 5), (12, 8, 8), mat('6a3a5a 8a4e76 a86a94', 'cloth', contrast=.5)).box((-7, -17, 6.5), (14, 5, 5), mat('b0a07a cabc96 e2d8b6', 'cloth', contrast=.5))
    ch.box((-10.5, -5, -9.8), (21, 4, 4), rug, decor=dict(front=['o.' * 11] * 2)).part('bell', (0, 0, -9.5)).box((-3, 0, -3), (6, 6, 6), gold).box((-4, 5, -4), (8, 2, 8), gold)
    n.box((-5.5, -20, -5.5), (11, 3, 11), rug, decor=dict(front=['oooooooooooo', 'r.c.r.c.r.c.'], left=['ooooooooooo', 'r.c.r.c.r.c'], right=['ooooooooooo', 'r.c.r.c.r.c']))
    h.box((-6, -11, -7.5), (12, 3, 12), rug, decor=dict(front=['oooooooooooo'], left=['oooooooooooo'], right=['oooooooooooo'])).box((-1.5, -13, -8), (3, 4, 2), gold, decor=dict(front=['.r.', 'rrr', '.r.']))
    n.part('lantern', (0, -21, 6), (0, 0, 0)).box((-.5, 0, 0), (1, 1, 7), wood).box((-2, 1, 4), (4, 6, 4), gold, decor=dict(front=['OOOO', 'OllO', 'OllO', 'OllO', 'OOOO'], back=['OOOO', 'OllO', 'OllO', 'OllO', 'OOOO'], left=['OOOO', 'OllO', 'OllO', 'OllO', 'OOOO'], right=['OOOO', 'OllO', 'OllO', 'OllO', 'OOOO']))
    return m

def wandering_trader():
    m = Model('wandering_trader', dict(k='141416', b='2a1a12', g='6affc8*', G='1a9a78', n='a8705a', N='7a4a3a', o='f4c640', O='a87414', r='c8302a', l='ffe27a*', M='5a2a26', e='3cff8c*', E='0f8a48', c='4ac8d8', p='d86ab0'))
    skin = mat('8a5644 a86e58 c0876e d39c82 e4b49a', contrast=.45)
    robe = mat('101c40 182c60 224080 3058a4 4674c4', 'cloth')
    robe2 = mat('0c1430 142048 1e3064 2a4482', 'cloth')
    trim = mat('7a5210 a87418 d49c28 f4c640 ffe88a', 'metal', edge=.2)
    scarf = mat('6a1a18 8e2622 b03a30 c85846', 'cloth', contrast=.5)
    boot = mat('2a1a10 402a1a 583c26 705034')
    wood = mat('3a2412 50341c 6a4828 846038 9a744a', 'fur', contrast=.5)
    edge = lambda w, h: {f: [''] * (h - 2) + ['o' * w, 'O' * w] for f in ('front', 'back', 'left', 'right')}
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (4.5 * s, -18, 1), (-.12, 0, -.05 * s)).box((-3.5, -1, -3.5), (7, 11, 7), robe2, share='thigh', mirror=s > 0)
        l.part(side('shin', s), (0, 9, 0), (.2, 0, 0)).box((-3, 0, -3), (6, 9, 6), robe2, share='shin', mirror=s > 0).box((-3.5, 4, -5), (7, 5, 9), boot, share='boot', mirror=s > 0)
    belly = m.root.part('belly', (0, -19, 1), (.12, 0, 0)).box((-8, -11, -5.5), (16, 14, 11), robe).box((-8.5, -2, -6), (17, 4, 12), scarf, decor=dict(front=['', '.......ooo.......', '.......ooo.......']))
    for i, (z, r) in enumerate(((-6, -.1), (6, .12))): belly.part(('skirt_f', 'skirt_b')[i], (0, 1, z), (r, 0, 0)).box((-8, 0, -1), (16, 15, 2), robe, share='skirt', decor=edge(16, 15))
    chest = belly.part('chest', (0, -10, 0), (.2, 0, 0)).box((-11, -13, -6.5), (22, 14, 13), robe, decor=dict(front=['..........oo..........'] * 14)).box((-9, -15, -7.5), (18, 5, 15), scarf)
    chest.part('scarf', (4, -11, -7.5), (-.1, 0, -.1)).box((-2.5, 0, -1), (5, 15, 1), mat('6a1a18 8e2622 b03a30 c85846', 'cloth', tear=4), decor=dict(front=['.....', 'ooooo']))
    pack = chest.part('pack', (0, -8, 6.5), (-.1, 0, 0)).box((-10, -12, 0), (20, 24, 10), wood, decor=dict(back=['k' * 20] + ['k' + ''.join('rrccooppeeOOrrccoo'[(i + j // 6 * 5) % 18] if j % 6 in (1, 2, 3, 4) else 'k' for i in range(18)) + 'k' for j in range(22)] + ['k' * 20]))
    pack.box((-14, -18, 1), (28, 6, 7), mat('b0a07a cabc96 e2d8b6', 'cloth', contrast=.5), decor=dict(left=['', '..rrr..', '.r...r.', '..rrr..'], right=['', '..rrr..', '.r...r.', '..rrr..'])).box((-10, -22, 2), (20, 5, 6), mat('6a3a5a 8a4e76 a86a94', 'cloth', contrast=.5))
    pack.box((10, -4, 2), (4, 11, 6), mat('2a5a24 3c7a32 58a04a', 'fur', contrast=.7), decor=dict(left=['.k..k.', 'k..k..'] * 5)).box((-14, -2, 2), (4, 9, 6), mat('8a4a2a a8623c c47e54', contrast=.4))
    pole = pack.part('pole', (7, -18, 6), (.5, 0, 0)).box((-1, -18, -1), (2, 20, 2), wood).box((-1, -18, -11), (2, 2, 11), wood)
    pole.part('lamp', (0, -16, -10), (-.5, 0, 0)).box((-.5, 0, -.5), (1, 3, 1), trim).box((-3, 3, -3), (6, 8, 6), trim, decor={f: ['OOOOOO', 'OllllO', 'OllllO', 'OllllO', 'OllllO', 'OllllO', 'OllllO', 'OOOOOO'] for f in ('front', 'back', 'left', 'right')})
    head = chest.part('head', (0, -13, -2), (-.2, 0, 0)).box((-5, -11, -6), (10, 12, 10), skin, decor=dict(front=['', '', '', '', 'bbbb..bbbb', '..bb..bb..', '.kgk..kgk.', '.kGk..kGk.', '..nn..nn..']))
    head.box((-6.5, -13, -5), (13, 14, 12), robe, decor=dict(front=['ooooooooooooo'] + ['o___________o'] * 13), inflate=.2).box((-7, -13, -7), (14, 4, 4), robe, decor=dict(front=['', '', 'oooooooooooooo', 'OOOOOOOOOOOOOO'])).part('peak', (0, -12, 5), (-.7, 0, 0)).box((-4, -3, 0), (8, 7, 9), robe).box((-2, -1, 8), (4, 4, 6), robe)
    head.part('nose', (0, -4, -6), (-.12, 0, 0)).box((-1.5, -1, -4), (3, 8, 4), skin, decor=dict(front=['', '', '', '', '', 'nnn', 'nNn']))
    head.part('jaw', (0, 1, 0), (.05, 0, 0)).box((-4, 0, -5.5), (8, 2, 8), skin, decor=dict(top=['M' * 8] * 7))
    for s in (-1, 1):
        a = chest.part(side('arm', s), (11.5 * s, -9, -1), (-.3, 0, -.18 * s)).box((-3.5 if s > 0 else -4.5, -3, -4), (8, 14, 8), robe, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (.3 * s, 10, 0), (-.8, 0, 0)).box((-2.5, 0, -2.5), (5, 13, 5), skin, share='fore', mirror=s > 0).box((-4.5, -2, -4.5), (9, 10, 9), robe, share='sleeve', mirror=s > 0, decor=edge(9, 10))
        f.part(side('fist', s), (0, 13, 0)).box((-3, -1, -3), (6, 5, 6), skin, share='fist', mirror=s > 0)
        b = chest.part(side('spare', s), (9 * s, -6, 6), (-2.3, 0, .55 * s)).box((-2, 0, -2), (4, 12, 4), robe2, share='sparearm', mirror=s > 0)
        c = b.part(side('sparefore', s), (0, 11, 0), (-.7, 0, .3 * s)).box((-1.5, 0, -1.5), (3, 11, 3), skin, share='sparefore').box((-2.5, -1, -2.5), (5, 5, 5), robe2, share='cuff', decor=edge(5, 5))
        v = c.part(side('flask', s), (0, 12, -1), (1.8, 0, 0)).box((-2, -1, -2), (4, 3, 4), skin, share='grip').box((-1, -5, -1), (2, 4, 2), wood, share='cork')
        v.box((-3, -12, -3), (6, 7, 6), mat('5a1a8a 9a3ad0 d88aff' if s < 0 else '1a8a5a 3ad08a 9affd0', 'slime', contrast=.7, glow=True), share='flask' + ('r' if s < 0 else 'l'))
    return m

def sand_spit():
    m = Model('sand_spit', {}); m.root.pivot = (0, 0, 0)
    m.root.box((-4, -4, -4), (8, 8, 8), mat('9a7a44 c4a464 e2c88c f4e4b4', 'slime', contrast=.6)).box((-2.5, -2.5, 3), (5, 5, 4), mat('9a7a44 c4a464 e2c88c', 'slime', contrast=.6))
    return m

def llama_spit():
    m = Model('llama_spit', {}); m.root.pivot = (0, 0, 0)
    a = mat('8aa04e b0c874 d4e8a0 f4ffd8', 'slime', contrast=.6, glow=True)
    m.root.box((-2, -2, -4), (4, 4, 7), a).box((-1, -1, 3), (2, 2, 4), a).box((1, -3, -1), (2, 2, 2), a)
    return m

def dye_bomb():
    m = Model('dye_bomb', {}); m.root.pivot = (0, 0, 0)
    for at, c in (((-4, -4, -4), '8e1a1a c8302a f06a5a'), ((0, -4, -4), '14409a 2a6ad0 6aa8f8'), ((-4, 0, -4), 'a87a14 f0b830 ffe48a'), ((0, 0, -4), '1a7a2a 3ab84a 8af090')): m.root.box(at, (4, 4, 8), mat(c, 'slime', contrast=.7))
    return m

def flask():
    m = Model('flask', {}); m.root.pivot = (0, 0, 0)
    m.root.box((-3, -2, -3), (6, 6, 6), mat('5a1a8a 9a3ad0 d88aff', 'slime', contrast=.7, glow=True)).box((-1, -5, -1), (2, 3, 2), mat('9ab8c8 c4dce8 f0faff', contrast=.4)).box((-1.5, -7, -1.5), (3, 2, 3), mat('50341c 6a4828 846038'))
    return m

def feline(m, fur, pale, dark, eye, long=1.0, tails=1, mark=None):
    """Body of a big cat, 20 above the ground; returns trunk, belly, rump, chest, neck, head."""
    claw = mat('8a8478 b4aea0 dcd6c8 f8f4ea', contrast=.35)
    t = m.root.part('trunk', (0, -20, 1))
    be = t.part('belly').box((-6, -7, -5), (12, 13, 19), fur, decor=mark and dict(left=mark, right=mark, top=mark)).box((-5, 4, -5), (10, 3, 18), pale)
    ru = be.part('rump', (0, 0, 13)).box((-6.5, -8, 0), (13, 14, 9), fur, decor=mark and dict(left=mark, right=mark, top=mark))
    ch = be.part('chest', (0, -1, -3)).box((-7, -8, -11), (14, 15, 13), fur, decor=mark and dict(left=mark, right=mark, top=mark)).box((-5, 3, -12), (10, 5, 10), pale)
    n = ch.part('neck', (0, -5, -9), (-.25, 0, 0)).box((-4.5, -7, -6), (9, 12, 9), fur)
    h = n.part('head', (0, -7, -4), (.25, 0, 0)).box((-7, -7, -9), (14, 12, 11), fur, decor=dict(front=eye_face(14, 12, ((1, 4, eye), (9, 4, [r[::-1] for r in eye])), ((6, 0, ['dd', 'dd', 'd']), (2, 0, ['.d', 'd']), (10, 0, ['d', '.d'])))))
    h.box((-3.5, 0, -13), (7, 5, 5), pale, decor=dict(front=['..nnn..', '...n...', '..k.k..', '.k...k.']))
    h.part('jaw', (0, 4.5, -5), (.04, 0, 0)).box((-3, 0, -7), (6, 2, 9), pale, decor=dict(top=['.pppp.'] * 8))
    for x in (-2.7, 1.7): h.box((x, 4.5, -12.4), (1, 3, 1), claw, share='fang')
    for s in (-1, 1):
        h.part(side('ear', s), (4.6 * s, -6, -2), (-.1, -.15 * s, .18 * s)).box((-2.5, -5, -1.5), (5, 6, 3), fur, share='ear', mirror=s > 0, decor=dict(front=['', '..p..', '.ppp.', '.ppp.'])).box((-1.5, -7, -1), (3, 3, 2), dark, share='eartip', mirror=s > 0)
        h.part(side('whisker', s), (3.5 * s, 2, -11), (0, .5 * s, 0)).box((0 if s > 0 else -8, -1, 0), (8, 1, 1), claw, share='whisk', mirror=s > 0).box((0 if s > 0 else -7, 1, 0), (7, 1, 1), claw, share='whisk2', mirror=s > 0)
        for k, z in (('fore', -9), ('hind', 16)):
            l = t.part(side(k, s), (4.8 * s, 1, z)).box((-3, -4, -3.5), (6, 13, 7), fur, share='thigh' + k, mirror=s > 0)
            q = l.part(side(k + 'shin', s), (0, 9, 0)).box((-2.5, -1, -2.5), (5, 10, 5), fur, share='shin', mirror=s > 0).box((-3, 7, -5), (6, 3, 8), dark, share='paw', mirror=s > 0)
            for i in range(3): q.box((-2.6 + i * 2, 8, -7), (1, 2, 2), claw, share='claw')
    for i in range(tails):
        a = i - (tails - 1) / 2
        q = ru.part(f'tail{i}', (a * 3, -6, 8), (.9 - abs(a) * .3, a * .6, 0)).box((-1.5, -1.5, 0), (3, 3, int(11 * long)), fur, share='ta')
        q = q.part(f'tailb{i}', (0, 0, int(11 * long) - 1), (.35, a * .1, 0)).box((-1.5, -1.5, 0), (3, 3, int(10 * long)), fur, share='tb')
        q.part(f'tailc{i}', (0, 0, int(10 * long) - 1), (.35, 0, 0)).box((-2, -2, 0), (4, 4, 7), dark, share='tc')
    return t, be, ru, ch, n, h

CATS = {'': ('6a5a48 8e7a60 b09a78 d0ba94 ead8b4', 'b8aa94 d8ccb8 f4ece0', '2a2018 40342a 5a4a3c', 'gold'), '_black': ('0c0c10 18181e 26262e 36363f 4a4a56', '1c1c22 2c2c34 40404a', '08080a 121216 1e1e24', 'lime'),
        '_siamese': ('b0a088 ccbc9e e2d4b8 f2e8d0 fffaea', 'd2c6b0 e8dec8 faf4e4', '2a1c14 40301f 5c4632', 'blue'), '_calico': ('a8a49c c8c4bc e4e0d8 f6f4ee ffffff', 'd8d4cc ecebe4 fffdf6', '7a3a10 b06020 dc8a3a', 'gold')}
IRIS = dict(gold=('ffd45a*', 'c88a20*'), lime=('b0ff5a*', '4aa020*'), blue=('8ae0ff*', '2a90d0*'))

def cat(skin=''):
    c, p, d, i = CATS[skin]
    m = Model('cat', dict(k='0c0a0a', y=IRIS[i][0], Y=IRIS[i][1], n='c87878', p='c89090', d={'': '4a3a2a', '_black': '101014', '_siamese': '5c4632', '_calico': 'c87028'}[skin], r='ff5a4a', o='f4c640'))
    mark = {'': ['d..d..d..d..d..d..d'] * 4 + ['...d..d..d..d..d...'] * 4, '_calico': ['dddd.....kkkk......', 'ddddd...kkkkkk.....', '.dddd...kkkkk...ddd', '..dd.....kkk...dddd', '...............dddd', 'kkk....ddd......dd.', 'kkkk..ddddd........', '.kk...dddd.........']}.get(skin)
    fur = mat(c, 'fur', contrast=.55)
    t, be, ru, ch, n, h = feline(m, fur, mat(p, 'fur', contrast=.5), mat(d, 'fur', contrast=.5), ['kkkk', 'kyyk', 'kYyk', '.kk.'], 1.1, 2, mark)
    n.box((-5, 1, -6.5), (10, 3, 10), mat('6a1410 9a221a c83c2a', 'cloth', contrast=.4)).part('bell', (0, 4, -7)).box((-1.5, 0, -1.5), (3, 3, 3), mat('8a5a10 dca028 ffe88a', 'metal', edge=.2))
    for k in range(9): # nine lights, one for every life
        a = k * 2 * math.pi / 9
        be.part(f'life{k}', (round(math.sin(a) * 13, 2), -14 + (k % 3), round(math.cos(a) * 13, 2) + 4)).box((-1, -1, -1), (2, 2, 2), mat('2a9a6a 5ae0a0 c8ffe4', 'slime', glow=True), share='life')
    return m

cat.skins = ('', '_black', '_siamese', '_calico')

def ocelot():
    m = Model('ocelot', dict(k='140c06', y='aaff5a*', Y='3a9a1a*', n='b06860', p='c89080', d='3a2410'))
    spot = ['.dd...dd...dd...dd.', 'd..d.d..d.d..d.d..d', '.dd...dd...dd...dd.', '...................', '....dd...dd...dd...', '...d..d.d..d.d..d..', '....dd...dd...dd...', '...................'] * 2
    t, be, ru, ch, n, h = feline(m, mat('8a5a18 b47c28 d8a040 f0c060 fcdc8c', 'fur', contrast=.5), mat('c8b890 e2d6b4 f8f0d8', 'fur', contrast=.5), mat('2a1a0a 40280f 5a3c1a', 'fur', contrast=.5), ['kkkk', 'kyyk', 'kYyk', 'kkk.'], 1.4, 1, spot)
    vine = mat('1e3a14 2e5a1e 468030 68a84a', 'fur', contrast=.7)
    leaf = mat('2a5a1a 3e802a 5ca83e 8cd062', 'fur', contrast=.6, tear=3)
    for z in (-7, 1, 9): be.box((-7, -8, z), (14, 15, 2), vine, share='vine')
    for i, (x, y, z, r) in enumerate(((-6, -8, -5, -.5), (6, -8, 3, .5), (-5, -9, 10, -.3), (0, -9, -1, 0), (5, -9, 11, .4))): be.part(f'leaf{i}', (x, y, z), (-.7, r, r)).box((-2.5, -8, -.5), (5, 9, 1), leaf, share='leaf')
    be.part('flower', (3, -9, 6)).box((-2.5, -2, -2.5), (5, 2, 5), mat('a01a4a d83a7a ff7ab0', 'fur', contrast=.5)).box((-1, -3, -1), (2, 1, 2), mat('f0c040 ffe88a', contrast=.3))
    h.box((-7.5, -8, -6), (15, 3, 3), vine)
    return m

PARROTS = {'': ('7a1010 b01818 e03020 f86048 ffa080', '14409a 2a6ad0 5aa0f0', 'f0b830 ffe070'), '_blue': ('10307a 1a50b8 2a78e8 60a8ff a8d4ff', 'c88a10 f0b830 ffe48a', 'f0b830 ffe070'), '_green': ('1a5a14 2a8a20 46b838 7ae060 baf8a0', '9a1a1a d83028 ff6a50', '2ab0d0 7ae8ff'), '_cyan': ('10606a 1a90a0 30c0d0 70e8f0 b8ffff', 'c8c8c8 ececec ffffff', 'f0b830 ffe070'), '_gray': ('4a4a4e 6a6a70 8e8e96 b4b4bc dcdce2', '8a1414 c02020 f04838', 'f0f0f0 ffffff')}

def parrot(skin=''):
    c, w, t2 = PARROTS[skin]
    m = Model('parrot', dict(k='101010', y='ffe27a*', Y='d08a1a*', w='f8f8f4', n='1a1a1e'))
    fur, wing, tip = mat(c, 'fur', contrast=.6), mat(w, 'fur', contrast=.6), mat(t2, 'fur', contrast=.4)
    beak, claw, white = mat('1a1a1e 2e2e34 484850 6a6a74', 'chitin', contrast=.5), mat('2a2a2e 44444a 64646c', contrast=.4), mat('d8d4cc f0eee8 ffffff', 'fur', contrast=.4)
    b = m.root.part('trunk', (0, -20, 0), (.35, 0, 0)).box((-7, -10, -6), (14, 20, 12), fur).box((-6, -7, -7.5), (12, 13, 3), fur)
    h = b.part('head', (0, -10, -1), (-.35, 0, 0)).box((-6, -11, -7), (12, 12, 12), fur).box((-6.5, -8, -6), (13, 7, 7), white, decor=dict(left=eye_face(7, 7, ((1, 1, ['kkkk', 'kyyk', 'kYyk', 'kkkk']),)), right=eye_face(7, 7, ((2, 1, ['kkkk', 'kyyk', 'kyYk', 'kkkk']),))))
    h.box((-3, -8, -12), (6, 6, 6), beak).box((-2, -3, -13), (4, 5, 4), beak).box((-1, 1, -12.6), (2, 2, 2), beak)
    h.part('jaw', (0, -2, -7), (.05, 0, 0)).box((-2, 0, -4), (4, 3, 5), beak)
    for i in range(4): h.part(f'crest{i}', (0, -10, -4 + i * 2.6), (-.5 - i * .25, 0, 0)).box((-1, -10 + i, -1), (2, 11 - i, 2), (tip, wing)[i % 2], share=f'crest{i}')
    for s in (-1, 1):
        w1 = b.part(side('wing', s), (7 * s, -7, 0), (0, 0, -.5 * s)).box((0 if s > 0 else -13, -1, -5), (13, 2, 11), fur, share='wing', mirror=s > 0)
        w2 = w1.part(side('wingtip', s), (12 * s, 0, 0), (0, 0, .25 * s)).box((0 if s > 0 else -14, -.5, -4), (14, 1, 13), wing, share='wingtip', mirror=s > 0)
        for i in range(3): w2.box((8 + i * 3 if s > 0 else -13 - i * 3, -.5, 7 - i * 3), (5, 1, 8), tip, share=f'quill{i}', mirror=s > 0)
        l = b.part(side('leg', s), (3.5 * s, 9, 1), (-.35, 0, 0)).box((-2, 0, -2), (4, 5, 4), fur, share='thigh', mirror=s > 0)
        l.part(side('foot', s), (0, 5, 0)).box((-1, 0, -1), (2, 4, 2), claw, share='shank').box((-2.5, 4, -5), (1, 1, 6), claw, share='toe').box((1.5, 4, -5), (1, 1, 6), claw, share='toe').box((-.5, 4, 0), (1, 1, 4), claw, share='toe2')
    q = b.part('tail1', (0, 9, 4), (.5, 0, 0)).box((-4, 0, -1.5), (8, 12, 3), fur)
    q.part('tail2', (0, 11, 0), (.1, 0, 0)).box((-3, 0, -1), (6, 14, 2), wing).box((-1, 10, -1), (2, 9, 2), tip)
    return m

parrot.skins = ('', '_blue', '_green', '_cyan', '_gray')

def bat():
    m = Model('bat', dict(k='0c0808', r='ff4a3a*', R='a81a1a*', p='8a4a52', P='5a2a34', w='f4ecdc', n='2a1a1a'))
    fur = mat('1c1416 2e2024 463238 60464e 7e606a', 'fur', contrast=.65)
    ruff = mat('4a3a34 6a5448 8e7462 b0947c', 'fur', contrast=.8, tear=5)
    skin = mat('2a1218 451e28 66303c 8a4854', contrast=.5)
    bone = mat('140c0e 241a1c 3a2c2e', contrast=.4)
    tooth = mat('a89a78 e4dcc4 fffaf0', contrast=.3)
    b = m.root.part('trunk', (0, -22, 0), (.25, 0, 0)).box((-6, -8, -5), (12, 17, 10), fur).box((-7, -9, -6), (14, 8, 12), ruff)
    h = b.part('head', (0, -8, -1), (-.25, 0, 0)).box((-6, -10, -6), (12, 11, 11), fur, decor=dict(front=['', '', '', '.rrk..krr.'.center(12, '.'), '.rRk..kRr.'.center(12, '.'), '.kk....kk.'.center(12, '.')]))
    h.box((-3, -5, -9), (6, 5, 4), skin, decor=dict(front=['.pkkp.', 'pkPPkp', '.pPPp.'])).part('jaw', (0, 0, -3), (.1, 0, 0)).box((-3.5, 0, -5), (7, 2, 7), fur, decor=dict(top=['.ppppp.'] * 6))
    for x in (-2.6, 1.6): h.box((x, 0, -8.4), (1, 4, 1), tooth, share='fang')
    for s in (-1, 1):
        h.part(side('ear', s), (4 * s, -8, 0), (-.1, -.25 * s, .3 * s)).box((-4, -13, -1), (8, 14, 2), fur, share='ear', mirror=s > 0, decor=dict(front=['..PPPP..'] + ['.PppppP.'] * 5 + ['.PpPPpP.'] * 5 + ['..PPPP..'])).box((-2, -17, -1), (4, 5, 2), fur, share='eartip', mirror=s > 0)
        w = b.part(side('wing', s), (6 * s, -6, 1), (0, .15 * s, -.3 * s)).box((0 if s > 0 else -16, -1.5, -1.5), (16, 3, 3), bone, share='arm', mirror=s > 0).box((0 if s > 0 else -16, 0, -.5), (16, 17, 1), skin, share='web', mirror=s > 0)
        w2 = w.part(side('wingtip', s), (15 * s, 0, 0), (0, -.1 * s, .35 * s)).box((0 if s > 0 else -20, -1, -1), (20, 2, 2), bone, share='finger', mirror=s > 0).box((0 if s > 0 else -18, 0, -.5), (18, 19, 1), mat('2a1218 451e28 66303c 8a4854', contrast=.5, tear=7), share='web2', mirror=s > 0)
        for i in range(2): w2.box((6 + 7 * i if s > 0 else -7 - 7 * i, 0, -1), (1, 17 - i * 4, 2), bone, share=f'rib{i}')
        w2.box((-1, -5, -1), (2, 5, 2), tooth, share='thumb')
        l = b.part(side('leg', s), (3 * s, 8, 1), (-.3, 0, 0)).box((-1.5, 0, -1.5), (3, 6, 3), fur, share='thigh', mirror=s > 0)
        l.part(side('foot', s), (0, 6, 0)).box((-1, 0, -1), (2, 4, 2), bone, share='shank').box((-2, 4, -3), (1, 2, 4), tooth, share='toe').box((1, 4, -3), (1, 2, 4), tooth, share='toe')
    return m

def mooshroom(skin=''):
    red = not skin
    m = Model('mooshroom', dict(k='140e0c', w='f4ecdc', y='ffb05a*' if red else 'ffe27a*', Y='c85a1a*', p='b07a72', W='fffaf0', s='f8f0e0'))
    hide = mat('5a0c0c 8a1614 b02420 cc3c34 e06054' if red else '3a2818 5a3e26 7a5636 987048 b48c60', 'fur', contrast=.5)
    pale = mat('b0a090 cec2b2 e8e0d2 fbf7ee', 'fur', contrast=.45)
    cap = mat('8a1010 b81c18 e03428 f86a58' if red else '6a4a2c 8e683e b48a58 d0a878', 'slime', contrast=.45)
    stem = mat('b8ac98 d6ccb8 efe8d8 fffaf0', contrast=.4)
    gill = mat('d0a090 e8c4b4 f8e4d8', contrast=.5)
    horn = mat('8a7a5c b4a482 d8caa8 f2e8cc', contrast=.45)
    hoof = mat('1a1614 2c2622 423a34', contrast=.4)
    myc = mat('6a5a6a 8a7a8c a89aaa c8bcc8', 'fur', contrast=.7, tear=4)
    dots = lambda w, h: draw(w, h, ('s', lambda x, y: (x * 3 + y * 5) % 11 < 2 and (x + y) % 2 == 0)) if red else None
    def shroom(at, name, pos, r, w, hh, rot=(0, 0, 0)):
        q = at.part(name, pos, rot).box((-1.5 if w < 9 else -2.5, -hh, -1.5 if w < 9 else -2.5), (3 if w < 9 else 5, hh + 1, 3 if w < 9 else 5), stem, share=f'stem{w}')
        q.box((-w / 2, -hh - w // 3, -w / 2), (w, w // 3, w), cap, share=f'cap{w}', decor=red and dict(top=dots(w, w), front=dots(w, w // 3), left=dots(w, w // 3), right=dots(w, w // 3), back=dots(w, w // 3)) or None).box((-w / 2 + 1, -hh, -w / 2 + 1), (w - 2, 1, w - 2), gill, share=f'gill{w}')
        q.box((-w / 2 + 2, -hh - w // 3 - 2, -w / 2 + 2), (w - 4, 2, w - 4), cap, share=f'captop{w}')
        return q
    t = m.root.part('trunk', (0, -26, 2))
    be = t.part('belly').box((-11, -11, -8), (22, 21, 22), hide, decor=dict(left=['', '', '', '....WWWW..........', '...WWWWWW....WWW..', '...WWWWW....WWWWW.', '....WWW......WWW..'], right=['', '', '', '..WWW.......WWWW..', '.WWWWW.....WWWWWW.', '..WWW.......WWWW..'])).box((-9, 8, -7), (18, 4, 20), pale)
    be.part('rump', (0, 0, 13)).box((-10.5, -10, 0), (21, 20, 9), hide)
    ch = be.part('chest', (0, -1, -7)).box((-12, -12, -9), (24, 23, 12), hide).box((-9, 8, -10), (18, 6, 10), myc)
    be.box((-9, -12, -12), (18, 2, 30), myc)
    shroom(be, 'cap0', (3, -11, 9), 0, 16, 10, (.08, 0, .12)); shroom(be, 'cap1', (-6, -11, 2), 0, 11, 7, (-.1, 0, -.25)); shroom(ch, 'cap2', (4, -12, -2), 0, 9, 6, (-.2, 0, .2)); shroom(be, 'cap3', (-7, -10, 15), 0, 8, 5, (.2, 0, -.3))
    n = ch.part('neck', (0, -4, -8), (.1, 0, 0)).box((-7, -8, -7), (14, 16, 10), hide)
    e = ['kkkk', 'kyYk', 'kkkk']
    h = n.part('head', (0, -3, -6), (.1, 0, 0)).box((-7, -8, -11), (14, 14, 12), hide, decor=dict(front=eye_face(14, 14, ((1, 4, e), (9, 4, [r[::-1] for r in e])), ((5, 0, ['WWWW', 'WWWW', '.WW.', '.WW.', '.WW.']),))))
    h.box((-5, 0, -16), (10, 6, 6), pale, decor=dict(front=['', '.kk....kk.', '.kk....kk.'])).part('jaw', (0, 5, -5), (.04, 0, 0)).box((-4, 0, -10), (8, 3, 11), pale, decor=dict(top=['.pppppp.'] * 10))
    shroom(h, 'cap4', (0, -7, -4), 0, 10, 4, (-.1, 0, .05))
    for s in (-1, 1):
        o = h.part(side('horn', s), (6.5 * s, -6, -4), (0, 0, -.2 * s)).box((0 if s > 0 else -8, -2, -2), (8, 4, 4), horn, share='horn', mirror=s > 0)
        o.box((5 if s > 0 else -8, -9, -1.5), (3, 8, 3), horn, share='horn2', mirror=s > 0)
        h.part(side('ear', s), (7 * s, -3, -1), (0, 0, .35 * s)).box((0 if s > 0 else -7, -1.5, -1.5), (7, 4, 3), hide, share='ear', mirror=s > 0)
        for k, z in (('fore', -11), ('hind', 17)):
            l = t.part(side(k, s), (7.5 * s, 3, z)).box((-4.5, -5, -4.5), (9, 15, 9), hide, share='thigh' + k, mirror=s > 0)
            l.part(side(k + 'shin', s), (0, 9, 0)).box((-3, 0, -3), (6, 11, 6), hide, share='shin', mirror=s > 0).box((-4, 10, -4.5), (8, 4, 8), hoof, share='hoof', mirror=s > 0)
    q = be.part('tail1', (0, -7, 22), (.3, 0, 0)).box((-1, 0, -1), (2, 14, 2), hide)
    shroom(q, 'cap5', (0, 15, 0), 0, 6, 2, (math.pi, 0, 0)).pivot
    return m

mooshroom.skins = ('', '_brown')

def hairball():
    m = Model('hairball', {}); m.root.pivot = (0, 0, 0)
    f = mat('3a2e24 5a4838 7e6852 a48c70', 'fur', contrast=.9)
    m.root.box((-3, -3, -3), (6, 6, 6), f).box((-4, -1, -2), (8, 3, 4), f).box((-2, -4, -1), (3, 8, 3), f)
    return m

def plume():
    m = Model('plume', {}); m.root.pivot = (0, 0, 0)
    m.root.box((-.5, -.5, -6), (1, 1, 12), mat('c8c0b0 f0ece0 ffffff')).box((-2.5, 0, -4), (5, 1, 4), mat('b01818 e03020 f86048', 'fur')).box((-2.5, 0, 0), (5, 1, 4), mat('14409a 2a6ad0 5aa0f0', 'fur')).box((-1.5, 0, 4), (3, 1, 3), mat('f0b830 ffe070', 'fur'))
    return m

def batling():
    m = Model('batling', dict(r='ff4a3a*')); m.root.pivot = (0, 0, 0)
    f, w = mat('1c1416 2e2024 463238 60464e', 'fur'), mat('451e28 66303c 8a4854')
    m.root.box((-2, -2, -3), (4, 4, 6), f, decor=dict(front=['....', 'r..r'])).box((-2, -5, -2), (1, 3, 1), f).box((1, -5, -2), (1, 3, 1), f)
    for s in (-1, 1): m.root.box((2 if s > 0 else -8, -1, -2), (6, 1, 4), w, share='w', mirror=s > 0)
    return m

def toadstool_bomb():
    m = Model('toadstool_bomb', dict(s='f8f0e0')); m.root.pivot = (0, 0, 0)
    c, st = mat('8a1010 b81c18 e03428 f86a58', 'slime', contrast=.45), mat('b8ac98 d6ccb8 efe8d8 fffaf0', contrast=.4)
    d = ['..........', '.ss....ss.', '.ss....ss.', '..........']
    m.root.box((-5, -4, -5), (10, 4, 10), c, decor=dict(front=d, back=d, left=d, right=d, top=['..........', '.ss....ss.', '.ss....ss.', '....ss....', '....ss....', '.ss....ss.', '.ss....ss.'])).box((-3, -6, -3), (6, 2, 6), c).box((-2, 0, -2), (4, 5, 4), st)
    return m

def toadstool():
    m = Model('toadstool', dict(s='f8f0e0'))
    c, st, g = mat('8a1010 b81c18 e03428 f86a58', 'slime', contrast=.45), mat('b8ac98 d6ccb8 efe8d8 fffaf0', contrast=.4), mat('d0a090 e8c4b4 f8e4d8', contrast=.5)
    d = ['..............', '.ss....ss..ss.', '.ss....ss..ss.', '...ss.........']
    m.root.box((-3, -16, -3), (6, 16, 6), st).box((-7, -20, -7), (14, 4, 14), c, decor=dict(front=d, back=d, left=d, right=d)).box((-5, -23, -5), (10, 3, 10), c).box((-6, -16, -6), (12, 1, 12), g).box((-5, -6, 2), (3, 6, 3), st).box((-6, -8, 1), (5, 2, 5), c)
    return m

def allay():
    m = Model('allay', dict(w='ffffff*', e='1a3a8a', k='0c2050', c='b8f4ff*', o='ffe88a*', l='5a3a10'))
    sk, dp, pl = mat('2a6ac8 3e94e0 5ac0f4 90e0ff c8f6ff', 'slime', contrast=.5), mat('1c3f9a 2a62c4 3f8ce4 64b8f8', 'cloth', contrast=.55), mat('90e0ff c8f6ff f0ffff', 'slime', glow=True, contrast=.3)
    wg = mat('5ab4f0 8ad8ff c0f2ff f0ffff', 'slime', alpha=150, contrast=.5, edge=.3)
    gold, wood, am = mat('8a5a10 c8901e f0c040 ffe88a', 'metal', edge=.2), mat('4a2c10 6e451c 94602a b47c3a', 'wood', contrast=.6), mat('6a2ab0 9a5ae0 c89aff f0dcff', 'slime', glow=True, contrast=.4)
    t = m.root.part('trunk', (0, -22, 0))
    t.box((-6, -8, -4), (12, 11, 8), sk).box((-5, 3, -3), (10, 5, 6), dp)
    t.part('heart', (0, -3, -4)).box((-2, -2, -1), (4, 4, 2), pl)
    v = t.part('veil', (0, 7, 0)).box((-6, 0, -4), (12, 7, 8), mat('1c3f9a 2a62c4 3f8ce4 64b8f8', 'cloth', contrast=.6, tear=2, strips=True))
    v.part('wisp', (0, 6, 1), (.2, 0, 0)).box((-3, 0, -2), (6, 8, 4), mat('2a62c4 5ac0f4 90e0ff', 'cloth', contrast=.6, tear=4, strips=True))
    h = t.part('head', (0, -8, 0)).box((-7, -12, -6), (14, 12, 12), sk, decor=dict(front=['..............'] * 4 + ['.cee......eec.', '.ceww....wwec.', '.eeww....wwee.', '.eeee....eeee.', '..ee......ee..', '......cc......', '.....c..c.....', '..............']))
    h.box((-8, -14, -3), (16, 5, 10), dp)
    for i, (x, r) in enumerate(((-4, -.35), (0, 0), (4, .35))): h.part(f'lock{i}', (x, -13, 3), (-.7, 0, r)).box((-1.5, -9 - 2 * (i == 1), -1), (3, 10 + 2 * (i == 1), 2), pl if i == 1 else dp, share='lock' + str(i == 1))
    for s in (-1, 1):
        a = t.part(side('arm', s), (7 * s, -6, 0), (-.25, 0, -.22 * s)).box((-2 if s > 0 else -2, -2, -2.5), (4, 9, 5), sk, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (0, 6, 0), (-.6, 0, 0)).box((-2, 0, -2), (4, 9, 4), sk, share='fore', mirror=s > 0).box((-2.5, 2, -2.5), (5, 3, 5), gold, share='ring', mirror=s > 0)
        for i in range(3): f.box((-2 + i * 1.5, 9, -2), (1, 4, 1), pl, share='finger')
        u = t.part(side('wing', s), (3 * s, -7, 4), (.1, -.5 * s, -.25 * s)).box((0 if s > 0 else -20, -12, 0), (20, 14, 1), wg, share='wing', mirror=s > 0)
        u.part(side('wingtip', s), (18 * s, -4, 0), (0, -.3 * s, -.2 * s)).box((0 if s > 0 else -9, -9, 0), (9, 11, 1), wg, share='wingt', mirror=s > 0)
        t.part(side('lowwing', s), (3 * s, 0, 4), (.1, -.55 * s, .4 * s)).box((0 if s > 0 else -14, -2, 0), (14, 9, 1), wg, share='lwing', mirror=s > 0)
        t.part(side('gem', s), (6 * s, -8, 1), (-.2, 0, .5 * s)).box((-1.5, -7, -1.5), (3, 8, 3), am, share='gem').box((.5, -4, -.5), (2, 4, 2), am, share='gem2')
    o = [t.part(f'loot{i}', (round(17 * math.sin(i * 1.571), 1), -4 + (i % 2) * 5, round(17 * math.cos(i * 1.571), 1))) for i in range(4)] # everything it has picked up
    o[0].box((-4, -4, -4), (8, 7, 8), wood, decor=dict(front=['', '...oo...', '...oo...'], left=['', '...oo...'], right=['', '...oo...'], back=['', '...oo...'])).box((-4.5, -2, -4.5), (9, 1, 9), gold)
    o[1].box((-1, -11, -1), (2, 14, 2), mat('5a7a8a 9ac4d0 d8f4f8', 'metal', edge=.2)).box((-3, 3, -1), (6, 2, 2), gold).box((-1, 5, -1), (2, 4, 2), wood)
    o[2].box((-1.5, -5, -1.5), (3, 9, 3), am).box((1, -2, -1), (2, 5, 2), am)
    o[3].box((-4, -2, -2), (8, 4, 4), gold).box((-3, -5, -1.5), (6, 3, 3), gold)
    return m

def sniffer():
    m = Model('sniffer', dict(k='140a06', y='ffd45a*', Y='c88a20*', w='fff4d8', n='6a3a18', p='c88a90'))
    fur, moss = mat('4a1810 6c281a 8e3c26 b05838 d07c54', 'fur', contrast=.6), mat('24481e 38682c 52883e 74ac58 a0d080', 'fur', contrast=.7)
    snout, pale, claw = mat('8a6a28 b48e3a d8b458 f0d88a', contrast=.4), mat('a07040 c4945a e0b880', 'fur', contrast=.5), mat('2a1a10 40281a 5a3a28', contrast=.4)
    petal, stem, pod = mat('c03010 f06018 ff9830 ffd860', 'slime', glow=True, contrast=.5), mat('2a5a1a 3e8a2a 64b440', contrast=.5), mat('2a5a5a 3e8a80 6ac0a8 a8e8cc', 'slime', contrast=.5)
    t = m.root.part('trunk', (0, -24, 2))
    be = t.part('belly').box((-13, -11, -13), (26, 20, 28), fur).box((-14, -13, -14), (28, 6, 30), moss)
    ru = be.part('rump', (0, 0, 14)).box((-12, -10, 0), (24, 18, 11), fur).box((-13, -12, 0), (26, 6, 12), moss)
    ru.part('tail1', (0, -4, 10), (.5, 0, 0)).box((-2, -1, 0), (4, 4, 10), fur).box((-3, -2, 8), (6, 6, 5), moss)
    ch = be.part('chest', (0, 0, -12)).box((-12, -10, -8), (24, 18, 9), fur).box((-13, -12, -8), (26, 6, 9), moss)
    n = ch.part('neck', (0, -1, -6), (.1, 0, 0)).box((-8, -7, -7), (16, 14, 9), fur)
    h = n.part('head', (0, 0, -6), (-.1, 0, 0)).box((-9, -9, -12), (18, 16, 13), fur, decor=dict(front=eye_face(18, 16, ((1, 3, ['kkkk', 'kyyk', 'kYyk', '.kk.']), (13, 3, ['kkkk', 'kyyk', 'kyYk', '.kk.']))), right=eye_face(13, 16, ((1, 3, ['kkk.', 'kyyk', 'kYyk', '.kk.']),)), left=eye_face(13, 16, ((8, 3, ['.kkk', 'kyyk', 'kyYk', '.kk.']),))))
    h.box((-8, -11, -11), (16, 4, 12), moss)
    sn = h.part('snout', (0, 1, -11)).box((-7, -4, -9), (14, 8, 10), snout, decor=dict(front=['', '', '..nnn....nnn..', '..nkn....nkn..', '..nnn....nnn..'])).box((-5, -6, -6), (10, 3, 7), snout)
    h.part('jaw', (0, 6, -9), (.05, 0, 0)).box((-6, -1, -8), (12, 3, 11), pale, decor=dict(top=['.pppppppppp.'] * 9))
    for s in (-1, 1):
        h.part(side('ear', s), (9 * s, -6, -4), (0, 0, -.25 * s)).box((0 if s > 0 else -3, -1, -4), (3, 15, 8), pale, share='ear', mirror=s > 0)
        for k, z in (('fore', -14), ('mid', 2), ('hind', 17)):
            l = t.part(side(k, s), (9.5 * s, 4, z)).box((-4, -3, -4), (8, 13, 8), fur, share='thigh', mirror=s > 0)
            q = l.part(side(k + 'shin', s), (0, 10, 0)).box((-4, -1, -4), (8, 11, 8), fur, share='shin', mirror=s > 0).box((-4.5, 7, -5.5), (9, 3, 10), pale, share='paw', mirror=s > 0)
            for i in range(3): q.box((-4 + i * 3, 8, -7), (2, 2, 2), claw, share='claw')
    for i, (x, z, r, a) in enumerate(((-7, -6, -.25, -.1), (6, 4, .2, .15), (-3, 14, -.1, .35))): # torchflowers
        f = be.part(f'flower{i}', (x, -12, z), (a, 0, r)).box((-1, -9, -1), (2, 10, 2), stem, share='stem').box((-3, -14, -3), (6, 5, 6), petal, share='bloom').box((-1.5, -17, -1.5), (3, 3, 3), petal, share='bloom2')
        f.box((-4, -5, -.5), (8, 3, 1), stem, share='leaf')
    for i, (x, z, r) in enumerate(((7, -8, .3), (-8, 5, -.35))): # pitcher plants
        f = be.part(f'pod{i}', (x, -12, z), (0, 0, r)).box((-1, -5, -1), (2, 6, 2), stem, share='pstem').box((-4, -13, -4), (8, 9, 8), pod, share='pod').box((-5, -14, -5), (10, 2, 10), mat('6a4aa0 9a7ad0 d0b8f8', 'slime', contrast=.4), share='lip')
    return m

def cave_spider():
    m = Model('cave_spider', dict(r='ff3a2a*', R='a81010*', w='ffe0d0*', k='040c0e', g='4affc8*', G='14a07a*'))
    hide, plate = mat('06181c 0c2a30 14424a 20606a 34838c', 'fur', contrast=.6), mat('08141a 10262e 1c3c46 2e5a64 4a828a', 'chitin')
    ven, bone = mat('0a7a5a 14b888 4affc8 c0fff0', 'slime', glow=True, contrast=.5), mat('6e6f5f 98a08a c0ccb4 e8f4dc', contrast=.35)
    b = m.root.part('body', (0, -13, 0)).box((-5, -4, -6), (10, 8, 12), hide).box((-4, -6, -5), (8, 3, 10), plate)
    h = b.part('head', (0, -1, -6)).box((-5, -5, -9), (10, 9, 9), hide, decor=dict(front=['..........', '.r..rr..r.', '...rwwr...', '.rr.rr.rr.', '.rw....wr.', '....kk....', '..kkkkkk..'], right=['', '.......r.', '..r...rr.', '......rw.'], left=['', '.r.......', '.rr...r..', '.wr......'])).box((-6, -7, -7), (12, 3, 7), plate)
    for s in (-1, 1):
        f = h.part(side('fang', s), (2.8 * s, 3, -8), (-.25, 0, -.16 * s)).box((-1.5, 0, -2), (3, 5, 4), plate, share='fang', mirror=s > 0)
        f.part(side('fang_tip', s), (0, 5, 0), (.5, 0, 0)).box((-1, -1, -1), (2, 6, 2), ven, share='fangt')
        h.part(side('palp', s), (5 * s, 2, -6), (.4, -.35 * s, 0)).box((-1, -1, -7), (2, 2, 7), hide, share='palp', mirror=s > 0)
        h.part(side('horn', s), (4 * s, -6, -4), (.6, 0, .45 * s)).box((-1, -8, -1), (2, 9, 2), bone, share='horn')
    a = b.part('abdomen', (0, -2, 5), (.55, 0, 0)).box((-3, -3, 0), (6, 6, 4), plate).box((-8, -9, 3), (16, 14, 17), hide, decor=dict(top=[''] * 2 + ['...g........g...', '....gg....gg....', '......g..g......', '.......gg.......', '.......gg.......', '......g..g......', '....gg....gg....', '...g........g...'])).box((-6, -11, 6), (12, 3, 11), plate)
    for i, (x, y, z, q) in enumerate(((-5, -10, 9, 5), (4, -11, 12, 6), (-1, -9, 18, 5), (-8, -3, 13, 4), (8, -4, 9, 4))): a.part(f'sac{i}', (x, y, z)).box((-q / 2, -q / 2, -q / 2), (q, q, q), ven, share=f'sac{q}')
    a.part('stinger', (0, 0, 19), (.5, 0, 0)).box((-2, -2, 0), (4, 4, 4), plate).box((-1, -1, 4), (2, 2, 7), ven)
    for i, z in enumerate((6, 10, 14)): a.part(f'quill{i}', (0, -10, z), (-.5 - .15 * i, 0, 0)).box((-1, -9 + i, -1), (2, 10 - i, 2), bone)
    for s in (-1, 1):
        for i, (z, yaw, lift) in enumerate(((-4, -.85, .82), (-1, -.3, .72), (2, .3, .72), (5, .85, .8))):
            x = lambda a, w: a if s > 0 else -a - w
            up = m.root.part(side(f'leg{i}', s), (4 * s, -13, z), (0, -yaw * s, -lift * s)).box((x(-1, 15), -1.5, -1.5), (15, 3, 3), hide, share='legu', mirror=s > 0)
            low = up.part(side(f'shin{i}', s), (13 * s, 0, 0), (0, 0, 1.85 * s)).box((x(-1, 20), -1, -1), (20, 2, 2), plate, share='legl', mirror=s > 0)
            low.part(side(f'tip{i}', s), (18 * s, 0, 0), (0, 0, .2 * s)).box((x(-1, 6), -.5, -.5), (6, 1, 1), ven, share='tip', mirror=s > 0)
    return m

def vex():
    m = Model('vex', dict(r='ff3a2a*', w='fff0e0*', k='141a28', R='b01818*', o='ffb060*'))
    sk, dk = mat('3e5068 566c88 7690ac 9ab4cc c4dcec', 'flesh', contrast=.55), mat('1e2838 2c3a50 40526e 5a7090', 'cloth', contrast=.6)
    rag, wg = mat('2c3a50 40526e 5a7090 86a0bc', 'cloth', contrast=.7, tear=5, strips=True), mat('6a86a4 90b0cc bcdaf0 e4f6ff', 'slime', alpha=140, contrast=.5, edge=.3)
    red, steel, gold = mat('7a0c0c b81c18 f03a28 ff8a60', 'slime', glow=True, contrast=.5), mat('4a5260 78828e a8b2bc dce4ea', 'metal', edge=.25), mat('5a3a10 8a6020 c09038', 'metal', edge=.2)
    t = m.root.part('trunk', (0, -22, 0)).box((-6, -9, -4), (12, 10, 8), sk, decor=dict(front=['............', '..r......r..', '...r....r...', '....rrrr....', '...r.rr.r...', '..r..rr..r..'])).box((-4, 1, -3), (8, 6, 6), sk).box((-7, -10, -4.5), (14, 4, 9), dk)
    t.part('heart', (0, -4, -4)).box((-1.5, -1.5, -1), (3, 3, 2), red)
    r0 = t.part('tail0', (0, 5, 0), (.25, 0, 0)).box((-5, 0, -3.5), (10, 9, 7), rag)
    r0.part('tailb0', (0, 8, 0), (.35, 0, 0)).box((-3, 0, -2), (6, 10, 4), rag)
    for s in (-1, 1): t.part(side('rag', s), (5 * s, 3, 1), (.2, 0, -.2 * s)).box((-2, 0, -2), (4, 11, 4), rag, share='ragt', mirror=s > 0)
    h = t.part('head', (0, -9, 0)).box((-6, -11, -6), (12, 11, 12), sk, decor=dict(front=['............', '.k........k.', '.kk......kk.', '.krk....krk.', '.krwr..rwrk.', '..rrr..rrr..', '............', '...kkkkkk...', '..kwkwwkwk..', '...kkkkkk...']))
    h.part('jaw', (0, -1, -3), (.05, 0, 0)).box((-5, -1, -3.5), (10, 3, 7), sk, decor=dict(front=['..w..ww..w']))
    h.box((-7, -13, -5), (14, 5, 12), dk)
    for s in (-1, 1):
        h.part(side('ear', s), (6 * s, -7, 1), (0, -.4 * s, -.3 * s)).box((0 if s > 0 else -11, -3, -1), (11, 5, 2), sk, share='ear', mirror=s > 0)
        h.part(side('horn', s), (4 * s, -12, 1), (.5, 0, .4 * s)).box((-1.5, -8, -1.5), (3, 9, 3), steel, share='horn').box((-1, -12, -1), (2, 4, 2), red, share='hornt')
        a = t.part(side('arm', s), (7 * s, -7, 0), (-.35, 0, -.3 * s)).box((-2, -2, -2.5), (4, 11, 5), sk, share='arm', mirror=s > 0).box((-3 if s > 0 else -4, -4, -3.5), (7, 5, 7), dk, share='pad', mirror=s > 0)
        f = a.part(side('forearm', s), (0, 8, 0), (-.7, 0, 0)).box((-2, 0, -2), (4, 10, 4), sk, share='fore', mirror=s > 0).box((-2.5, 3, -2.5), (5, 4, 5), dk, share='cuff', mirror=s > 0)
        b = f.part(side('blade', s), (0, 10, 0), (-1.1, 0, 0)).box((-1, -5, -1), (2, 7, 2), gold, share='grip').box((-4, 2, -1.5), (8, 2, 3), gold, share='guard').box((-2, 4, -.5), (4, 20, 1), steel, share='blade').box((-1, 6, -1), (2, 14, 2), red, share='rune').box((-1, 24, -.5), (2, 4, 1), steel, share='point')
        u = t.part(side('wing', s), (3 * s, -8, 4), (.15, -.5 * s, -.45 * s)).box((0 if s > 0 else -21, -5, 0), (21, 13, 1), wg, share='wing', mirror=s > 0).box((0 if s > 0 else -21, -6, -.5), (21, 2, 2), dk, share='bone', mirror=s > 0)
        u.part(side('wingtip', s), (20 * s, -4, 0), (0, -.2 * s, .5 * s)).box((0 if s > 0 else -12, -2, 0), (12, 11, 1), wg, share='wingt', mirror=s > 0).box((0 if s > 0 else -13, -2, -.5), (13, 2, 2), dk, share='bonet', mirror=s > 0)
    return m

def treasure():
    m = Model('treasure', dict(o='ffe88a')); m.root.pivot = (0, 0, 0)
    w, g = mat('4a2c10 6e451c 94602a b47c3a', 'wood', contrast=.6), mat('8a5a10 c8901e f0c040 ffe88a', 'metal', edge=.2)
    m.root.box((-6, -5, -5), (12, 10, 10), w, decor=dict(front=['', '', '', '....oooo....', '....oooo....'])).box((-7, -2, -6), (14, 2, 12), g).box((-7, -6, -6), (2, 12, 12), g, share='band').box((5, -6, -6), (2, 12, 12), g, share='band').box((-3, -8, -2), (3, 3, 3), mat('6a2ab0 9a5ae0 c89aff f0dcff', 'slime', glow=True)).box((1, -7, 0), (3, 2, 3), g)
    return m

def refrain():
    m = Model('refrain', {}); m.root.pivot = (0, 0, 0)
    c = mat('2a8ae0 5ac0f4 a0e8ff ffffff', 'slime', glow=True, contrast=.4)
    m.root.box((-4, 1, -2), (4, 3, 4), c).box((3, 0, -2), (4, 3, 4), c).box((-1, -6, -1), (1, 8, 2), c).box((6, -7, -1), (1, 8, 2), c).box((-1, -8, -1), (8, 3, 2), c)
    return m

def clod():
    m = Model('clod', {}); m.root.pivot = (0, 0, 0)
    d, g = mat('3a2414 543820 74502e 946c42', 'stone', contrast=.8), mat('2e5a1e 468030 6aa848', 'fur', contrast=.7)
    m.root.box((-6, -5, -5), (12, 10, 11), d).box((-4, -7, -4), (9, 3, 8), g).box((-8, -2, -3), (3, 5, 6), d).box((4, -1, -6), (4, 5, 5), d).box((-1, 4, -1), (2, 4, 2), mat('a08050 d0b078', contrast=.4))
    return m

def venom():
    m = Model('venom', {}); m.root.pivot = (0, 0, 0)
    v = mat('0a7a5a 14b888 4affc8 c0fff0', 'slime', glow=True, contrast=.5)
    m.root.box((-2.5, -2.5, -4), (5, 5, 7), v).box((-1.5, -1.5, 3), (3, 3, 4), v).box((-.5, -.5, 7), (1, 1, 3), v)
    return m

def venom_quill():
    m = Model('venom_quill', {}); m.root.pivot = (0, 0, 0)
    m.root.box((-.5, -.5, -8), (1, 1, 5), mat('0a7a5a 4affc8 c0fff0', 'slime', glow=True)).box((-1, -1, -3), (2, 2, 9), mat('6e6f5f 98a08a c0ccb4 e8f4dc', contrast=.35)).box((-2, 0, 3), (4, 1, 3), mat('10262e 1c3c46 2e5a64', 'chitin'))
    return m

def ghost_blade():
    m = Model('ghost_blade', {}); m.root.pivot = (0, 0, 0)
    s, r = mat('6a86a4 90b0cc bcdaf0 e4f6ff', 'metal', edge=.3), mat('7a0c0c b81c18 f03a28 ff8a60', 'slime', glow=True)
    m.root.box((-2.5, -.5, -12), (5, 1, 16), s).box((-1, -1, -11), (2, 2, 13), r).box((-1, -.5, -15), (2, 1, 3), s).box((-4.5, -1, 4), (9, 2, 2), mat('5a3a10 8a6020 c09038', 'metal', edge=.2)).box((-1, -1, 6), (2, 2, 5), mat('1e2838 40526e', 'cloth'))
    return m

def torchflower():
    m = Model('torchflower', {})
    p, s = mat('c03010 f06018 ff9830 ffd860', 'slime', glow=True, contrast=.5), mat('2a5a1a 3e8a2a 64b440', contrast=.5)
    m.root.box((-1.5, -18, -1.5), (3, 18, 3), s).box((-6, -10, -.5), (12, 8, 1), s).box((-.5, -9, -6), (1, 7, 12), s).box((-5, -25, -5), (10, 7, 10), p).box((-3, -30, -3), (6, 5, 6), p).box((-1, -33, -1), (2, 3, 2), p)
    for i in range(4):
        a = i * math.pi / 2; m.root.part(f'petal{i}', (round(math.sin(a) * 5, 2), -21, round(math.cos(a) * 5, 2)), (.5 * round(math.cos(a)), 0, -.5 * round(math.sin(a)))).box((-2, -5, -2), (4, 7, 4), p, share='petal')
    return m

def pitcher_plant():
    m = Model('pitcher_plant', dict(k='1a2a3a'))
    p, l, s = mat('2a5a5a 3e8a80 6ac0a8 a8e8cc', 'slime', contrast=.5), mat('6a4aa0 9a7ad0 d0b8f8', 'slime', contrast=.4), mat('2a5a1a 3e8a2a 64b440', contrast=.5)
    m.root.box((-1.5, -10, -1.5), (3, 10, 3), s).box((-7, -5, -.5), (14, 5, 1), s).box((-.5, -5, -7), (1, 5, 14), s).box((-5, -24, -5), (10, 14, 10), p).box((-7, -27, -7), (14, 3, 14), l, decor=dict(top=['..............'] * 3 + ['...kkkkkkkk...'] * 8))
    for i in range(4):
        a = i * math.pi / 2; m.root.part(f'fang{i}', (round(math.sin(a) * 6.5, 2), -26, round(math.cos(a) * 6.5, 2)), (-.35 * round(math.cos(a)), 0, .35 * round(math.sin(a)))).box((-1, -5, -1), (2, 6, 2), l, share='fang')
    return m

def illusioner():
    m = Model('illusioner', dict(k='101018', w='e8ecff*', c='7ab8ff*', C='2a62c8*', o='f4d060', O='a87a18', n='7a7e7e', b='2a2e36', s='c8e4ff*'))
    skin, robe, robe2 = mat('5e6466 7a8284 98a0a0 b4bcba ccd2ce', contrast=.45), mat('0c1a48 142a6e 1f3f98 2f5ac0 4a7ae0', 'cloth', contrast=.55), mat('0a1030 101c4c 1a2c6e 26408e', 'cloth', contrast=.55)
    trim, boot, glass = mat('7a5210 a87418 d49c28 f4c640 ffe88a', 'metal', edge=.2), mat('14141c 22222e 343444 4a4a5c'), mat('5a8ad0 8abcf4 c4e4ff ffffff', 'slime', glow=True, contrast=.5)
    bow = mat('2a2a4a 40406e 5e5e98 8a8ac8', 'metal', edge=.2)
    star = ['........................', '..w.......c.......w.....', '......c.......w.......c.', '............c...........', '...w....w.........c..w..', '.........c....w.........']
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (4 * s, -20, 1), (-.08, 0, -.05 * s)).box((-3, -1, -3), (6, 12, 6), robe2, share='thigh', mirror=s > 0)
        l.part(side('shin', s), (0, 10, 0), (.14, 0, 0)).box((-3, 0, -3), (6, 10, 6), robe2, share='shin', mirror=s > 0).box((-3.5, 6, -4.5), (7, 4, 8), boot, share='boot', mirror=s > 0)
    belly = m.root.part('belly', (0, -20, 1), (.06, 0, 0)).box((-7, -11, -4.5), (14, 13, 9), robe, decor=dict(front=star, back=star)).box((-7.5, -2, -5), (15, 3, 10), trim)
    for i, (z, r) in enumerate(((-5, -.08), (5, .1))): belly.part(('skirt_f', 'skirt_b')[i], (0, 1, z), (r, 0, 0)).box((-7, 0, -1), (14, 17, 2), mat('0c1a48 142a6e 1f3f98 2f5ac0', 'cloth', contrast=.55, tear=3), share='skirt', decor=dict(front=star, back=star))
    chest = belly.part('chest', (0, -10, 0), (.1, 0, 0)).box((-9, -12, -5.5), (18, 13, 11), robe, decor=dict(front=['.' * 18, '..w....oooo....c..', '......o....o......', '...c..o.kk.o..w...', '......o.kk.o......', '..w...o....o...c..', '.......oooo.......'], back=star)).box((-10, -13, -6.5), (20, 4, 13), robe2)
    cape = chest.part('cape', (0, -10, 6), (.12, 0, 0)).box((-9, 0, 0), (18, 14, 1), robe2, decor=dict(back=star * 2))
    cape.part('cape2', (0, 14, 0), (.1, 0, 0)).box((-10, 0, 0), (20, 14, 1), mat('0a1030 101c4c 1a2c6e 26408e', 'cloth', contrast=.55, tear=5), decor=dict(back=star * 2))
    head = chest.part('head', (0, -12, -1), (-.12, 0, 0)).box((-5, -11, -5.5), (10, 12, 10), skin, decor=dict(front=['', '', '', '', '.bb....bb.', '..bb..bb..', '.kwc..cwk.', '.kck..kck.', '....nn....']))
    head.box((-6.5, -13, -6.5), (13, 6, 12), robe).box((-5, -18, -4.5), (10, 5, 9), robe).part('hat', (0, -17, 0), (.35, 0, .1)).box((-3.5, -6, -3), (7, 7, 6), robe, decor=dict(front=['...w...'])).part('hat2', (0, -5, 0), (.6, 0, .15)).box((-2, -6, -2), (4, 7, 4), robe).box((-1, -9, -1), (2, 3, 2), glass)
    head.box((-6.5, -7, -7), (13, 1, 13), trim)
    head.part('nose', (0, -4, -5.5), (-.12, 0, 0)).box((-1.5, -1, -3), (3, 7, 3), skin)
    head.part('jaw', (0, 1, 0), (.05, 0, 0)).box((-4, 0, -5), (8, 2, 7), skin)
    for s in (-1, 1):
        a = chest.part(side('arm', s), (9.5 * s, -9, 0), (-.35, 0, -.16 * s)).box((-3 if s > 0 else -4, -3, -3.5), (7, 13, 7), robe, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (.3 * s, 9, 0), (-.7, 0, 0)).box((-2, 0, -2), (4, 12, 4), skin, share='fore', mirror=s > 0).box((-4, -2, -4), (8, 9, 8), robe, share='sleeve', mirror=s > 0, decor={q: [''] * 7 + ['oooooooo', 'OOOOOOOO'] for q in ('front', 'back', 'left', 'right')})
        g = f.part(side('fist', s), (0, 12, 0)).box((-2.5, -1, -2.5), (5, 5, 5), skin, share='fist', mirror=s > 0)
        if s < 0: g.part('orb', (0, 6, -1)).box((-3, -3, -3), (6, 6, 6), glass)
        else:
            b = g.part('bow', (0, 2, -1), (1.5, 0, 0)).box((-1, -4, -1), (2, 8, 2), mat('5a3a18 7e5626 a87a3c'))
            for t in (-1, 1): b.part('limb_u' if t < 0 else 'limb_d', (0, 4 * t, 0), (.35 * t, 0, 0)).box((-1, 0 if t > 0 else -14, -1), (2, 14, 2), bow, share=f'limb{t}').box((-.5, 13 if t > 0 else -17, 0), (1, 4, 4), glass, share=f'limbt{t}')
            b.box((-.5, -16, 5), (1, 32, 1), mat('c8e4ff ffffff', 'slime', glow=True))
    for i in range(4): # mirrors around him
        a = i * math.pi / 2 + .4
        chest.part(f'mirror{i}', (round(math.sin(a) * 18, 2), -8 + (i % 2) * 8, round(math.cos(a) * 18, 2)), (0, round(a, 3), .15 - .3 * (i % 2))).box((-3, -5, -.5), (6, 10, 1), mat('8abcf4 c4e4ff ffffff', 'slime', alpha=170, contrast=.4, edge=.3), share='mir').box((-4, -6, -1), (8, 1, 2), trim, share='mf').box((-4, 5, -1), (8, 1, 2), trim, share='mf')
    return m

def giant():
    m = Model('giant', dict(k='0a0c08', r='ffb02a*', R='c84a10*', t='e8dcb8', d='6a1410', D='3a0a08', o='c8a050', g='4a7a2a'))
    skin, shirt, pant = mat('2e4a26 3f6434 527e42 6a9a54 84b46a', contrast=.5), mat('0e4a4e 146468 1c8488 34a4a4', 'cloth', contrast=.6, tear=2), mat('241c5a 342a7a 463a9c 5c50bc', 'cloth', contrast=.55)
    moss, bone, rock = mat('24481e 3a6a2a 548a3a 78ac54', 'fur', contrast=.7), mat('8a8060 b4aa84 dcd4ae f8f2d4', contrast=.35), mat('4a4a4a 646464 828282 a0a0a0', 'stone', contrast=.7)
    wood, leaf, steel = mat('3a2412 50341c 6a4828 846038', 'fur', contrast=.5), mat('16361a 224e24 34702e 4c9040', 'fur', contrast=.7, tear=2), mat('4a5058 6e767e 98a0a8 c8d0d8', 'metal', edge=.25)
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (4.5 * s, -18, 0), (-.05, 0, -.04 * s)).box((-4, -1, -4), (8, 11, 8), pant, share='thigh', mirror=s > 0)
        q = l.part(side('shin', s), (0, 9, 0), (.12, 0, 0)).box((-3.5, 0, -3.5), (7, 9, 7), skin, share='shin', mirror=s > 0).box((-4, -1, -4), (8, 4, 8), mat('241c5a 342a7a 463a9c', 'cloth', contrast=.6, tear=3), share='cuff').box((-4, 6, -6), (8, 3, 10), skin, share='foot', mirror=s > 0)
        for i in range(3): q.box((-4 + i * 3, 7, -7), (2, 2, 2), bone, share='toe')
        q.part(side('shackle', s), (0, 5, 0)).box((-4.5, -1, -4.5), (9, 2, 9), steel, share='shackle')
    belly = m.root.part('belly', (0, -18, 0), (.1, 0, 0)).box((-8, -9, -5), (16, 11, 10), skin, decor=dict(front=['', '', '...dd...........', '..dttd......DD..', '..dttd.....DDDD.', '...dd.......DD..'])).box((-8.5, -1, -5.5), (17, 3, 11), wood, decor=dict(front=['......ooooo......'] * 3))
    chest = belly.part('chest', (0, -8, 0), (.14, 0, 0)).box((-11, -12, -6), (22, 14, 12), shirt, decor=dict(front=[''] * 5 + ['.......D..............', '.....DDd..............', '......dDD.....g.......'])).box((-12, -13, -6.5), (24, 4, 13), moss)
    chest.part('sword', (5, -2, -5), (.5, .2, .4)).box((-1, -1, -9), (2, 2, 3), wood).box((-2, -2, -6), (4, 4, 1), steel).box((-1, -.5, -5), (2, 1, 5), steel)
    tr = chest.part('tree', (-8, -13, 2), (-.05, 0, -.18)).box((-1, -7, -1), (2, 8, 2), wood)
    tr.box((-4, -9, -4), (8, 4, 8), leaf).box((-3, -13, -3), (6, 4, 6), leaf).box((-1, -16, -1), (2, 3, 2), leaf)
    chest.part('hut', (8, -13, 1), (0, .3, .12)).box((-3, -5, -3), (6, 5, 6), wood, decor=dict(front=['', '.oo...', '.oo.kk', '....kk', '....kk'])).box((-4, -7, -4), (8, 2, 8), mat('5a3a1a 7e5626 a87a3c', 'fur')).box((-3, -9, -3), (6, 2, 6), mat('5a3a1a 7e5626 a87a3c', 'fur')).box((1, -11, 1), (2, 3, 2), rock)
    head = chest.part('head', (0, -11, -3), (-.2, 0, 0)).box((-6, -11, -6), (12, 12, 11), skin, decor=dict(front=['', '', '', '.kkk....kkk.', '.kkkk..kkkk.', '.krrk..krrk.', '.kRrk..krRk.', '..kk....kk..', '.....kk.....', '....kkkk....', '.kkkkkkkkkk.', '.t.t.tt.t.t.'])).box((-6.5, -13, -5), (13, 3, 10), moss)
    head.part('jaw', (0, 0, -1), (.12, 0, 0)).box((-5, 0, -5), (10, 4, 8), skin, decor=dict(front=['t..t..t..t'])).box((-4.5, -2, -5), (2, 2, 1), bone).box((2.5, -2, -5), (2, 2, 1), bone)
    for s in (-1, 1): head.part(side('ear', s), (6 * s, -5, 0), (0, -.3 * s, 0)).box((0 if s > 0 else -1, -2, -1), (1, 4, 3), skin, share='ear')
    for s in (-1, 1):
        a = chest.part(side('arm', s), (12 * s, -9, 0), (-.25, 0, -.14 * s)).box((-3 if s > 0 else -5, -3, -4), (8, 13, 8), shirt, share='arm', mirror=s > 0)
        f = a.part(side('forearm', s), (1 * s, 10, 0), (-.45, 0, 0)).box((-3.5, 0, -3.5), (7, 11, 7), skin, share='fore', mirror=s > 0).box((-4, 6, -4), (8, 3, 8), steel, share='cuffm')
        g = f.part(side('fist', s), (0, 11, 0)).box((-4, -1, -4), (8, 7, 8), skin, share='fist', mirror=s > 0)
        for i in range(3): g.box((-3.5 + i * 2.5, 4, -5), (2, 3, 2), bone, share='nail')
    return m

def elder_guardian():
    m = Model('elder_guardian', dict(k='14121c', r='b04aff*', R='5a1a9a*', p='e8b0ff*', w='fff6ff*', v='9a8aa8', c='6ad8d0*', d='5a5648'))
    sc, br = mat('6a6454 8a8470 aaa48e c8c2aa e2dcc6', 'stone', contrast=.55), mat('2a5e58 3e8078 5aa498 7ac4b4', 'chitin', contrast=.6)
    thorn, fin, lamp = mat('3a1a5a 5a2a8a 7e44b8 ac7ae0', contrast=.4), mat('5a4a78 7a689a 9c8cbc c4b6dc', contrast=.6, cell=2), mat('8ad0c8 b8ece4 e4fffa ffffff', 'slime', glow=True, contrast=.5)
    kelp, lid = mat('1e4a2a 2e6a38 46904a', 'fur', contrast=.6, tear=5, strips=True), mat('524c3e 6e6856 8a8470 a8a28c', 'stone')
    head = m.root.part('head', (0, -32, 0)).box((-19, -19, -19), (38, 38, 38), sc, decor=dict(left=draw(38, 38, ('d', lambda x, y: (y % 9 == 0) or ((x + (y // 9) * 5) % 13 == 0))), right=draw(38, 38, ('d', lambda x, y: (y % 9 == 0) or ((x + (y // 9) * 5) % 13 == 0)))))
    head.box((-22, -14, -15), (44, 28, 30), sc).box((-14, -22, -15), (28, 44, 30), sc).box((-15, -15, -21), (30, 30, 42), sc, decor=dict(front=draw(30, 30, ('d', oval(15, 15, 13.5, 13.5)), ('v', oval(15, 15, 11.5, 11.5)))))
    for i, (o, sz, r) in enumerate((((0, -21, 0), (24, 6, 26), 0), ((-20, -8, 4), (6, 18, 22), .1), ((20, -8, 4), (6, 18, 22), -.1), ((0, 12, 19), (22, 14, 6), 0))): head.part(f'plate{i}', o, (0, 0, r)).box(tuple(-q / 2 for q in sz), sz, br)
    e = head.part('eye', (0, 0, -21)).box((-10, -9, -2), (20, 18, 9), mat('a89ab0 cabed0 e8e0ec fffaff', contrast=.3), decor=dict(front=draw(20, 18, ('v', lambda x, y: (x * 5 + y * 3) % 17 == 0))))
    e.part('pupil', (0, 0, -2)).box((-6, -6, -1), (12, 12, 1), mat('5a1a9a 8a30d8 b04aff e8b0ff', 'slime', glow=True), decor=dict(front=draw(12, 12, ('r', lambda x, y: 1), ('p', oval(6, 6, 5, 5)), ('R', oval(6, 6, 3.4, 3.4)), ('k', oval(6, 6, 1.6, 5)), ('w', oval(4, 3.5, 1, 1)))))
    head.part('lid_u', (0, -9, -21)).box((-12, -11, -4), (24, 11, 7), lid)
    head.part('lid_d', (0, 10, -21)).box((-12, 0, -4), (24, 7, 7), lid)
    jaw = head.part('jaw', (0, 17, -9), (.15, 0, 0)).box((-13, 0, -13), (26, 6, 16), br)
    for i in range(6): jaw.part(f'tooth{i}', (i * 4.4 - 11, 0, -11.5), (.1, 0, 0)).box((-1, -6 - i % 2 * 2, -1), (2, 7 + i % 2 * 2, 2), thorn, share=f'tooth{i % 2}')
    for i, x in enumerate((-9, -3, 3, 9)): jaw.part(f'beard{i}', (x, 5, -8 + (i % 2) * 5), (.1, 0, 0)).box((-3, 0, 0), (6, 16 - (i % 3) * 3, 1), kelp, share=f'beard{i % 3}')
    n = 0
    for d in [(x, y, z) for x in (-1, 1) for y in (-1, 1) for z in (-.75, .75)] + [(0, -1, -.25), (0, -1, .7), (0, 1, .5), (-1, .05, -.55), (1, .05, -.55), (-.5, -1, .2), (.5, -1, .2)]:
        L = math.hypot(*d); x, y, z = (q / L for q in d)
        head.part(f'spine{n}', (x * 20, y * 20, z * 20), (math.asin(-z), 0, math.atan2(x, -y))).box((-2.5, -10, -2.5), (5, 11, 5), thorn, share='spine').box((-1.5, -19, -1.5), (3, 10, 3), thorn, share='spinet'); n += 1
    for s in (-1, 1):
        x = lambda a, w: a if s > 0 else -a - w
        f = head.part(side('fin', s), (20 * s, 8, 2), (.1, -.35 * s, .35 * s)).box((x(0, 18), -1, -5), (18, 3, 5), br, share='fina', mirror=s > 0).box((x(0, 19), 0, 0), (19, 1, 15), fin, share='finb', mirror=s > 0)
        f.part(side('fin2', s), (17 * s, 0, -3), (0, -.3 * s, .25 * s)).box((x(0, 16), -1, -1), (16, 2, 3), thorn, share='finc', mirror=s > 0).box((x(0, 15), 0, 2), (15, 1, 11), fin, share='find', mirror=s > 0)
    t = head.part('tail0', (0, 0, 19)).box((-10, -10, 0), (20, 20, 14), sc).box((-11, -7, 3), (22, 14, 7), br)
    t2 = t.part('tail1', (0, 0, 13)).box((-7, -7, 0), (14, 14, 15), sc)
    t3 = t2.part('tail2', (0, 0, 14)).box((-5, -5, 0), (10, 10, 13), sc)
    t3.part('fluke', (0, 0, 11)).box((-1.5, -5, -1), (3, 10, 10), br)
    for s in (-1, 1): t3.part('fluke_u' if s < 0 else 'fluke_d', (0, 3 * s, 13), (-.55 * s, 0, 0)).box((-.5, -21 if s < 0 else 0, -3), (1, 21, 15), fin, share=f'fl{s}')
    for i, (x, y, z, q) in enumerate(((-12, -20, -8, 7), (13, -18, -9, 6), (17, 14, 10, 7), (-17, 15, 6, 6), (0, -24, 6, 8))): head.part(f'lamp{i}', (x, y, z), (.3, .4, .2)).box((-q / 2,) * 3, (q,) * 3, lamp)
    for i in range(4): # pieces of the monument, still guarding it
        a = i * math.pi / 2 + math.pi / 4
        m.root.part(f'shield{i}', (round(math.sin(a) * 38, 2), -32, round(math.cos(a) * 38, 2)), (0, round(a, 3), 0)).box((-8, -11, -2), (16, 22, 4), br, share='sh', decor=dict(front=draw(16, 22, ('c', lambda x, y: (x in (2, 13) and 2 < y < 19) or (y in (3, 18) and 2 < x < 13))), back=draw(16, 22, ('c', lambda x, y: (x in (2, 13) and 2 < y < 19) or (y in (3, 18) and 2 < x < 13))))).box((-3, -3, -3), (6, 6, 6), lamp, share='shl')
    return m

def star_arrow():
    m = Model('star_arrow', {}); m.root.pivot = (0, 0, 0)
    g, s, f = mat('5a8ad0 8abcf4 c4e4ff ffffff', 'slime', glow=True, contrast=.5), mat('2a2a4a 40406e 5e5e98'), mat('142a6e 2f5ac0 4a7ae0', 'fur')
    m.root.box((-.5, -.5, -5), (1, 1, 11), s).box((-1.5, -1.5, -8), (3, 3, 3), g).box((-.5, -.5, -10), (1, 1, 2), g).box((-2, 0, 3), (4, 1, 4), f).box((0, -2, 3), (1, 4, 4), f)
    return m

def uprooted_tree():
    m = Model('uprooted_tree', {}); m.root.pivot = (0, 0, 0)
    w, l, d = mat('3a2412 50341c 6a4828 846038', 'fur', contrast=.6), mat('16361a 224e24 34702e 4c9040', 'fur', contrast=.7), mat('3a2414 543820 74502e 946c42', 'stone', contrast=.8)
    m.root.box((-5, -5, -10), (10, 10, 40), w).box((-9, -9, 26), (18, 18, 9), d).box((-13, -2, 30), (26, 4, 4), w).box((-2, -13, 30), (4, 26, 4), w)
    m.root.box((-18, -18, -14), (36, 36, 10), l).box((-14, -14, -25), (28, 28, 11), l).box((-9, -9, -35), (18, 18, 10), l).box((-4, -4, -43), (8, 8, 8), l)
    return m

def prism():
    m = Model('prism', {}); m.root.pivot = (0, 0, 0)
    p, g = mat('2a5e58 3e8078 5aa498 7ac4b4 b8ece4', 'metal', edge=.3), mat('8a30d8 b04aff e8b0ff', 'slime', glow=True)
    m.root.box((-2, -2, -6), (4, 4, 12), p).box((-1, -1, -11), (2, 2, 5), p).box((-1, -1, 6), (2, 2, 4), p).box((-3, -3, -2), (6, 6, 3), g)
    return m

def warden():
    m = Model('warden', dict(k='050a0e', c='29dfeb*', C='0f8a96*', w='d8fffc*', t='d6cfa8', d='0a1a20'))
    hide, dark = mat('0a1c24 0f2a34 163c46 1f5460', contrast=.6), mat('061016 0a1a22 0e2630', contrast=.5)
    bone, rib = mat('7a7252 a49c74 ccc49a ece6c4', contrast=.4), mat('8a8260 b4ac84 d8d0a8', contrast=.4)
    sculk = mat('04222a 07343e 0a5058 0f8a96', 'slime', contrast=.8, spots=None)
    soul, vein = mat('0fa8b4 29dfeb 86f6f4 e8fffe', 'slime', glow=True, contrast=.5), mat('0a4a54 0f8a96 29dfeb', 'slime', glow=True, contrast=.6)
    speck = lambda n, h, k: draw(n, h, ('c', lambda x, y: (x * 7 + y * 5 + k) % 37 == 0), ('C', lambda x, y: (x * 7 + y * 5 + k) % 37 in (2, 11)))
    for s in (-1, 1):
        l = m.root.part(side('leg', s), (6.5 * s, -17, 1), (-.12, 0, -.05 * s)).box((-4, -1, -4), (8, 10, 8), hide, share='thigh', mirror=s > 0)
        q = l.part(side('shin', s), (0, 8, 0), (.24, 0, 0)).box((-3, 0, -3), (7, 7, 7), hide, share='shin', mirror=s > 0)
        q.part(side('foot', s), (0, 6, 0), (-.12, 0, 0)).box((-4, 0, -7), (9, 3, 11), dark, share='foot', mirror=s > 0).box((-4, 1, -9), (2, 2, 3), bone, share='claw').box((0, 1, -9), (2, 2, 3), bone, share='claw').box((3, 1, -9), (2, 2, 3), bone, share='claw')
    belly = m.root.part('belly', (0, -17, 1), (.22, 0, 0)).box((-8, -9, -5), (16, 11, 10), dark, decor=dict(front=speck(16, 11, 3), back=speck(16, 11, 9)))
    chest = belly.part('chest', (0, -8, 0), (.2, 0, 0)).box((-14, -19, -4), (28, 20, 13), hide, decor=dict(back=speck(28, 20, 4), left=speck(13, 20, 1), right=speck(13, 20, 8)))
    chest.box((-15, -21, -6), (30, 7, 17), sculk, decor=dict(front=speck(30, 7, 2), top=speck(30, 17, 6), back=speck(30, 7, 11))).box((-9, -14, -6), (18, 14, 2), mat('041014 06181e', contrast=.3))
    heart = chest.part('heart', (0, -7, -5)).box((-4, -5, -3), (8, 9, 5), soul, decor=dict(front=draw(8, 9, ('w', oval(4, 4, 2, 2.4)), ('k', lambda x, y: y == 6 and x in (2, 5)))))
    heart.box((-6, -3, -1), (2, 2, 2), vein).box((4, 0, -1), (2, 2, 2), vein).box((-1, -8, -1), (2, 3, 2), vein)
    for s in (-1, 1):
        r = chest.part(side('ribs', s), (11 * s, -7, -4), (0, 0, 0))
        for i in range(4):
            r.box((-9 if s > 0 else 0, -8 + i * 4, -5), (9, 2, 2), rib, share='rib', mirror=s > 0).box((-1 if s > 0 else -1, -8 + i * 4, -5), (2, 2, 6), rib, share='ribside', mirror=s > 0)
            r.box((-10 if s > 0 else 8, -8 + i * 4, -6), (2, 2, 2), bone, share='ribtip')
    for i, (x, y, L, rz) in enumerate(((-7, -18, 9, -.35), (0, -20, 13, 0), (7, -18, 9, .35), (-4, -10, 7, -.2), (4, -10, 7, .2))):
        chest.part(f'spine{i}', (x, y, 9), (-.8, 0, rz)).box((-2, -L, -2), (4, L, 4), bone, share=f'spine{L}').box((-1, -L - 4, -1), (2, 4, 2), soul, share='spinetip')
    b = chest.part('bloom', (0, -21, 5), (-.15, 0, 0)).box((-5, -5, -5), (10, 6, 10), sculk, decor=dict(front=speck(10, 6, 1), back=speck(10, 6, 5))).box((-3, -7, -3), (6, 2, 6), soul)
    for i in range(4):
        a = i * math.pi / 2; b.part(f'petal{i}', (round(math.sin(a) * 5, 2), -5, round(math.cos(a) * 5, 2)), (-.5 * round(math.cos(a)), 0, .5 * round(math.sin(a)))).box((-2, -5, -1 if i % 2 == 0 else -2), (4, 6, 2) if i % 2 == 0 else (2, 6, 4), bone, share=f'petal{i % 2}')
    for s in (-1, 1): # a shrieker has grown on either shoulder
        k = chest.part(side('shrieker', s), (14 * s, -20, 2), (0, 0, .35 * s)).box((-5, -5, -5), (10, 5, 10), sculk, share='shrA', decor=dict(front=speck(10, 5, 3))).box((-3, -6, -3), (6, 1, 6), soul, share='shrB')
        for i in range(4): k.box(((-5, 3)[i % 2], -9, (-5, 3)[i // 2]), (2, 4, 2), bone, share='shrC')
    head = chest.part('head', (0, -18, -8), (-.62, 0, 0)).box((-9, -12, -8), (18, 11, 12), hide, decor=dict(front=['', '..c............c..', '...C..........C...', '', '....kk......kk....', '...kkkk....kkkk...', '....kk..kk..kk....', '........kk........', '.kkkkkkkkkkkkkkkk.', 'ktkttkttkkttkttktk', '.t..t..t..t..t..t.']))
    head.box((-9.5, -13, -8.5), (19, 4, 13), sculk, decor=dict(front=speck(19, 4, 7), top=speck(19, 13, 2)))
    jaw = head.part('jaw', (0, -2, 1), (.18, 0, 0)).box((-8, 0, -9), (16, 5, 11), dark, decor=dict(top=draw(16, 11, ('C', oval(8, 6, 6, 4)), ('c', oval(8, 7, 3, 2)))))
    for i in range(6): jaw.part(f'tooth{i}', (i * 2.8 - 7, 0, -8.5)).box((-.5, -3 - i % 2, -.5), (1, 4, 1), bone, share='tooth')
    x = lambda a, w, s: a if s > 0 else -a - w
    for s in (-1, 1):
        for n, (y, L, rz) in enumerate(((-9, 14, -.25), (-4, 9, .2))):
            e = head.part(side('tendril' if n == 0 else 'whisker', s), (9 * s, y, -2), (0, -.25 * s, rz * s)).box((x(0, L, s), -1, 0), (L, 3, 2), bone, share=f'ten{n}', mirror=s > 0)
            for i in range(L // 4): e.box((x(3 + i * 4, 2, s), -5 + i % 2, 0), (2, 4, 2), vein, share='fringe').box((x(3 + i * 4, 2, s), 2, 0), (2, 3, 2), vein, share='fringed')
        a = chest.part(side('arm', s), (15 * s, -14, 1), (-.2, 0, -.16 * s)).box((x(-2, 10, s), -4, -5), (10, 17, 10), hide, share='arm', mirror=s > 0, decor=dict(front=speck(10, 17, 5), back=speck(10, 17, 2)))
        f = a.part(side('forearm', s), (3 * s, 12, 0), (-.4, 0, 0)).box((-6, 0, -6), (12, 15, 12), hide, share='fore', mirror=s > 0, decor=dict(front=speck(12, 15, 6), left=speck(12, 15, 12), right=speck(12, 15, 15)))
        f.part(side('blade', s), (5 * s, 6, 3), (.5, 0, .35 * s)).box((-1, -9, -1), (2, 10, 3), bone, share='blade').box((-.5, -13, 0), (1, 4, 2), soul, share='bladet')
        g = f.part(side('fist', s), (0, 15, 0)).box((-7, -2, -7), (14, 7, 14), dark, share='fist', mirror=s > 0)
        for i in range(3): g.part(f'claw{i}' + ('_l' if s > 0 else '_r'), (i * 5 - 5, 4, -5), (-.3, 0, 0)).box((-1.5, 0, -1.5), (3, 5, 3), bone, share='nail').box((-.5, 5, -.5), (1, 2, 1), soul, share='nailt')
    return m

def sculk_spike():
    m = Model('sculk_spike', {})
    d, b, g = mat('04222a 07343e 0a5058 0f8a96', 'slime', contrast=.8), mat('7a7252 a49c74 ccc49a ece6c4', contrast=.4), mat('0fa8b4 29dfeb 86f6f4 e8fffe', 'slime', glow=True, contrast=.5)
    m.root.box((-5, -6, -5), (10, 6, 10), d).box((-3, -16, -3), (6, 10, 6), d).box((-2, -25, -2), (4, 9, 4), b).box((-1, -31, -1), (2, 6, 2), g)
    for i in range(4):
        a = i * math.pi / 2; m.root.part(f'side{i}', (round(math.sin(a) * 4, 2), -4, round(math.cos(a) * 4, 2)), (-.6 * round(math.cos(a)), 0, .6 * round(math.sin(a)))).box((-1, -10, -1), (2, 10, 2), b, share='side').box((-.5, -13, -.5), (1, 3, 1), g, share='sidet')
    return m

def lost_soul():
    m = Model('lost_soul', dict(k='052a30', w='ffffff*')); m.root.pivot = (0, 0, 0)
    g, t = mat('0fa8b4 29dfeb 86f6f4 e8fffe', 'slime', glow=True, contrast=.5), mat('0a6a78 0fa8b4 29dfeb', 'slime', glow=True)
    m.root.box((-4, -4, -5), (8, 8, 8), g, decor=dict(front=['', '.kk..kk.', '.kk..kk.', '', '...kk...', '..kkkk..', '..kkkk..'])).box((-3, -3, 3), (6, 6, 4), t).box((-2, -2, 7), (4, 4, 4), t).box((-1, -1, 11), (2, 2, 4), t)
    return m

def wither():
    m = Model('wither', dict(k='08080a', w='f4faff*', b='7ab8ff*', B='2a5ac8*', t='b4b0a4', d='141418'))
    dark, coal = mat('101014 1c1c22 2a2a32 3a3a44', contrast=.6), mat('08080c 121218 1e1e26', 'stone', contrast=.7)
    bone, soul = mat('4a4844 6a6660 8e8a80 b4b0a4', contrast=.5), mat('2a5ac8 4a8af4 9accff f0f8ff', 'slime', glow=True, contrast=.5)
    blade, rag = mat('2a2a30 4a4a54 74747e a8a8b2 dcdce4', 'metal', edge=.3), mat('0a0a10 16161e 24242e 30303c', 'cloth', contrast=.7, tear=6, strips=True)
    x = lambda a, w, s: a if s > 0 else -a - w
    chest = m.root.part('chest', (0, -48, 0), (.1, 0, 0)).box((-22, -4, -5), (44, 9, 10), dark).box((-14, -7, -6), (28, 6, 12), coal)
    core = chest.part('core', (0, 13, 0)).box((-4, -5, -4), (8, 10, 8), soul)
    chest.box((-3, 4, 1), (6, 22, 6), dark)
    for s in (-1, 1):
        r = chest.part(side('ribs', s), (3 * s, 0, 3))
        for i in range(4): r.box((x(0, 13 - i * 2, s), 6 + i * 5, -1), (13 - i * 2, 3, 3), bone, share=f'rib{i}', mirror=s > 0).box((x(11 - i * 2, 3, s), 6 + i * 5, -11), (3, 3, 11), bone, share=f'ribs{i}', mirror=s > 0).box((x(6 - i, 6, s), 6 + i * 5, -12), (6, 3, 2), bone, share=f'ribf{i}', mirror=s > 0)
    s0 = chest.part('tail0', (0, 26, 3), (.25, 0, 0)).box((-4, 0, -4), (8, 10, 8), dark).box((-6, 3, -2), (12, 3, 4), bone)
    s1 = s0.part('tail1', (0, 10, 0), (.3, 0, 0)).box((-3, 0, -3), (6, 10, 6), dark).box((-5, 3, -2), (10, 3, 4), bone)
    s2 = s1.part('tail2', (0, 10, 0), (.35, 0, 0)).box((-2, 0, -2), (4, 9, 4), dark)
    s2.part('hook', (0, 8, 0), (-.5, 0, 0)).box((-1, 0, -3), (2, 5, 9), blade).box((-1, 2, -9), (2, 3, 7), blade).box((-1, 1, -13), (2, 2, 5), blade)
    head = chest.part('head', (0, -6, -2), (-.1, 0, 0)).box((-10, -18, -10), (20, 18, 18), coal, decor=dict(front=['', '', '', '....................', '..kkkk........kkkk..', '..kwwwk......kwwwk..', '..kwwbwk....kwbwwk..', '...kwwwk....kwwwk...', '....kkk..kk..kkk....', '.........kk.........', '', '..kkkkkkkkkkkkkkkk..', '.ktkttkttkkttkttktk.', '.ktkttkttkkttkttktk.', '..kkkkkkkkkkkkkkkk..']))
    head.part('jaw', (0, -2, 2), (.12, 0, 0)).box((-8, 0, -11), (16, 5, 14), coal, decor=dict(front=['t.tt.tt..tt.tt.t']))
    for i in range(7):
        a = (i - 3) * .52; head.part(f'crown{i}', (round(math.sin(a) * 9, 2), -17, round(-math.cos(a) * 7 + 1, 2)), (.3 * math.cos(a), 0, .35 * math.sin(a))).box((-2, -9 + abs(i - 3) * 2, -2), (4, 10 - abs(i - 3) * 2, 4), bone, share=f'crown{abs(i - 3)}').box((-1, -13 + abs(i - 3) * 2, -1), (2, 4, 2), soul, share='crowntip')
    face = ['', '', '.kkk....kkk.', '.kwwk..kwwk.', '.kwbk..kbwk.', '..kk....kk..', '.....kk.....', '', '.kkkkkkkkkk.', '.tkttkkttkt.']
    for s in (-1, 1):
        n = chest.part(side('neck', s), (20 * s, -3, 0), (0, 0, .5 * s)).box((-4, -8, -4), (8, 9, 8), dark, share='neck', mirror=s > 0)
        h = n.part(side('head', s), (0, -7, 0), (0, -.25 * s, -.4 * s)).box((-6, -12, -7), (12, 12, 13), coal, share='head2', decor=dict(front=face)).box((-5, -15, -2), (3, 4, 3), bone, share='horna').box((2, -15, -2), (3, 4, 3), bone, share='horna')
        h.part(side('jaw', s), (0, -1, 1), (.1, 0, 0)).box((-5, 0, -7), (10, 3, 10), coal, share='jaw2')
        q = chest.part(side('skull', s), (15 * s, 9, -4), (.1, -.3 * s, .12 * s)).box((-4, -4, -7), (8, 8, 8), coal, share='head3', decor=dict(front=['', '.kk..kk.', '.wb..bw.', '', '...kk...', '.kkkkkk.', '.tkttkt.'])).box((-1, -1, 0), (2, 2, 5), dark, share='link')
        a = chest.part(side('arm', s), (22 * s, 1, 0), (-.5, 0, -.5 * s)).box((-3, -2, -3), (6, 18, 6), dark, share='arm', mirror=s > 0).box((-4, -3, -4), (8, 5, 8), bone, share='pad', mirror=s > 0)
        f = a.part(side('forearm', s), (0, 16, 0), (-1.1, 0, .25 * s)).box((-2, 0, -2), (4, 18, 4), dark, share='fore', mirror=s > 0).box((-3, 12, -3), (6, 3, 6), bone, share='wrist', mirror=s > 0)
        b = f.part(side('scythe', s), (0, 17, 0), (-.2, 0, 0)).box((-1, -2, -3), (2, 10, 6), blade, share='blA').box((-1, 6, -9), (2, 8, 9), blade, share='blB').box((-1, 11, -17), (2, 5, 9), blade, share='blC').box((-1, 13, -23), (2, 2, 7), blade, share='blD')
    for i, x0 in enumerate((-17, -6, 6, 17)): chest.part(f'veil{i}', (x0, -3, 5), (.25, 0, 0)).box((-5, 0, 0), (11, 34 - abs(i * 2 - 3) * 4, 1), rag, share=f'veil{abs(i * 2 - 3)}')
    return m

def ender_dragon():
    m = Model('ender_dragon', dict(k='0a080c', e='f0a0ff*', E='a030e0*', w='fff0ff*', t='d8d4dc', g='5a5860'))
    scale, belly = mat('0c0a10 16141c 221f2a 322e3c', 'chitin', contrast=.7), mat('2a2832 3e3b48 565262 6e6a7a', 'chitin', contrast=.6)
    grey, bone = mat('4a4852 66646e 86848e a8a6b0', contrast=.5), mat('8a8690 b4b0bc d8d4dc f4f0f8', contrast=.4)
    gem, skin = mat('6a1ab0 a030e0 d878ff fce0ff', 'slime', glow=True, contrast=.6), mat('16131c 241f2e 342c42 4a3e5c', contrast=.7, cell=2)
    x = lambda a, w, s: a if s > 0 else -a - w
    trunk = m.root.part('trunk', (0, -34, 0)).box((-12, -11, -22), (24, 22, 24), scale).box((-10, -10, 2), (20, 19, 22), scale).box((-9, 9, -20), (18, 4, 40), belly).box((-14, -13, -18), (28, 8, 14), belly)
    for i in range(5): trunk.part(f'plate{i}', (0, -10, -16 + i * 9), (-.35, 0, 0)).box((-1, -9 + abs(i - 1), -3), (2, 10 - abs(i - 1), 7), grey, share=f'plate{abs(i - 1)}')
    for i, (px, py, pz, rz) in enumerate(((-8, -11, -10, -.5), (8, -11, -6, .5), (-7, -9, 8, -.6), (6, -9, 12, .4))): trunk.part(f'gem{i}', (px, py, pz), (-.3, 0, rz)).box((-2, -9 + i % 2 * 2, -2), (4, 11 - i % 2 * 2, 4), gem, share=f'gem{i % 2}').box((-1, -12 + i % 2 * 2, -1), (2, 3, 2), gem, share='gemt')
    neck = trunk.part('neck', (0, -5, -20), (-.55, 0, 0)).box((-7, -7, -13), (14, 14, 15), scale).box((-1, -13, -10), (2, 7, 7), grey, share='nplate')
    n2 = neck.part('neck2', (0, 0, -12), (.05, 0, 0)).box((-6, -6, -13), (12, 12, 14), scale).box((-1, -12, -10), (2, 7, 7), grey, share='nplate')
    head = n2.part('head', (0, 0, -12), (.55, 0, 0)).box((-9, -9, -13), (18, 14, 15), scale, decor=dict(front=['', '', '', 'kkkk..........kkkk', 'kEeek........keeEk', 'kEewek......keweEk', '.kkkkk......kkkkk.'])).box((-6, -3, -29), (12, 8, 17), scale, decor=dict(front=['', '.gg......gg.', '.gk......kg.', '', '', '.t.t.tt.t.t.', '.t........t.']))
    for i in range(4): head.box((-6 + i * 3 + (1 if i > 1 else 0), 5, -28), (2, 3, 2), bone, share='fang')
    jaw = head.part('jaw', (0, 4, -8), (.12, 0, 0)).box((-6, 0, -20), (12, 4, 21), scale, decor=dict(top=draw(12, 21, ('E', oval(6, 12, 4, 7)), ('e', oval(6, 13, 2, 4)))))
    for i in range(5):
        for s in (-1, 1): jaw.box((x(4, 1, s), -2, -19 + i * 3), (1, 3, 1), bone, share='tooth')
    for s in (-1, 1):
        L = 16 if s > 0 else 9 # one of them broke off
        h = head.part(side('horn', s), (6 * s, -8, -4), (-.9, .2 * s, .2 * s)).box((-2, -L + 2, -2), (4, L, 4), bone, share=f'horn{L}')
        if s > 0: h.box((-1, -21, -1), (2, 7, 2), bone, share='hornt')
        head.part(side('frill', s), (9 * s, -2, 0), (0, .5 * s, 0)).box((x(0, 9, s), -5, 0), (9, 11, 1), skin, share='frill', mirror=s > 0)
        w = trunk.part(side('wing', s), (11 * s, -10, -12), (-.1, .15 * s, -.45 * s)).box((x(0, 38, s), -3, -3), (38, 6, 6), scale, share='wbone', mirror=s > 0).box((x(0, 38, s), 0, 3), (38, 1, 34), skin, share='wmem', mirror=s > 0)
        w.part(side('spur', s), (37 * s, -2, 0), (-.5, 0, 0)).box((-1, -9, -1), (3, 10, 3), bone, share='spur')
        t = w.part(side('wingtip', s), (37 * s, 0, 0), (0, .2 * s, .55 * s)).box((x(0, 40, s), -2, -2), (40, 4, 4), scale, share='tbone', mirror=s > 0).box((x(0, 38, s), 0, 2), (38, 1, 32), skin, share='tmem', mirror=s > 0)
        for i in range(2): t.part(f'finger{i}' + side('', s), ((12 + i * 13) * s, 0, 2), (0, -.12 * s, 0)).box((-1, -1, 0), (2, 2, 32 - i * 5), grey, share=f'finger{i}')
        for k, z, sz in (('fore', -14, 8), ('hind', 16, 10)):
            l = trunk.part(side(k, s), (11 * s, 2, z), (.2 if k == 'fore' else -.3, 0, -.12 * s)).box((-sz / 2, -4, -sz / 2), (sz, 18, sz), scale, share=k, mirror=s > 0)
            q = l.part(side(k + 'shin', s), (0, 13, 0), (-.5 if k == 'fore' else .6, 0, 0)).box((-3, 0, -3), (6, 15, 6), scale, share=k + 's', mirror=s > 0).box((-1, 2, 3), (2, 6, 3), grey, share='shinplate')
            p = q.part(side(k + 'paw', s), (0, 14, 0), (.3 if k == 'fore' else -.3, 0, .1 * s)).box((-5, 0, -9), (10, 5, 12), scale, share='paw')
            for i in range(3): p.box((-5 + i * 4, 1, -13), (2, 3, 5), bone, share='claw')
    p = trunk
    for i in range(6):
        w = 14 - i * 2; p = p.part(f'tail{i}', (0, -2 if i == 0 else 0, 22 if i == 0 else 12), ((.12, .12, .05, -.05, -.12, -.1)[i], 0, 0)).box((-w / 2, -w / 2, 0), (w, w, 13), scale, share=f'tail{i}').box((-1, -w / 2 - 6 + i // 2, 3), (2, 7 - i // 2, 6), grey, share=f'tplate{i // 2}')
    b = p.part('tailtip', (0, 0, 12)).box((-3, -3, 0), (6, 6, 8), gem).box((-2, -2, 8), (4, 4, 7), gem).box((-1, -1, 15), (2, 2, 6), gem)
    for s in (-1, 1): b.part(side('barb', s), (2 * s, 0, 2), (0, -.6 * s, 0)).box((-1, -1, 0), (2, 2, 11), gem, share='barb')
    return m

def soul_skull():
    m = Model('soul_skull', dict(k='08080a', w='f4faff*', b='7ab8ff*', t='b4b0a4')); m.root.pivot = (0, 0, 0)
    c, g = mat('101014 1c1c22 2a2a32 3a3a44', 'stone', contrast=.7), mat('2a5ac8 4a8af4 9accff', 'slime', glow=True)
    m.root.box((-4, -4, -4), (8, 8, 8), c, decor=dict(front=['', '.kk..kk.', '.wb..bw.', '.kk..kk.', '...kk...', '.kkkkkk.', '.tkttkt.'])).box((-3, -3, 4), (6, 6, 3), g).box((-2, -2, 7), (4, 4, 4), g).box((-1, -1, 11), (2, 2, 4), g)
    return m

def grave_rib():
    m = Model('grave_rib', {})
    b, d, g = mat('4a4844 6a6660 8e8a80 b4b0a4', contrast=.5), mat('08080c 121218 1e1e26', 'stone', contrast=.7), mat('2a5ac8 4a8af4 9accff f0f8ff', 'slime', glow=True, contrast=.5)
    m.root.box((-5, -4, -5), (10, 4, 10), d).box((-3, -14, -3), (6, 11, 6), b)
    q = m.root.part('mid', (0, -13, 0), (.25, 0, 0)).box((-2, -12, -2), (4, 13, 4), b); q.part('tip', (0, -11, 0), (.35, 0, 0)).box((-1, -9, -1), (2, 10, 2), b).box((-1, -12, -1), (2, 3, 2), g)
    return m

def dragon_fire():
    m = Model('dragon_fire', {}); m.root.pivot = (0, 0, 0)
    a, b = mat('6a1ab0 a030e0 d878ff fce0ff', 'slime', glow=True, contrast=.6), mat('4a1080 7a20c0 b050f0', 'slime', glow=True, contrast=.6)
    m.root.box((-5, -5, -5), (10, 10, 10), a).box((-4, -4, 5), (8, 8, 5), b).box((-2, -2, 10), (4, 4, 5), b)
    for i in range(4): m.root.part(f'lick{i}', (0, 0, 2), (0, 0, i * math.pi / 2)).box((-2, -8, -2), (4, 4, 8), b, share='lick')
    return m

def killer_bunny():
    m = Model('killer_bunny', dict(k='180606', r='ff2412*', R='a80a08*', w='ffe8c8*', b='9a1210', B='5e0808', p='d88c8c', P='a85a5a'))
    fur, pale = mat('9c8e86 c0b4aa e0d6cc f4eee6 fffdf8', 'fur', contrast=.65, tear=2), mat('b8aaa0 dcd0c6 f4ece4 fffefa', 'fur', contrast=.5, tear=3)
    gore, skin = mat('3e0606 6e0c0c 9e1614 c42a22', 'fur', contrast=.7, tear=4), mat('8a4040 b06060 d08c88 eab4ae', contrast=.5)
    bone, claw, tooth = mat('8a7c60 b4a688 dcd0b0 f8f0d8', contrast=.35), mat('17100f 2e2220 4c3a36 72584e', contrast=.4), mat('b09a70 dcc894 f6eac0 fffdf0', contrast=.3)
    chain = mat('3a3a40 5a5a64 84848e b4b4bc', 'metal', edge=.25)
    splash = ['', '...b.........b', '..bbb.....b.bb', '...b.....bbb..', '..........b...', '....b.........', '...bbb........']
    t = m.root.part('trunk', (0, -14, 2)).box((-7, -6, -9), (14, 12, 12), fur, decor=dict(left=splash, right=splash)).box((-8, -9, 1), (16, 14, 11), fur, decor=dict(left=splash)).box((-5, 5, -8), (10, 2, 14), pale)
    for i, (y, z, h, r) in enumerate(((-6, -7, 5, -.5), (-6, -3, 6, -.45), (-9, 2, 7, -.4), (-9, 6, 6, -.5), (-8, 10, 4, -.7))): t.part(f'spine{i}', (0, y, z), (r, 0, 0)).box((-1, -h, -1), (2, h + 1, 2), bone)
    for i in range(3): t.box((-7.5, -4 + 3 * i, -7), (15, 1, 7), bone)
    t.part('tail', (0, -5, 11), (.5, 0, 0)).box((-3.5, -3.5, 0), (7, 7, 6), pale).box((-2.5, -2.5, 5), (5, 5, 2), gore)
    n = t.part('neck', (0, -4, -8), (-.2, 0, 0)).box((-5, -5, -6), (10, 10, 8), fur).box((-6.5, -3, -5), (13, 9, 5), gore)
    n.box((-6, -5.5, -3), (12, 11, 2), chain)
    for i, x in enumerate((-3.5, 0, 3.5)): n.part(f'skull{i}', (x, 6 - abs(x) * .3, -4), (.15, 0, -.08 * x)).box((-1.5, 0, -1.5), (3, 3, 3), bone, share='sk', decor=dict(front=['', 'k.k'])).box((-1, 3, -1.5), (2, 1, 2), bone, share='sj')
    h = n.part('head', (0, -3, -5), (.22, 0, 0)).box((-6, -8, -9), (12, 10, 11), fur, decor=dict(front=['', '', 'kk........kk', 'krrk....krrk', 'kwrrk..krrwk', '.krrk..krrk.', '..kk....kk..'], left=['', '..b........', '.bbb..kkk..', '..b..krrrk.', '.....kkkk..'], right=['', '........b..', '..kkk..bbb.', '.krrrk..b..', '..kkkk.....']))
    h.box((-6.5, -9, -7), (13, 3, 6), pale)
    h.box((-4.5, -3.5, -14), (9, 5, 6), pale, decor=dict(front=['...pp....', '..bPPb...', '.bbkkbb..', 'bbbbbbbb.', '.b.bb.bb.'], left=['', '', '....bb', '...bbb', '..bbbb'], right=['', '', 'bb....', 'bbb...', 'bbbb..']))
    for s in (-1, 1): h.part(side('fang', s), (2.2 * s, 1, -13), (-.1, 0, -.06 * s)).box((-1.5, 0, -1), (3, 8, 2), tooth, share='fg', mirror=s > 0).box((-.5, 7, -.5), (1, 3, 1), gore, share='fgt')
    j = h.part('jaw', (0, 1.5, -4), (.3, 0, 0)).box((-4, 0, -9), (8, 2, 10), pale).box((-3, -.5, -8.5), (6, 1, 8), gore)
    for s in (-1, 1): j.part(side('tusk', s), (3 * s, 0, -8)).box((-1, -4, -1), (2, 5, 2), tooth, share='tk')
    for s in (-1, 1):
        w = h.part(side('whisker', s), (4.5 * s, 0, -11), (0, -.35 * s, 0))
        for i in range(2): w.box((0 if s > 0 else -7, -1.5 + 2 * i, 0), (7, 1, 1), claw, share=f'wh{i}', mirror=s > 0)
        e = h.part(side('ear', s), (3.4 * s, -8, 0), (-.55 if s < 0 else -.35, 0, .22 * s)).box((-2.5, -14, -1), (5, 15, 2), fur, share='ear', mirror=s > 0, decor=dict(front=['', '.PpP.'] + ['.ppp.'] * 10 + ['.PbP.', '.bbb.']))
        if s > 0: e.part('ear_tip', (0, -13.5, 0), (-.35, 0, .1)).box((-2, -7, -1), (4, 8, 2), fur, decor=dict(front=['', '.pp.', '.pp.', '.pp.', '.PP.']))
        else: e.box((-2.5, -17, -1), (2, 3, 2), gore).box((1, -16, -1), (1, 2, 2), gore)
        f = t.part(side('fore', s), (5.8 * s, -2, -6), (.12, 0, 0)).box((-2.5, -2, -3), (5, 10, 6), fur, share='fore', mirror=s > 0)
        f = f.part(side('foreshin', s), (0, 7.5, 0), (-.12, 0, 0)).box((-2, 0, -2), (4, 8, 4), pale, share='fsh', mirror=s > 0).box((-2.5, 5, -5), (5, 3, 7), gore, share='paw', mirror=s > 0)
        for i in range(3): f.part(side(f'claw{i}', s), (-1.8 + 1.8 * i, 6.5, -5), (.3, 0, 0)).box((-.5, -.5, -3), (1, 2, 4), claw, share='claw')
        l = t.part(side('hind', s), (6.8 * s, -2, 6), (-.62, 0, 0)).box((-3.5, -5, -5), (7, 15, 10), fur, share='thigh', mirror=s > 0)
        l = l.part(side('hindshin', s), (0, 8.5, 2), (.62, 0, 0)).box((-2.5, -1, -2), (5, 9, 5), fur, share='hsh', mirror=s > 0).box((-3, 5.4, -11), (6, 3, 14), pale, share='hfoot', mirror=s > 0)
        for i in range(3): l.box((-2.5 + 2 * i, 6.4, -13), (1, 2, 2), claw, share='toe')
    return m

def charged_creeper():
    m = Model('charged_creeper', dict(k='04100a', c='5ce0ff*', C='1c86e0*', w='f4ffff*', o='d07c40', O='8a4a24', g='1e5a24', G='6fc45a'))
    hide, dark = mat('174a1e 24682a 379038 56b44e 86d678', 'fur', contrast=.75, cell=2), mat('0c2a14 143c1c 205628 327a38', 'fur', contrast=.7, cell=2)
    core, cop, coil = mat('1470d0 34acf4 8ce8ff f4ffff', 'slime', glow=True, contrast=.6), mat('5a2a14 8a4826 b86a3a de9660 f8c090', 'metal', edge=.25), mat('2a4a44 3e6e62 5a9a86 86c8b0', 'metal', edge=.25)
    claw = mat('1a1410 33281e 54432f 7c6648', contrast=.4)
    vein = lambda w, h, sd: draw(w, h, ('C', lambda x, y: any(x - 1 == (q + (0, 1, 2, 2, 1, 0)[(y + sd + q) // 2 % 6]) % w for q in range(sd % 4 + 1, w, 8)) and y > 0), ('c', lambda x, y: any(x == (q + (0, 1, 2, 2, 1, 0)[(y + sd + q) // 2 % 6]) % w for q in range(sd % 4 + 1, w, 8)) and y > 0))
    t = m.root.part('trunk', (0, -13, 0)).box((-7, -5, -7), (14, 9, 14), hide, decor=dict(front=vein(14, 9, 1), left=vein(14, 9, 4), right=vein(14, 9, 6), back=vein(14, 9, 2))).box((-6, 3, -6), (12, 2, 12), dark)
    n = t.part('neck', (0, -4, 1), (.12, 0, 0))
    for s in (-1, 1): n.part(side('flank', s), (4.5 * s, 0, 0), (0, 0, .04 * s)).box((-3 if s > 0 else -4, -20, -5), (7, 21, 10), hide, share='flank', mirror=s > 0, decor=dict(front=vein(7, 21, 3), left=vein(10, 21, 5), right=vein(10, 21, 5)))
    n.box((-4, -19, -2), (8, 19, 6), dark)
    n.part('core', (0, -10, -3)).box((-2.5, -7, -2), (5, 14, 4), core)
    for i in range(3): n.part(f'coil{i}', (0, -4 - i * 6, -.5)).box((-8.5, -1, -6), (17, 2, 12), cop if i % 2 == 0 else coil, share=f'cl{i % 2}')
    h = n.part('head', (0, -19, -1), (-.12, 0, 0)).box((-7, -13, -7), (14, 14, 14), hide, decor=dict(front=['....c.........', '....cC........', '..kk.C....kk..', '.kkkk....kkkk.', '.kcwk....kwck.', '.kwck....kcwk.', '..kk..kk..kk..', '.....kkkk.....', '....kkcckk....', '....kcwwck....', '....kcwwck....', '....kc..ck....', '....kk..kk....'], top=vein(14, 14, 2), left=vein(14, 14, 1), right=vein(14, 14, 7), back=vein(14, 14, 3)))
    h.part('jaw', (0, 0, -3), (.1, 0, 0)).box((-5, 0, -4), (10, 3, 8), dark, decor=dict(front=['.k.k..k.k.']))
    for i, (x, z, hh, rx, rz) in enumerate(((0, 0, 11, -.1, 0), (-5, 3, 8, -.25, -.35), (5, 3, 8, -.25, .35))): h.part(f'rod{i}', (x, -12.5, z), (rx, 0, rz)).box((-1, -hh, -1), (2, hh, 2), cop, share=f'rd{i}').box((-2, -hh - 3, -2), (4, 4, 4), cop, share='rtip').box((-.5, -hh - 5, -.5), (1, 2, 1), core, share='rsp')
    for i, (y, z, r) in enumerate(((-17, 5, .9), (-11, 6, 1.05), (-5, 6, 1.2))): n.part(f'spine{i}', (0, y, z - 1), (-r, 0, 0)).box((-1, -7, -1), (2, 8, 2), cop, share='sp').box((-1.5, -9, -1.5), (3, 3, 3), cop, share='spt')
    for i in range(4): # sparks around it
        a = i * math.pi / 2
        o = m.root.part(f'spark{i}', (round(math.sin(a) * 15, 2), -24 + (i % 2) * 12, round(math.cos(a) * 15, 2)), (0, round(a, 3), 0))
        o.box((-.5, -6, 0), (1, 5, 1), core, share='s1').box((.5, -2, 0), (3, 1, 1), core, share='s2').box((2.5, -2, 0), (1, 5, 1), core, share='s3').box((-1.5, 2, 0), (4, 1, 1), core, share='s4').box((-1.5, 2, 0), (1, 5, 1), core, share='s5')
    for name, z in (('fore', -6.5), ('hind', 6.5)):
        for s in (-1, 1):
            l = t.part(side(name, s), (5.5 * s, 0, z), ((-.35 if z < 0 else .35), 0, -.06 * s)).box((-3.5, -3, -3.5), (7, 10, 7), hide, share='thigh', mirror=s > 0)
            l = l.part(side(name + 'shin', s), (0, 6, 0), ((.35 if z < 0 else -.35), 0, 0)).box((-3, 0, -3), (6, 8, 6), dark, share='shin', mirror=s > 0).box((-3.5, 1, -3.5), (7, 2, 7), cop, share='cuff')
            for i in range(3): l.box((-3 + 2.2 * i, 5, -5), (2, 2, 3), claw, share='toe')
    return m

def rider_bones(root, at, hood):
    """The four-armed archer: rides with legs spread, stands once the gait straightens them."""
    bone, cloth = mat('847c66 aaa288 cec6aa ece6d0 fffcee', contrast=.45), mat(hood, 'cloth', contrast=.55, tear=4)
    wrap, bowm = mat('3a1a14 5a2a1e 7e4230 a46246', 'cloth', contrast=.5), mat('6a604c 988c70 c8bc9c f0e8cc', contrast=.4)
    string = mat('e8f0ff ffffff', 'slime', glow=True)
    ribs = lambda w, h: draw(w, h, ('k', lambda x, y: y % 3 == 2 and 0 < x < w - 1 and y < h - 1))
    r = root.part('rider', at).box((-5, -2, -3), (10, 5, 6), bone).box((-5.5, -1, -3.5), (11, 3, 7), wrap)
    r.part('loin', (0, 2, -3), (-.3, 0, 0)).box((-4, 0, -.5), (8, 10, 1), cloth)
    for s in (-1, 1):
        l = r.part(side('rleg', s), (4 * s, 1, 0), (-1.05, -.62 * s, 0)).box((-2, -1, -2), (4, 11, 4), bone, share='rleg', mirror=s > 0)
        l.part(side('rshin', s), (0, 9.5, 0), (1.1, 0, 0)).box((-1.5, 0, -1.5), (3, 10, 3), bone, share='rshin', mirror=s > 0).box((-2.5, 1, -2.5), (5, 5, 5), wrap, share='rgreave', mirror=s > 0).box((-2, 8, -5), (4, 2, 7), bone, share='rfoot', mirror=s > 0)
    b = r.part('rbelly', (0, -2, 0), (.1, 0, 0)).box((-1.5, -7, -1.5), (3, 8, 3), bone)
    c = b.part('rchest', (0, -6, 0), (.12, 0, 0)).box((-7, -11, -4), (14, 11, 8), bone, decor=dict(front=ribs(14, 11), back=ribs(14, 11), left=ribs(8, 11), right=ribs(8, 11))).box((-8.5, -13, -5), (17, 5, 10), cloth)
    c.part('rcape', (0, -11, 5), (.2, 0, 0)).box((-7, 0, 0), (14, 17, 1), cloth)
    q = c.part('rquiver', (4, -6, 6), (.1, 0, -.45)).box((-3, -7, -2), (6, 14, 5), wrap)
    for i, x in enumerate((-1.5, .5, 2)): q.box((x - .5, -11, -1 + i), (1, 5, 1), bone, share='shaft').box((x - 1.5, -13, -1 + i), (3, 4, 1), mat('5a0a0a 8a1414 c02a20', 'cloth'), share='fletch')
    h = c.part('rhead', (0, -12, -1), (-.15, 0, 0)).box((-4.5, -9, -5), (9, 9, 9), bone, decor=dict(front=['', '...b.....', '', '.kkk.kkk.', '.krk.krk.', '.kkk.kkk.', '....k....', '.bkbkbkb.'])).box((-5.5, -10, -5), (11, 10, 11), cloth, inflate=.3, decor=dict(front=['...........'] + ['.._______..'] * 9, bottom=['_' * 11] * 11))
    h.part('rjaw', (0, -.5, -1), (.1, 0, 0)).box((-3.5, 0, -4), (7, 2, 6), bone, decor=dict(front=['kbkbkbk']))
    for s in (-1, 1):
        a = c.part(side('rarm', s), (8.5 * s, -9, 0), (-1.1, .25 * s, -.1 * s)).box((-2, -2, -2), (4, 11, 4), bone, share='rarm', mirror=s > 0)
        f = a.part(side('rfore', s), (0, 8.5, 0), (-.5, 0, 0)).box((-1.5, 0, -1.5), (3, 11, 3), bone, share='rfore', mirror=s > 0).box((-2, 2, -2), (4, 5, 4), wrap, share='rbrace', mirror=s > 0)
        a = c.part(side('rein', s), (6.5 * s, -4, -2), (-.95, -.2 * s, 0)).box((-1.5, -1, -1.5), (3, 9, 3), bone, share='rein', mirror=s > 0)
        a.part(side('reinfore', s), (0, 7.5, 0), (-.35, -.25 * s, 0)).box((-1, 0, -1), (2, 9, 2), bone, share='reinf', mirror=s > 0)
        if s > 0:
            w = f.part('rbow', (0, 11, 0), (1.57, 0, 0)).box((-1, -3, -1.5), (2, 6, 3), wrap)
            for u in (-1, 1): w.part('rlimb_u' if u < 0 else 'rlimb_d', (0, 3 * u, 0), (.35 * u, 0, 0)).box((-1, 0 if u > 0 else -13, -1), (2, 13, 2), bowm, share=f'rl{u}').box((-.5, 12 if u > 0 else -15, 0), (1, 3, 3), bowm, share=f'rlt{u}')
            w.box((-.5, -14, 5), (1, 28, 1), string)
    return r

def spider_jockey():
    m = Model('spider_jockey', dict(k='0c0808', r='ff5a18*', R='b02a08*', w='ffe8a0*', b='c8bfa4', c='e8b040'))
    hide, plate = mat('1a120c 2c1e14 42301f 5c462e 7c6244', 'fur', contrast=.6), mat('100c0c 201818 362828 504040 726060', 'chitin')
    web, bone = mat('a8a8b0 ccccd4 ececf2 ffffff', 'cloth', contrast=.45, tear=3), mat('847c66 aaa288 cec6aa ece6d0', contrast=.4)
    fang = mat('5a1404 9a2c08 d85414 ffa040', 'metal', edge=.2)
    b = m.root.part('body', (0, -16, 0)).box((-7, -5, -8), (14, 10, 16), hide).box((-6, -7, -6), (12, 3, 11), plate)
    b.part('saddle', (0, -7, 1)).box((-6, -2, -5), (12, 3, 11), web).box((-7.5, 0, -4), (15, 6, 9), web).box((-4, -4, 5), (8, 4, 2), bone)
    h = b.part('head', (0, 0, -8)).box((-6, -6, -9), (12, 11, 9), hide, decor=dict(front=['', '.rr.rrrr.rr.', '.rw.rwwr.wr.', '....rrrr....', 'rr..kkkk..rr', '....k..k....', '...kkkkkk...'], left=['', '.rr......', '.rw..r...', '.....r...'], right=['', '......rr.', '...r..wr.', '...r.....'])).box((-7, -8, -7), (14, 4, 7), plate)
    h.box((-6.5, -2, -9.5), (13, 1, 9), web)
    for s in (-1, 1):
        f = h.part(side('fang', s), (3.5 * s, 4, -8), (-.2, 0, -.14 * s)).box((-2, 0, -2), (4, 5, 4), plate, share='fg', mirror=s > 0)
        f.part(side('fang_tip', s), (0, 5, 0), (.5, 0, 0)).box((-1, -1, -1), (2, 8, 2), fang, share='fgt', mirror=s > 0)
        h.part(side('horn', s), (4.5 * s, -7, -4), (-.5, 0, .5 * s)).box((-1, -8, -1), (2, 9, 2), bone, share='hn', mirror=s > 0)
    ab = b.part('abdomen', (0, -2, 7), (.35, 0, 0)).box((-4, -3, 0), (8, 7, 4), plate)
    ab.box((-9, -8, 3), (18, 15, 19), hide, decor=dict(top=[''] * 3 + ['.....cc....cc.....', '......cccccc......', '.......cccc.......', '.....cc.cc.cc.....', '........cc........', '......cccccc......', '.....cc....cc.....'], back=[''] * 3 + ['......cccccc......', '.....c.c..c.c.....', '......cccccc......', '.......c..c.......'])).box((-7, -10, 6), (14, 4, 12), plate)
    ab.part('trophy', (0, -10, 13), (-.3, 0, 0)).box((-1, -9, -1), (2, 10, 2), bone).box((-3, -13, -3), (6, 5, 6), bone, decor=dict(front=['', '.kk.kk', '.kk.kk', '...k..']))
    for i, (x, z) in enumerate(((-8, 9), (8, 13))): ab.part(f'cocoon{i}', (x, 2, z), (0, 0, .3 if x < 0 else -.3)).box((-2.5, 0, -2.5), (5, 9, 5), web, share='cc')
    for s in (-1, 1):
        for i, (z, yaw, lift) in enumerate(((-6, -.85, .72), (-2, -.3, .62), (2, .28, .62), (6, .78, .68))):
            x = lambda a, w: a if s > 0 else -a - w
            l = b.part(side(f'leg{i}', s), (6 * s, 0, z), (0, yaw * s, -lift * s)).box((x(0, 17), -2, -2), (17, 4, 4), hide, share='leg', mirror=s > 0).box((x(11, 5), -3, -2.5), (5, 3, 5), plate, share='legp', mirror=s > 0)
            l.part(side(f'shin{i}', s), (16.5 * s, 0, 0), (0, 0, (lift + .95) * s)).box((x(0, 23), -1.5, -1.5), (23, 3, 3), plate, share='shin', mirror=s > 0).box((x(22, 5), -1, -1), (5, 2, 2), fang, share='tip', mirror=s > 0)
    rider_bones(m.root, (0, -27, 1), '2a0e0e 461616 6a2220 8e3630')
    return m

def chicken_jockey():
    m = Model('chicken_jockey', dict(k='100c0a', r='ff2c14*', y='ffd840*', w='fff4d0*', b='8a1a14', g='3e6a34', t='f0e8c8', T='b8a878'))
    plume, down = mat('7a6e64 a89c90 d0c6ba f0eae0 fffefa', 'chitin', contrast=.55), mat('6a5e54 94887c bcb0a4 e0d8cc', 'fur', contrast=.6, tear=3)
    quill, comb = mat('1c1416 38262a 5a3a3e 8a5a56', 'cloth', contrast=.5, tear=4), mat('6e0c0c 9e1816 cc2a22 f05a48', contrast=.5)
    beak, scale, steel = mat('5a3206 8a500e c07a1c eaa83c', contrast=.4), mat('6a4a10 98701c c89a34 ecc45c', 'chitin', contrast=.5), mat('3a3e46 5e646e 8a929e bcc4cc', 'metal', edge=.25)
    skin, shirt, pant = mat('2e5a28 42783a 5a9a4e 7cba6a', contrast=.5), mat('0e4448 166064 208286 36a8a8', 'cloth', contrast=.55, tear=2), mat('262060 382e86 4e42a8', 'cloth', contrast=.5)
    wood, shell, rope = mat('3a2412 5a3a1e 80582e a87c48', contrast=.45), mat('b0a890 d4ccb4 eee8d6 fffdf4', contrast=.35), mat('6a4a2a 947044 c09a66', 'cloth')
    b = m.root.part('bird', (0, -19, 0))
    c = b.part('keel', (0, 0, 0), (-.12, 0, 0)).box((-7, -9, -9), (14, 14, 19), plume).box((-8, -7, -10), (16, 10, 9), down).box((-5, 4, -5), (10, 3, 11), down)
    c.box((-5, -10.5, -4), (10, 2, 9), rope).box((-7.5, -9.5, -1), (15, 14, 3), rope)
    for i in range(5): c.part(f'fan{i}', ((i - 2) * 2.2, -6, 9), (abs(i - 2) * .14 - .95, 0, (i - 2) * .32)).box((-2, -15 + abs(i - 2) * 2, -.5), (4, 16 - abs(i - 2) * 2, 1), quill, share=f'fan{abs(i - 2)}')
    n = c.part('neck', (0, -5, -9), (.6, 0, 0)).box((-4, -11, -4), (8, 13, 8), down).box((-4.5, -5, -4.5), (9, 3, 9), steel)
    h = n.part('head', (0, -10, -1), (-.45, 0, 0)).box((-4.5, -8, -6), (9, 9, 10), plume, decor=dict(front=['', 'kk.....kk', '.kk...kk.', '.krk.krk.', '.kyk.kyk.', '..k...k..'], left=['', '......kk..', '.....krrk.', '.....kryk.', '......kk..'], right=['', '..kk......', '.krrk.....', '.kyrk.....', '..kk......'])).box((-5, -9, -4), (10, 4, 7), steel)
    h.box((-2.5, -4, -12), (5, 4, 7), beak).box((-1.5, -2.5, -14), (3, 4, 3), beak)
    h.part('jaw', (0, 0, -5), (.1, 0, 0)).box((-2, 0, -6), (4, 2, 7), beak)
    h.part('wattle', (0, 1, -6)).box((-2.5, 0, -1), (2, 6, 2), comb, share='wt').box((.5, 0, -1), (2, 6, 2), comb, share='wt')
    for i, (z, hh, r) in enumerate(((-4, 5, .4), (-1, 8, .15), (2, 7, -.2), (4, 5, -.5))): h.part(f'comb{i}', (0, -8.5, z), (r, 0, 0)).box((-1, -hh, -1.5), (2, hh, 3), comb)
    for s in (-1, 1):
        w = c.part(side('wing', s), (7.5 * s, -6, -4), (.1, 0, -.08 * s)).box((-1.5 if s > 0 else -.5, -2, -3), (2, 12, 13), plume, share='wing', mirror=s > 0)
        w2 = w.part(side('wing2', s), (.5 * s, 7, 5), (.35, 0, 0)).box((-1, 0, -6), (2, 7, 13), plume, share='wing2', mirror=s > 0)
        for i in range(4): w2.part(side(f'feather{i}', s), (.3 * s, 5, -4 + i * 3.4), (.2 * i, 0, 0)).box((-.5, 0, -1.5), (1, 12 - i, 3), quill, share=f'fe{i}', mirror=s > 0)
        l = b.part(side('leg', s), (4 * s, 4, 1), (-.3, 0, -.06 * s)).box((-3, -3, -3.5), (6, 9, 7), down, share='leg', mirror=s > 0)
        l = l.part(side('shin', s), (0, 5, 1), (.55, 0, 0)).box((-1.5, 0, -1.5), (3, 10, 3), scale, share='shin', mirror=s > 0).box((-2, 3, -2), (4, 4, 4), steel, share='greave', mirror=s > 0)
        f = l.part(side('foot', s), (0, 9.4, 0), (-.25, 0, 0)).box((-2, -1, -2), (4, 2, 4), scale, share='foot', mirror=s > 0)
        for i, yaw in enumerate((.45, 0, -.45)): f.part(side(f'toe{i}', s), (0, 0, -1), (0, yaw, 0)).box((-1, -1, -6), (2, 2, 6), scale, share='toe').box((-.5, -1, -9), (1, 2, 3), quill, share='talon')
        f.part(side('spur', s), (0, -2, 1), (.5, 0, 0)).box((-.5, -.5, 0), (1, 1, 6), steel, share='spur')
    r = m.root.part('rider', (0, -30, 3)).box((-4, -2, -3), (8, 5, 6), pant)
    for s in (-1, 1):
        l = r.part(side('rleg', s), (3 * s, 1, 0), (-1.15, -.6 * s, 0)).box((-2, -1, -2), (4, 7, 4), pant, share='rleg', mirror=s > 0)
        l.part(side('rshin', s), (0, 5.5, 0), (1.15, 0, 0)).box((-2, 0, -2), (4, 5, 4), skin, share='rshin', mirror=s > 0).box((-2, 4, -4), (4, 2, 6), skin, share='rfoot', mirror=s > 0)
    q = r.part('rbelly', (0, -2, 0), (.12, 0, 0)).box((-5, -9, -3.5), (10, 10, 7), shirt, decor=dict(front=['', '...b......', '..bbb.....', '...b...g..', '......ggg.'])).box((-5.5, -1, -4), (11, 2, 8), rope)
    h = q.part('rhead', (0, -9, 0), (-.05, 0, 0)).box((-7, -13, -7), (14, 13, 13), skin, decor=dict(front=['', '', '', '', '..kkk....kkk..', '.kkrkk..kkrkk.', '.krwrk..krwrk.', '..kkk....kkk..', '......kk......', '...kkkkkkkk...', '..kkkkkkkkkk..', '..ktktktktkk..']))
    h.box((-7.5, -15, -7.5), (15, 6, 14), shell).box((-5, -18, -5), (10, 4, 9), shell)
    for i, x in enumerate((-6.5, -2.5, 2, 5.5)): h.box((x, -9.5, -7.5), (2, 1 + i % 2, 1), shell)
    h.part('rjaw', (0, -.5, -2), (.12, 0, 0)).box((-5, 0, -5), (10, 3, 8), skin, decor=dict(front=['t.tt..t.t.', 'kkkkkkkkkk'])).box((-4.5, -1, -4.8), (2, 1, 1), shell).box((1.5, -1, -4.8), (2, 1, 1), shell)
    for s in (-1, 1):
        a = q.part(side('rarm', s), (6 * s, -7.5, 0), (-.95, 0, -.12 * s)).box((-2 if s > 0 else -2, -2, -2), (4, 7, 4), shirt, share='rarm', mirror=s > 0)
        f = a.part(side('rfore', s), (0, 4.5, 0), (-.45, 0, 0)).box((-1.5, 0, -1.5), (3, 7, 3), skin, share='rfore', mirror=s > 0).box((-2, 5, -2), (4, 4, 4), skin, share='rfist', mirror=s > 0)
        if s < 0:
            w = f.part('lance', (0, 7, 0), (-.15, 0, 0)).box((-1.5, -14, -1.5), (3, 38, 3), wood).box((-1, 23, -1), (2, 9, 2), steel).box((-2.5, 20, -2.5), (5, 4, 5), steel).box((-4, 3, -4), (8, 2, 8), steel)
            w.part('pennant', (0, 18, 1.5), (0, 0, 0)).box((-.5, -9, 0), (1, 8, 11), comb)
        else: f.box((-3, 4, -5), (6, 6, 1), rope)
    return m

def bone_arrow():
    m = Model('bone_arrow', dict(r='ff5a18*')); m.root.pivot = (0, 0, 0)
    bone, red = mat('847c66 aaa288 cec6aa ece6d0', contrast=.4), mat('5a0a0a 8a1414 c02a20', 'cloth')
    a = m.root.part('shaft').box((-1, -1, -8), (2, 2, 15), bone).box((-1.5, -1.5, -13), (3, 3, 5), bone, decor=dict(front=['...', '.r.'])).box((-.5, -.5, -16), (1, 1, 3), bone)
    a.box((-3, -.5, 4), (6, 1, 5), red).box((-.5, -3, 4), (1, 6, 5), red)
    return m

def holy_orb():
    m = Model('holy_orb', dict(r='ff4a5a*', b='4a9aff*')); m.root.pivot = (0, 0, 0)
    gold = mat('7a4a08 a87414 d8a428 f8d050 fff0a0', 'metal', edge=.25)
    o = m.root.part('orb', (0, 3, 0)).box((-4, -4, -4), (8, 8, 8), gold, decor={f: ['', '', '...rr...', '...rr...', '', '.b....b.'] for f in ('front', 'back', 'left', 'right')}).box((-4.5, -1, -4.5), (9, 2, 9), gold)
    o.box((-3, -5, -3), (6, 1, 6), gold).box((-1, -8, -1), (2, 3, 2), gold).box((-1, -13, -1), (2, 6, 2), gold).box((-3, -11, -1), (6, 2, 2), gold)
    return m

def storm_rod():
    m = Model('storm_rod', dict(c='8ce8ff*'))
    cop, core = mat('5a2a14 8a4826 b86a3a de9660 f8c090', 'metal', edge=.25), mat('34acf4 8ce8ff f4ffff', 'slime', glow=True, contrast=.5)
    r = m.root.part('rod').box((-3, -3, -3), (6, 3, 6), cop).box((-1, -26, -1), (2, 23, 2), cop).box((-2, -10, -2), (4, 2, 4), cop).box((-2, -17, -2), (4, 2, 4), cop)
    r.box((-2.5, -31, -2.5), (5, 5, 5), cop).box((-1, -35, -1), (2, 4, 2), core)
    return m

MOBS = [spider, drowned, slime, witch, piglin, ghast, guardian, stray, silverfish, endermite, magma_cube, wolf, chicken, sheep, cow, bee, rabbit, villager, golem, evoker, vindicator, pillager, ravager, zombified_piglin, piglin_brute, zoglin, strider, polar_bear, goat, panda, fox, squid, glow_squid, dolphin, pufferfish, turtle, cod, salmon, tropical_fish, axolotl, tadpole, frog, horse, donkey, mule, skeleton_horse, zombie_horse, camel, llama, trader_llama, wandering_trader, cat, ocelot, parrot, bat, mooshroom, allay, sniffer, cave_spider, vex, illusioner, giant, elder_guardian, warden, wither, ender_dragon, killer_bunny, spider_jockey, chicken_jockey, charged_creeper]
ALL = MOBS + [wave, hex_bolt, spine, tear, ice_spike, scale, rift_orb, magma_bomb, magma_spike, rift_spike, egg, feather, wool_ball, stinger, honey_glob, carrot, emerald, anvil, iron_fist, hatchet, ballista_bolt, quarrel, rocket, boulder, flail_ball, blackstone_spike, lava_glob, ice_boulder, bamboo_javelin, foxfire, ink_bomb, glow_orb, puffer_spine, thrown_scute, cod_dart, coral_thorn, bubble, jelly_glob, crate, rib, horse_head, sand_spit, llama_spit, dye_bomb, flask, hairball, plume, batling, toadstool_bomb, toadstool, treasure, refrain, clod, venom, venom_quill, ghost_blade, torchflower, pitcher_plant, star_arrow, uprooted_tree, prism, sculk_spike, lost_soul, soul_skull, grave_rib, dragon_fire, bone_arrow, holy_orb, storm_rod]
