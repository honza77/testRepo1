#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 2 ]]; then
  echo "Usage: $0 OLD.xlsx NEW.xlsx" >&2
  exit 2
fi

old_file=$1
new_file=$2
tmp_dir=$(mktemp -d)
trap 'rm -rf "$tmp_dir"' EXIT

mkdir -p "$tmp_dir/old" "$tmp_dir/new"
unzip -qq "$old_file" -d "$tmp_dir/old"
unzip -qq "$new_file" -d "$tmp_dir/new"

diff -ru "$tmp_dir/old" "$tmp_dir/new"
