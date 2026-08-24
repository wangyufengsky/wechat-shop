#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
base_ref="${API_BASE_REF:-origin/main}"

if ! git -C "$repo_dir" rev-parse --verify --quiet "$base_ref^{commit}" >/dev/null; then
  echo "OpenAPI diff skipped: base ref $base_ref does not exist."
  exit 0
fi

if ! git -C "$repo_dir" cat-file -e "$base_ref:api-contract/app-v1.yaml" 2>/dev/null; then
  echo "OpenAPI diff skipped: $base_ref has no contract baseline."
  exit 0
fi

if ! command -v oasdiff >/dev/null 2>&1; then
  echo "oasdiff 1.28.x is required when a contract baseline exists." >&2
  exit 1
fi

temp_dir="$(mktemp -d)"
trap 'rm -rf "$temp_dir"' EXIT

for contract in app-v1 admin-v1 callback-v1 internal-v1 errors; do
  git -C "$repo_dir" show "$base_ref:api-contract/$contract.yaml" > "$temp_dir/$contract.yaml"
  oasdiff breaking "$temp_dir/$contract.yaml" "$repo_dir/api-contract/$contract.yaml" --fail-on ERR
done
