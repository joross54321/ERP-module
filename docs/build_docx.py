#!/usr/bin/env python
"""Build the System Integration DOCX from the Markdown source."""

import os
import re

from docx import Document
from docx.enum.section import WD_SECTION
from docx.enum.table import WD_TABLE_ALIGNMENT
from docx.enum.text import WD_ALIGN_PARAGRAPH, WD_BREAK
from docx.oxml import OxmlElement
from docx.oxml.ns import qn
from docx.shared import Inches, Pt, RGBColor

HERE = os.path.dirname(os.path.abspath(__file__))
MD = os.path.join(HERE, "System_Integration_and_Screen_Flow.md")
OUT = os.path.join(HERE, "ERP_System_Integration_and_Screen_Flow.docx")

NAVY = RGBColor(11, 45, 78)
ACCENT = RGBColor(10, 114, 162)
TEXT = RGBColor(30, 41, 59)
MUTED = RGBColor(100, 116, 139)
LIGHT = "F3F6FA"
CODE_BG = "F1F5F9"


# ---------------------------------------------------------------- helpers
def shade(element, fill):
    tcPr = element.get_or_add_tcPr() if hasattr(element, "get_or_add_tcPr") else element
    shd = OxmlElement("w:shd")
    shd.set(qn("w:val"), "clear")
    shd.set(qn("w:color"), "auto")
    shd.set(qn("w:fill"), fill)
    tcPr.append(shd)


def cell_shade(cell, fill):
    shade(cell._tc.get_or_add_tcPr(), fill)


def set_cell_margins(cell, top=60, start=80, bottom=60, end=80):
    tcPr = cell._tc.get_or_add_tcPr()
    mar = OxmlElement("w:tcMar")
    for tag, value in (("top", top), ("start", start), ("bottom", bottom), ("end", end)):
        node = OxmlElement(f"w:{tag}")
        node.set(qn("w:w"), str(value))
        node.set(qn("w:type"), "dxa")
        mar.append(node)
    tcPr.append(mar)


def add_field(paragraph, instr):
    run = paragraph.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr_el = OxmlElement("w:instrText")
    instr_el.set(qn("xml:space"), "preserve")
    instr_el.text = instr
    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    placeholder = OxmlElement("w:t")
    placeholder.text = "1"
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    for el in (fld_begin, instr_el, fld_sep, placeholder, fld_end):
        run._r.append(el)


def set_paragraph_border(paragraph, color="CBD5E1", size=6, space=4):
    pPr = paragraph._p.get_or_add_pPr()
    pBdr = OxmlElement("w:pBdr")
    bottom = OxmlElement("w:bottom")
    bottom.set(qn("w:val"), "single")
    bottom.set(qn("w:sz"), str(size))
    bottom.set(qn("w:space"), str(space))
    bottom.set(qn("w:color"), color)
    pBdr.append(bottom)
    pPr.append(pBdr)


def set_left_border(paragraph, color="0A72A2", size=18, space=8):
    pPr = paragraph._p.get_or_add_pPr()
    pBdr = OxmlElement("w:pBdr")
    left = OxmlElement("w:left")
    left.set(qn("w:val"), "single")
    left.set(qn("w:sz"), str(size))
    left.set(qn("w:space"), str(space))
    left.set(qn("w:color"), color)
    pBdr.append(left)
    pPr.append(pBdr)


def keep_row_together(row):
    trPr = row._tr.get_or_add_trPr()
    trPr.append(OxmlElement("w:cantSplit"))


def add_toc(doc):
    p = doc.add_paragraph()
    run = p.add_run()
    fld_begin = OxmlElement("w:fldChar")
    fld_begin.set(qn("w:fldCharType"), "begin")
    instr = OxmlElement("w:instrText")
    instr.set(qn("xml:space"), "preserve")
    instr.text = r'TOC \o "1-1" \h \z \u'
    fld_sep = OxmlElement("w:fldChar")
    fld_sep.set(qn("w:fldCharType"), "separate")
    text = OxmlElement("w:t")
    text.text = "Right-click and choose Update Field to build the table of contents."
    fld_end = OxmlElement("w:fldChar")
    fld_end.set(qn("w:fldCharType"), "end")
    for el in (fld_begin, instr, fld_sep, text, fld_end):
        run._r.append(el)


def inline_runs(paragraph, text, size=None, color=None, bold_all=False):
    """Add text to a paragraph, honouring **bold** and `code`."""
    parts = re.split(r"(\*\*.+?\*\*|`.+?`)", text)
    for part in parts:
        if not part:
            continue
        if part.startswith("**") and part.endswith("**"):
            run = paragraph.add_run(part[2:-2])
            run.bold = True
        elif part.startswith("`") and part.endswith("`"):
            run = paragraph.add_run(part[1:-1])
            run.font.name = "Consolas"
            run.font.size = Pt((size or 10.5) - 1)
        else:
            run = paragraph.add_run(part)
            if bold_all:
                run.bold = True
        if size:
            run.font.size = Pt(size)
        if color:
            run.font.color.rgb = color


def code_block(doc, lines):
    table = doc.add_table(rows=1, cols=1)
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = True
    keep_row_together(table.rows[0])
    cell = table.cell(0, 0)
    cell_shade(cell, CODE_BG)
    set_cell_margins(cell, 100, 120, 100, 120)
    cell.text = ""
    first = True
    for line in lines:
        p = cell.paragraphs[0] if first else cell.add_paragraph()
        first = False
        p.paragraph_format.space_before = Pt(0)
        p.paragraph_format.space_after = Pt(0)
        p.paragraph_format.line_spacing = 1.0
        run = p.add_run(line if line else " ")
        run.font.name = "Consolas"
        run.font.size = Pt(8.5)
        run.font.color.rgb = RGBColor(30, 41, 59)
    doc.add_paragraph().paragraph_format.space_after = Pt(2)


def add_table(doc, rows):
    cols = len(rows[0])
    table = doc.add_table(rows=len(rows), cols=cols)
    table.style = "Table Grid"
    table.alignment = WD_TABLE_ALIGNMENT.CENTER
    table.autofit = True
    for r_idx, row in enumerate(rows):
        keep_row_together(table.rows[r_idx])
        for c_idx, value in enumerate(row):
            cell = table.cell(r_idx, c_idx)
            cell.text = ""
            p = cell.paragraphs[0]
            p.paragraph_format.space_before = Pt(2)
            p.paragraph_format.space_after = Pt(2)
            inline_runs(p, value, size=9, color=TEXT, bold_all=(r_idx == 0))
            set_cell_margins(cell, 50, 70, 50, 70)
            if r_idx == 0:
                cell_shade(cell, "0B2D4E")
                for run in p.runs:
                    run.font.color.rgb = RGBColor(255, 255, 255)
                    run.bold = True
            elif r_idx % 2 == 0:
                cell_shade(cell, LIGHT)
    table.rows[0]._tr.get_or_add_trPr().append(OxmlElement("w:tblHeader"))
    doc.add_paragraph().paragraph_format.space_after = Pt(2)


# ---------------------------------------------------------------- styles
def setup(doc):
    section = doc.sections[0]
    section.page_width = Inches(8.27)
    section.page_height = Inches(11.69)
    section.top_margin = Inches(0.75)
    section.bottom_margin = Inches(0.7)
    section.left_margin = Inches(0.8)
    section.right_margin = Inches(0.8)

    normal = doc.styles["Normal"]
    normal.font.name = "Calibri"
    normal.font.size = Pt(10.5)
    normal.font.color.rgb = TEXT
    normal.paragraph_format.space_after = Pt(6)
    normal.paragraph_format.line_spacing = 1.12

    for name, size, color, before, after in (
        ("Heading 1", 16, NAVY, 16, 6),
        ("Heading 2", 13, ACCENT, 12, 4),
        ("Heading 3", 11.5, NAVY, 10, 3),
    ):
        style = doc.styles[name]
        style.font.name = "Calibri"
        style.font.size = Pt(size)
        style.font.bold = True
        style.font.color.rgb = color
        style.paragraph_format.space_before = Pt(before)
        style.paragraph_format.space_after = Pt(after)
        style.paragraph_format.keep_with_next = True

    # Header
    header = section.header.paragraphs[0]
    header.text = ""
    header.alignment = WD_ALIGN_PARAGRAPH.RIGHT
    run = header.add_run("ERP Sales System  |  System Integration")
    run.font.name = "Calibri"
    run.font.size = Pt(8)
    run.font.color.rgb = MUTED
    set_paragraph_border(header, "D8E0EA", 4, 2)

    # Footer with page numbers
    footer = section.footer.paragraphs[0]
    footer.alignment = WD_ALIGN_PARAGRAPH.CENTER
    run = footer.add_run("Page ")
    run.font.size = Pt(8)
    run.font.color.rgb = MUTED
    add_field(footer, "PAGE")
    run = footer.add_run(" of ")
    run.font.size = Pt(8)
    run.font.color.rgb = MUTED
    add_field(footer, "NUMPAGES")


def title_page(doc):
    for _ in range(5):
        doc.add_paragraph()

    p = doc.add_paragraph()
    p.alignment = WD_ALIGN_PARAGRAPH.LEFT
    run = p.add_run("SYSTEM INTEGRATION DOCUMENTATION")
    run.font.name = "Calibri"
    run.font.size = Pt(10)
    run.font.bold = True
    run.font.color.rgb = ACCENT

    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(6)
    p.paragraph_format.space_after = Pt(4)
    run = p.add_run("ERP Sales System")
    run.font.name = "Calibri"
    run.font.size = Pt(32)
    run.font.bold = True
    run.font.color.rgb = NAVY

    p = doc.add_paragraph()
    p.paragraph_format.space_after = Pt(18)
    run = p.add_run("Registry-to-Sales Integration and\nScreen-by-Screen Data Flow")
    run.font.name = "Calibri"
    run.font.size = Pt(17)
    run.font.color.rgb = RGBColor(51, 65, 85)

    rule = doc.add_paragraph()
    set_paragraph_border(rule, "0A72A2", 12, 8)

    meta = [
        ("System", "Employee ERP — Sales Module"),
        ("Prepared for", "System Integration checking"),
        ("Focus", "Registry ↔ Sales module interconnection"),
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
        run.font.color.rgb = MUTED
        p = right.paragraphs[0]
        run = p.add_run(value)
        run.font.size = Pt(10)
        run.font.color.rgb = TEXT

    doc.add_paragraph()
    p = doc.add_paragraph()
    p.paragraph_format.space_before = Pt(20)
    run = p.add_run(
        "Registry  →  Sales Order  →  Sales Invoice  →  Payment  →  Sales Report"
    )
    run.font.name = "Consolas"
    run.font.size = Pt(10)
    run.font.color.rgb = ACCENT

    doc.add_page_break()

    p = doc.add_paragraph()
    run = p.add_run("Contents")
    run.font.name = "Calibri"
    run.font.size = Pt(16)
    run.font.bold = True
    run.font.color.rgb = NAVY
    add_toc(doc)
    doc.add_page_break()


# ---------------------------------------------------------------- parser
def build():
    with open(MD, encoding="utf-8") as handle:
        lines = handle.read().splitlines()

    # Start at the first numbered section, skipping the Markdown title block.
    start = next(i for i, line in enumerate(lines) if line.startswith("## 1."))
    lines = lines[start:]

    doc = Document()
    setup(doc)
    title_page(doc)

    i = 0
    paragraph_buffer = []

    def flush():
        nonlocal paragraph_buffer
        if paragraph_buffer:
            text = " ".join(part.strip() for part in paragraph_buffer).strip()
            paragraph_buffer = []
            if text:
                p = doc.add_paragraph()
                inline_runs(p, text, size=10.5, color=TEXT)
                if re.fullmatch(r"\*\*.+\*\*", text):
                    p.paragraph_format.keep_with_next = True

    while i < len(lines):
        line = lines[i]
        stripped = line.strip()

        if not stripped:
            flush()
            i += 1
            continue

        if stripped.startswith("```"):
            flush()
            i += 1
            block = []
            while i < len(lines) and not lines[i].strip().startswith("```"):
                block.append(lines[i])
                i += 1
            i += 1
            code_block(doc, block)
            continue

        if stripped.startswith("|"):
            flush()
            rows = []
            while i < len(lines) and lines[i].strip().startswith("|"):
                row = lines[i].strip()
                if not re.match(r"^\|[\s:\-|]+\|$", row):
                    cells = [c.strip() for c in row.strip("|").split("|")]
                    rows.append(cells)
                i += 1
            if rows:
                add_table(doc, rows)
            continue

        image = re.match(r"!\[(.*?)\]\((.*?)\)", stripped)
        if image:
            flush()
            alt, rel = image.groups()
            path = os.path.join(HERE, rel)
            if os.path.exists(path):
                p = doc.add_paragraph()
                p.alignment = WD_ALIGN_PARAGRAPH.CENTER
                p.paragraph_format.space_before = Pt(4)
                p.paragraph_format.space_after = Pt(2)
                p.add_run().add_picture(path, width=Inches(6.3))
                cap = doc.add_paragraph()
                cap.alignment = WD_ALIGN_PARAGRAPH.CENTER
                cap.paragraph_format.space_after = Pt(10)
                run = cap.add_run(alt)
                run.font.size = Pt(8.5)
                run.font.italic = True
                run.font.color.rgb = MUTED
            i += 1
            continue

        if stripped.startswith("#"):
            flush()
            level = len(stripped) - len(stripped.lstrip("#"))
            text = stripped[level:].strip()
            if level == 2:
                p = doc.add_paragraph(style="Heading 1")
                inline_runs(p, text, size=16, color=NAVY, bold_all=True)
            elif level == 3:
                p = doc.add_paragraph(style="Heading 2")
                inline_runs(p, text, size=13, color=ACCENT, bold_all=True)
            else:
                p = doc.add_paragraph(style="Heading 3")
                inline_runs(p, text, size=11.5, color=NAVY, bold_all=True)
            i += 1
            continue

        if stripped == "---":
            flush()
            p = doc.add_paragraph()
            set_paragraph_border(p, "D8E0EA", 6, 4)
            p.paragraph_format.space_after = Pt(4)
            i += 1
            continue

        if stripped.startswith("> "):
            flush()
            text = stripped[2:].strip()
            p = doc.add_paragraph()
            p.paragraph_format.left_indent = Inches(0.25)
            p.paragraph_format.space_before = Pt(2)
            p.paragraph_format.space_after = Pt(8)
            inline_runs(p, text, size=10.5, color=RGBColor(51, 65, 85))
            for run in p.runs:
                run.font.italic = True
            set_left_border(p, "0A72A2", 18, 8)
            i += 1
            continue

        if stripped.startswith("- "):
            flush()
            p = doc.add_paragraph(style="List Bullet")
            p.paragraph_format.space_after = Pt(2)
            inline_runs(p, stripped[2:], size=10.5, color=TEXT)
            i += 1
            continue

        if re.match(r"^\d+\.\s", stripped):
            flush()
            p = doc.add_paragraph(style="List Paragraph")
            p.paragraph_format.left_indent = Inches(0.3)
            p.paragraph_format.first_line_indent = Inches(-0.3)
            p.paragraph_format.space_after = Pt(3)
            inline_runs(p, stripped, size=10.5, color=TEXT)
            i += 1
            continue

        paragraph_buffer.append(stripped)
        i += 1

    flush()
    doc.save(OUT)
    print("saved", OUT)


if __name__ == "__main__":
    build()
