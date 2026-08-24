#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$repo_dir"

node_major="$(node -p 'process.versions.node.split(".")[0]')"
pnpm_major="$(pnpm --version | cut -d. -f1)"
java_version="$(java -XshowSettings:properties -version 2>&1 | awk -F'= ' '/java.specification.version/{print $2; exit}')"

if [[ "$node_major" != "24" ]]; then
  echo "Node.js 24 is required; found $(node --version)." >&2
  exit 1
fi
if [[ "$pnpm_major" != "10" ]]; then
  echo "pnpm 10 is required; found $(pnpm --version)." >&2
  exit 1
fi
if [[ "$java_version" != "25" ]]; then
  echo "Java 25 is required; found $java_version." >&2
  exit 1
fi

pnpm api:lint
pnpm api:bundle
pnpm api:generate
pnpm api:breaking
git diff --exit-code -- api-contract/bundled api-contract/generated

./backend/mvnw -f backend/pom.xml verify
pnpm lint
pnpm typecheck
pnpm test
pnpm build

if command -v docker >/dev/null 2>&1; then
  docker compose --env-file .env.example -f deploy/compose.yaml config --quiet
else
  echo "Docker Compose config check skipped: docker is not installed."
fi

git diff --check
