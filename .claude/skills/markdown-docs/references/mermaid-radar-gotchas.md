# Radar / XY Gotchas (K-Dense)

Upstream value from [markdown-mermaid-writing](https://github.com/K-Dense-AI/scientific-agent-skills/tree/main/skills/markdown-mermaid-writing). Attribution: Superior Byte Works / K-Dense.

## Radar: `radar-beta` (not `radar`)

**Wrong:**

```mermaid
radar
title Example
x-axis ["A", "B", "C"]
"Series" : [1, 2, 3]
```

**Right:**

```mermaid
radar-beta
title Example
axis a["A"], b["B"], c["C"]
curve series["Series"]{1, 2, 3}
max 3
```

- Keyword: `radar-beta`
- Axes: `axis id["Label"]`, not `x-axis`
- Data: `curve id["Label"]{…}`, not `"Series" : […]`
- `accTitle`/`accDescr` are often **not** supported: put a short italic paragraph above the fence

## XY Chart vs Radar

| Diagram | Keyword | Axes | Data |
|----------|---------|--------|-------|
| XY (Bars/Lines) | `xychart-beta` | `x-axis […]` | `bar […]` / `line […]` |
| Radar | `radar-beta` | `axis …` | `curve …{…}` |

## Type choice reminder

Not always a flowchart: timeline or Gantt for chronology, sequence for calls, ER for schemas, see `mermaid-type-catalog.md`.
