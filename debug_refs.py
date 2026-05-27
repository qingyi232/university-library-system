# -*- coding: utf-8 -*-
from docx import Document
import re

doc = Document('江晓琴-2201010546_backup.docx')
in_ref = False
for i, p in enumerate(doc.paragraphs):
    text = p.text.strip()
    if '参考文献' in text:
        in_ref = True
        print(f'REF at para {i}: "{text}" len={len(text)}')
        continue
    if in_ref:
        if text:
            match = re.match(r'^\[\d+\]', text)
            print(f'[{i}] match={bool(match)} runs={len(p.runs)} "{text[:80]}"')
            if i > 320:
                break
