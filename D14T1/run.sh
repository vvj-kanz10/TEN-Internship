#!/usr/bin/env bash
# One command: build, test, run.   Usage: ./run.sh [--count N]
set -euo pipefail
cd "$(dirname "$0")"
mvn -q -B clean verify
java -jar target/catalogue-d14t1.jar "$@"
