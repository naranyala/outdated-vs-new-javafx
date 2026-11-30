#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"

usage() {
  cat <<'EOF'
Usage: ./run.sh <example>

Run a JavaFX example (requires Java and Maven):
  ./run.sh mindmap
  ./run.sh book-drafter
  ./run.sh dnd-kanban-board
EOF
}

run_example() {
  local name="$1"
  local project="$ROOT_DIR/examples/$name"

  if [[ ! -f "$project/pom.xml" ]]; then
    echo "Error: no Maven project found for '$name' at $project" >&2
    return 1
  fi

  echo "==> Starting $name"
  (cd "$project" && mvn javafx:run)
}

if [[ $# -ne 1 ]]; then
  usage >&2
  exit 2
fi

case "$1" in
  -h|--help|help)
    usage
    ;;
  book-drafter|dnd-kanban-board|mindmap)
    run_example "$1"
    ;;
  *)
    echo "Error: unknown example '$1'" >&2
    usage >&2
    exit 2
    ;;
esac
