#!/usr/bin/env sh
set -e
cd "$(dirname "$0")"
mvn -B -q clean verify
java -jar target/finance-d25t2.jar
