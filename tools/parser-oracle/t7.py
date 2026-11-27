import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import oracle
from oracle import load, check, report

t = oracle.thread_title(load("showthread_p422668.html"))
check("arabic title has no leading space", t == t.strip(), True)
check("arabic title has no 'الموضوع:' prefix", t.startswith("الموضوع"), False)
check("arabic title starts correctly", t.startswith("دَرَجات حَرارةِ المُنَاخ"), True)

check("english title",
      oracle.thread_title(load("showthread_multipage.html")),
      "The Series of Clarifications about Corona Virus and its Well-Concealed Secret")

check("falls back when no og:title",
      oracle.thread_title("<html><head><title> Hello </title></head><body></body></html>"),
      "Hello")
check("strips the h1 label when that is all there is",
      oracle.thread_title("<html><body><h1>الموضوع: عنوان</h1></body></html>"),
      "عنوان")
check("empty page gives empty title", oracle.thread_title("<html></html>"), "")
sys.exit(1 if report("T7 oracle: thread title") else 0)
