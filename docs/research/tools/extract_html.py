"""Extract readable text from saved HTML research sources.

Usage: python extract_html.py <input.html> [output.txt] [--grep TERM ...]
This is a research helper only; it does not fetch anything from the network.
"""
from __future__ import annotations

import re
import sys
from pathlib import Path

from bs4 import BeautifulSoup


def main() -> None:
    args = sys.argv[1:]
    if not args:
        raise SystemExit("usage: extract_html.py INPUT [OUTPUT] [--grep TERM ...]")
    inp = Path(args[0])
    out = None
    terms: list[str] = []
    i = 1
    while i < len(args):
        if args[i] == "--grep":
            terms.append(args[i + 1].lower())
            i += 2
        else:
            out = Path(args[i])
            i += 1
    html = inp.read_text(encoding="utf-8", errors="replace")
    soup = BeautifulSoup(html, "lxml")
    for tag in soup(["script", "style", "noscript", "nav", "header", "footer", "svg"]):
        tag.decompose()
    title = soup.title.get_text(" ", strip=True) if soup.title else ""
    main = soup.find("article") or soup.find("main") or soup.body or soup
    text = main.get_text("\n", strip=True)
    text = re.sub(r"\n{3,}", "\n\n", text)
    lines = [line.strip() for line in text.splitlines() if line.strip()]
    rendered = f"TITLE: {title}\nSOURCE_FILE: {inp.name}\n\n" + "\n".join(lines) + "\n"
    if terms:
        for n, line in enumerate(lines):
            low = line.lower()
            if any(t in low for t in terms):
                lo = max(0, n - 2)
                hi = min(len(lines), n + 3)
                print(f"--- match at line {n + 1} ---")
                print("\n".join(lines[lo:hi]))
    if out:
        out.write_text(rendered, encoding="utf-8")
        print(f"wrote {out} ({len(rendered):,} chars, {len(lines):,} lines)")
    elif not terms:
        print(rendered)


if __name__ == "__main__":
    main()
