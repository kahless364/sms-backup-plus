#!/usr/bin/env python3
"""U-076 AC-21 (iii): find one node in a uiautomator dump kept outside the repository; print nothing else of it.

usage: python -I -X utf8 ui_find.py <dump.xml> text <label>   centre "X Y" of the one node whose text equals
                                                              <label> (case and surrounding space ignored)
       python -I -X utf8 ui_find.py <dump.xml> checked        "checked=<text>" of the one checked node
Exit 0 = exactly one node; 1 = none or more than one ("found=<n>"), or the dump is unreadable ("xml=unreadable").
"""
import re
import sys
import xml.etree.ElementTree as ET

BOUNDS = re.compile(r"^\[(\d+),(\d+)\]\[(\d+),(\d+)\]$")


def main(argv):
    if len(argv) < 3 or argv[2] not in ("text", "checked") or (argv[2] == "text" and len(argv) != 4):
        print(__doc__)
        return 1
    try:
        root = ET.parse(argv[1]).getroot()
    except (ET.ParseError, OSError):
        print("xml=unreadable")
        return 1
    nodes = list(root.iter("node"))
    if argv[2] == "text":
        want = argv[3].strip().lower()
        hits = [n for n in nodes if (n.get("text") or "").strip().lower() == want]
        if len(hits) != 1:
            print("found=%d" % len(hits))
            return 1
        m = BOUNDS.match(hits[0].get("bounds") or "")
        if not m:
            print("bounds=unreadable")
            return 1
        x1, y1, x2, y2 = (int(g) for g in m.groups())
        print("%d %d" % ((x1 + x2) // 2, (y1 + y2) // 2))
        return 0
    hits = [n for n in nodes if n.get("checked") == "true" and (n.get("text") or "").strip()]
    if len(hits) != 1:
        print("found=%d" % len(hits))
        return 1
    print("checked=%s" % hits[0].get("text").strip())
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv))
