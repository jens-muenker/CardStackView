# Markdown Structure (MD-01–MD-20)

Applies to documentation in `.md` files. Code examples in Markdown follow the **`code-documentation` skill**.

## Rules

| ID | Level | Rule |
|----|-------|------|
| MD-01 | **MUST** | Exactly one `#` H1 at the top |
| MD-02 | **MUST** | Prose and headings in **English** |
| MD-03 | **MUST** | Headings descend one level at a time |
| MD-04 | **MUST** | Blank line before and after every heading, code block, list and blockquote |
| MD-05 | **MUST** | File ends with exactly one newline |
| MD-06 | **MUST** | Fenced code blocks with triple backticks |
| MD-07 | **MUST** | Language identifier on every fenced block |
| MD-08 | **MUST** | Links with non-empty text: `[Text](url)` |
| MD-09 | **MUST NOT** | Bare URLs outside code blocks |
| MD-10 | **MUST** | Images with alt text: `![Description](path)` |
| MD-11 | **SHOULD** | One consistent list marker (`-`) |
| MD-12 | **SHOULD** | Consistent indentation in nested lists |
| MD-13 | **SHOULD** | Prose lines under 120 characters where practical |
| MD-14 | **MUST** | ATX headings, no underline style |
| MD-15 | **MUST** | Bold with `**text**`, italics with `*text*` |
| MD-16 | **MUST NOT** | Trailing whitespace |
| MD-17 | **MUST** | Tables with header row and `---` separator per column |
| MD-18 | **MUST** | Horizontal rules only as `---` on its own line with blank lines around |
| MD-19 | **SHOULD** | Reference link definitions match their use |
| MD-20 | **SHOULD** | Lists either tight or loose, not mixed |

## Structure

```markdown
# Document title

Short introduction in one paragraph.

## First section

Text with blank lines around it.

### Subsection

- Item one
- Item two
```

## Code blocks

````markdown
```kotlin
fun example(): Unit = Unit
```
````

Inline code: `` `ViewModel` `` for short references.

## Links and images

```markdown
See [Mermaid overview](./mermaid-overview.md).
API base: <https://api.example.com>
![Architecture overview](./images/architecture.png)
```

## Tables

```markdown
| Column A | Column B |
|----------|----------|
| Value 1  | Value 2  |
```

## Typography

- Straight or typographic quotes, used consistently
- Gender-neutral wording
- Keep technical terms (API, ViewModel, REST) unchanged

## Scope

| Context | Skill |
|---------|-------|
| Markdown prose and structure | `markdown-docs` (this document) |
| KDoc in code blocks | `code-documentation` |
| Mermaid diagrams | `mermaid-overview.md`, `mermaid-diagrams-*.md` |
