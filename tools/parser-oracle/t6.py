import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import oracle
from oracle import load, check, report, BASE

# SectionParser: one page carries BOTH subforums and threads
st, sec = oracle.section_parse(load("forumdisplay_f24.html"))
check("f24 section is Success", st, "ok")
check("f24 has 2 subforums", len(sec["subforums"]), 2)
check("f24 has 20 list threads", len(sec["threads"]), 20)
check("f24 has 20 pinned", len(sec["pinned"]), 20)
check("f24 next page", sec["nextUrl"], f"{BASE}/forumdisplay.php?f=24&page=2")

# the front page has sections but no thread list -> still a Success with no threads
st2, sec2 = oracle.section_parse(load("index.html"))
check("index section is Success", st2, "ok")
check("index subforums", len(sec2["subforums"]), 97)
check("index threads empty", len(sec2["threads"]), 0)

# neither subforums nor threads -> Failure, which sends the screen to a WebView
check("empty page fails", oracle.section_parse("<html><body>x</body></html>")[0], "fail")
sys.exit(1 if report("T6 oracle: SectionParser") else 0)
