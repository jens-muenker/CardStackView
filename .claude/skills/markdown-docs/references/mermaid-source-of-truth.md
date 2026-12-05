# Mermaid-first Source of Truth

Upstream: [K-Dense markdown-mermaid-writing](https://github.com/K-Dense-AI/scientific-agent-skills/tree/main/skills/markdown-mermaid-writing) (Apache-2.0 content via Superior Byte Works; skill under MIT repo). CardStackView rules win on conflict.

## Philosophy

Commit structural and relational diagrams first as **Mermaid in Markdown**, not as PNG, Matplotlib or generated images.

| Criterion | Mermaid in `.md` | Image |
|-----------|------------------|-------|
| Readable git diff | yes | no |
| Editable without regenerating | yes | no |
| GitHub and IDE preview | yes | only if hosted |
| Tokens compared with prose | often fewer | more, or vision needed |

## Three-phase workflow

1. **Phase 1 (MUST):** the Mermaid fence in `.md` is the source of truth (`accTitle` / `accDescr` where supported)
2. **Phase 2 (optional):** data charts with real values in Python or matplotlib
3. **Phase 3 (optional):** polished raster images, only if Mermaid cannot carry the message

The Mermaid source stays in the repository even after phase 2 or 3.

## Relation to the MERM rules

| Topic | Applies |
|-------|---------|
| No `style` / `classDef` in project docs | CardStackView MERM rules, **not** upstream colors |
| No emoji on every H2 | Project style |
| Export and validation | `mermaid-workflow.md` |
| Type choice | `mermaid-type-catalog.md` |
