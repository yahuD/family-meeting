#!/usr/bin/env python3
"""
competition-intro.md → 带样式的 HTML → PDF

替代旧的 generate-pdf.js（其依赖 puppeteer 且指向已不存在的 competition-intro.html）。
链路：Python markdown 转 HTML（含打印样式）→ Edge headless 打印为 PDF。
用法：python md-to-pdf.py   （输出 competition-intro.html + competition-intro.pdf）
"""
import os
import subprocess
import sys

import markdown

BASE_DIR = os.path.dirname(os.path.abspath(__file__))
MD_PATH = os.path.join(BASE_DIR, "competition-intro.md")
HTML_PATH = os.path.join(BASE_DIR, "competition-intro.html")
PDF_PATH = os.path.join(BASE_DIR, "competition-intro.pdf")

EDGE_CANDIDATES = [
    r"C:\Program Files (x86)\Microsoft\Edge\Application\msedge.exe",
    r"C:\Program Files\Microsoft\Edge\Application\msedge.exe",
]

CSS = """
@page { size: A4; margin: 18mm 16mm; }
* { box-sizing: border-box; }
body {
  font-family: "Microsoft YaHei", "PingFang SC", "Segoe UI", sans-serif;
  color: #2d2a26; line-height: 1.65; font-size: 12.5px; margin: 0;
}
h1 { font-size: 22px; color: #c0504d; border-bottom: 3px solid #e8815a; padding-bottom: 8px; }
h2 { font-size: 17px; color: #c0504d; margin-top: 26px; border-left: 4px solid #e8815a; padding-left: 8px; }
h3 { font-size: 14.5px; color: #7eb8a0; margin-top: 20px; }
h4 { font-size: 13px; color: #9b8ec7; margin-top: 16px; }
p { margin: 8px 0; }
blockquote {
  margin: 10px 0; padding: 8px 14px; background: #faf4ec;
  border-left: 4px solid #f0d875; border-radius: 4px; color: #5b544a;
}
blockquote p { margin: 4px 0; }
table { border-collapse: collapse; width: 100%; margin: 12px 0; font-size: 12px; }
th, td { border: 1px solid #d8d2c8; padding: 6px 9px; text-align: left; vertical-align: top; }
th { background: #f5ede3; font-weight: 600; color: #6b5132; }
tr:nth-child(even) td { background: #fbf8f3; }
code {
  font-family: "Consolas", "Courier New", monospace;
  background: #f4f1ea; border-radius: 3px; padding: 1px 4px; font-size: 11.5px; color: #b05a3a;
}
pre {
  background: #2e2a26; color: #f2ece2; padding: 10px 12px; border-radius: 6px;
  overflow-x: auto; font-size: 11px; line-height: 1.5;
}
pre code { background: none; color: inherit; padding: 0; }
img { max-width: 100%; }
hr { border: none; border-top: 1px dashed #d8d2c8; margin: 18px 0; }
strong { color: #b05a3a; }
a { color: #7ea8c7; text-decoration: none; }
ul, ol { padding-left: 22px; }
li { margin: 4px 0; }
"""


def main():
    with open(MD_PATH, "r", encoding="utf-8") as f:
        md_text = f.read()
    body = markdown.markdown(
        md_text,
        extensions=["tables", "fenced_code", "sane_lists", "toc"],
    )
    html = f"""<!DOCTYPE html>
<html lang="zh-CN">
<head>
<meta charset="utf-8">
<style>{CSS}</style>
</head>
<body>
{body}
</body>
</html>"""
    with open(HTML_PATH, "w", encoding="utf-8") as f:
        f.write(html)
    print(f"HTML written: {HTML_PATH}")

    edge = next((p for p in EDGE_CANDIDATES if os.path.exists(p)), None)
    if not edge:
        print("未找到 Edge，跳过 PDF 生成（HTML 已生成，可手动打印）", file=sys.stderr)
        sys.exit(1)

    file_url = "file:///" + HTML_PATH.replace("\\", "/")
    result = subprocess.run(
        [edge, "--headless", "--disable-gpu", "--no-pdf-header-footer",
         f"--print-to-pdf={PDF_PATH}", file_url],
        capture_output=True, text=True, timeout=120,
    )
    if os.path.exists(PDF_PATH):
        print(f"PDF written: {PDF_PATH}")
    else:
        print("PDF 生成失败，Edge 输出：", result.stdout, result.stderr, file=sys.stderr)
        sys.exit(1)


if __name__ == "__main__":
    main()
