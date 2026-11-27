import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import oracle
from oracle import load, check, report, BASE

html = load("forumdisplay_f24.html")
st, page = oracle.thread_list_parse(html)
items, nxt = page
# the list is ol#threads only: 20 rows. The 20 pinned rows live in ol#stickies and
# vBulletin re-renders them on EVERY page, so appending them would duplicate keys.
check("list holds only ol#threads rows", len(items), 20)
check("pinned are separate", len(oracle.pinned_parse(html)), 20)
check("no row appears in both",
      set(t["id"] for t in items) & set(t["id"] for t in oracle.pinned_parse(html)), set())
check("25652 is pinned, not in the list", 25652 in [t["id"] for t in oracle.pinned_parse(html)], True)
check("25652 absent from the list", 25652 in [t["id"] for t in items], False)
check("list rows are not flagged sticky", [t["id"] for t in items if t["sticky"]], [])
check("pinned rows are flagged sticky",
      all(t["sticky"] for t in oracle.pinned_parse(html)), True)
check("next page unchanged", nxt, f"{BASE}/forumdisplay.php?f=24&page=2")

# a template without ol#threads must still yield its rows
legacy = """<html><body><ol id="x"><li class="threadbit" id="thread_7">
  <h3 class="threadtitle"><a href="showthread.php?t=7">t</a></h3></li></ol></body></html>"""
check("falls back when there is no ol#threads", len(oracle.thread_list_parse(legacy)[1][0]), 1)

# section content keeps the three groups apart
s2, sec = oracle.section_parse(html)
check("section subforums", len(sec["subforums"]), 2)
check("section pinned", len(sec["pinned"]), 20)
check("section threads", len(sec["threads"]), 20)
sys.exit(1 if report("T8 oracle: pinned vs list") else 0)
