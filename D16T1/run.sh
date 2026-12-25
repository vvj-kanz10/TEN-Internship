#!/usr/bin/env bash
# One command: build, test, run.
set -euo pipefail
cd "$(dirname "$0")"
mvn -q -B clean verify
java -jar target/catalogue-d16t1.jar
