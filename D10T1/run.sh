#!/usr/bin/env bash
set -euo pipefail
mvn -B test package
java -jar target/appointment-collections-repo-1.0.0.jar
