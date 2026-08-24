#!/usr/bin/env bash
set -euo pipefail

repo_dir="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
bundle_dir="$repo_dir/api-contract/bundled"
mkdir -p "$bundle_dir"

for contract in app-v1 admin-v1 callback-v1 internal-v1 errors; do
  "$repo_dir/node_modules/.bin/redocly" bundle \
    "$repo_dir/api-contract/$contract.yaml" \
    --output "$bundle_dir/$contract.yaml"
done
