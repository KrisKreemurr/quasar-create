#!/usr/bin/env python3
"""Rewrites Create's generated loot tables from the 1.21/26.2 JSON format to Minecraft 26.3's:
  functions -> modifier, function -> type, conditions -> condition (one, or all_of), condition key -> type,
  block_state_property -> match_block (block -> blocks, properties -> state), silk-touch match_tool ->
  the vanilla minecraft:tool/can_silk_touch predicate, copy_name -> copy_components(custom_name),
  integral floats -> ints, bonus_rolls 0 and set_count add=false dropped."""
import json, sys, glob

def num(v):
    if isinstance(v, float) and v.is_integer(): return int(v)
    if isinstance(v, dict) and v.get("type") in ("minecraft:uniform", "minecraft:constant"):
        return {k: num(x) for k, x in v.items()}
    return v

def is_silk(c):
    try:
        e = c["predicate"]["predicates"]["minecraft:enchantments"]
        return len(e) == 1 and e[0]["enchantments"] == "minecraft:silk_touch"
    except (KeyError, TypeError): return False

def cond(c):
    c = dict(c)
    t = c.pop("condition")
    if t == "minecraft:match_tool" and is_silk(c): return "minecraft:tool/can_silk_touch"
    if t == "minecraft:block_state_property":
        out = {"type": "minecraft:match_block", "blocks": c.pop("block")}
        if "properties" in c: out["state"] = c.pop("properties")
        out.update(c); return out
    if t == "minecraft:inverted":
        return {"type": t, "term": cond(c["term"])}
    if t in ("minecraft:any_of", "minecraft:all_of"):
        return {"type": t, "terms": [cond(x) for x in c["terms"]]}
    return {"type": t, **c}

def conds(lst):
    lst = [cond(x) for x in lst]
    return lst[0] if len(lst) == 1 else {"type": "minecraft:all_of", "terms": lst}

def func(f):
    f = dict(f); t = f.pop("function")
    if t == "minecraft:copy_name":
        out = {"type": "minecraft:copy_components", "include": ["minecraft:custom_name"], "source": "block_entity"}
    else:
        out = {"type": t}
        for k, v in f.items():
            if k == "conditions": continue
            if k == "count": v = num(v)
            if t == "minecraft:set_count" and k == "add" and v is False: continue
            out[k] = conv(v)
    if f.get("conditions"): out["condition"] = conds(f["conditions"])
    return out

def conv(o):
    if isinstance(o, list): return [conv(x) for x in o]
    if not isinstance(o, dict): return o
    out = {}
    for k, v in o.items():
        if k == "functions":
            mods = [func(x) for x in v]
            out["modifier"] = mods[0] if len(mods) == 1 else mods
        elif k == "conditions":
            if v: out["condition"] = conds(v)
        elif k in ("rolls",): out[k] = num(v)
        elif k == "bonus_rolls" and num(v) == 0: continue
        else: out[k] = conv(v)
    return out

n = 0
for p in sys.argv[1:]:
    for f in glob.glob(p + "/**/*.json", recursive=True):
        d = json.load(open(f))
        json.dump(conv(d), open(f, "w"), indent=2); n += 1
print("converted", n)
