#!/usr/bin/env python3
"""Writes axis-aware stair/slab models + blockstates for basalt and polished basalt into src/main/resources."""
import json, os, re, zipfile, glob

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
RES = os.path.join(ROOT, "src/main/resources/assets/red_woods")
JAR = glob.glob(os.path.expanduser("~/.gradle/caches/fabric-loom/minecraftMaven/net/minecraft/minecraft-clientonly-deobf/26.4/*.jar"))[0]
BASE = {"stairs": "stairs", "inner": "inner_stairs", "outer": "outer_stairs"}
VANILLA = {}
with zipfile.ZipFile(JAR) as z:
    for k, v in BASE.items():
        VANILLA[k] = json.loads(z.read(f"assets/minecraft/models/block/{v}.json"))["elements"]

# facing/half/shape -> (base model, x, y), copied from vanilla's stair blockstate layout
def stair_rot(facing, half, shape):
    ys = {"east": 0, "south": 90, "west": 180, "north": 270}[facing]
    kind = "stairs" if shape == "straight" else shape.split("_")[0]
    left = shape.endswith("left")
    y = ys + (270 if left else 0)
    x = 0
    if half == "top":
        x = 180
        if not left and shape != "straight":
            y = ys + 90
        elif left:
            y = ys
    return kind, x, y % 360

def rot_box(b, x, y):
    f, t = [c - 8 for c in b[0]], [c - 8 for c in b[1]]
    def rx(p):  # 180 about X
        return [p[0], -p[1], -p[2]]
    def ry(p):  # 90 clockwise from above: (dx,dz)->(-dz,dx)
        return [-p[2], p[1], p[0]]
    pts = [f, t]
    if x == 180:
        pts = [rx(p) for p in pts]
    for _ in range(y // 90):
        pts = [ry(p) for p in pts]
    lo = [min(a, b) + 8 for a, b in zip(*pts)]
    hi = [max(a, b) + 8 for a, b in zip(*pts)]
    return lo, hi

def faces(lo, hi, axis):
    x0, y0, z0 = lo; x1, y1, z1 = hi
    uv = {
        "up": [x0, z0, x1, z1], "down": [x0, 16 - z1, x1, 16 - z0],
        "north": [16 - x1, 16 - y1, 16 - x0, 16 - y0], "south": [x0, 16 - y1, x1, 16 - y0],
        "west": [z0, 16 - y1, z1, 16 - y0], "east": [16 - z1, 16 - y1, 16 - z0, 16 - y0],
    }
    edge = {"up": y1 == 16, "down": y0 == 0, "north": z0 == 0, "south": z1 == 16, "west": x0 == 0, "east": x1 == 16}
    nax = {"up": "y", "down": "y", "north": "z", "south": "z", "west": "x", "east": "x"}
    out = {}
    for d, r in uv.items():
        face = {"uv": r, "texture": "#end" if nax[d] == axis else "#side"}
        if nax[d] != axis and axis != "y":
            # grain must run along the block axis: rotate the (transposed) texture region
            face["uv"] = [r[1], r[0], r[3], r[2]]
            if (axis == "x" and d in ("up", "down", "north", "south")) or (axis == "z" and d in ("east", "west")):
                face["rotation"] = 90
            else:
                face["uv"] = r  # grain already along the axis
        if edge[d]:
            face["cullface"] = d
        out[d] = face
    return out

def model(boxes, axis, tex):
    return {"textures": {"particle": "#side", "end": f"minecraft:block/{tex}_top", "side": f"minecraft:block/{tex}_side"},
            "elements": [{"from": lo, "to": hi, "faces": faces(lo, hi, axis)} for lo, hi in boxes]}

def write(path, data):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    json.dump(data, open(path, "w"), indent=2)

for name, tex in (("basalt", "basalt"), ("polished_basalt", "polished_basalt")):
    mdir = f"{RES}/models/block"
    stairs, slab = {}, {}
    for axis in "xyz":
        write(f"{mdir}/{name}_double_{axis}.json", model([([0, 0, 0], [16, 16, 16])], axis, tex))
        for half in ("bottom", "top"):
            box = ([0, 0, 0], [16, 8, 16]) if half == "bottom" else ([0, 8, 0], [16, 16, 16])
            write(f"{mdir}/{name}_slab_{half}_{axis}.json", model([box], axis, tex))
            slab[f"axis={axis},type={half}"] = {"model": f"red_woods:block/{name}_slab_{half}_{axis}"}
        slab[f"axis={axis},type=double"] = {"model": f"red_woods:block/{name}_double_{axis}"}
        for facing in ("north", "east", "south", "west"):
            for half in ("bottom", "top"):
                for shape in ("straight", "inner_left", "inner_right", "outer_left", "outer_right"):
                    kind, x, y = stair_rot(facing, half, shape)
                    boxes = [rot_box((e["from"], e["to"]), x, y) for e in VANILLA[kind]]
                    mid = f"{name}_stairs_{axis}_{facing}_{half}_{shape}"
                    write(f"{mdir}/{mid}.json", model(boxes, axis, tex))
                    stairs[f"axis={axis},facing={facing},half={half},shape={shape}"] = {"model": f"red_woods:block/{mid}"}
    write(f"{RES}/blockstates/{name}_slab.json", {"variants": slab})
    write(f"{RES}/blockstates/{name}_stairs.json", {"variants": stairs})
    for item, m in ((f"{name}_slab", f"{name}_slab_bottom_y"), (f"{name}_stairs", f"{name}_stairs_y_east_bottom_straight")):
        write(f"{RES}/items/{item}.json", {"model": {"type": "minecraft:model", "model": f"red_woods:block/{m}"}})
