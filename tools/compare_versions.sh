#!/usr/bin/env bash
# Compares the behaviour of two versions of the application on every recorded scenario.
#
#   tools/compare_versions.sh [old-ref]
#
# The old version (default: tag v1-initial) is checked out into a temporary git worktree and built; the new
# version is the working tree. Every scenario in src/test/resources/scenarios is played on both with the
# same scenario player and the same fixed dates. A scenario passes when both versions print exactly the same
# transcript and that transcript equals the one recorded on version 1. The script exits with 1 otherwise.
set -uo pipefail

old_ref=${1:-v1-initial}
root=$(cd "$(dirname "$0")/.." && pwd)
work="$root/target/compare"
scenarios="$root/src/test/resources/scenarios"

rm -rf "$work"; mkdir -p "$work"
git -C "$root" worktree prune
git -C "$root" worktree add --detach "$work/old" "$old_ref" >/dev/null 2>&1 || { echo "cannot check out $old_ref"; exit 2; }
trap 'git -C "$root" worktree remove --force "$work/old" >/dev/null 2>&1' EXIT

echo "building $old_ref and the working tree ..."
(cd "$work/old" && mvn -o -q compile) || { echo "old version does not build"; exit 2; }
(cd "$root" && mvn -o -q compile) || { echo "new version does not build"; exit 2; }
mkdir -p "$work/player"
javac -encoding UTF-8 -cp "$root/target/classes" -d "$work/player" "$root/src/test/java/todo/ScenarioPlayer.java" || exit 2

play() { # classes-dir scenario-file output-file
  java -Dfile.encoding=UTF-8 -cp "$1:$work/player" todo.ScenarioPlayer "$2" > "$3"
}

printf '%-34s %-12s %-12s %s\n' scenario "old=golden" "new=golden" "old=new"
failed=0; total=0
for input in "$scenarios"/*.in; do
  name=$(basename "$input" .in)
  golden="${input%.in}.out"
  play "$work/old/target/classes" "$input" "$work/$name.old"
  play "$root/target/classes" "$input" "$work/$name.new"
  a=FAIL; b=FAIL; c=FAIL
  cmp -s "$work/$name.old" "$golden" && a=ok
  cmp -s "$work/$name.new" "$golden" && b=ok
  cmp -s "$work/$name.old" "$work/$name.new" && c=ok
  printf '%-34s %-12s %-12s %s\n' "$name" "$a" "$b" "$c"
  total=$((total + 1))
  if [ "$a$b$c" != "okokok" ]; then failed=$((failed + 1)); diff "$work/$name.old" "$work/$name.new" | head -20; fi
done
echo
echo "$((total - failed)) of $total scenarios behave identically on $old_ref and on the working tree"
[ "$failed" -eq 0 ]
