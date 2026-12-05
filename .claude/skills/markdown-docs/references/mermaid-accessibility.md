# Mermaid Accessibility

Accessibility in Mermaid diagrams ([accessibility options](https://mermaid.js.org/config/accessibility.html)). Makes visual information available to screen readers and search engines.

## Rules

| ID | Level | Rule |
|----|-------|------|
| MERM-04 | **MUST** | `accTitle:` in every diagram |
| MERM-05 | **SHOULD** | `accDescr` for more than 3 nodes or complex diagrams |
| MERM-13 | **SHOULD** | `accTitle` describes the purpose, not only the type |
| MERM-14 | **SHOULD** | `accDescr` explains the flow to readers without the picture |
| MERM-15 | **MUST** | No essential information only in the diagram; accompanying text **SHOULD** exist |

## Generated automatically

Mermaid sets `aria-roledescription` on the SVG. That does **not** replace manual titles and descriptions.

## accTitle (single line)

```mermaid
accTitle: Swipe flow
accDescr: From drag start to completion

flowchart TD
    A[Start] --> B[End]
```

Syntax: `accTitle: text to end of line` (colon, no block).

## accDescr single line

```text
accDescr: Short description in one line.
```

## accDescr multiline

```mermaid
accTitle: Big decisions
accDescr {
Multiline description for complex diagrams.
Explains context that the SVG conveys visually.
}

flowchart TD
    A[Decision] --> B[Implementation]
```

Multiline: `accDescr {` without a colon, content inside braces.

## Examples by diagram type

### Class diagram

```mermaid
accTitle: Library classes
accDescr: State and config with their relation

classDiagram
    class CardStackState
    class CardStackConfig
    CardStackState --> CardStackConfig
```

### Entity relationship diagram

```mermaid
accTitle: Example schema
accDescr: USER and ITEM with a foreign key

erDiagram
    USER ||--o{ ITEM : owns
```

### Gantt

```mermaid
accTitle: Release schedule Q2
accDescr: Milestones of the quarter

gantt
    title Q2
    section Library
    Task A :2026-04-01, 30d
```

### GitGraph

```mermaid
accTitle: Feature branch workflow
accDescr: Branch, commit, merge back

gitGraph
    commit
    branch feature
    commit
    checkout main
    merge feature
```

### Pie chart

```mermaid
accTitle: Category distribution
accDescr: Shares of two categories

pie title Categories
    "A" : 50
    "B" : 50
```

### Requirement diagram

```mermaid
accTitle: Security requirement
accDescr: Requirement with risk and verification

requirementDiagram
    requirement req1 {
        id: 1
        text: HTTPS only
        risk: high
        verifymethod: test
    }
```

### Sequence diagram

```mermaid
accTitle: Login flow
accDescr: Client and API exchanging a token

sequenceDiagram
    Client->>API: authorize
    API-->>Client: token
```

### State diagram

```mermaid
accTitle: Order status
accDescr: Transitions from new to shipped

stateDiagram-v2
    [*] --> New
    New --> Shipped
    Shipped --> [*]
```

### User journey

```mermaid
accTitle: Onboarding journey
accDescr: Steps from install to first swipe

journey
    title Onboarding
    section App
      Install: 5: User
      Swipe: 4: User
```

## HTML output (reference)

Mermaid generates in the SVG:

```html
<svg aria-labelledby="chart-title-..." aria-describedby="chart-desc-..." aria-roledescription="flowchart-v2">
  <title id="chart-title-...">accTitle value</title>
  <desc id="chart-desc-...">accDescr value</desc>
</svg>
```

## Checklist

- [ ] `accTitle` set and meaningful
- [ ] `accDescr` where complex
- [ ] Surrounding Markdown text explains the diagram
- [ ] Short labels; details in `accDescr` or prose
