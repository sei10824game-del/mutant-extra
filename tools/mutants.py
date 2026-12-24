"""The five mutants (and their projectiles) described with modelgen."""
from modelgen import Model, mat

def side(name, s): return f'{name}_{"r" if s < 0 else "l"}'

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

ALL = [spider, drowned, slime, witch, piglin, wave, hex_bolt]
