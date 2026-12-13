#!/usr/bin/env bash
# Build with actual Maven, save reports even if a test or analysis fails.
set -u
cd "$(dirname "$0")/.."
mkdir -p reports/maven
if ! command -v mvn >/dev/null 2>&1; then
  echo 'Maven is not installed; official build and coverage NOT RUN.' >&2
  exit 2
fi
mvn -B clean verify > reports/maven/build.log 2>&1
result=$?
cat reports/maven/build.log
for item in target/site/jacoco target/surefire-reports target/spotbugsXml.xml; do
  if [ -e "$item" ]; then
    rm -rf "reports/maven/$(basename "$item")"
    cp -R "$item" reports/maven/
  fi
done
if [ "$result" -ne 0 ]; then
  echo "Maven verification FAILED (exit $result)." | tee reports/maven/status.txt
  exit "$result"
fi
echo 'Maven verification PASSED.' | tee reports/maven/status.txt
if [ -f target/site/jacoco/jacoco.csv ] && command -v python3 >/dev/null 2>&1; then
  python3 - <<'PY' | tee reports/maven/line_coverage.txt
import csv
with open('target/site/jacoco/jacoco.csv') as file:
    rows = list(csv.DictReader(file))
covered = sum(int(row['LINE_COVERED']) for row in rows)
missed = sum(int(row['LINE_MISSED']) for row in rows)
if covered + missed:
    print(f'JaCoCo line coverage: {covered/(covered+missed):.2%} ({covered}/{covered+missed})')
PY
fi
