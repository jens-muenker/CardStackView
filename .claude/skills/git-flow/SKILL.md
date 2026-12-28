---
name: git-flow
description: >-
  Git flow of CardStackView with only two permanent branches (main, develop): feature and bugfix into develop, release via release/X.Y.Z into main, automatic tag and JitPack build, back-merge.
  Use for creating a release, feature branches, PRs, tags and version questions.
disable-model-invocation: true
---

# git-flow

## Branches

- `main`: release states only. Version `X.Y.Z` (no suffix). Changes by PR only.
- `develop`: development. Version `X.Y.Z-SNAPSHOT`. Changes by PR only.
- `feature/<short-name>`, `bugfix/<short-name>`: target `develop`. The same applies to `chore/*` and `docs/*`.
- `release/X.Y.Z`: branches off `develop`, sets the version to `X.Y.Z`, targets `main`.
- `chore/back-merge-X.Y.Z`: `main` into `develop` with the next SNAPSHOT version (created automatically).
- Forbidden: merging `develop` into `main` directly, force-pushing `main` or `develop`, merging with `--admin`.

## Release (fully automatic after the merge)

1. Branch `release/X.Y.Z` off `develop`, set `VERSION_NAME` in `gradle.properties` to `X.Y.Z`, turn `[Unreleased]` in `CHANGELOG.md` into `[X.Y.Z]`.
2. Open a PR into `main`. The `semver-gate` check verifies that the version is `X.Y.Z` and the tag does not exist yet.
3. After the merge, `release.yml` creates the tag `X.Y.Z` (without `v`, as before) and the GitHub release. JitPack builds from the tag.
4. `back-merge.yml` opens the PR `main` → `develop` with `X.Y.(Z+1)-SNAPSHOT`.

## Required checks

Branch protection for `main` and `develop` requires only `ci-gate`. It fails if any job of `pr-validation.yml` fails or is cancelled and accepts skipped jobs; add new jobs to its `needs` list.

## Commits and PRs

Use Conventional Commits (`feat`, `fix`, `perf`, `refactor`, `test`, `docs`, `build`, `ci`, `chore`), breaking changes with `!`. Write commit and PR texts in English, with no AI notes in commits, PRs or issues. Wait for CI with `gh pr checks <nr> --watch`.
