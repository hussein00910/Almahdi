import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import oracle
from oracle import load, check, report, BASE

st, page = oracle.thread_list_parse(load("forumdisplay_f24.html"))
check("f24 is Success", st, "ok")
items, nxt = page
check("f24 list count (pinned excluded)", len(items), 20)

# 25652 is a pinned row, so it is checked through pinned_parse
by_id = {t["id"]: t for t in oracle.pinned_parse(load("forumdisplay_f24.html"))}
t = by_id.get(25652, {})
check("first thread author", t.get("author"), "راضيه بالنعيم الاعظم")
check("first thread postTime has date", "02-02-2016" in (t.get("postTime") or ""), True)
check("pinned row is flagged locked", t.get("locked"), True)
check("pinned row is flagged sticky", t.get("sticky"), True)
check("first thread title not blank", bool((t.get("title") or "").strip()), True)
check("first thread replies", t.get("replies"), 1)
check("first thread views (comma stripped)", t.get("views"), 152173)

# Review Focus #3: the next page of the LIST, never the pinned-thread pagination
check("nextUrl is the list page 2", nxt, f"{BASE}/forumdisplay.php?f=24&page=2")
check("nextUrl is not stickypage", "stickypage" in (nxt or ""), False)
check("nextUrl carries no session", "s=" in (nxt or "").split("?", 1)[-1].replace("page=", ""), False)

check("every thread has an id", all(isinstance(x["id"], int) for x in items), True)
check("every thread has a title", all(x["title"].strip() for x in items), True)

check("failure when no threads",
      oracle.thread_list_parse("<html><body><ol id='threads'></ol></body></html>")[0], "fail")
sys.exit(1 if report("T4 oracle: ThreadListParser") else 0)
