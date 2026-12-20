#!/usr/bin/env bash
# BROWSER=<chrome or chrome-headless-shell> TEAVM_CLI=<teavm cli jar> grade.sh <tasks file> <checks file> <answers file>...
# Compiles the answers, builds them with TeaVM and checks each page in headless Chrome (see Grader.java).
cd "$(dirname "$0")"; source ./env.sh
exec java --sun-misc-unsafe-memory-access=allow -Dteavm="$TEAVM" -Dbrowser="${BROWSER:?set BROWSER to a Chrome executable}" -Dhere=. -cp "$GCP" Grader.java "$@"
