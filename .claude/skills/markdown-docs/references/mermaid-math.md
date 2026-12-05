# Mermaid Math (KaTeX)

Math expressions in Mermaid diagrams through KaTeX ([math config](https://mermaid.js.org/config/math.html), v10.9.0 and later).

## Rules

| ID | Level | Rule |
|----|-------|------|
| MERM-10 | **MUST** | Wrap math in `$$` delimiters |
| MERM-11 | **SHOULD** | Math only in **flowchart** and **sequence** diagrams; other types do not support it |
| MERM-12 | **SHOULD** | Prefer simple notation; put complex formulas into prose |

## Syntax

Expressions in node labels or messages:

```text
$$E = mc^2$$
$$\frac{n!}{k!(n-k)!}$$
```

## Flowchart with math

```mermaid
accTitle: Cost formula
accDescr: Total cost with a volume discount

flowchart LR
    A["Quantity $$n$$"] --> B["Price $$p$$"]
    B --> C["Sum $$n \cdot p \cdot 0.9$$"]
```

## Sequence with math

```mermaid
accTitle: Calculation request
accDescr: API returns a computed value as formula

sequenceDiagram
    participant Client
    participant API
    Client->>API: calculate($$x$$, $$y$$)
    API-->>Client: $$z = x^2 + y^2$$
```

## Rendering modes

Default: **MathML**. For older browsers or consistent rendering:

| Config | Behaviour |
|--------|-----------|
| `legacyMathML: true` | CSS fallback; include the KaTeX stylesheet yourself |
| `forceLegacyMathML: true` | Always the KaTeX stylesheet, recommended for uniform output |

Example (HTML deployment, not GitHub Markdown):

```html
<script type="module">
  import mermaid from 'https://cdn.jsdelivr.net/npm/mermaid@11/dist/mermaid.esm.min.mjs';
  mermaid.initialize({ forceLegacyMathML: true });
</script>
```

## GitHub Markdown

Math support depends on GitHub's Mermaid version. Check in the [live editor](https://mermaid.live/) before merging.

## Best practices

- Short formulas in labels; long derivations as Markdown text outside the diagram
- Name variables: `$$rate$$` instead of single letters without context
- Set `accTitle` and `accDescr` on math diagrams too (see `mermaid-accessibility.md`)
