# Fingerprint of a copied library.db: schema version, row counts, and the rows that matter for an update, without secrets.
import sqlite3, sys
c = sqlite3.connect(sys.argv[1])
print("user_version", c.execute("pragma user_version").fetchone()[0])
counts = []
for (t,) in c.execute("select name from sqlite_master where type='table' order by name").fetchall():
    n = c.execute(f'select count(*) from "{t}"').fetchone()[0]
    if n: counts.append(f"{t}={n}")
print("rows", " ".join(counts))
def cols(t): return [r[1] for r in c.execute(f'pragma table_info("{t}")')]
for t, want in [("profile", None), ("source", None), ("download", None), ("watch_state", None)]:
    cs = cols(t)
    keep = [x for x in cs if not any(s in x.lower() for s in ("pin", "hash", "salt", "token", "secret", "password", "url", "address", "host", "path", "credential"))]
    secret = [x for x in cs if x not in keep]
    for row in c.execute(f'select {",".join(chr(34)+k+chr(34) for k in keep)} from "{t}"'):
        print(t, dict(zip(keep, row)))
    for x in secret:
        filled = c.execute(f'select count(*) from "{t}" where "{x}" is not null and "{x}" <> \'\'').fetchone()[0]
        print(t, f"{x}: set in {filled} row(s)")
