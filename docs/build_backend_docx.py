#!/usr/bin/env python
"""Build the backend table-connection DOCX from its Markdown source."""

import os

import build_docx as b
from docx.shared import Inches, Pt, RGBColor
from docx.enum.text import WD_ALIGN_PARAGRAPH

HERE = os.path.dirname(os.path.abspath(__file__))
b.MD = os.path.join(HERE, "Backend_Table_Connections_and_Screen_Usage.md")
b.OUT = os.path.join(HERE, "ERP_Backend_Table_Connections_and_Screen_Usage.docx")


def title_page(doc):
    for _ in range(5):
        doc.add_paragraph()

    p = doc.add_paragraph()
    run = p.add_run("BACKEND DOCUMENTATION")
    run.font.name = "Calibri"
    run.font.size = Pt(10)
    run.font.bold = True
    run.font.color.rgb = b.ACCENT

    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(4)
    run = p.add_run("ERP Sales System")
    run.font.name = "Calibri"
    run.font.size = Pt(32)
    run.font.bold = True
    run.font.color.rgb = b.NAVY

    p = doc.add_paragraph()
    p.paragraph_format.space_after = Pt(18)
    run = p.add_run("Backend Data Flow, Table Connections,\nand Screen Usage")
    run.font.name = "Calibri"
    run.font.size = Pt(17)
    run.font.color.rgb = RGBColor(51, 65, 85)

    rule = doc.add_paragraph()
    b.set_paragraph_border(rule, "0A72A2", 12, 8)

    meta = [
        ("System", "Employee ERP - Sales Module"),
        ("Basis", "Actual running system and dbemployee database"),
        ("Focus", "Registry to sales module integration"),
        ("Date", "December 4, 2026"),
    ]
    table = doc.add_table(rows=len(meta), cols=2)
    table.autofit = False
    table.columns[0].width = Inches(1.5)
    table.columns[1].width = Inches(5.2)
    for i, (label, value) in enumerate(meta):
        left, right = table.cell(i, 0), table.cell(i, 1)
        left.width = Inches(1.5)
        right.width = Inches(5.2)
        p = left.paragraphs[0]
        run = p.add_run(label)
        run.font.size = Pt(10)
        run.font.bold = True
        run.font.color.rgb = b.MUTED
        p = right.paragraphs[0]
        run = p.add_run(value)
        run.font.size = Pt(10)
        run.font.color.rgb = b.TEXT

    doc.add_paragraph()
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(20)
    run = p.add_run(
        "Registry  ->  Sales Order  ->  Sales Invoice  ->  Payment  ->  Sales Report"
    )
    run.font.name = "Consolas"
    run.font.size = Pt(10)
    run.font.color.rgb = b.ACCENT

    doc.add_page_break()

    p = doc.add_paragraph()
    run = p.add_run("Contents")
    run.font.name = "Calibri"
    run.font.size = Pt(16)
    run.font.bold = True
    run.font.color.rgb = b.NAVY
    b.add_toc(doc)
    doc.add_page_break()


b.title_page = title_page

if __name__ == "__main__":
    b.build()
