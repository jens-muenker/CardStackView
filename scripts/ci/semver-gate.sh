#!/usr/bin/env bash
# SemVer and SNAPSHOT gate.
# - Target main: only X.Y.Z, and the tag X.Y.Z must not exist yet.
# - Target develop: only X.Y.Z-SNAPSHOT (release versions are created only on release/X.Y.Z).
set -euo pipefail

target="${1:?specify target main or develop}"
version="$(sed -n 's/^VERSION_NAME=//p' gradle.properties)"
echo "VERSION_NAME=${version} (target: ${target})"

if [ "$target" = "main" ]; then
  if ! echo "$version" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+$'; then
    echo "Only release versions X.Y.Z (without -SNAPSHOT) may go into main: ${version}" >&2
    exit 1
  fi
  if git ls-remote --exit-code --tags origin "refs/tags/${version}" >/dev/null 2>&1; then
    echo "The tag ${version} already exists, bump the version." >&2
    exit 1
  fi
else
  if ! echo "$version" | grep -Eq '^[0-9]+\.[0-9]+\.[0-9]+-SNAPSHOT$'; then
    echo "Only X.Y.Z-SNAPSHOT may go into develop and feature/*: ${version}" >&2
    exit 1
  fi
fi
