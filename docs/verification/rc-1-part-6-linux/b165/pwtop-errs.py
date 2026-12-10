import sys
# Per node (name and ID): the highest ERR pw-top showed for it during the run, and in how many samples.
nodes = {}
for line in open(sys.argv[1]):
    f = line.split()
    if len(f) >= 11 and f[0] in ("R", "I") and f[1].isdigit():
        try:
            err = int(f[8])
        except ValueError:
            continue
        m = nodes.setdefault((f[-1], f[1]), [0, 0])
        m[0] = max(m[0], err)
        m[1] += 1
for (name, nid), (err, n) in sorted(nodes.items(), key=lambda x: int(x[0][1])):
    if name not in ("Dummy-Driver", "Freewheel-Driver"):
        print(f"{name} id {nid}: ERR max {err} ({n} samples)")
