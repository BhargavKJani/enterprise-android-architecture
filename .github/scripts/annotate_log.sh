#!/usr/bin/env bash
# Emit the end of a build log as a single GitHub error annotation.
# Annotations show on the run page and on the PR, and are readable without
# signing in, unlike raw step logs.
#
# Usage: annotate_log.sh <title> <log file> [max lines]
set -euo pipefail

title="$1"
log="$2"
max_lines="${3:-150}"

body=$(
  awk '!/^> Task / || /FAILED$/' "$log" |
    grep -v -E '^(Download |Starting a Gradle Daemon|Daemon will be stopped)' |
    grep -v -E '^[[:space:]]*$' |
    tail -n "$max_lines" |
    head -c 60000 |
    tr -d '\r' |
    sed -e 's/%/%25/g' |
    awk '{printf "%s%%0A", $0}'
)

echo "::error title=${title}::${body}"
