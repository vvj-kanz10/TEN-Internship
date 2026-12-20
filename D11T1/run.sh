#!/usr/bin/env bash
set -euo pipefail
mvn -B test spring-boot:run -Dspring-boot.run.profiles=dev
