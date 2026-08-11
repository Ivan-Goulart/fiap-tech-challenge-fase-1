from __future__ import annotations

import html
import re
import shutil
import subprocess
from pathlib import Path

import pdfplumber
from PIL import Image, ImageDraw
from pypdf import PdfReader
from reportlab.graphics.shapes import Drawing, Line, Rect, String
from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER, TA_JUSTIFY, TA_LEFT
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle, getSampleStyleSheet
from reportlab.lib.units import cm
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen import canvas
from reportlab.platypus import (
    KeepTogether,
    PageBreak,
    Paragraph,
    Preformatted,
    SimpleDocTemplate,
    Spacer,
    Table,
    TableStyle,
)
from reportlab.platypus.tableofcontents import TableOfContents


ROOT = Path(__file__).resolve().parents[2]
SOURCE = ROOT / "docs" / "RELATORIO_TECNICO.md"
OUTPUT_DIR = ROOT / "output" / "pdf"
OUTPUT = OUTPUT_DIR / "TechChallenge_Fase1_Ivan_Anderson_RM375076.pdf"
RENDER_DIR = ROOT / "tmp" / "pdfs" / "rendered"
CONTACT_DIR = ROOT / "tmp" / "pdfs" / "contatos"

BLUE = colors.HexColor("#0B3B60")
CYAN = colors.HexColor("#0F6E8C")
TEAL = colors.HexColor("#18A6A6")
LIGHT_BLUE = colors.HexColor("#EAF4F8")
LIGHT_GRAY = colors.HexColor("#F3F5F7")
DARK = colors.HexColor("#20303C")
MUTED = colors.HexColor("#5A6B78")


def clean_text(value: str) -> str:
    return (
        value.replace("\u2014", "-")
        .replace("\u2013", "-")
        .replace("\u2011", "-")
        .replace("\u00a0", " ")
    )


def register_fonts() -> None:
    font_dir = Path("/usr/share/fonts/truetype/dejavu")
    pdfmetrics.registerFont(TTFont("DejaVu", font_dir / "DejaVuSans.ttf"))
    pdfmetrics.registerFont(TTFont("DejaVu-Bold", font_dir / "DejaVuSans-Bold.ttf"))
    pdfmetrics.registerFont(TTFont("DejaVuMono", font_dir / "DejaVuSansMono.ttf"))
    pdfmetrics.registerFontFamily(
        "DejaVu", normal="DejaVu", bold="DejaVu-Bold", italic="DejaVu", boldItalic="DejaVu-Bold"
    )


def inline_markup(value: str) -> str:
    value = clean_text(value.strip())
    value = html.escape(value)
    value = re.sub(r"\[([^\]]+)\]\(([^)]+)\)", r'<link href="\2" color="#0F6E8C">\1</link>', value)
    value = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", value)
    value = re.sub(r"`([^`]+)`", r'<font name="DejaVuMono" color="#0B3B60">\1</font>', value)
    return value


class ReportDocTemplate(SimpleDocTemplate):
    def afterFlowable(self, flowable):
        if not isinstance(flowable, Paragraph):
            return
        style_name = flowable.style.name
        if style_name not in {"Heading1TC", "Heading2TC", "Heading3TC"}:
            return
        level = {"Heading1TC": 0, "Heading2TC": 1, "Heading3TC": 2}[style_name]
        text = flowable.getPlainText()
        key = f"heading-{level}-{self.page}-{abs(hash(text))}"
        self.canv.bookmarkPage(key)
        self.canv.addOutlineEntry(text, key, level=level, closed=False)
        self.notify("TOCEntry", (level, text, self.page, key))


def build_styles():
    base = getSampleStyleSheet()
    styles = {}
    styles["Body"] = ParagraphStyle(
        "BodyTC",
        parent=base["BodyText"],
        fontName="DejaVu",
        fontSize=9.2,
        leading=13.4,
        textColor=DARK,
        alignment=TA_JUSTIFY,
        spaceAfter=7,
    )
    styles["Bullet"] = ParagraphStyle(
        "BulletTC",
        parent=styles["Body"],
        leftIndent=15,
        firstLineIndent=-9,
        alignment=TA_LEFT,
        spaceAfter=4,
    )
    styles["H1"] = ParagraphStyle(
        "Heading1TC",
        parent=base["Heading1"],
        fontName="DejaVu-Bold",
        fontSize=20,
        leading=25,
        textColor=BLUE,
        spaceBefore=4,
        spaceAfter=14,
    )
    styles["H2"] = ParagraphStyle(
        "Heading2TC",
        parent=base["Heading2"],
        fontName="DejaVu-Bold",
        fontSize=15,
        leading=19,
        textColor=BLUE,
        spaceAfter=10,
    )
    styles["H3"] = ParagraphStyle(
        "Heading3TC",
        parent=base["Heading3"],
        fontName="DejaVu-Bold",
        fontSize=11.5,
        leading=15,
        textColor=CYAN,
        spaceBefore=9,
        spaceAfter=6,
        keepWithNext=True,
    )
    styles["Code"] = ParagraphStyle(
        "CodeTC",
        fontName="DejaVuMono",
        fontSize=6.8,
        leading=8.8,
        textColor=colors.HexColor("#18252E"),
        leftIndent=7,
        rightIndent=7,
        spaceBefore=5,
        spaceAfter=8,
    )
    styles["Table"] = ParagraphStyle(
        "TableCellTC",
        fontName="DejaVu",
        fontSize=7.2,
        leading=9.4,
        textColor=DARK,
        alignment=TA_LEFT,
    )
    styles["TableHeader"] = ParagraphStyle(
        "TableHeaderTC",
        parent=styles["Table"],
        fontName="DejaVu-Bold",
        textColor=colors.white,
    )
    styles["Caption"] = ParagraphStyle(
        "CaptionTC",
        parent=styles["Body"],
        fontSize=7.5,
        leading=10,
        textColor=MUTED,
        alignment=TA_CENTER,
        spaceBefore=3,
        spaceAfter=9,
    )
    return styles


def arrow(drawing: Drawing, x1: float, y1: float, x2: float, y2: float) -> None:
    drawing.add(Line(x1, y1, x2, y2, strokeColor=CYAN, strokeWidth=1.4))
    if abs(x2 - x1) >= abs(y2 - y1):
        direction = 1 if x2 > x1 else -1
        drawing.add(Line(x2, y2, x2 - 6 * direction, y2 + 3, strokeColor=CYAN, strokeWidth=1.4))
        drawing.add(Line(x2, y2, x2 - 6 * direction, y2 - 3, strokeColor=CYAN, strokeWidth=1.4))
    else:
        direction = 1 if y2 > y1 else -1
        drawing.add(Line(x2, y2, x2 - 3, y2 - 6 * direction, strokeColor=CYAN, strokeWidth=1.4))
        drawing.add(Line(x2, y2, x2 + 3, y2 - 6 * direction, strokeColor=CYAN, strokeWidth=1.4))


def box(drawing: Drawing, x: float, y: float, w: float, h: float, title: str, subtitle: str = "") -> None:
    drawing.add(Rect(x, y, w, h, rx=6, ry=6, fillColor=LIGHT_BLUE, strokeColor=CYAN, strokeWidth=1.2))
    drawing.add(String(x + w / 2, y + h / 2 + 5, title, fontName="DejaVu-Bold", fontSize=8, fillColor=BLUE, textAnchor="middle"))
    if subtitle:
        drawing.add(String(x + w / 2, y + h / 2 - 8, subtitle, fontName="DejaVu", fontSize=6.3, fillColor=MUTED, textAnchor="middle"))


def architecture_diagram() -> Drawing:
    d = Drawing(480, 330)
    box(d, 165, 285, 150, 34, "Clientes HTTP", "Postman, Swagger e aplicações")
    box(d, 165, 230, 150, 34, "Spring Security", "Filtro JWT stateless")
    box(d, 20, 165, 130, 42, "API REST", "Controllers, DTOs e validação")
    box(d, 175, 165, 130, 42, "Aplicação", "Casos de uso e portas")
    box(d, 330, 165, 130, 42, "Domínio", "Usuario, Endereco e regras")
    box(d, 20, 95, 130, 42, "Persistência JPA", "Repositório e mapeadores")
    box(d, 175, 95, 130, 42, "BCrypt", "Codificação de senhas")
    box(d, 330, 95, 130, 42, "JWT", "Emissão e validação HS256")
    box(d, 20, 25, 130, 42, "PostgreSQL 17", "Tabela usuarios")
    box(d, 175, 25, 130, 42, "Flyway", "Migração versionada V1")
    arrow(d, 240, 285, 240, 264)
    arrow(d, 240, 230, 90, 207)
    arrow(d, 150, 186, 175, 186)
    arrow(d, 305, 186, 330, 186)
    arrow(d, 205, 165, 85, 137)
    arrow(d, 240, 165, 240, 137)
    arrow(d, 275, 165, 395, 137)
    arrow(d, 85, 95, 85, 67)
    arrow(d, 205, 67, 145, 46)
    return d


def domain_diagram() -> Drawing:
    d = Drawing(480, 330)
    d.add(Rect(15, 45, 255, 270, rx=6, ry=6, fillColor=colors.white, strokeColor=CYAN, strokeWidth=1.3))
    d.add(Rect(15, 282, 255, 33, rx=6, ry=6, fillColor=BLUE, strokeColor=BLUE))
    d.add(String(142, 293, "Usuario", fontName="DejaVu-Bold", fontSize=11, fillColor=colors.white, textAnchor="middle"))
    usuario_fields = [
        "Long id", "String nome", "String email (único)", "String login (único)",
        "String senhaHash", "TipoUsuario tipoUsuario", "Endereco endereco",
        "Instant dataUltimaAlteracao", "Long versao", "", "atualizarDados()", "alterarSenha()",
    ]
    y = 264
    for field in usuario_fields:
        if field:
            d.add(String(30, y, field, fontName="DejaVuMono", fontSize=7.5, fillColor=DARK))
        else:
            d.add(Line(25, y + 4, 260, y + 4, strokeColor=colors.HexColor("#D4DCE1")))
        y -= 17

    box(d, 310, 180, 155, 120, "Endereco", "")
    endereco = ["rua", "numero", "complemento", "bairro", "cidade", "estado", "cep"]
    y = 260
    for field in endereco:
        d.add(String(330, y, f"String {field}", fontName="DejaVuMono", fontSize=7.2, fillColor=DARK))
        y -= 13

    box(d, 310, 60, 155, 85, "TipoUsuario", "enumeração")
    d.add(String(335, 100, "CLIENTE", fontName="DejaVuMono", fontSize=7.4, fillColor=DARK))
    d.add(String(335, 82, "DONO_RESTAURANTE", fontName="DejaVuMono", fontSize=7.4, fillColor=DARK))
    arrow(d, 270, 235, 310, 235)
    arrow(d, 270, 110, 310, 110)
    return d


def table_widths(rows: list[list[str]], available: float) -> list[float]:
    headers = [clean_text(cell).lower() for cell in rows[0]]
    if headers[:2] == ["método", "endpoint"] and len(headers) == 5:
        return [45, 142, 52, 72, available - 311]
    if headers and headers[0] == "coluna" and len(headers) == 4:
        return [95, 105, 42, available - 242]
    if len(headers) == 3:
        return [available * 0.55, available * 0.225, available * 0.225]
    if len(headers) == 2:
        return [available * 0.40, available * 0.60]
    weights = []
    for col in range(len(headers)):
        longest = max(len(re.sub(r"[`*]", "", row[col])) if col < len(row) else 0 for row in rows)
        weights.append(max(8, min(longest, 35)))
    total = sum(weights)
    return [available * weight / total for weight in weights]


def make_table(raw_rows: list[list[str]], styles, available: float) -> Table:
    data = []
    for row_index, row in enumerate(raw_rows):
        style = styles["TableHeader"] if row_index == 0 else styles["Table"]
        data.append([Paragraph(inline_markup(cell), style) for cell in row])
    table = Table(data, colWidths=table_widths(raw_rows, available), repeatRows=1, hAlign="LEFT")
    table.setStyle(
        TableStyle(
            [
                ("BACKGROUND", (0, 0), (-1, 0), BLUE),
                ("GRID", (0, 0), (-1, -1), 0.35, colors.HexColor("#BCC8CF")),
                ("VALIGN", (0, 0), (-1, -1), "TOP"),
                ("LEFTPADDING", (0, 0), (-1, -1), 5),
                ("RIGHTPADDING", (0, 0), (-1, -1), 5),
                ("TOPPADDING", (0, 0), (-1, -1), 5),
                ("BOTTOMPADDING", (0, 0), (-1, -1), 5),
                ("ROWBACKGROUNDS", (0, 1), (-1, -1), [colors.white, LIGHT_GRAY]),
            ]
        )
    )
    return table


def split_table_row(line: str) -> list[str]:
    return [cell.strip() for cell in line.strip().strip("|").split("|")]


def is_table_separator(line: str) -> bool:
    cells = split_table_row(line)
    return bool(cells) and all(re.fullmatch(r":?-{3,}:?", cell) for cell in cells)


def wrap_code(code: str, width: int = 104) -> str:
    wrapped = []
    for line in clean_text(code).splitlines():
        if len(line) <= width:
            wrapped.append(line)
            continue
        indent = re.match(r"\s*", line).group(0)
        remaining = line
        while len(remaining) > width:
            cut = remaining.rfind(" ", 0, width)
            if cut <= len(indent):
                cut = width
            wrapped.append(remaining[:cut])
            remaining = indent + "  " + remaining[cut:].lstrip()
        wrapped.append(remaining)
    return "\n".join(wrapped)


def parse_markdown(lines: list[str], styles, available: float):
    story = []
    diagram_index = 0
    index = next(i for i, line in enumerate(lines) if line.startswith("## 1. "))

    while index < len(lines):
        line = lines[index].rstrip()
        if not line:
            index += 1
            continue

        if line.startswith("## "):
            if story:
                story.append(PageBreak())
            story.append(Paragraph(inline_markup(line[3:]), styles["H1"]))
            index += 1
            continue
        if line.startswith("### "):
            story.append(Paragraph(inline_markup(line[4:]), styles["H2"]))
            index += 1
            continue
        if line.startswith("#### "):
            story.append(Paragraph(inline_markup(line[5:]), styles["H3"]))
            index += 1
            continue

        if line.startswith("```"):
            language = line[3:].strip()
            block = []
            index += 1
            while index < len(lines) and not lines[index].startswith("```"):
                block.append(lines[index])
                index += 1
            index += 1
            if language == "mermaid":
                diagram_index += 1
                diagram = architecture_diagram() if diagram_index == 1 else domain_diagram()
                caption = "Figura 1 - Arquitetura da aplicação" if diagram_index == 1 else "Figura 2 - Modelo de domínio"
                story.append(KeepTogether([diagram, Paragraph(caption, styles["Caption"])]))
            else:
                story.append(Preformatted(clean_text(wrap_code("\n".join(block))), styles["Code"]))
            continue

        if line.startswith("|") and index + 1 < len(lines) and is_table_separator(lines[index + 1]):
            rows = [split_table_row(line)]
            index += 2
            while index < len(lines) and lines[index].strip().startswith("|"):
                rows.append(split_table_row(lines[index]))
                index += 1
            story.append(make_table(rows, styles, available))
            story.append(Spacer(1, 8))
            continue

        bullet_match = re.match(r"^\s*[-*]\s+(.+)$", line)
        ordered_match = re.match(r"^\s*(\d+)\.\s+(.+)$", line)
        if bullet_match:
            story.append(Paragraph("• " + inline_markup(bullet_match.group(1)), styles["Bullet"]))
            index += 1
            continue
        if ordered_match:
            story.append(Paragraph(f"{ordered_match.group(1)}. " + inline_markup(ordered_match.group(2)), styles["Bullet"]))
            index += 1
            continue

        paragraph = [line]
        index += 1
        while index < len(lines):
            candidate = lines[index].rstrip()
            if not candidate:
                break
            if candidate.startswith(("## ", "### ", "#### ", "```", "|")):
                break
            if re.match(r"^\s*[-*]\s+", candidate) or re.match(r"^\s*\d+\.\s+", candidate):
                break
            paragraph.append(candidate)
            index += 1
        story.append(Paragraph(inline_markup(" ".join(paragraph)), styles["Body"]))

    return story


def draw_cover_page(canv, doc):
    canv.saveState()
    width, height = A4
    canv.setFillColor(BLUE)
    canv.rect(0, height - 7.2 * cm, width, 7.2 * cm, fill=1, stroke=0)
    canv.setFillColor(TEAL)
    canv.rect(0, height - 7.35 * cm, width, 0.15 * cm, fill=1, stroke=0)
    canv.setFillColor(colors.white)
    canv.setFont("DejaVu-Bold", 12)
    canv.drawString(2.0 * cm, height - 2.0 * cm, "FIAP - PÓS-TECH")
    canv.setFont("DejaVu-Bold", 27)
    canv.drawString(2.0 * cm, height - 3.8 * cm, "TECH CHALLENGE")
    canv.setFont("DejaVu", 16)
    canv.drawString(2.0 * cm, height - 5.0 * cm, "Relatório Técnico - Fase 1")
    canv.setFillColor(DARK)
    canv.setFont("DejaVu-Bold", 15)
    canv.drawString(2.0 * cm, height - 10.0 * cm, "Gestão compartilhada de restaurantes")
    canv.setFont("DejaVu", 10)
    canv.setFillColor(MUTED)
    canv.drawString(2.0 * cm, height - 11.0 * cm, "Backend Java 21, Spring Boot, PostgreSQL e arquitetura hexagonal")
    canv.setFillColor(LIGHT_BLUE)
    canv.roundRect(2.0 * cm, height - 16.7 * cm, width - 4.0 * cm, 3.5 * cm, 8, fill=1, stroke=0)
    canv.setFillColor(BLUE)
    canv.setFont("DejaVu-Bold", 11)
    canv.drawString(2.6 * cm, height - 14.2 * cm, "Aluno")
    canv.setFont("DejaVu", 11)
    canv.drawString(2.6 * cm, height - 14.9 * cm, "Ivan Anderson da Cruz Goulart")
    canv.setFont("DejaVu-Bold", 11)
    canv.drawString(2.6 * cm, height - 15.8 * cm, "RM")
    canv.setFont("DejaVu", 11)
    canv.drawString(4.0 * cm, height - 15.8 * cm, "RM375076")
    canv.setFont("DejaVu-Bold", 9)
    canv.drawString(2.0 * cm, height - 18.0 * cm, "Repositório público")
    canv.setFont("DejaVu", 8.5)
    canv.drawString(
        2.0 * cm,
        height - 18.6 * cm,
        "github.com/Ivan-Goulart/fiap-tech-challenge-fase-1",
    )
    canv.setFillColor(MUTED)
    canv.setFont("DejaVu", 9)
    canv.drawString(2.0 * cm, 2.0 * cm, "São Paulo - 2026")
    canv.setFont("DejaVu", 7.5)
    canv.drawRightString(width - 1.7 * cm, 1.0 * cm, "Página 1")
    canv.restoreState()


def draw_later_page(canv, doc):
    canv.saveState()
    width, height = A4
    canv.setStrokeColor(colors.HexColor("#D7E0E5"))
    canv.setLineWidth(0.6)
    canv.line(1.7 * cm, height - 1.35 * cm, width - 1.7 * cm, height - 1.35 * cm)
    canv.setFont("DejaVu-Bold", 7.5)
    canv.setFillColor(BLUE)
    canv.drawString(1.7 * cm, height - 1.05 * cm, "TECH CHALLENGE - FASE 1")
    canv.setFont("DejaVu", 7.5)
    canv.setFillColor(MUTED)
    canv.drawRightString(width - 1.7 * cm, height - 1.05 * cm, "Ivan Anderson da Cruz Goulart - RM375076")
    canv.setStrokeColor(colors.HexColor("#D7E0E5"))
    canv.line(1.7 * cm, 1.35 * cm, width - 1.7 * cm, 1.35 * cm)
    canv.setFont("DejaVu", 7.5)
    canv.setFillColor(MUTED)
    canv.drawRightString(width - 1.7 * cm, 1.0 * cm, f"Página {canv.getPageNumber()}")
    canv.restoreState()


def make_contact_sheets(images: list[Path]) -> list[Path]:
    CONTACT_DIR.mkdir(parents=True, exist_ok=True)
    for old in CONTACT_DIR.glob("*.png"):
        old.unlink()
    output = []
    per_sheet = 6
    thumb_width = 320
    for sheet_index in range(0, len(images), per_sheet):
        batch = images[sheet_index : sheet_index + per_sheet]
        thumbs = []
        for image_path in batch:
            image = Image.open(image_path).convert("RGB")
            ratio = thumb_width / image.width
            thumb = image.resize((thumb_width, int(image.height * ratio)))
            thumbs.append((image_path, thumb))
        cell_height = max(thumb.height for _, thumb in thumbs) + 34
        sheet = Image.new("RGB", (thumb_width * 3 + 40, cell_height * 2 + 30), "#DCE5EA")
        draw = ImageDraw.Draw(sheet)
        for position, (image_path, thumb) in enumerate(thumbs):
            col = position % 3
            row = position // 3
            x = 10 + col * (thumb_width + 10)
            y = 10 + row * cell_height
            sheet.paste(thumb, (x, y + 20))
            draw.text((x + 5, y + 2), image_path.stem, fill="#20303C")
        contact_path = CONTACT_DIR / f"contato-{sheet_index // per_sheet + 1:02d}.png"
        sheet.save(contact_path)
        output.append(contact_path)
    return output


def validate_and_render() -> None:
    reader = PdfReader(OUTPUT)
    if len(reader.pages) < 10:
        raise RuntimeError(f"PDF gerado com poucas páginas: {len(reader.pages)}")
    if reader.metadata.title != "Tech Challenge - Relatório Técnico - Fase 1":
        raise RuntimeError("Metadado de título ausente ou incorreto.")

    with pdfplumber.open(OUTPUT) as pdf:
        extracted = "\n".join((page.extract_text() or "") for page in pdf.pages)
    required = [
        "Ivan Anderson da Cruz Goulart",
        "Arquitetura da aplicação",
        "POST /api/v1/usuarios",
        "Tabela usuarios",
        "Docker Compose",
        "24",
    ]
    missing = [value for value in required if value not in extracted]
    if missing:
        raise RuntimeError(f"Conteúdo obrigatório ausente no PDF: {missing}")

    if RENDER_DIR.exists():
        resolved = RENDER_DIR.resolve()
        if ROOT.resolve() not in resolved.parents:
            raise RuntimeError("Diretório temporário fora do workspace.")
        shutil.rmtree(RENDER_DIR)
    RENDER_DIR.mkdir(parents=True)
    subprocess.run(
        ["pdftoppm", "-png", "-r", "110", str(OUTPUT), str(RENDER_DIR / "pagina")],
        check=True,
    )
    images = sorted(RENDER_DIR.glob("pagina-*.png"))
    if len(images) != len(reader.pages):
        raise RuntimeError("Quantidade de páginas renderizadas não corresponde ao PDF.")
    contacts = make_contact_sheets(images)
    print(f"pdf={OUTPUT}")
    print(f"pages={len(reader.pages)}")
    print(f"rendered_pages={len(images)}")
    print(f"contact_sheets={len(contacts)}")


def main() -> None:
    register_fonts()
    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    styles = build_styles()
    doc = ReportDocTemplate(
        str(OUTPUT),
        pagesize=A4,
        rightMargin=1.7 * cm,
        leftMargin=1.7 * cm,
        topMargin=1.8 * cm,
        bottomMargin=1.7 * cm,
        title="Tech Challenge - Relatório Técnico - Fase 1",
        author="Ivan Anderson da Cruz Goulart - RM375076",
        subject="Backend para gestão compartilhada de restaurantes",
    )

    toc = TableOfContents()
    toc.levelStyles = [
        ParagraphStyle("TOC1", fontName="DejaVu-Bold", fontSize=10, leading=14, leftIndent=0, textColor=BLUE),
        ParagraphStyle("TOC2", fontName="DejaVu", fontSize=8.5, leading=12, leftIndent=14, textColor=DARK),
        ParagraphStyle("TOC3", fontName="DejaVu", fontSize=8, leading=11, leftIndent=28, textColor=MUTED),
    ]
    story = [
        Spacer(1, 23.0 * cm),
        PageBreak(),
        Paragraph("Sumário", styles["H1"]),
        toc,
        PageBreak(),
    ]
    source_lines = SOURCE.read_text(encoding="utf-8").splitlines()
    story.extend(parse_markdown(source_lines, styles, A4[0] - 3.4 * cm))
    doc.multiBuild(
        story,
        onFirstPage=draw_cover_page,
        onLaterPages=draw_later_page,
    )
    validate_and_render()


if __name__ == "__main__":
    main()
