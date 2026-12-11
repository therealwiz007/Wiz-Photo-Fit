"""Merge rest/<loc>.txt (positional, order = sorted keys missing from tr_<loc>.py core) into tr_<loc>.py as full TR. Checks placeholders."""
import sys, re, importlib
sys.path.insert(0, '.')
import en
loc = sys.argv[1]
core = importlib.import_module("tr_" + loc.replace("-", "_")) if True else None
core_tr = dict(core.TR)
miss = [k for k in sorted(en.EN) if k not in core_tr]
lines = open(f"rest/{loc}.txt", encoding="utf-8").read().split("\n")
if lines and lines[-1] == "": lines.pop()
assert len(lines) == len(miss), (loc, len(lines), len(miss))
ph = lambda s: sorted(re.findall(r"%\d\$[sd]|%%", s))
bad = [k for k, v in zip(miss, lines) if ph(v) != ph(en.EN[k])]
if bad: print("PLACEHOLDER MISMATCH", loc, bad); sys.exit(1)
core_tr.update(dict(zip(miss, lines)))
for k, v in core_tr.items():
    if ph(v) != ph(en.EN[k]): print("core placeholder mismatch", loc, k)
src = open(f"tr_{loc}.py", encoding="utf-8").read().split("\nTR = {")[0]
with open(f"tr_{loc}.py", "w", encoding="utf-8") as f:
    f.write(src.replace("(core UI strings); remaining keys fall back to English", "(all keys)") + "\nTR = {\n")
    for k in sorted(core_tr): f.write(f"    {k!r}: {core_tr[k]!r},\n")
    f.write("}\n")
print(loc, "merged", len(core_tr))
