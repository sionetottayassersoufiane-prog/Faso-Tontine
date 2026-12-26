#!/usr/bin/env bash
set -euo pipefail
export FASOTONTINE_TEST_DB_URL="${FASOTONTINE_TEST_DB_URL:-jdbc:postgresql://localhost:5432/fasotontine_test}"
export FASOTONTINE_TEST_DB_USER="${FASOTONTINE_TEST_DB_USER:-fasotontine}"
export FASOTONTINE_TEST_DB_PASSWORD="${FASOTONTINE_TEST_DB_PASSWORD:-fasotontine}"
cd "$(dirname "$0")"
mvn -B clean verify
