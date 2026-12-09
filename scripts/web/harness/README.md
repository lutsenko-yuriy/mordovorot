# Web harness (GH-147, GH-148, GH-156, GH-174, GH-167, GH-168, GH-262)

Checks that the web game fits phone screens, headless, compares its computed styles against master,
checks it from the keyboard and serves it to a real phone.

## Headless measurements

```
./gradlew :web:jsBrowserDistribution
scripts/web/harness/measure.sh "v=mouse" "v=touch&mode=solution&boards=3"
```

One line per case: `OK`/`BAD`, then the page and window sizes, the toolbar's height, width and
position, the footer's height, the tiles' position and size, Mordie's spot, the panel's height (wide
only), how far the steps scroll sideways (solution screen), the dialog's height against its content
(a taller dialog scrolls inside itself) and the furthest any control goes past any of the window's
four edges. `OK` means the page is exactly the window's size, nothing is past an edge, the toolbar
has at most `rows` rows, the footer one line and the steps don't scroll sideways. A dialog's own
buttons don't count, since they scroll inside it; the dialog box itself does. A dialog that scrolls
sideways is `BAD` (`w<client>/<scroll>`, GH-408), so a control pushed past its side still shows.

With `fit=scroll` (GH-168), for larger text, the page may be taller than the window and the toolbar
and footer may wrap: `OK` then means nothing is past a side or the page's top (a page scrolled down isn't), the page doesn't scroll
sideways, every tile label fits its tile (`labels out N` counts those that don't) and tiles are at
least 16px.

## Driving page events (GH-338)

`--dump-dom` cannot click or dispatch events. To check a flow like leaving the page (shift, `beforeunload` and `pagehide`, reload), copy the distribution into a scratch directory next to a page that loads `index.html` in a same-origin iframe, drives it from script (click, `dispatchEvent`, `location.reload()`, read `localStorage`) and writes the results into the DOM. Serve the directory, then dump that page with `--virtual-time-budget` and a throwaway profile. Seed `mordovorot.pref.tutorial=seen` first, or a cold load opens on the tutorial.

## Larger text (GH-168)

```
scripts/web/harness/measure.sh --text-size=150 "v=mouse&fit=scroll" "v=touch&fit=scroll&sizes=landscape"
scripts/web/harness/styles_diff.sh --text-size=200 --build-baseline ../master-dist
```

`--text-size=<percent>`, first, sets the browser's font size as a whole percent of the standard
16px, from 50 to 400, rounded to the nearest px (`150` is 24px), as a player's browser setting would: it writes
`webkit.webprefs.default_font_size` into the throwaway profile's `Preferences`. Each line's label
then says the page's root size (`text 24px`); at 16px it says nothing, so lines read as before.
`report=styles` leaves it out, so a branch and a master case still pair up when their root sizes
differ. `styles_diff.sh` sets it for both bundles.

### Profiles and portability (GH-363)

Each query runs on a profile of its own: a copy of the `--text-size` profile (an empty one without it), removed when
the query ends. What one query stored in `localStorage` (labels, layout, language, the tutorial's seen flag) never
reaches the next, and neither do the service workers and caches of one `mode=offline` or `update=` case. Before this,
one shared profile leaked those between queries, so a query could start with another's labels or on the wrong screen.

The scripts work with GNU and BSD `sed` (the `touch` variant's rewrite of the CSS and `web.js`), so on Linux `v=touch`
really forces the touch rules, and they fail with a message when the bundle has no touch rules to rewrite.
`tests/test_lib.py` (run in CI) covers `lib.sh`'s variant rewrite, the per-query profiles and the wait for the server.

### Writing a case without a sleep (GH-363)

A step is done when the page has nothing left to do, not after a guessed number of milliseconds. `wait.js` (loaded
before `keys.js` and `modes.js`, copied into the site by `make_work`) gives two helpers:

- `settled(win)`: the page is loaded, has no short timer or animation frame pending, no animation or transition that
  will end (an infinite one, such as the tutorial's halo, is ignored), and has drawn two frames after that. It
  resolves `false` after 5 s, and a keys line then ends ` | UNSETTLED`, so a page that never goes idle shows in the
  diff instead of passing silently. It counts the page's own `setTimeout` and `requestAnimationFrame` calls (wrapped on
  the frame's window the first time it is asked, again after a reload), so a new timer in the page needs nothing here;
  a timer set before the first `settled` is not counted.
- `waitFor(() => condition, timeout)`: polls until the condition is truthy, or resolves `false` at the timeout. Use it
  to wait for a particular thing (a dialog, a button), then `settled` for the redraw and the fade-in.

`wait:<ms>` in a keys case is only for a page timer longer than a second, which `settled` leaves out (the tutorial's
3 s pause, `WebTutorial.PAUSE_MS`); `wait:reload` waits for the page to reload (Update, once the worker is active), which
`settled` can't see; a line ends ` | NO RELOAD` when none came within 20 s. Mordie's search is a worker: `untilGiveUp(win)` (`modes.js`) shifts until Give Up
lights up. Don't add a bare `await wait(n)` to a case; if a case seems to need one, name what it waits for and wait for that.

Query options (harness.html):

| Option | Default | Meaning |
|---|---|---|
| `v` | `mouse` | `mouse`, `touch` (the `pointer: coarse` rules always on); `master`, `master-touch` with `--baseline` |
| `sizes` | `portrait` | comma-separated `WxH`, or a preset: `portrait` (SE through Pro Max), `landscape` (the same turned, plus 750x390 and 814x430: the 14 and Pro Max less Safari's notch insets, GH-148) |
| `boards` | `3,4,5` | board sides |
| `mode` | `play` | `play`, `dialog` (Tile labels open), `alphabet-hint` (the Hint dialog open, GH-332: add `labels=` for a letter scheme, as the button is dimmed under Numbers), `share` (the Share dialog after one move, so its progress toggle is on, GH-243, GH-272), `solution` (shifts until Give Up lights, then gives up), `shared-labels` (a visit to a share link that carries Pairs, so the page asks about them, GH-267; the modes' setup is in `modes.js`), `shared-progress` (a visit to a link that carries the sender's progress, `n12`, so Mordie's opening line says it, GH-272), `shared-result` or `shared-result-hidden` (a link that carries a speedrun result, so the page opens that variant's explanation naming it, GH-382) or `offline` (below, GH-262), `speedrun` (GH-380: a speedrun on the case's board), `speedrun-solved` (3x3 only: solved too, so its stats are open), `hidden` (GH-381: a Hidden speedrun, its board covered) or `hidden-solved` (3x3 only: uncovered and solved, so its stats are open) or `delete-save`, `deleted-save` or `save-over` (GH-412: with `saves=` and `restore=1`, the first save's delete confirmation, after its deletion, the list with the message that names it (two or more saves) or the status line behind the size picker (one), or the Save dialog's overwrite warning, so a long name's fit can be measured) or `tutorial` (the first-launch tutorial's 4x4 board at `step` 1 to 5, GH-288: the shifts before it are played; every other mode seeds `tutorial=seen`, so a launch with no saves doesn't open on it) |
| `shorter` | `0` | px taken off each height, standing in for the browser's own toolbars (try `100`) |
| `rows` | `1` | toolbar rows allowed (`2` under 300px wide) |
| `fit` | `window` | `window` (the page is the window's size) or `scroll` (larger text: may be taller, see above, GH-168) |
| `step` | `1` | With `mode=tutorial`: the step to show, 1 to 5 (GH-288) |
| `report` | `fit` | `fit` (one line per case, above), `styles` (every element's computed styles, for `styles_diff.sh`), `qr` (with `mode=share`: the Share dialog's QR code read back by Chrome's `BarcodeDetector`, GH-243; the line says `NO-DETECTOR` where Chrome has none) or `keys` (below; `sizes` then defaults to `1200x800` and `boards` to `4`) |
| `keys` | | with `report=keys`, the steps to play, comma-separated (below) |
| `lang` | | `de` or `ru` starts with that language picked (GH-275; the phone toolbar wraps to two rows in both, so add `rows=2`); with none, the page follows the browser, which is English; `measure.sh` and the keys report then read that language's texts |
| `labels` | | A tile labels wire name, such as `cyrillic_letter_pairs` or `greek_letters`: starts with that scheme remembered, as an earlier visit would have left it (GH-313); `mode=dialog` opens the Tile labels dialog in every language |
| `layout` | | `left` starts with the left-handed keys (GH-171) |
| `saves` | | comma-separated names of solved 4x4 saves to put in `localStorage` before the game starts (GH-251); startup's restore dialog is cancelled unless `restore=1` |
| `corrupt` | | comma-separated names of entries no save decodes, listed by name alone (GH-251) |
| `restore` | | `1` with `saves` or `corrupt` leaves the startup restore dialog open, for the keys to start in (GH-251) |
| `update` | | `ready` (GH-262) loads the `with-worker` variant, has the page register its worker, then has the server serve the next version of it and reloads, so the case starts with the footer's New version available notice up |
| `install` | | `prompt` (GH-360) has the browser offer its install prompt once the case is up (a synthetic `beforeinstallprompt` with a stubbed `prompt()` that counts in `installPrompts`), so the footer shows `Install the game`; `installed` then fires `appinstalled` too, so it is gone again. Headless Chrome can't be Safari, so the steps dialog is not reachable here |
| `grid` | | with `report=keys`, `1` adds the board as a screen reader's table or grid to each line (below, GH-167, GH-171) |

To compare against master, build master's bundle into another directory and pass it with
`--baseline <dir>`; positions in the `master` lines should match the `mouse` ones where nothing
was meant to change. Keep each query to a few cases on the solution screen: Mordie needs a few
seconds each, and a query gives up after 10 minutes (`TIMEOUT`). Every board size reaches its solution screen:
the fast solver's answer (GH-222) lights Give Up at the first check, and on 6×6 to 9×9 (GH-225) the solution list has
130 to 340 steps.

## Offline play (GH-262)

```
./gradlew :web:jsBrowserDistribution
scripts/web/harness/measure.sh "mode=offline&boards=4&sizes=1200x800"
```

Registers the offline worker from the `with-worker` variant (the only one that has
`offline-worker.js`; `lib.sh` leaves it out of the others, so no other case changes), waits until it
is active, which is when every file is cached, then has the server answer 503 to everything and
opens the game. `OK` means the board rendered from the cache, Mordie searched (Give Up lit after a
few shifts, so his worker script came from the cache too) and the Save and Share dialogs opened.
The network is switched on again after the case. Deleting the worker's `fetch` handler turns this
`BAD`, which is how to see the check can fail.

`serve.py` takes three POSTs for it: `/offline` (every later GET answers 503), `/online` (served
again) and `/next-version` (`offline-worker.js` is served with one more comment line each time, so
the browser finds a new version of the worker from the same files). `tests/test_serve.py` covers them.

`update=ready` (GH-262) uses them to show the notice: the page registers `offline-worker.js` itself, the
harness waits until it is active, posts `/next-version` and reloads the page, which installs the new
version and shows `New version available. Update`. The case is then measured or keyed like any other,
`update=uncontrolled` skips the reload, so the page the worker never took control of finds the version by itself; `OK` means Update then reloads it. For `update=ready`, e.g. `measure.sh "update=ready&sizes=portrait"` (the footer stays one line) or `keys_check.sh`'s
`update=ready` query (Update, the dialog, Escape).

## A full store (GH-366)

`storage=full` fills the origin's `localStorage` with filler entries (`harness.filler.N`, not the game's keys) until even a 1-character write throws, before the game loads. The game then meets a quota error, as on a phone with no space, so an autosave fails: Update and the tutorial replay keep their questions (`Update to the new version?`, `Save your game first?`), which a normal run skips. `keys_check.sh` uses it for both.

## Computed-style diff

```
scripts/web/harness/styles_diff.sh --build-baseline ../master-dist
```

Compares every element's computed styles in the branch's bundle against a baseline bundle, so a
CSS refactor can show the game looks the same: `measure.sh` checks only a few sizes and positions,
which two different cascades can share. It builds the branch's bundle first, so a CSS edit is never
compared from an old build. `--build-baseline` builds `origin/master` (or
`--build-baseline=<ref>`) in a temporary worktree into the given directory. It stamps the bundle
with its commit (`.commit`), so later runs reuse it until the ref moves, then build again;
`git fetch` first so `origin/master` is current. It won't overwrite a non-empty directory it
didn't build. Without the flag, pass any bundle directory as is.

It makes four variants: `mouse` and `touch` from the branch, `master` and `master-touch` from the
baseline. Each gets a seeded `Math.random`, so the scramble and Mordie's solution match across
bundles. It then compares `mouse` with `master` and `touch` with `master-touch` case by case,
element by element (`TAG.class.class`), as property maps, so the order Chrome lists them in
doesn't count. `<link>` elements are skipped, and an element on one side only is reported as such.
By default it runs the play, dialog and solution screens on a 4×4 board at 390x844, 844x390 and
1200x800: 18 compared cases, a few minutes. Other queries go after the directory, without `v` and
`report`, which it sets itself.

It prints each differing element with each property's old and new values, then a total. Elements
sharing a selector are numbered by their place among them in that case, on the branch's side
(`DIV.step[3]`), or the baseline's for one only there (`-`); a run that changed the same way is one
entry (`DIV.step[1-6]`), and `inline-size` and the like are left out when they only repeat `width`. Exit 0
means no differences; 1 means differences, or a case on one side only; 2 means a usage error, a
failed build or a `TIMEOUT`. It serves on port 8767 (`STYLES_DIFF_PORT`), so it can run
next to `measure.sh` (8765) and `serve_lan.sh` (8766).
Two runs on the same port, from two sessions or from a review agent next to you, mix up their
results: give each its own `PHONE_FIT_PORT` and `STYLES_DIFF_PORT` (GH-168).

Before calling a difference a regression, rerun the cases it's in. The harness waits for
animations to finish (up to 5s) before reading the styles, but a case can still be caught midway
(GH-153: a dialog's fade gave `opacity` 0 or 0.62 against 1). Under load (next to a build or
`measure.sh`, or with the machine asleep partway) a scroll box can also come out 15px narrower, a
scrollbar's width, and Mordie may not reveal its solution in time, so a `solution` case is missing
its `[solution]` mark on one side. Both went away when rerun alone (GH-156). `::before` and
`::after` aren't compared.

The compare logic and `serve_lan.sh`'s rebuild and commit-following are unit-tested: `python3 -m unittest discover -s
scripts/web/harness/tests -t scripts/web/harness`.

## From the keyboard

```
scripts/web/harness/measure.sh "report=keys&keys=click:Labels,Tab,S-Tab,Escape"
scripts/web/harness/keys_check.sh
```

`report=keys` plays the steps in `keys` against the screen `mode` leaves, and prints a line for
that screen, then one after each step, once the page is `settled` (`wait.js`; a line that never settles ends ` | UNSETTLED`):

```
mouse play 1200x800 4x4 | S-Tab page -> focus label-group-numbers role button name "Numbers" | dialog "Tile labels" | ring solid | keyboard yes | inert DIV.stage DIV.panel FOOTER.footer | said -
```

A step is `click:<button text>` (a click with no mouse `detail`), `mouse:<button text>` (one with it, GH-380), `focus:<data-focus key>`, `wait:<ms>` (waits that long, so a timer such as the tutorial's 3 s pause can fire between steps, GH-289), `wait:reload` (waits for the page to reload, GH-363), or a key: `Tab`,
`S-Tab` (Shift+Tab), `Escape`, `Enter`, `Space`, `ArrowUp` and the like, sent as a `keydown` to
the focused control; `fire:appinstalled` (GH-360) sends the page the browser's `appinstalled` event, `R-` before a key is its auto-repeat while held (`R-Enter`, GH-164), and `@` after one names its position (`ц@KeyW`, GH-200). A synthetic key gets no default action, so when the page doesn't take it
(`preventDefault`), the harness does what the browser would: Tab moves to the next control in
DOM order (the page sets no positive `tabindex`) that isn't disabled, hidden or `inert`, and
leaves the page past either end; Enter and Space click a button. The step's mark says which:
`page`, `native`, or `-` (a click, a `focus:`, or a key neither acted on).

After the arrow: the focused control's `data-focus` key (or its tag and text), its role,
accessible name (`aria-label`, `aria-labelledby` or its text) and `checked`; the open dialog's
name; the ring, the focused control's computed `outline-style` (`:focus-visible` matching
misled in GH-163); whether the page has seen a key (`.keyboard`, which turns the rings on); the
`inert` elements; and `said`, what the live region `#announcer` holds once the step is done,
which is what a screen reader would announce (GH-166; emptied before each step, `-` for nothing).
With `grid=1`, two more fields (GH-167): `grid`, the board's table (its name, `rows`, `cells`,
`unread-copies` - copies of a wrapping tile neither a cell nor `aria-hidden`, so `0` -, how many
cells say `in place`, and the first row's cells as heard, without what is `aria-hidden`), or `grid -` off play; and `read-board`, the
hidden Read board button: `enabled`, `disabled` or `-`.

Headless can't show what VoiceOver says or how a ring looks; those stay a short checklist for
the user (`docs/workflows/FEATURE.md` step 10.0).

`keys_check.sh` builds the bundle, plays GH-163's dialog flows (Labels with Tab and Shift+Tab
wrapping, and GH-323's groups: their headers, the open group's one radio and its arrows; New from Enter, Save, each closed with Escape) and GH-164's kept focus (Tab on from
Load after its dialog closes; an arrow pressed twice, then a held Enter and Tab; Prev at the first
step and Restart on the solution screen), GH-166's announcements (New 5x5, then an arrow) and
GH-167's board table and Read board (pressed, after a shift, under the Labels dialog, with
Letters said phonetically, and absent from the solution screen), GH-171's Controls dialog, digits and
board keys (both layouts, the grid's active descendant against the outlines, Tab order, focus after
a dialog from the board, and on a footer link), 0 and the solution screen's
keys, with whether each frame kept the board (`kept` or `new` on `grid` lines), GH-251's save deletion
(the confirmation, where focus lands after it, the last save, a corrupt entry), and
diffs the lines against
`tests/keys_expected.txt`. Exit 0 means as expected, 1 differences (the diff is printed), 2 a
failed build or a `TIMEOUT`. The solution screen's board is random, so on its lines `said` keeps
only the shape (`Step N of N: LINE N DIR N`); so does the play board on `grid` lines. It needs Chrome, so the agent runs it rather than CI. When a change
to the page's keys or focus is meant, update the expected file and check each changed line.

## On a real phone

The user runs `! scripts/web/harness/serve_lan.sh` (auto mode blocks the agent from serving to
the network); it prints the address to open on a phone on the same Wi-Fi, and a QR code for the
phone's camera when `qrencode` is installed (`brew install qrencode`), so the phone's browser can't
swap in an older address from its history (GH-148). Ctrl+C stops it.

It builds the bundle first unless the bundle was built from `HEAD` with a clean tree: each build
stamps the bundle with its commit (`.commit`), and uncommitted changes always rebuild at start-up
(GH-160: the phone showed a bundle older than the fix it was meant to check).

It then follows the commits (GH-283): every 15 seconds (`SERVE_LAN_POLL_S`) it looks at `HEAD`, and
after a new commit, checkout or amend it builds the bundle again and serves that one, so a fix is
re-checked on the phone with a reload, with no restart. It prints `Serving <commit>` once the new
bundle is up. Saving a file starts no build: uncommitted edits are built at start-up, and ride along (stamped `-dirty`) in a build a commit starts. A build that fails prints its error
and `still serving <commit>`, keeps the old bundle, and is not tried again until the next commit.
Each build is copied to `web/build/serve-lan/` and served from there with `Cache-Control:
no-cache`, so the phone never gets a half-built bundle, nor one that a `measure.sh` run left in
`dist/`. `SERVE_LAN_DRY_RUN=1` stops it before it serves, and `SERVE_LAN_BIND` sets the address it
serves on (`0.0.0.0`); `tests/test_serve_lan.py` uses both.
