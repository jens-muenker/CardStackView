# Prose Cleanup (DESLOP-01–DESLOP-14)

Removes generated-sounding and redundant text from **Markdown prose**. Does **not** apply to code docs; use the `code-documentation` skill for those.

Sources: deslop templates, [stop-slop](https://github.com/hardikpandya/stop-slop), [Vercel writing guidelines](https://github.com/vercel-labs/writing-guidelines).

## Rules

| ID | Level | Rule |
|----|-------|------|
| DESLOP-01 | **MUST** | No filler phrases ("It is important to note…", "In summary…", "In this section…") |
| DESLOP-02 | **MUST** | Do not explain the same fact twice |
| DESLOP-03 | **MUST** | Do not explain the obvious; only non-trivial logic and constraints |
| DESLOP-04 | **MUST NOT** | Empty headings without content |
| DESLOP-05 | **MUST NOT** | Lists with a single item (deliberate checklists excepted) |
| DESLOP-06 | **SHOULD** | Reduce excessive bold and italics; bold only for UI and critical facts |
| DESLOP-07 | **MUST** | Keep content and facts unchanged; only style and redundancy |
| DESLOP-08 | **MUST** | Minimal diff; no broad rewrites without cause |
| DESLOP-09 | **MUST** | Active and concrete: the subject acts |
| DESLOP-10 | **MUST** | No formulaic contrasts ("not X but Y"), no meta transitions ("Now that we…") |
| DESLOP-11 | **SHOULD** | No marketing words (easy, simple, quick, very, just, really); replace weasel words with facts |
| DESLOP-12 | **SHOULD** | Vary rhythm; avoid three equally long sentences in a row and heavy em dash use |
| DESLOP-13 | **SHOULD** | Open a section with a one-sentence summary; headings describe content |
| DESLOP-14 | **SHOULD** | Roughly check a deslop score (directness, rhythm, trust, authenticity, density); rework below about 35/50 |

## Patterns to remove

### Filler phrases

| Bad | Better |
|-----|--------|
| It is important to note that the API uses HTTPS. | The API uses HTTPS. |
| In summary, MVVM separates the layers. | MVVM separates view, ViewModel and domain. |
| In this section we will describe the architecture. | *(the heading is enough)* |
| It should be mentioned that … | *(say it directly)* |

### Redundancy

```markdown
<!-- Bad: said twice -->
## Authentication
Login uses JWT.

### Login
Users sign in with JWT.

<!-- Better: once, precise -->
## Authentication
Users sign in with JWT. Refresh tokens rotate every 24 hours.
```

### Over-explanation

```markdown
<!-- Bad -->
Git is a version control system that lets developers store code.

<!-- Better: project specifics only -->
Branches follow `feature/`, `bugfix/` and `release/`, see CONTRIBUTING.
```

## Guardrails

- Leave behaviour and technical statements **unchanged**
- Invent no new facts
- Do not restructure sections unasked
- Summarize a cleanup pass in one to three sentences

## Quick checks

- Rewrite adverbs, passive voice and inanimate subjects with human verbs
- Delete throat clearing ("Here is…", "What this means…")
- Turn vague declaratives ("The reasons are structural") into concrete statements

## Docs voice

- Address the reader directly where it helps; use the imperative in how-tos
- Keep sentences under about 20 words
- No rhetorical questions; no "easy", "simple" or "quick" for reader actions
- Introduce lists with a colon; tag code blocks with a language

## Scope

| Context | Rules |
|---------|-------|
| Markdown prose | DESLOP-01–DESLOP-14 |
| Code comments (KDoc) | `code-documentation` skill |
| Mermaid labels | Short and factual |
