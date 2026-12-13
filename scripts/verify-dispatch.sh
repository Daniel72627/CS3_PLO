#!/usr/bin/env bash
# Run from any directory. Requires a JDK (17 or newer) and diff.
set -eu
cd "$(dirname "$0")/.."
mode=${1:-official}
case "$mode" in
  local)
    calls=data/local_check/calls.csv
    units=data/local_check/units.csv
    roads=data/local_check/roads.csv
    expected=data/local_check/expected.txt
    nodes=4
    ;;
  official)
    calls=data/calls_small.csv
    units=data/units.csv
    roads=data/roads.csv
    expected=data/expected_output.txt
    nodes=500
    ;;
  *) echo 'Usage: bash scripts/verify-dispatch.sh [local|official]' >&2; exit 2 ;;
esac
mkdir -p reports
status="reports/${mode}_diff_status.txt"
output="reports/${mode}_output.txt"
diff_file="reports/${mode}_diff.txt"
errors="reports/${mode}_dispatch_errors.txt"
rm -f "$output" "$diff_file" "$errors"
for file in "$calls" "$units" "$roads" "$expected"; do
  if [ ! -f "$file" ]; then
    printf '%s comparison NOT RUN: missing %s.\n' "$mode" "$file" | tee "$status" >&2
    exit 2
  fi
done
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
if ! javac --release 17 -Xlint:all -d "$classes" src/main/java/*.java; then
  echo "$mode comparison NOT RUN: compilation failed." | tee "$status" >&2
  exit 2
fi
if ! java -cp "$classes" Dispatch "$calls" "$units" "$roads" "$nodes" > "$output" 2> "$errors" || [ -s "$errors" ]; then
  echo "$mode comparison FAILED: see $errors." | tee "$status" >&2
  exit 2
fi
if diff -u "$expected" "$output" > "$diff_file"; then
  echo "$mode comparison PASSED: no differences ($diff_file is empty)." | tee "$status"
else
  result=$?
  echo "$mode comparison FAILED: inspect $diff_file (diff exit $result)." | tee "$status" >&2
  exit "$result"
fi
