# Code Review Checklist

Master checklist for CardStackView PR reviews. Detailed checklists:

- **Compose:** [CMP-15](ui-jetpack-compose.md#cmp-15-compose-code-review-checklist) and [CMP-18.5](ui-jetpack-compose.md#cmp-185-expressive-design-checklist) in `ui-jetpack-compose.md`
- **MD3 design:** [material-3 SKILL.md](../../material-3/SKILL.md)
- **Documentation:** [DOC-01–DOC-09](../../code-documentation/references/principles.md) in `code-documentation`

## General

- [ ] Code follows the naming conventions (`var`/`val` camelCase; `const val` only `UPPER_SNAKE_CASE`)
- [ ] No dependency on ad-hoc scripts; maintenance happens through the IDE and Gradle plugins
- [ ] The `package` declaration matches the folder structure under the source root
- [ ] No unused imports (optimize imports, tooling green)
- [ ] No magic numbers or strings
- [ ] No code duplication
- [ ] Error handling implemented
- [ ] Clean code principles followed

## Library

- [ ] Public API is intentional and minimal (`explicitApi()`), everything else is `internal`
- [ ] Breaking changes are marked with `!` and listed in `CHANGELOG.md`

## UI: Jetpack Compose

- [ ] Full checklist [CMP-15](ui-jetpack-compose.md#cmp-15-compose-code-review-checklist) completed
- [ ] **Material 3 Expressive** (sample app): [CMP-18.5](ui-jetpack-compose.md#cmp-185-expressive-design-checklist) ticked; [material-3 SKILL.md](../../material-3/SKILL.md) checked
- [ ] Unidirectional data flow (CMP-01, CMP-02)
- [ ] Side effects only through effect APIs (CMP-04)
- [ ] `Lazy*` with `key`, `key { }` in loops (CMP-05)
- [ ] Layout: Column/Row/Box, modifier chain, scroll vs. lazy ([CMP-20](ui-jetpack-compose.md#cmp-20-compose-layout-basics))
- [ ] Stability: immutable UI models (CMP-07)
- [ ] Semantic design tokens: color, typography, shape, 8 dp spacing (CMP-18.2)
- [ ] Official M3 components, no imitations (CMP-18.3)
- [ ] Button labels: no fixed height for multiline text; long CTAs stacked (CMP-08.6–08.8)
- [ ] **One UI composable per file** (CMP-14.6); file name matches the composable
- [ ] Previews for every UI composable file except a thin `*Screen` (light and dark) (CMP-12.1)
- [ ] Structural UI duplicates: [CMP-19](ui-jetpack-compose.md#cmp-19-reusable-compose-ui-and-structural-duplicates) checked or justified
- [ ] Shared UI: slots, one root `Modifier`, theme instead of parameter drilling ([CMP-19.6](ui-jetpack-compose.md#cmp-196-compose-design-patterns-reuse-without-over-engineering))

## Testing

- [ ] Unit tests present
- [ ] UI tests present
- [ ] Tests use the Arrange-Act-Assert pattern
- [ ] Fakes preferred over mocks
- [ ] Library line coverage at least 80 %
- [ ] Pure logic: PIT mutation score in the green range

## Security

- [ ] Sensitive data is encrypted
- [ ] HTTPS is used
- [ ] Input validation present
- [ ] R8 consumer rules are correct

## Performance

- [ ] Compose lists use `key` and lean items
- [ ] Memory leaks avoided
- [ ] Images are cached
- [ ] Expensive calculations use `remember`; unnecessary recompositions are watched with the profiler or tests

## Details per topic

| Check | File |
|-------|------|
| Architecture, date and time | `architecture-and-mvvm.md` |
| Naming, packages | `code-style-and-naming.md` |
| Tests, security, performance | `testing.md`, `security.md`, `performance.md` |
