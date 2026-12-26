"""Structures for the in-game helper (GuideME): art/guide/NAME.txt -> pack/kubejs/assets/sithcraft/guides/sithcraft/guide/assets/NAME.snbt

    python3 art/guide.py                     write all structures
    python3 art/guide.py take FILE.json...   turn captured builds {"lines": [...]} into art/guide/NAME.txt
    python3 art/guide.py test                self check

A line of a list is `x y z block[state]<TAB>nbt`. The lists come from the live world, because a pipe, a fence or a cable
knows its connections only there.
"""
import json, pathlib, re, sys

HERE = pathlib.Path(__file__).parent
LISTS = HERE / "guide"
OUT = HERE.parent / "pack/kubejs/assets/sithcraft/guides/sithcraft/guide/assets"
# colour key behind a build, and the creative blocks that kept a test build running
HIDDEN = {"minecraft:lime_concrete", "minecraft:magenta_concrete", "minecraft:barrier", "minecraft:light", "minecraft:structure_void"}
SWAP = {"mekanism:creative_energy_cube": "mekanism:ultimate_energy_cube", "mekanism:creative_fluid_tank": "mekanism:ultimate_fluid_tank",
        "ae2:creative_energy_cell": "ae2:energy_cell", "powah:energy_cell_creative": "powah:energy_cell_nitro"}
NOISE = {"ForgeCaps", "x", "y", "z", "id"}
TOKEN = re.compile(r'\s*("(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'|[{}\[\],:;]|[^{}\[\],:;"\'\s]+)')


def parse(text):
    """SNBT to dict, list or a string that is already SNBT. A typed array is the tuple (letter, items)."""
    toks = TOKEN.findall(text)[::-1]

    def value():
        t = toks.pop()
        if t == "{":
            d = {}
            while toks[-1] != "}":
                k = toks.pop()
                assert toks.pop() == ":", k
                d[k.strip("\"'")] = value()
                if toks[-1] == ",": toks.pop()
            toks.pop()
            return d
        if t == "[":
            kind = None
            if len(toks) > 1 and toks[-2] == ";": kind = toks.pop(); toks.pop()
            a = []
            while toks[-1] != "]":
                a.append(value())
                if toks[-1] == ",": toks.pop()
            toks.pop()
            return (kind, a) if kind else a
        return t
    v = value()
    assert not toks, text[:80]
    return v


def dump(v):
    if isinstance(v, dict): return "{" + ",".join((k if re.fullmatch(r"\w+", k) else json.dumps(k)) + ":" + dump(x) for k, x in v.items()) + "}"
    if isinstance(v, tuple): return "[" + v[0] + ";" + ",".join(v[1]) + "]"
    if isinstance(v, list): return "[" + ",".join(map(dump, v)) + "]"
    return v


def read(lines):
    """[(pos, state, nbt text)] without hidden blocks, moved to the corner."""
    out = []
    for l in lines:
        head, _, nbt = l.rstrip("\n").partition("\t")
        if not head or head[0] == "#": continue
        x, y, z, state = head.split(" ", 3)
        name = state.split("[")[0]
        if name in HIDDEN: continue
        if name in SWAP: state = SWAP[name] + state[len(name):]
        d = parse(nbt) if nbt else None
        if d and name in SWAP: d = {k: v for k, v in d.items() if k not in ("EnergyContainers",)}
        if d: d = {k: v for k, v in d.items() if k not in NOISE}
        out.append(((int(x), int(y), int(z)), state, dump(dict(d, id=json.dumps(block_entity(state)))) if d else ""))
    lo = [min(p[i] for p, _, _ in out) for i in range(3)]
    return [(tuple(p[i] - lo[i] for i in range(3)), s, n) for p, s, n in out]


def block_entity(state): return state.split("[")[0]


def structure(blocks):
    states = {s: re.sub(r"=", ":", s).replace("[", "{").replace("]", "}") for _, s, _ in blocks}
    size = [max(p[i] for p, _, _ in blocks) + 1 for i in range(3)]
    rows = ",\n".join('        {pos: [%d, %d, %d], state: "%s"%s}' % (*p, states[s], ", nbt: " + n if n else "") for p, s, n in blocks)
    pal = ",\n".join('        "%s"' % s for s in dict.fromkeys(states.values()))
    return "{\n    DataVersion: 3465,\n    size: [%d, %d, %d],\n    data: [\n%s\n    ],\n    entities: [],\n    palette: [\n%s\n    ]\n}\n" % (*size, rows, pal)


def test():
    s = '{a:[I;1,2],"b:c":[{d:"x{,}"},1b],e:{}}'
    assert dump(parse(s)) == s
    b = read(["5 1 5 minecraft:lime_concrete\t", "6 1 5 mekanism:creative_energy_cube[facing=north]\t{ForgeCaps:{},EnergyContainers:[],a:1b,x:3}", "7 2 5 minecraft:stone\t"])
    assert b == [((0, 0, 0), "mekanism:ultimate_energy_cube[facing=north]", '{a:1b,id:"mekanism:ultimate_energy_cube"}'), ((1, 1, 0), "minecraft:stone", "")], b
    assert '"mekanism:ultimate_energy_cube{facing:north}"' in structure(b)


if __name__ == "__main__":
    cmd = sys.argv[1] if len(sys.argv) > 1 else ""
    if cmd == "test": test()
    elif cmd == "take":
        LISTS.mkdir(exist_ok=True)
        for f in map(pathlib.Path, sys.argv[2:]):
            rows = read(json.loads(f.read_text())["lines"])
            (LISTS / (f.stem.removeprefix("cap_").removeprefix("m_") + ".txt")).write_text("".join("%d %d %d %s\t%s\n" % (*p, s, n) for p, s, n in rows))
    else:
        OUT.mkdir(parents=True, exist_ok=True)
        for f in sorted(LISTS.glob("*.txt")): (OUT / (f.stem + ".snbt")).write_text(structure(read(f.read_text().splitlines())))
