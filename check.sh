#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
mkdir -p target
rm -f target/trade-progress.txt
echo 'Running six Spring checks. The first run may download dependencies.'
code=0
bash ./mvnw -B -Dtest=TradeApiTest test >target/practice.log 2>&1 || code=$?
if [[ -f target/trade-progress.txt ]]; then
  cat target/trade-progress.txt
else
  echo 'No score yet. Check your JDK, build and startup errors in target/practice.log.'
  grep -E '\[ERROR\]|Caused by:|JAVA_HOME' target/practice.log | head -12 || true
fi
if [[ $code != 0 ]]; then echo 'Open target/practice.log for the first failed assertion or build error.'; fi
exit "$code"
