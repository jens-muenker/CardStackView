# Sources and Claims in Docs

Applies to Markdown and design docs and to review prose. Code docs follow DOC-01–09 (`code-documentation` skill).

## Rules

| ID | Level | Rule |
|----|-------|------|
| SRC-01 | **SHOULD** | Support external claims (numbers, "X says Y", spec links) with a source |
| SRC-02 | **SHOULD** | Cite with Markdown footnotes `[^1]` or inline links with descriptive text, no bare URLs (MD-09) |
| SRC-03 | **MUST** | No invented papers, URLs or version numbers |
| SRC-04 | **SHOULD** | Prefer primary sources (spec, RFC, official docs) over blog summaries |
| SRC-05 | **MUST NOT** | Unsupported absolutes ("always", "never", "industry standard") without context |

## Footnote pattern

```markdown
The API uses Problem Details[^1].

[^1]: [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)
```

Or inline: `[RFC 9457](https://www.rfc-editor.org/rfc/rfc9457)`.

## Scope

| Topic | Where |
|-------|-------|
| KDoc | `code-documentation` skill |
| Prose style | `prose-deslop.md` |
