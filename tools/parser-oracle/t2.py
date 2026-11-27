import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from oracle import normalize, forum_id_of, thread_id_of, check, report, BASE

S = "979d0e23c1d13c4743b4b4f2bdf703cd"
# --- the plan's four tests ---
check("normalizeDropsSessionParam",
      normalize(f"{BASE}/forumdisplay.php?f=24&s={S}&stickypage=2"),
      f"{BASE}/forumdisplay.php?f=24&stickypage=2")
check("normalizeKeepsUrlWithoutSession",
      normalize(f"{BASE}/forumdisplay.php?f=24&stickypage=2"),
      f"{BASE}/forumdisplay.php?f=24&stickypage=2")
check("normalizeMakesRelativeAbsolute",
      normalize("showthread.php?t=5"), f"{BASE}/showthread.php?t=5")
check("forumIdOf", forum_id_of(f"{BASE}/forumdisplay.php?f=24&s=x"), 24)
check("threadIdOf", thread_id_of(f"{BASE}/showthread.php?t=46926&s=x&goto=newpost"), 46926)
check("forumIdOf none", forum_id_of(f"{BASE}/showthread.php?t=5"), None)
check("threadIdOf none", thread_id_of(f"{BASE}/forumdisplay.php?f=24"), None)

# --- Review Focus #2: shapes that actually occur on this site ---
# homepage links use the bare form forumdisplay.php?33
check("bareForumIdForm", forum_id_of(f"{BASE}/forumdisplay.php?33"), 33)
# session id as the only parameter must leave no stray '?'
check("sessionOnlyLeavesNoQuestionMark",
      normalize(f"{BASE}/register.php?s={S}"), f"{BASE}/register.php")
# post anchors appear as showthread.php?t=..&s=..&p=..#post123456
check("anchorIsDropped",
      normalize(f"{BASE}/showthread.php?t=53529&s={S}&p=513259#post513259"),
      f"{BASE}/showthread.php?t=53529&p=513259")
# same page reached with and without a session must share one cache key
check("sameKeyWithAndWithoutSession",
      normalize(f"{BASE}/forumdisplay.php?f=192&s={S}") == normalize(f"{BASE}/forumdisplay.php?f=192"),
      True)
# jsoup gives absolute urls, but a raw href may still carry &amp;
check("ampEntityHref",
      normalize("forumdisplay.php?f=24&amp;s=" + S), f"{BASE}/forumdisplay.php?f=24")
# a thread id must not be read out of an unrelated numeric param
check("doesNotReadTFromPostParam", thread_id_of(f"{BASE}/showthread.php?p=422668"), None)
check("httpOnThisHostUpgraded",
      normalize("http://nasser-alyamani.org/forumdisplay.php?f=24"),
      f"{BASE}/forumdisplay.php?f=24")
check("builderForumIsAlreadyNormalized",
      normalize(f"{BASE}/forumdisplay.php?f=24"), f"{BASE}/forumdisplay.php?f=24")

sys.exit(1 if report("T2 oracle: SiteUrls") else 0)
