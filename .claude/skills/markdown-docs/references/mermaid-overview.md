# Mermaid Overview (MERM-01–MERM-05)

[Mermaid](https://mermaid.js.org/intro/) builds diagrams from text definitions in Markdown. GitHub renders ` ```mermaid ` blocks natively ([GitHub blog](https://github.blog/developer-skills/github/include-diagrams-markdown-files-mermaid/)).

## Rules

| ID | Level | Rule |
|----|-------|------|
| MERM-01 | **MUST** | Mermaid only in fenced blocks with language `mermaid` |
| MERM-02 | **MUST** | Node IDs without spaces (camelCase or PascalCase) |
| MERM-03 | **MUST** | Labels with `()`, `[]`, `:` in quotes: `A["Step (1)"]` |
| MERM-04 | **MUST** | Every diagram has `accTitle:` |
| MERM-05 | **SHOULD** | `accDescr` for more than 3 nodes or complex diagrams |

## Embedding in Markdown

````markdown
```mermaid
flowchart LR
    A[Start] --> B[End]
```
````

## Rendering

- **GitHub:** iframe-based rendering, sandboxed against XSS
- **IDE:** Markdown preview with Mermaid support
- **Without JS:** the raw text stays visible

## Security

User-supplied Mermaid on public sites can be risky. In project docs commit only trusted content, no external diagram sources without review.

## Syntax basics

1. **No spaces in node IDs:** `userService`, not `user service`
2. **Reserved keywords:** escape or quote `end`, `subgraph` and similar in labels
3. **No manual colors** in project docs: no `style`, no `classDef`
4. **No HTML entities** for escaping; use quotes
5. **Direction:** `flowchart TD` or `flowchart LR`, chosen to fit the layout

## Choosing a diagram

Full catalog: `mermaid-type-catalog.md`. In short:

| Purpose | Recommended type |
|---------|------------------|
| Architecture, flows | `flowchart` |
| Component interaction | `sequenceDiagram` |
| Domain model | `classDiagram` |
| State machine | `stateDiagram-v2` |
| Database schema | `erDiagram` |
| Scheduling | `gantt` / `timeline` |
| Shares | `pie` |
| Service layout | `architecture-beta` |
| Git branching | `gitGraph` |
| Requirements | `requirementDiagram` |
| User flow | `journey` |

Details: `mermaid-diagrams-core.md`, `mermaid-diagrams-extended.md`. Export and validation: `mermaid-workflow.md`.

## Math and accessibility

- Math: `mermaid-math.md` (`$$` delimiters)
- Accessibility: `mermaid-accessibility.md`

## References

- [Mermaid intro](https://mermaid.js.org/intro/)
- [Syntax](https://mermaid.js.org/intro/#diagram-types)
- [Accessibility](https://mermaid.js.org/config/accessibility.html)
- [Math](https://mermaid.js.org/config/math.html)
