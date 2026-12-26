#!/usr/bin/env bash
# Runs a command that only downloads, again after a pause when it fails (issue #360).
# Never use it for a command that runs checks or tests: a real failure must fail at once.
#
# Usage: bash scripts/retry.sh <command> [arguments...]
set -u

readonly MAX_ATTEMPTS=4
readonly RETRY_DELAY_SECONDS=30

for ((attempt = 1; ; attempt++)); do
  "$@" && exit 0
  status=$?
  ((attempt < MAX_ATTEMPTS)) || exit "$status"
  echo "::warning::A download failed (attempt $attempt of $MAX_ATTEMPTS); retrying in ${RETRY_DELAY_SECONDS}s."
  sleep "$RETRY_DELAY_SECONDS"
done
