---
name: markdown-docs
description: >
  Write and check Markdown structure, Mermaid diagrams (accessibility, math) and prose cleanup (MD, MERM, DESLOP rules).
  English. Use when writing or reviewing .md documentation, AGENTS.md or Mermaid diagrams.
paths:
  - "docs/**/*.md"
  - "**/AGENTS.md"
  - ".claude/**/*.md"
---

# Markdown Documentation (CardStackView)

Where this conflicts with generic Markdown advice, **this skill wins**. Code docs inside `.md` examples follow [`code-documentation`](../code-documentation/SKILL.md).
Passive rule: `.claude/rules/markdown-docs.md`. Slash: `/markdown-docs [format|mermaid|deslop|review]`.

Levels: **MUST** blocks the merge, **SHOULD** means justify the deviation, **MUST NOT** is forbidden.

## Workflow

1. Read the target file.
2. Check structure against MD-01–MD-20.
3. Mermaid: choose the type, check MERM syntax, validate before exporting.
4. Check prose against DESLOP-01–DESLOP-14.
5. Apply fixes, read the file again, report.

## References (read only the matching file)

| File | Read for |
|------|----------|
| `references/markdown-structure.md` | Structure, links, tables (MD-01–MD-20) |
| `references/mermaid-overview.md` | MERM-01–MERM-05, rendering, security |
| `references/mermaid-type-catalog.md` | Choosing a diagram type |
| `references/mermaid-diagrams-core.md` | Flowchart, sequence, class, state, ER, Gantt, pie |
| `references/mermaid-diagrams-extended.md` | Quadrant, XY, C4, Kanban and others |
| `references/mermaid-radar-gotchas.md` | `radar-beta`, XY pitfalls |
| `references/mermaid-source-of-truth.md` | Mermaid first instead of PNG |
| `references/mermaid-workflow.md` | Validate, export, theme, batch |
| `references/mermaid-accessibility.md` | `accTitle`, `accDescr`, ARIA |
| `references/mermaid-math.md` | KaTeX, `$$` |
| `references/prose-deslop.md` | DESLOP-01–DESLOP-14 |
| `references/sources-and-claims.md` | Sources and evidence (SRC-01–SRC-05) |
| `references/doc-templates.md` | ADR, how-to, status |
| `references/code-review-checklists.md` | Master checklist (shared by `/markdown-reviewer`, `/mermaid-auditor`) |

## Gotchas

| Gotcha | Rule |
|--------|------|
| Several or missing H1 | MD-01 |
| Reviewing code docs with `/markdown-reviewer` | Use the `code-documentation` skill |
| Spaces in node IDs | MERM-02 |
| Diagram without `accTitle` | MERM-04 (MUST) |
| `style`/`classDef` | Automatic theme, no manual colors |
| Filler phrases, meta transitions, marketing words | DESLOP-01, -10, -11 |
| Bare URLs | MD-09 |
| Export without validation | `mermaid-workflow.md` |
| `radar` instead of `radar-beta` | `mermaid-radar-gotchas.md` |

## Review mode

Output: Critical / Suggestion / Nice to have with `MD-xx` / `MERM-xx` / `DESLOP-xx`. Subagents: `/markdown-reviewer`, `/mermaid-auditor`.
