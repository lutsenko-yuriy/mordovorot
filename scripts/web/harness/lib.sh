# GH-156: shared by measure.sh and styles_diff.sh, which set here, chrome, port and max_wait_s first,
# and text_size (GH-168) through take_text_size. make_work sets work, results and server for them;
# stop_work, the EXIT trap, removes them.
#
# Real time, never --virtual-time-budget: Mordie's search keeps virtual time from ever running out.
# Chrome runs headless with a throwaway profile, never the user's own (docs/CONSTRAINTS.md). GH-363: a
# profile of its own for each query, so what one query stored (labels, layout, language, the tutorial's
# seen flag) is not in the next, and no fixed sleep stands in for a condition.

# A scratch dir with the harness in its site, removed with the server on exit.
make_work() {
  work="$(mktemp -d)"
  server=""
  trap stop_work EXIT
  mkdir -p "$work/site"
  cp "$here/harness.html" "$here/wait.js" "$here/keys.js" "$here/modes.js" "$work/site/"
  results="$work/results.txt"
  : >"$results"
  text_size_prefs "$text_size" "$work/profile"
}

# GH-168: the browser's font size as a whole percent of the standard 16px, in the throwaway profile's
# Preferences, as a player's browser setting would set it, rounded to the nearest px; 100 leaves the
# profile as it is.
text_size_prefs() {
  valid_text_size "$1" || return 1
  [[ "$1" -eq 100 ]] && return 0
  mkdir -p "$2/Default"
  printf '{"webkit":{"webprefs":{"default_font_size":%d}}}\n' $((($1 * 16 + 50) / 100)) >"$2/Default/Preferences"
}

# A whole percent from 50 to 400 (8px to 64px).
valid_text_size() {
  [[ "$1" =~ ^[1-9][0-9]{0,2}$ ]] && (($1 >= 50 && $1 <= 400))
}

# Sets text_size from a leading --text-size=<percent> and returns 0 when it took one, 1 when $1 is
# something else; exits 2 on a bad value.
take_text_size() {
  [[ "${1:-}" == --text-size=* ]] || return 1
  text_size="${1#*=}"
  if ! valid_text_size "$text_size"; then
    echo "--text-size takes a whole percent of the standard 16px from 50 to 400, e.g. --text-size=150" >&2
    exit 2
  fi
}

stop_work() {
  if [[ -n "$server" ]]; then
    kill "$server" 2>/dev/null
    wait "$server" 2>/dev/null
  fi
  rm -rf "$work"
}

# A variant: a copy of a bundle, with the touch-screen rules forced on when asked. GH-262: without
# offline-worker.js unless a fourth argument says "worker", so a case that doesn't ask for it can't
# be changed by one; mode=offline uses the one variant that has it.
add_variant() {
  cp -R "$1" "$work/site/$2"
  [[ "${4:-}" == "worker" ]] || rm -f "$work/site/$2/offline-worker.js"
  if [[ "$3" == "touch" ]]; then
    # GH-363: sed -i.bak, the one form GNU and BSD sed share, and no variant that silently stayed the mouse's.
    local css=("$work/site/$2"/*.css)
    grep -qF '@media (pointer: coarse)' "${css[@]}" || { echo "add_variant: no '@media (pointer: coarse)' in $1's CSS" >&2; return 1; }
    # GH-287: the page reads the same query, to tell a computer from a touch screen.
    grep -qF '(pointer: coarse)' "$work/site/$2/web.js" || { echo "add_variant: no '(pointer: coarse)' in $1's web.js" >&2; return 1; }
    sed -i.bak 's/@media (pointer: coarse)/@media all/' "${css[@]}"
    sed -i.bak 's/(pointer: coarse)/all/' "$work/site/$2/web.js"
    rm -f "$work/site/$2"/*.bak
  fi
}

start_server() {
  local token="$$-$RANDOM-$RANDOM"
  printf '%s' "$token" >"$work/site/harness-token.txt"
  python3 "$here/serve.py" "$work/site" "$results" "$port" &
  server=$!
  wait_for_server "$port" "$server" "$token" || exit 2
}

# GH-363: returns 0 once the server on port $1 serves this run's token $3 (a file of its own site), so another
# run's server on the same port doesn't count; 1 at once if our process $2 has exited (the port is in use,
# say), and 1 after SERVER_WAIT_TRIES tries of 0.1 s (100, about 10 s, unless set).
wait_for_server() {
  local i tries="${SERVER_WAIT_TRIES:-100}"
  for ((i = 0; i < tries; i++)); do
    if ! kill -0 "$2" 2>/dev/null; then
      echo "serve.py exited before it answered on port $1 (is the port already in use?)" >&2
      return 1
    fi
    [[ "$(curl -sf --max-time 1 --noproxy '*' "http://127.0.0.1:$1/harness-token.txt")" == "$3" ]] && return 0
    sleep 0.1
  done
  echo "serve.py did not answer on port $1 with this run's token ($tries tries of 0.1 s)" >&2
  return 1
}

# GH-363: a new profile directory for query $1, copied from the text-size profile, so no query sees another's
# localStorage, service workers or caches. Prints its path.
query_profile() {
  local dir="$work/profile-$1"
  rm -rf "$dir"
  if [[ -d "$work/profile" ]]; then cp -R "$work/profile" "$dir"; else mkdir -p "$dir"; fi
  echo "$dir"
}

# Loads harness.html with each query in turn; prints "TIMEOUT <query>" and returns 1 if any never reports.
run_queries() {
  local query before browser profile i n=0 timed_out=0
  for query in "$@"; do
    before=$(grep -c '^#done' "$results")
    # The count is bumped here, not inside $(...), which would lose it.
    n=$((n + 1))
    profile="$(query_profile "$n")"
    "$chrome" --headless=new --user-data-dir="$profile" "http://127.0.0.1:$port/harness.html?$query" \
      >/dev/null 2>&1 &
    browser=$!
    for ((i = 0; i < max_wait_s * 10; i++)); do
      [[ $(grep -c '^#done' "$results") -gt "$before" ]] && break
      sleep 0.1
    done
    kill "$browser" 2>/dev/null
    wait "$browser" 2>/dev/null
    # Chrome's helper processes may still be writing; whatever is left goes with $work on exit.
    rm -rf "$profile" 2>/dev/null
    if [[ $(grep -c '^#done' "$results") -le "$before" ]]; then
      echo "TIMEOUT $query"
      timed_out=1
    fi
  done
  return "$timed_out"
}
