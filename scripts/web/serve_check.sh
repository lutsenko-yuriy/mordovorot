#!/bin/bash
# GH-376: checks that the dev server of a clean checkout serves the game, Mordie's worker included.
# `serve` runs on a copy of the working tree, so nothing is built yet, as in a fresh clone, and your
# own build directories are left alone.
#
# Usage: serve_check.sh
# Needs port 8080, the dev server's, to be free. SERVE_CHECK_TIMEOUT_S (600) bounds the wait for it.

set -u

project="$(cd "$(dirname "$0")/../.." && pwd)"
url="http://localhost:8080"
timeout="${SERVE_CHECK_TIMEOUT_S:-600}"

status() { curl -s -o /dev/null -m 120 -w '%{http_code}' "$url/$1"; }

if [[ "$(status index.html)" != "000" ]]; then
  echo "serve_check: something already answers on $url; stop it first" >&2
  exit 1
fi

work="$(mktemp -d)" || exit 1
copy="$work/copy"
log="$work/serve.log"
pid=""

cleanup() {
  if [[ -n "$pid" ]]; then
    # Ending the client cancels the continuous build, which stops the dev server with it.
    kill "$pid" 2>/dev/null
    wait "$pid" 2>/dev/null
    for _ in $(seq 1 30); do
      [[ "$(status index.html)" == "000" ]] && break
      sleep 1
    done
  fi
  rm -rf "$work"
}
trap cleanup EXIT
trap 'exit 1' INT TERM

mkdir "$copy" || exit 1
# Tracked and new files, but nothing ignored, so no build output comes along.
(cd "$project" && git ls-files -z --cached --others --exclude-standard |
  while IFS= read -r -d '' file; do [[ -e "$file" ]] && printf '%s\0' "$file"; done |
  tar -cf - --null -T -) | tar -xf - -C "$copy" || exit 1

(cd "$copy" && exec ./gradlew :web:serve -t --console=plain) >"$log" 2>&1 &
pid=$!

deadline=$((SECONDS + timeout))
until [[ "$(status index.html)" == "200" ]]; do
  if ! kill -0 "$pid" 2>/dev/null || ((SECONDS >= deadline)) || grep -q "BUILD FAILED" "$log"; then
    echo "serve_check: the dev server did not come up; the end of its log:" >&2
    tail -30 "$log" >&2
    exit 1
  fi
  # The build ends only after the server was due to start, so a little longer is enough.
  if grep -q "Waiting for changes" "$log" && ((deadline > SECONDS + 30)); then
    deadline=$((SECONDS + 30))
  fi
  sleep 2
done

failed=0
for file in index.html web.js mordie-worker.js speedrun.css glide.css; do
  code="$(status "$file")"
  echo "$file $code"
  [[ "$code" == "200" ]] || failed=1
done
exit "$failed"
