# Documentation Principles (DOC-01–DOC-09)

Rules for code documentation in Kotlin. Syntax: `kdoc-comments.md`.

## Rules

| ID | Level | Rule |
|----|-------|------|
| DOC-01 | **MUST** | Every symbol (public **and** private, tests included) has a doc block |
| DOC-02 | **MUST** | Doc text and inline comments are written in **English** |
| DOC-03 | **MUST** | Focus on the **why**: context, constraints, side effects |
| DOC-04 | **MUST** | KDoc tags complete (`@param`, `@return`, `@throws`, `@property`), see `kdoc-comments.md` |
| DOC-08 | **MUST NOT** | Commented-out code instead of deletion |
| DOC-09 | **Exception** | Generated code needs no manual documentation |

## WHY instead of WHAT (DOC-03)

Good: explains a constraint or the reason.

Bad: repeats the symbol name or the obvious flow without added value.

## TODO and FIXME

Add a ticket or issue reference where possible.

## Inline comments

- Explain magic numbers
- Give the reason and removal condition for workarounds
- Briefly frame complex expressions

## Tests

Test classes, test methods and private helpers **MUST** be documented too (DOC-01). Arrange-Act-Assert sections **SHOULD** be marked with comments.

## Review checklist

| Check | Rule |
|-------|------|
| Doc block on all changed symbols, private ones and tests included | DOC-01 |
| English, why instead of what | DOC-02, DOC-03 |
| Tags complete | DOC-04 |
| No commented-out code | DOC-08 |
| Generated code (`**/build/generated/`) is exempt | DOC-09 |
