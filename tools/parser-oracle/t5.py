import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import oracle
from oracle import load, check, report, BASE

# --- single post ---
st, page = oracle.thread_parse(load("showthread_p422668.html"))
check("single is Success", st, "ok")
posts, nxt, title = page
check("single post count", len(posts), 1)
p = posts[0]
check("post id", p["id"], 422668)
check("post number", p["number"], 1)
check("post date", p["date"], "26-07-2023 - 07:46 AM")
check("post content has the author line",
      "الإمام المهديّ ناصر محمد اليمانيّ" in p["contentHtml"], True)
check("single page has no next", nxt, None)
check("single page has a title", title.startswith("دَرَجات"), True)

# --- several posts, still one page ---
st6, (posts6, nxt6, _t6) = oracle.thread_parse(load("showthread_6posts.html"))
check("6posts is Success", st6, "ok")
check("6posts count", len(posts6), 6)
check("6posts has no next", nxt6, None)

# --- multi page ---
stm, (postsm, nxtm, _tm) = oracle.thread_parse(load("showthread_multipage.html"))
check("multipage is Success", stm, "ok")
check("multipage post count", len(postsm), 10)
check("multipage nextUrl", nxtm, f"{BASE}/showthread.php?t=43755&page=2")
check("multipage post numbers ascend",
      [x["number"] for x in postsm], list(range(1, 11)))

check("failure without postbit",
      oracle.thread_parse("<html><body><div>nothing</div></body></html>")[0], "fail")

# --- Review Focus #4: sanitizer ---
dirty = ("<p>hello</p><script>steal()</script><iframe src='//evil.test'></iframe>"
         "<img src='images/a.png' onerror='x()'><a href='showthread.php?t=5'>go</a>")
clean = oracle.sanitize(dirty)
check("script removed", "script" in clean.lower(), False)
check("iframe removed", "iframe" in clean.lower(), False)
check("onerror removed", "onerror" in clean.lower(), False)
check("relative img absolutized", f"{BASE}/images/a.png" in clean, True)
check("relative link absolutized", f"{BASE}/showthread.php?t=5" in clean, True)
check("text kept", "hello" in clean, True)
styled = oracle.sanitize('<div style="position:fixed;inset:0">x</div>')
check("inline style dropped", "position:fixed" in styled, False)
check("styled text kept", "x" in styled, True)

# real post content must survive sanitizing
real = oracle.sanitize(posts[0]["contentHtml"])
check("real post keeps its text", "الإمام المهديّ" in real, True)
check("real post has no script", "<script" in real.lower(), False)
sys.exit(1 if report("T5 oracle: ThreadParser + sanitizer") else 0)
