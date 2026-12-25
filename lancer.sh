#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
mvn -B clean package -DskipTests
java -jar target/fasotontine.jar
