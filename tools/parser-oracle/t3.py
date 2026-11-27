import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import oracle
from oracle import load, check, report

# mirrors ForumListParserTest + LanguageTest
r = oracle.forum_list_parse(load("forumdisplay_f24.html"))
check("f24 is Success", r[0], "ok")
check("f24 node count", len(r[1]), 2)
check("f24 has Other Translations", (155, "Other Translations", 7, 9) in r[1], True)

r2 = oracle.forum_list_parse(load("index.html"))
check("index is Success", r2[0], "ok")
check("index node count", len(r2[1]), 97)
check("index forum33 stats", [n for n in r2[1] if n[0] == 33][:1],
      [(33, "۞ موسوعة بيانات الإمام المهدي المنتظر ۞", 1470, 3149)])
check("index skips category 19", [n for n in r2[1] if n[0] == 19], [])
check("index includes English 24", any(n[0] == 24 for n in r2[1]), True)

check("failure on unrelated html",
      oracle.forum_list_parse("<html><body>x</body></html>")[0], "fail")

check("languageOf 24", oracle.language_of(24), "EN")
check("languageOf 149", oracle.language_of(149), "EN")
check("languageOf 54", oracle.language_of(54), None)
check("languageOf 33", oracle.language_of(33), "AR")
check("languageOf 19 excluded", oracle.language_of(19), None)
check("languageOf 155 (English subforum)", oracle.language_of(155), "EN")
check("languageOf 69 (English questions)", oracle.language_of(69), "EN")
check("languageOf 158 (Persian subforum)", oracle.language_of(158), None)
check("languageOf 147 (mixed channels group)", oracle.language_of(147), None)
# the front page lists every language; filtering is what keeps the app to two
check("front page excluded-language sections",
      len([n for n in r2[1] if oracle.language_of(n[0]) is None]), 22)
check("front page Arabic count", len([n for n in r2[1] if oracle.language_of(n[0]) == "AR"]), 71)
check("front page English count",
      sorted(n[0] for n in r2[1] if oracle.language_of(n[0]) == "EN"), [24, 149, 186, 191])
check("every front page section is classified",
      len(r2[1]), 22 + 71 + 4)

sys.exit(1 if report("T3 oracle: ForumListParser + language") else 0)
