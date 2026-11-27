import sys, os
sys.path.insert(0, os.path.dirname(__file__))
from oracle import load, check_true, report
# mirrors SmokeTest.fixturesAreReadable
for n in ("forumdisplay_f24.html", "showthread_p422668.html"):
    check_true(f"{n} loads and contains <html", "<html" in load(n))
sys.exit(1 if report("T1 oracle: fixtures") else 0)
