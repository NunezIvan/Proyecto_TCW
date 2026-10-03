import { readFileSync, writeFileSync } from "node:fs";
import { dirname, resolve } from "node:path";
import { marked } from "marked";
import { parse as parseYaml } from "yaml";
import {
  AlignmentType, BorderStyle, Document, Footer, HeadingLevel, ImageRun,
  PageBreak, PageNumber, Packer, Paragraph, Table, TableCell, TableRow,
  TextRun, WidthType, TableOfContents
} from "docx";

const ROOT = process.cwd();
const FONT = "Times New Roman";
const informePath = resolve(ROOT, "docs/fase-1/informe.md");
const md = readFileSync(informePath, "utf8");
const config = parseYaml(readFileSync(resolve(ROOT, "openspec/config.yaml"), "utf8"));
const teammates = (config.teammates || []).map((t) => String(t.name).trim());

function imageRun(href, alt) {
  const abs = resolve(dirname(informePath), href);
  const data = readFileSync(abs);
  const isMobile = /mobile/.test(href);
  return new ImageRun({
    type: "png",
    data,
    transformation: { width: isMobile ? 240 : 600, height: isMobile ? 480 : 375 },
    altText: { title: alt || "wireframe", description: alt || "", name: alt || "" }
  });
}

function runsFromInline(tokens, opts = {}) {
  const out = [];
  for (const t of tokens || []) {
    if (t.type === "strong") out.push(...runsFromInline(t.tokens, { ...opts, bold: true }));
    else if (t.type === "em") out.push(...runsFromInline(t.tokens, { ...opts, italics: true }));
    else if (t.type === "del") out.push(...runsFromInline(t.tokens, { ...opts, strike: true }));
    else if (t.type === "link") out.push(...runsFromInline(t.tokens, opts));
    else if (t.type === "image") out.push(imageRun(t.href, t.text));
    else if (t.type === "br") out.push(new TextRun({ break: 1 }));
    else if (t.tokens) out.push(...runsFromInline(t.tokens, opts));
    else if (t.text) out.push(new TextRun({ text: t.text, font: FONT, ...opts }));
  }
  return out;
}

const cell = (token) => new TableCell({
  children: [new Paragraph({ children: runsFromInline(token.tokens), spacing: { after: 0 } })]
});
function tableFromToken(t) {
  const rows = [new TableRow({ tableHeader: true, children: t.header.map(cell) })];
  for (const r of t.rows) rows.push(new TableRow({ children: r.map(cell) }));
  return new Table({ rows, width: { size: 100, type: WidthType.PERCENTAGE } });
}

const cover = [
  new Paragraph({ spacing: { before: 2600 }, alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Sistema Web Inteligente para la Gestión Integral de Servicios Universitarios", bold: true, size: 34 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 240 }, children: [new TextRun({ text: "ENTREGABLE FASE I", bold: true, size: 30 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 360 }, children: [new TextRun({ text: "GRUPO 4", bold: true, size: 26 })] }),
  ...teammates.map((n) => new Paragraph({ alignment: AlignmentType.CENTER, spacing: { after: 40 }, children: [new TextRun({ text: n, size: 24 })] })),
  new Paragraph({ alignment: AlignmentType.CENTER, spacing: { before: 360 }, children: [new TextRun({ text: "Taller de Construcción de Software (TCW) — Ciclo 6", size: 22 })] }),
  new Paragraph({ alignment: AlignmentType.CENTER, children: [new TextRun({ text: "Octubre 2026", size: 22 })] }),
  new Paragraph({ children: [new PageBreak()] }),
  new Paragraph({ heading: HeadingLevel.HEADING_1, children: [new TextRun("Índice")] }),
  new TableOfContents("Índice", { hyperlink: true, headingStyleRange: "1-3" }),
  new Paragraph({ children: [new PageBreak()] })
];

const tokens = marked.lexer(md);
let frontMatterDone = false;
const children = [...cover];
for (const t of tokens) {
  if (!frontMatterDone) {
    if (t.type === "hr") frontMatterDone = true;
    continue;
  }
  if (t.type === "heading") {
    const levels = [HeadingLevel.HEADING_1, HeadingLevel.HEADING_2, HeadingLevel.HEADING_3];
    children.push(new Paragraph({ heading: levels[Math.min(t.depth, 3) - 1], children: runsFromInline(t.tokens) }));
  } else if (t.type === "paragraph") {
    children.push(new Paragraph({ children: runsFromInline(t.tokens), spacing: { after: 120 } }));
  } else if (t.type === "list") {
    for (const item of t.items) {
      children.push(new Paragraph({ children: runsFromInline(item.tokens), bullet: { level: 0 }, spacing: { after: 40 } }));
    }
  } else if (t.type === "table") {
    children.push(tableFromToken(t));
    children.push(new Paragraph({ children: [], spacing: { after: 120 } }));
  } else if (t.type === "code") {
    for (const line of String(t.text).split("\n")) {
      children.push(new Paragraph({ children: [new TextRun({ text: line || " ", font: FONT, size: 20 })], spacing: { after: 0 } }));
    }
    children.push(new Paragraph({ children: [], spacing: { after: 120 } }));
  } else if (t.type === "blockquote") {
    children.push(new Paragraph({ children: runsFromInline(t.tokens), indent: { left: 360 }, spacing: { after: 120 } }));
  } else if (t.type === "hr") {
    children.push(new Paragraph({ border: { bottom: { style: BorderStyle.SINGLE, size: 6, color: "94A3B8" } }, children: [] }));
  }
}

const doc = new Document({
  styles: {
    default: { document: { run: { font: FONT, size: 22 } } },
    paragraphStyles: [
      { id: "Heading1", name: "Heading 1", basedOn: "Normal", next: "Normal", quickFormat: true, run: { font: FONT, size: 32, bold: true, color: "1E3A8A" }, paragraph: { spacing: { before: 240, after: 120 }, outlineLevel: 0 } },
      { id: "Heading2", name: "Heading 2", basedOn: "Normal", next: "Normal", quickFormat: true, run: { font: FONT, size: 28, bold: true, color: "1E3A8A" }, paragraph: { spacing: { before: 200, after: 100 }, outlineLevel: 1 } },
      { id: "Heading3", name: "Heading 3", basedOn: "Normal", next: "Normal", quickFormat: true, run: { font: FONT, size: 24, bold: true, color: "334155" }, paragraph: { spacing: { before: 160, after: 80 }, outlineLevel: 2 } }
    ]
  },
  sections: [{
    properties: { page: { margin: { top: 1134, bottom: 1134, left: 1418, right: 1418 } } },
    footers: {
      default: new Footer({
        children: [new Paragraph({
          alignment: AlignmentType.CENTER,
          children: [
            new TextRun({ text: "ENTREGABLE_FASE1_GRUPO4 — Grupo 4 · Página ", size: 18, font: FONT }),
            new TextRun({ children: [PageNumber.CURRENT], size: 18, font: FONT })
          ]
        })]
      })
    },
    children
  }]
});

const buffer = await Packer.toBuffer(doc);
const out = resolve(ROOT, "ENTREGABLE_FASE1_GRUPO4.docx");
writeFileSync(out, buffer);
console.log(`Generado ${out} (${buffer.length} bytes)`);
