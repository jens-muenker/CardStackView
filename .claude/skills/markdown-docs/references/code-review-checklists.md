# Markdown and Mermaid Review Checklist

Master checklist for `/markdown-reviewer` and `/mermaid-auditor`. Output format:

```text
## Critical (must fix)
- MD-xx / MERM-xx / DESLOP-xx: issue → fix

## Suggestion (should fix)
- …

## Nice to have
- …
```

## Markdown structure (MD)

- [ ] MD-01: Exactly one H1
- [ ] MD-02: English
- [ ] MD-03: No heading jumps
- [ ] MD-04: Blank lines around blocks
- [ ] MD-05: Trailing newline
- [ ] MD-06–MD-07: Fenced blocks with language
- [ ] MD-08–MD-09: Links formatted correctly
- [ ] MD-10: Images with alt text
- [ ] MD-14–MD-18: ATX, bold and italics, tables, rules

## Mermaid (MERM)

- [ ] MERM-01: ` ```mermaid ` fence
- [ ] MERM-02: Node IDs without spaces
- [ ] MERM-03: Special characters in labels quoted
- [ ] MERM-04: `accTitle` present
- [ ] MERM-05: `accDescr` for complex diagrams
- [ ] No `style` or `classDef` in project docs
- [ ] Diagram type fits the content (see `mermaid-type-catalog.md`)
- [ ] Math only with `$$` in flowchart and sequence diagrams (see `mermaid-math.md`)

## Prose cleanup (DESLOP)

- [ ] DESLOP-01–DESLOP-14 per `prose-deslop.md`

## Cross checks

- [ ] Code examples in `.md` with a sensible language tag
- [ ] Internal links relative and resolvable

## Mermaid auditor (per diagram)

| Status | Meaning |
|--------|---------|
| **Valid** | Syntax and MERM rules fulfilled |
| **Warning** | MERM-05 missing, suboptimal diagram choice |
| **Error** | Syntax error, missing `accTitle`, invalid IDs |

Report format:

```text
## Diagram 1 (line 42, flowchart)
Status: Valid | Warning | Error
- MERM-xx: …
```
