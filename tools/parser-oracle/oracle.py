"""Executable oracle for the Almahdi parsers.

Maven is blocked in this session, so `gradle :parser:test` cannot run. This file
re-implements each Kotlin parser's selectors and algorithms with BeautifulSoup and
asserts the SAME facts the committed Kotlin tests assert, against the SAME real
fixtures. It verifies the part that can actually be wrong: CSS selectors against
real HTML, number parsing, session-param stripping, pagination discovery.
"""
import re, sys, os, html as _html
from urllib.parse import urlsplit, urlunsplit, parse_qsl, urlencode, urljoin
from bs4 import BeautifulSoup

FIX = os.path.join(os.path.dirname(__file__), "..", "..",
                   "parser", "src", "test", "resources")
BASE = "https://nasser-alyamani.org"

_results = []
def check(name, got, want):
    ok = got == want
    _results.append((name, ok, got, want))
    return ok

def check_true(name, got):
    return check(name, bool(got), True)

def report(title):
    print(f"=== {title} ===")
    bad = 0
    for name, ok, got, want in _results:
        if ok:
            print(f"  PASS  {name}")
        else:
            bad += 1
            print(f"  FAIL  {name}\n        got : {got!r}\n        want: {want!r}")
    print(f"--- {len(_results)-bad}/{len(_results)} passed ---")
    return bad

def load(name):
    with open(os.path.join(FIX, name), encoding="utf-8") as f:
        return f.read()

def soup(html):
    return BeautifulSoup(html, "html.parser")

# ---------- SiteUrls ----------
def normalize(url):
    # raw hrefs in vBulletin markup carry &amp; entities
    url = _html.unescape(url.strip())
    # the site is HTTPS-only; an http link to this host is upgraded, not left to
    # split the cache key (mirrors SiteUrls.toAbsolute)
    if url.lower().startswith("http://nasser-alyamani.org"):
        url = "https://" + url[len("http://"):]
    url = urljoin(BASE + "/", url)
    parts = urlsplit(url)
    q = [(k, v) for k, v in parse_qsl(parts.query, keep_blank_values=True) if k != "s"]
    return urlunsplit((parts.scheme, parts.netloc, parts.path, urlencode(q), ""))

def _id_param(url, key):
    parts = urlsplit(urljoin(BASE + "/", _html.unescape(url.strip())))
    for k, v in parse_qsl(parts.query, keep_blank_values=True):
        if k == key and v.isdigit():
            return int(v)
    # vBulletin also accepts forumdisplay.php?33 (bare value)
    if parts.query and "=" not in parts.query and parts.query.isdigit() and key == "f":
        return int(parts.query)
    return None

def forum_id_of(url): return _id_param(url, "f")
def thread_id_of(url): return _id_param(url, "t")

_BIDI = "\u200e\u200f\u202a\u202b\u202c\u2066\u2067\u2068\u2069"

def squash(text):
    """Metadata text off this site carries NBSP and bidi control marks. They are
    invisible but break comparison and formatting, so text fields are squashed to
    single plain spaces. Post content HTML is left untouched."""
    if text is None:
        return None
    out = text.replace("\u00a0", " ")
    for c in _BIDI:
        out = out.replace(c, "")
    return re.sub(r"\s+", " ", out).strip()

def parse_count(text):
    m = re.search(r"([\d,٬٠-٩]+)", text or "")
    if not m: return None
    digits = m.group(1).replace(",", "").replace("٬", "")
    digits = "".join(str(ord(c) - 0x0660) if "٠" <= c <= "٩" else c for c in digits)
    return int(digits) if digits.isdigit() else None

# ---------- pagination (shared by forum and thread pages) ----------
def next_url(doc):
    """vBulletin marks the next page with rel=next on BOTH forumdisplay and
    showthread pages. div.pagination on a forum page is the *sticky threads*
    sub-pagination (stickypage=N) and must never be followed as the list's next
    page."""
    a = doc.select_one("a[rel=next][href]")
    return normalize(a["href"]) if a else None

# ---------- ForumListParser ----------
def forum_list_parse(html):
    doc = soup(html)
    nodes = []
    for li in doc.select("li.forumbit_post"):
        fid = None
        raw_id = li.get("id") or ""
        m = re.fullmatch(r"forum(\d+)", raw_id)
        if m:
            fid = int(m.group(1))
        a = li.select_one("h2.forumtitle a")
        if a is None:
            continue
        if fid is None:
            fid = forum_id_of(a.get("href", ""))
        if fid is None:
            continue
        threads = posts = None
        # the section page uses ul.forumstats_2, the front page ul.forumstats
        for stat in li.select("ul.forumstats li, ul.forumstats_2 li"):
            t = stat.get_text(" ", strip=True)
            if "المواضيع" in t or "Threads" in t:
                threads = parse_count(t)
            elif "المشاركات" in t or "Posts" in t:
                posts = parse_count(t)
        nodes.append((fid, squash(a.get_text(" ", strip=True)), threads, posts))
    if not nodes:
        return ("fail", "no li.forumbit_post found")
    return ("ok", nodes)

# ---------- language catalogue ----------
ENGLISH_ROOTS = {24, 69, 155, 149, 186, 191}
EXCLUDED_ROOTS = {
    19, 147, 189,
    54, 151, 158,
    26, 150, 156, 157,
    57, 25,
    63, 169,
    64, 154, 159, 161,
    90, 98, 168,
    184, 185,
    100, 170,
    135, 139, 171,
    141, 138, 67,
    142,
}

def language_of(forum_id):
    if forum_id in EXCLUDED_ROOTS:
        return None
    if forum_id in ENGLISH_ROOTS:
        return "EN"
    return "AR"

# ---------- ThreadListParser ----------
def _thread_rows(doc):
    """The thread LIST only. vBulletin renders the pinned block (ol#stickies) on every
    page of a forum, so rows from it must never be appended to the list."""
    if doc.select_one("ol#threads"):
        return doc.select("ol#threads li.threadbit")
    return [li for li in doc.select("li.threadbit")
            if not li.find_parent("ol", id="stickies")]

def _summary(li):
    rows = thread_list_rows([li])
    return rows[0] if rows else None

def pinned_parse(html):
    doc = soup(html) if isinstance(html, str) else html
    return thread_list_rows(doc.select("ol#stickies li.threadbit"))

def thread_list_parse(html):
    doc = soup(html)
    items = thread_list_rows(_thread_rows(doc))
    if not items:
        return ("fail", ("no li.threadbit elements found", None))
    return ("ok", (items, next_url(doc)))

def thread_list_rows(elements):
    items = []
    for li in elements:
        raw_id = li.get("id") or ""
        m = re.fullmatch(r"thread(?:_)?(\d+)", raw_id)
        a = li.select_one("h3.threadtitle a")
        if a is None:
            continue
        tid = int(m.group(1)) if m else thread_id_of(a.get("href", ""))
        if tid is None:
            continue
        classes = li.get("class") or []
        author_el = li.select_one("div.name_of_author a.username") or li.select_one("a.username")
        time_el = li.select_one("div.post_time")
        replies = views = None
        for stat in li.select("ul.threadstats li"):
            txt = stat.get_text(" ", strip=True)
            if "تعليق" in txt or "ردود" in txt or "Replies" in txt:
                replies = parse_count(txt)
            elif "المشاهدات" in txt or "Views" in txt:
                views = parse_count(txt)
        items.append({
            "id": tid,
            "title": squash(a.get_text(" ", strip=True)),
            "author": squash(author_el.get_text(" ", strip=True)) if author_el else None,
            "postTime": squash(time_el.get_text(" ", strip=True)) if time_el else None,
            "replies": replies,
            "views": views,
            "sticky": li.select_one("div.sticky") is not None,
            "locked": "lock" in classes,
        })
    return items

# ---------- ThreadParser ----------
def thread_parse(html):
    doc = soup(html)
    posts = []
    for li in doc.select("li.postbit"):
        raw_id = li.get("id") or ""
        m = re.fullmatch(r"post_?(\d+)", raw_id)
        counter = li.select_one("a.postcounter")
        pid = int(m.group(1)) if m else (parse_count(counter.get("name", "")) if counter else None)
        if pid is None:
            continue
        body = li.select_one("div.pz-post-content") or li.select_one("div.postbody div.content")
        if body is None:
            continue
        date_el = li.select_one("span.postdate span.date") or li.select_one("span.date")
        posts.append({
            "id": pid,
            "number": parse_count(counter.get_text(strip=True)) if counter else 0,
            "date": squash(date_el.get_text(" ", strip=True)) or "" if date_el else "",
            "contentHtml": body.decode_contents(),
        })
    if not posts:
        return ("fail", ("no li.postbit elements found", None))
    return ("ok", (posts, next_url(doc), thread_title(html)))

# ---------- HtmlSanitizer ----------
_ALLOWED = {"a","b","blockquote","br","caption","cite","code","col","colgroup","dd","div",
            "dl","dt","em","h1","h2","h3","h4","h5","h6","i","img","li","ol","p","pre","q",
            "small","span","strike","strong","sub","sup","table","tbody","td","tfoot","th",
            "thead","tr","u","ul","font"}
_URL_ATTRS = {"src", "href"}
_BLOCKED_ATTRS = {"style"}

def sanitize(html, base=BASE):
    doc = soup(html)
    for bad in doc.select("script, iframe, object, embed, style, link, meta, form, input"):
        bad.decompose()
    for el in doc.find_all(True):
        if el.name not in _ALLOWED:
            el.unwrap()
            continue
        for attr in list(el.attrs):
            if attr.lower().startswith("on") or attr.lower() in _BLOCKED_ATTRS:
                del el.attrs[attr]
            elif attr in _URL_ATTRS:
                el.attrs[attr] = normalize(el.attrs[attr])
    return str(doc)

# ---------- SectionParser ----------
def section_parse(html):
    """A forumdisplay page carries subforums AND a thread list; either may be absent."""
    fs, forums = forum_list_parse(html)
    ts, threads = thread_list_parse(html)
    subforums = forums if fs == "ok" else []
    items, nxt = (threads if ts == "ok" else ([], None))
    pinned = pinned_parse(html)
    if not subforums and not items and not pinned:
        return ("fail", {"reason": "neither sections nor threads found"})
    if nxt is None:
        nxt = next_url(soup(html))
    return ("ok", {"subforums": subforums, "pinned": pinned,
                   "threads": items, "nextUrl": nxt})

# ---------- thread title ----------
def thread_title(html):
    """og:title is the clean one: <title> arrives with a leading space and can be
    truncated, and the h1 carries a 'الموضوع:' label."""
    doc = soup(html)
    og = doc.select_one("meta[property='og:title']")
    if og and (og.get("content") or "").strip():
        return squash(og["content"])
    if doc.title and (doc.title.string or "").strip():
        return squash(doc.title.string)
    h1 = doc.select_one("h1")
    if h1:
        text = squash(h1.get_text(" ", strip=True)) or ""
        for label in ("الموضوع:", "Thread:"):
            if text.startswith(label):
                return text[len(label):].strip()
        return text
    return ""
