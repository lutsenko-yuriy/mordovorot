# Changelog

A record of all versioned releases. For planned work and known issues, see @docs/BACKLOG.md.

---

<!-- This file is maintained by the Product Owner agent.
     New sections are prepended after each merged PR in the format:

## [X.Y.Z] — YYYY-MM-DD (PR #N merged)

### Added / Changed / Fixed
- ...
-->

## [0.65.6] — 2026-12-10 (PR #417 merged)

### Fixed

- [user] (PR #417) GH-398: In high-contrast mode, the chosen options, the Share switches, the current solution step and the cover over a hidden run now show.

## [0.65.5] — 2026-12-09 (PR #415 merged)

### Fixed

- [user] (PR #415) GH-412: A long save name now wraps in the delete confirmation and the other messages that show it, instead of making them scroll sideways.

## [0.65.4] — 2026-12-08 (PR #414 merged)

### Changed

- [app] (PR #414) GH-410: moved the test-only Mordie search factory (`MordieSearchFactory.NONE`) out of production code into the shared testing module; behaviour-preserving, the game plays the same.

## [0.65.3] — 2026-12-08 (PR #413 merged)

### Changed

- [app] (PR #413) GH-409: removed the web glide code that has been switched off since GH-381 (the glide module, its styles and tests, and the glide hooks in the board and toolbar); behaviour-preserving, the board looks and plays the same.

## [0.65.2] — 2026-12-08 (PR #411 merged)

### Added

- [test] (PR #411) GH-408: harness checks for deleting a save: `keys_check.sh` covers the keyboard flows of deleting a save from the Load and restore dialogs (focus, Escape, the confirmation), with 40 new lines in `keys_expected.txt`; the harness reports a dialog that scrolls sideways as BAD; no product change.

## [0.65.1] — 2026-12-08 (PR #405 merged)

### Fixed

- GH-404: [app] the Kotlin/JS build tools' lockfile now locks patched cross-spawn 7.1.2, ws 8.23.1, http-proxy-middleware 4.2.2 and terser 5.51.4, and yarn resolutions in the root build.gradle.kts give the mocha test runner glob 14 and minimatch 11 (clears 11 Dependabot alerts); a weekly Dependabot config updates GitHub Actions. Build tooling only; the game and web.js are unchanged.

## [0.65.0] — 2026-12-07

### Changed

- GH-397: [user] The German, Russian and English texts agree with each other: one word for each thing across the game (German `Speicherstand` everywhere, `Du` on the German solution screen, `Решено!` and `доска` in the Russian result lines, `A friend solved this board` in English, and the German Labels button reads `Beschriftungen`). Three new text checks keep them that way.

## [0.64.0] — 2026-12-06 (PR #402 merged)

### Added

- GH-382: [user] Speedrun mode: share a result. `Solved!` of a speedrun has a Share button that makes a link with the run's starting board and its result (`&r=`, time and moves); opening it shows the friend's result and starts the same board as a race in the same variant (standard or hidden). Kill switch `speedrun` off opens such links as plain boards.

## [0.63.2] — 2026-12-06 (PR #401 merged)

### Changed

- GH-382 WU2/3: [wip] [app] opening a speedrun result link: its explanation names the friend's result and Start speedrun begins the link's board in the link's variant, with no size picker; Cancel changes nothing; with the kill switch off, or an unreadable result, the link opens as a plain game (`result_shared`)

## [0.63.1] — 2026-12-06 (PR #400 merged)

### Changed

- GH-382 WU1/3: [wip] [app] the result of a solved speedrun in the share link (&r=) and the viewmodel's solvedRun() and startSharedSpeedrun(); nothing the player sees yet

## [0.63.0] — 2026-12-06 (PR #395 merged)

### Added

- GH-381: [user] A Hidden speedrun: the board stays covered until you start, and a mode picker in the corner (the cover's line is one size on every board; the mode animations and GH-380's glides are off until GH-394)

## [0.62.4] — 2026-12-06 (PR #393 merged)

### Changed

- GH-381 WU4/5: [wip] [app] the mode picker (Normal / Speedrun / Hidden, three buttons or a dropdown) replaces the Speedrun switch, and a hidden run's board stays under a cover until it is tapped or a key is pressed

## [0.62.3] — 2026-12-06 (PR #392 merged)

### Changed

- [wip] [app] (PR #392) GH-381: WU3 of 5, the hidden run in the web flows: a hidden run's board stays covered and takes no input until a key or the cover reveals it. A key reveals without doing anything else, except the toolbar's digits, Tab, Escape, modifier, function and system keys (volume, media, browser, launch, menu, PrintScreen), which leave it covered. A hidden run has no Restart; after solving, focus goes to New. The cover's line is in English, German and Russian. The page still has no way to start a hidden run; WU4 and WU5 add the picker, the cover on the page and the animations.

## [0.62.2] — 2026-12-06 (PR #391 merged)

### Changed

- [wip] [app] (PR #391) GH-381: WU2 of 5, choosing the mode on the web: the flows switch between Normal, Speedrun and Hidden, with each variant's explanation, the remembered variant and its analytics. The page still shows only the Speedrun switch; the one visible change is the explanation's last sentence. WU3 to WU5 add the covered board, the picker and the animations.

## [0.62.1] — 2026-12-06 (PR #390 merged)

### Added

- [wip] [app] (PR #390) GH-381: WU1 of 5, the hidden start variant in the shared viewmodel: a speedrun can be started from a hidden variant whose board stays covered until it is revealed. Nothing in the UI yet; WU2 to WU5 add the screens and the reveal.

## [0.62.0] — 2026-12-05 (PR #388 merged)

### Added

- [user] (PR #388) GH-380: A Speedrun mode: a timer, a bigger board and your stats at the end, with an animated switch.

## [0.61.16] — 2026-12-05 (PR #387 merged)

### Added

- [wip] [app] (PR #387) GH-380: WU4 of 5, the page draws speedrun mode and switches it on: a computer's speedrun is stacked with its buttons under the board, and large text keeps Moves clear of the Speedrun switch. Players can now start a speedrun; the glide between modes follows in WU5.

## [0.61.15] — 2026-12-05 (PR #386 merged)

### Added

- [wip] [app] (PR #386) GH-380: WU3 of 4, the speedrun run itself on the web: a timer and final stats, the speedrun stats, and key hint words. The toggle is still hidden until WU4, so players see no change yet.

## [0.61.14] — 2026-12-05 (PR #385 merged)

### Added

- [wip] [app] (PR #385) GH-380: WU2 of 4, switching speedrun mode on and off in the web client. It stays off until WU4 draws the toggle, so players see no change yet. `WebGame.frame()` moved to `WebFrame.kt`.

## [0.61.13] — 2026-12-05 (PR #384 merged)

### Added

- [wip] [app] (PR #384) GH-380: WU1 of 4, speedrun mode in the shared viewmodel: a speedrun clock and time format, and a quiet return from a speedrun that keeps the save name and says so when a game can't be brought back. Nothing in the UI yet; WU2 to WU4 add the screens and the stats.

## [0.61.12] — 2026-12-05 (PR #379 merged)

### Changed

- [meta] (PR #379) GH-378: the `ship` skill is renamed to `merge-pr`, because Claude Code's built-in `/ship` shadowed it.

## [0.61.11] — 2026-12-05 (PR #377 merged)

### Fixed

- [app] (PR #377) GH-376: the dev server (`./gradlew :web:serve -t`) started from a clean checkout now serves Mordie's worker (`mordie-worker.js`), which was returning 404. `scripts/web/serve_check.sh` checks it in CI's `dev-server` job; the debrief note and a smoke-test line in `FEATURE.md` are included.

## [0.61.10] — 2026-12-04 (PR #375 merged)

### Changed

- [app] (PR #375) GH-369: WU6 of 6, the layers are enforced: `LayerBoundaryTest` reads every main source set and fails on an import that breaks the rules (domain, application, infrastructure, presentation, the composition root and `texts`), with a failing fixture per rule in `LayerRulesTest`; it runs in `./gradlew check`, so CI runs it. `docs/ARCHITECTURE.md`, the code style, the glossary and ADR-0009 describe the four layers. The code is now split into `domain`, `application`, `infrastructure` and `presentation` packages in `:shared` and `:web`, with no change in behaviour (WU1 to WU5 moved the files, 0.61.5 to 0.61.9).

## [0.61.9] — 2026-12-04 (PR #374 merged)

### Changed

- [wip] [app] (PR #374) GH-369: WU5 of 6, the web client's presentation gets its layer package: the rest of `web` is now `web.presentation` and `web.a11y`, `web.drag`, `web.qr` and `web.tutorial` are `web.presentation.a11y`, `.drag`, `.qr` and `.tutorial`; `Launch`, `Host`, `Layout` and `Main` stay in `web` as the composition root. 94 files moved with `git mv`, the 2005 tests all still run, `styles_diff.sh` shows no differences against master and `keys_check.sh` is unchanged.

## [0.61.8] — 2026-12-04 (PR #373 merged)

### Changed

- [wip] [app] (PR #373) GH-369: WU4 of 6, the web client's application and infrastructure get layer packages: `web.application` (`TutorialPreference`, `ShareTogglePreference`, `ShareLink`), `web.infrastructure.contracts` (`AppUpdates`, `AppInstall`, `Clipboard`, `PageAddress`), `web.infrastructure.storage` (was `web.storage`), `web.infrastructure.mordie` and `web.infrastructure.browser`. `safariDevice` and `installEntry` moved out of the `AppInstall` contract file into `InstallEntry.kt`, and `DomClipboard` takes the Share link field's key from `Main` instead of reading the presentation's `Focus`. 27 files moved with `git mv`, the 2005 tests all still run, `keys_check.sh` unchanged.

## [0.61.7] — 2026-12-04 (PR #372 merged)

### Changed

- [wip] [app] (PR #372) GH-369: WU3 of 6, the viewmodel gets its layer package: `viewmodel` is now `application.viewmodel` and `viewmodel.usecase` is `application.viewmodel.usecase` (the whole module is the application layer). 104 files moved with `git mv`, only `package` and `import` lines (and names in comments) changed, the 2005 tests all still run, `keys_check.sh` unchanged.

## [0.61.6] — 2026-12-04 (PR #371 merged)

### Changed

- [wip] [app] (PR #371) GH-369: WU2 of 6, storage and analytics get layer packages: `storage` is now `domain.storage` (the save and preference contracts, the `Saved*` carriers, both exceptions, `SaveNames`) and `infrastructure.storage` (the codecs and formats, `BoardLinkFormat`); `analytics` is now `infrastructure.analytics.contracts` (`AnalyticsService`) and `infrastructure.analytics` (the decorators). Files moved with `git mv`, only `package` and `import` lines (and names in comments and docs) changed, the 2005 tests all still run, `keys_check.sh` unchanged.

## [0.61.5] — 2026-12-04 (PR #370 merged)

### Changed

- [wip] [app] (PR #370) GH-369: WU1 of 6, the board and Mordie get layer packages: `board_model` is now `domain.board_model`, `mordie` is `domain.mordie`, and `BackgroundMordieSearch`, `SearchProtocol` and their tests are in `infrastructure.mordie`. Files moved with `git mv`, only `package` and `import` lines changed, the 2005 tests all still run. `docs/ARCHITECTURE.md`'s tree names the new packages (the layers narrative comes in WU6).

## [0.61.4] — 2026-12-04 (PR #368 merged)

### Added

- [test] (PR #368) GH-366: keys cases that reach the two questions the autosave made rare: a `storage=full` harness query fills `localStorage` (filler entries, helper in `modes.js`) so the autosave fails; `keys_check.sh` then covers Update's `Update to the new version?` (opens on Cancel; Escape and Cancel return to Update; OK reloads) and the tutorial replay's `Save your game first?` (Tab order, Escape), with 25 new lines in `keys_expected.txt` from 5 identical runs; no product change.

## [0.61.3] — 2026-12-03 (PR #367 merged)

### Added

- [test] (PR #367) GH-363: WU2 of 2, the headless harness waits for conditions instead of guessed times: `wait.js` (`waitFor`, and `settled`, which counts the page's own timers, frames and animations), the 24 fixed `wait(` calls and `keys.js`'s frame wait replaced, a line ending ` | UNSETTLED` when the page never goes idle (which also ends a hang after a reload) and ` | NO RELOAD` for a `wait:reload` that sees none, two more random-board shapes in `keys_check.sh`'s normaliser, `tests/keys_expected.txt` regenerated after five identical runs (`keys_check.sh` 200 s to about 150 s), and the debrief.

## [0.61.2] — 2026-12-03 (PR #365 merged)

### Added

- [wip] [test] (PR #365) GH-363: WU1 of 2, harness `lib.sh`: each query runs on a Chrome profile of its own (a shared one leaked one query's saved settings into the next), the touch variant's `sed` works with GNU and BSD `sed` (on Linux it was silently the mouse bundle) and fails loudly when the bundle has no touch rules, the server is asked instead of waited for, and `tests/test_lib.py` covers them in CI.

## [0.61.1] — 2026-11-27 (PR #364 merged)

### Added

- [meta] (PR #364) GH-359: research on listing the game in Google Play and the Apple App Store; decision recorded as ADR-0008: no store listing for now, the game stays an installable PWA.

## [0.61.0] — 2026-11-27 (PR #362 merged)

### Added

- [user] (PR #362) GH-360: Once the tutorial is done, the footer offers "Install the game": in Chrome, Edge and on Android it opens the browser's install prompt, and in Safari on iPhone, iPad and Mac it shows how to add the game.
- [non-user] (PR #362) GH-360: the install entry's detection (`safariDevice`, `installEntry`), the `install` kill switch, `app_launched.display_mode`, the harness `install=` option and the debrief.

## [0.60.0] — 2026-11-27 (PR #358 merged)

### Added

- [user] (PR #358) GH-357: The game can be installed from the browser to your home screen, dock or app list, with its own icon, and opens in its own window.
- [non-user] (PR #358) GH-357: the app icons are rendered by `scripts/web/icons/render_icons.js`; the web manifest gains a build check (`checkWebManifest`).

## [0.59.0] — 2026-11-22 (PR #356 merged)

### Added

- [user] (PR #356) GH-354: Tiles can be labelled with the letters of the Russian alphabet from before the 1918 reform, in a group of their own: 36 letters (the 35 old letters plus Й) up to 6x6, or as pairs up to 9x9, with the alphabet hint, spoken names for the old letters (ять, фита, ижица, и десятеричное) and the limit overlay.
- [non-user] (PR #356) GH-354: ADR-0004 and ADR-0005 amendments, debrief.

## [0.58.0] — 2026-11-18 (PR #353 merged)

### Added

- [user] (PR #353) GH-349: A `[ Restart ]` button after `[ New ]` (R on a computer) puts the game back to its starting arrangement, with the same size and tile labels. With moves made it asks `Save your game first?` (Cancel, Don't save, Save); a won board restarts at once. Mordie keeps his search and goes back to his opening line until his next check.
- [non-user] (PR #353) GH-349: the save question is a second dialog beside the tutorial's, sharing its title and buttons; ADR-0003 gains the R key.

## [0.57.1] — 2026-11-18 (PR #352 merged)

### Added

- [wip] [app] (PR #352) GH-349: Restart in the viewmodel and Mordie: `restartButton()` and `restartGame()`, the game's start recorded by new game, share link and load, Mordie keeping his search and going back to the game's opening line, `game_restarted` and `board_solved.restart_count`; `Mordie.kt` lost its snapshot helper to `MordieSnapshot.kt` (WU1 of 3; the page follows in WU2).

## [0.57.0] — 2026-11-18 (PR #348 merged)

### Added

- [user] (PR #348) GH-343: The tile labels ripple whenever they change, not only in the Tile labels dialog: after a share link's prompt, a new game, a load or a restore; with reduced motion on, they change at once.
- [user] (PR #348) GH-343: A move pressed while the label ripple plays waits for it and is made when it ends (the latest press only).
- [user] (PR #348) GH-343: A label that doesn't fit the board no longer shows "up to 5x5" in its row; pressing it, or reaching it with the arrow keys or Tab, shows the limit over the row without picking it.
- [non-user] (PR #348) GH-343: debrief.

## [0.56.2] — 2026-11-18 (PR #347 merged)

### Added

- [wip] [app] (PR #347) GH-343: a move pressed while the label wave plays waits for it and is made when it ends (the latest press only; a toolbar action or a drag drops it, reduced motion waits for nothing); the shift code moved out of `WebGame` into `WebShifts` (WU2 of 3; the limit bubble follows in WU3).

## [0.56.1] — 2026-11-18 (PR #346 merged)

### Added

- [wip] [app] (PR #346) GH-343: the label wave plays whenever the labels change, not only in the Tile labels dialog: a share link's prompt (and No), a new game, a load and a startup restore; on a page load or another board size the labels only fade in (WU1 of 3; moves waiting for the wave and the limit bubble follow in WU2 and WU3).

## [0.56.0] — 2026-11-18 (PR #344 merged)

### Added

- [user] (PR #344) GH-342: Changing the tile labels in the Tile labels dialog now ripples through the tiles on the board and in the preview, and switching between label groups slides smoothly; with reduced motion on, everything changes at once.
- [non-user] (PR #344) GH-342: debrief; review decisions are asked as pop-up questions, and motion changes get a recorded clip when the user is away.

## [0.55.0] — 2026-11-18 (PR #340 merged)

### Added

- [user] (PR #340) GH-338: The page autosaves the game to `Autosave_<label scheme>_<size>` when it is left; Update, a share link and the tutorial replay autosave first and ask only if that fails.

## [0.54.1] — 2026-11-17 (PR #337 merged)

### Added

- [meta] (PR #337) GH-336: MIT license, a third-party notices file (Apache-2.0 libraries in the web bundle) and a License section in the README.

## [0.54.0] — 2026-11-17 (PR #335 merged)

### Added

- [user] (PR #335) GH-332: The new [ Hint ] button, between Give Up and Tutorial, opens the alphabet of the letter tile labels (Latin, Cyrillic or Greek) with the letters the board uses highlighted; key 8 opens it on a computer, and the tutorial replay moves from 8 to 9.
- [non-user] (PR #335) GH-332 debrief: the alphabet hint's knowledge-base entry, and its workflow notes.

## [0.53.1] — 2026-11-17 (PR #334 merged)

### Added

- [wip] [app] (PR #334) GH-332: the alphabets of the letter tile labels, which letters a board uses, and the alphabet hint's screen view and texts, not shown yet (WU1 of 2; the Hint button and its dialog follow in WU2).

## [0.53.0] — 2026-11-17 (PR #330 merged)

### Added

- [user] (PR #330) GH-322: Tiles can be labelled with Greek letters or Greek letter pairs.
- [non-user] (PR #330) GH-322: FEATURE.md says what to send a user who is away from keyboard: every screenshot and file the PR touches, sent as soon as the PR is open, with the manual checklist kept in the PR.

## [0.52.0] — 2026-11-17 (PR #327 merged)

### Added

- [user] (PR #327) GH-323: The Tile labels dialog groups the labels by alphabet: Numbers, Numbers from 0, Latin letters and Cyrillic letters open one at a time, each with two schemes side by side, and a strip of tiles previews the marked scheme.
- [non-user] (PR #326) GH-323 WU0: scenarios for the label groups, as stubs.
- [non-user] (PR #327) GH-323 WU1: the grouped Tile labels dialog, with its styles in their own labels.css.

## [0.51.0] — 2026-11-17 (PR #321 merged)

### Added

- [user] (PR #321) GH-313: Tiles can be labelled with Cyrillic letters or Cyrillic letter pairs.
- [non-user] (PR #320) GH-313 WU1: save codec reads several versions of the packed format; a save from a newer version gets its own message.
- [non-user] (PR #321) GH-313 WU2: Cyrillic letters and letter pairs as tile labels, switched on.

## [0.50.0] — 2026-11-17 (PR #318 merged)

### Added

- [user] (PR #318) GH-275: You can play in German or Russian: the game follows your browser's language, and a picker in the top right corner switches it.
- [non-user] (PR #315) GH-275 WU1: Russian texts and per-language test snapshots.
- [non-user] (PR #316) GH-275 WU2: German texts and per-language test snapshots.
- [non-user] (PR #317) GH-275 WU3: language mechanism: the page follows the browser's language and remembers a pick.
- [non-user] (PR #318) GH-275 WU4: language picker in the top right corner; a click on a language toggle gives the board focus; the picker's focus ring shows only for the keyboard.

## [0.49.0] — 2026-11-16 (PR #312 merged)

### Changed

- [meta] (PR #312) GH-311: `serve_lan.sh` prints the phone's address and QR code again after each new build it serves, so the phone is one scan from the latest commit; the address and code also print at start-up as before.

## [0.49.0] — 2026-11-16 (PR #310 merged)

### Changed

- [user] (PR #310) GH-274: The game's texts are friendlier and more consistent, and Mordie no longer contradicts himself.
- [non-user] GH-274: every English text lives in the :shared:texts module and is read through texts(); the tests assert on text keys; an avoid-word test guards the wording.

## [0.48.1] — 2026-11-16 (PR #304 merged)

### Fixed

- [user] (PR #304) GH-303: On a phone, no copy highlight shows in the corner of the page after shifting any more.
- [non-user] GH-303: user-select and touch-callout rules moved from .app to body, so the live region and footer are covered too; the save dialog's input still takes text.

## [0.48.0] — 2026-11-16 (PR #302 merged)

### Added

- [user] (PR #302) GH-290: On a computer, the tutorial now shows three ways to make each shift: drag it, click its arrow, or press the keys, named for your chosen hand and following your selected tile. (WU0 #301, WU1 #302).
- [non-user] GH-290: tutorial_step_completed gains input (drag, click or key); new TutorialWays, KeyHints.selectKeys/shiftKeys, Guidance.ways; short-window bubble rules in tutorial.css; the spec and glossary are in the same PR.

## [0.47.0] — 2026-11-16 (PR #300 merged)

### Added

- [user] (PR #300) GH-289: Replay the tutorial any time from the new Tutorial button next to Give Up, with an offer to save your game first.
- [app] (PR #300) GH-289: the Tutorial row in the Give Up area, and the save-first offer before a replay (WU2 #300).

## [0.46.1] — 2026-11-16 (PR #299 merged)

### Fixed

- [user] (PR #299) GH-289: Keyboard focus no longer jumps to the start of the page when the screen changes behind an open dialog. (WU1 #299).
- [non-user] GH-289: every dialog button has a data-focus key, fallbackFocus falls back to the open dialog's default control, harness wait: step.

## [0.46.0] — 2026-11-16 (PR #297 merged)

### Added

- [user] (PR #297) GH-288: On a first visit, Mordie walks you through a short game: shifting a row, rows going round, what a move is, and a column. Skip any time. (WU1 #295, WU2 #296, WU3 #297).
- [non-user] GH-288: the tutorial's panel and highlight (DomGuidance.kt, tutorial.css), switched on in Main.kt; harness mode=tutorial; panel buttons fall back for focus; the spec and glossary are in the same PR.

## [0.45.2] — 2026-11-16 (PR #296 merged)

### Added

- [wip] [app] (PR #296) GH-288: the tutorial's flow, switched off on the site (WU2 of 3; the panel and switching it on follow in WU3).

## [0.45.1] — 2026-11-16 (PR #295 merged)

### Added

- [wip] [app] (PR #295) GH-288: the tutorial's board and rules, not shown yet (WU1 of 3; the screens, spec and glossary follow in WU2 and WU3).

## [0.45.0] — 2026-11-15 (PR #293 merged)

### Changed

- [user] (PR #293) GH-287: Drop the Mouse/Keyboard mode choice: a computer shows and does everything together, and the selection's outlines follow the last input (WU1 #292, WU2 #293).

## [0.44.4] — 2026-11-15 (PR #292 merged)

### Changed

- [wip] [app] (PR #292) GH-287: the Mouse/Keyboard mode choice is dropped: a computer shows and does everything, and in Controls the OK button puts focus on the board (WU1 of 2; the spec and glossary follow in WU2).

## [0.44.3] — 2026-11-15 (PR #286 merged)

### Changed

- [user] (PR #286) GH-282: on phones, Mordie checks much faster whether its answer is the shortest: the exact search now also cuts by a small table of exact distances for the first row and one more tile, built in the background beside the search. Same answers, about 15 times fewer steps on the ticket's board (desktop: proven at 11 moves in 1.2 s, was 5.6 s).
- [non-user] (PR #286) GH-282 (WU2): `PatternDatabase` (a 1 MiB table, 32 symmetric lookups, built in slices by `BestSolutionSolver`), `IdaStarSolver.usePatterns`, and the first slice of `BackgroundMordieSearch` ends once the first answer exists, so the table's allocation can't delay it. Debrief: FEATURE.md step 4 says to run CI's own commands locally, and ship polls on a pending check.

## [0.44.2] — 2026-11-15 (PR #285 merged)

### Changed

- [wip] [app] (PR #285) GH-282: the exact search spends less per node (same results, about twice as fast on desktop).

## [0.44.1] — 2026-11-15 (PR #284 merged)

### Changed

- [meta] (PR #284) GH-283: `serve_lan.sh` follows each commit while it runs: every 15 s it compares `HEAD`, rebuilds after a new commit, checkout or amend, and swaps the new bundle in with one rename, so a fix is re-checked on the phone with a reload instead of a restart. A failed build keeps the old bundle and says `still serving <commit>`; the server sends `Cache-Control: no-cache`; `SERVE_LAN_BIND` sets the address to serve on.

## [0.44.0] — 2026-11-15 (PR #281 merged)

### Added

- [user] (PR #281) GH-272: the Share dialog has an `Include my progress` toggle (moves made, solved or gave up), and your friend's Mordie opens by telling them how you did. Off by default, remembered, and dimmed until you have made a move.
- [non-user] (PR #281) GH-272 (WU2): the harness's `share` mode makes a move first, and keys_check gets queries for the progress toggle.

## [0.43.2] — 2026-11-15 (PR #280 merged)

### Added

- [wip] (PR #280) GH-272 (WU1): a share link can carry the sender's progress (`&p=`: not solved yet, solved or gave up, with the move count), and opening one makes Mordie's opening line say how the friend did, for shifts 0-4. Unreadable progress is ignored without a word, and `shared_board_opened` gets `progress`. Nothing builds such a link yet; the Share dialog's toggle is WU2. ADR-0005 is amended; the harness gets mode=shared-progress.

## [0.43.1] — 2026-11-15 (PR #278 merged)

### Fixed

- [user] (PR #278) GH-277: in keyboard mode the board keys work right after starting a new game, loading one or saving: focus goes to the board instead of staying on New, Load or Save.
- [ci] (PR #278) GH-277: the Python jobs run on 3.12 only: `ubuntu-latest` is now Ubuntu 26.04, which has no Python 3.9, so every `(3.9)` job failed before running a test.

## [0.43.0] — 2026-11-15 (PR #276 merged)

### Added

- [user] (PR #276) GH-273: Mordie's solution screen now starts with how your game went: "You gave up after 14 moves." or "You solved it in 14 moves.", in saves too.

## [0.42.0] — 2026-11-15 (PR #270 merged)

### Added

- [user] (PR #270) GH-267: the Share dialog has an `Include my tile labels (<scheme>)` toggle. On, the link carries the labels shown on the board, and a receiver is asked whether to use them for that game. Off by default, remembered.
- [non-user] (PR #270) GH-267 (WU2): the harness gets a keys_check query for the toggle, and its styles move to their own `toggle.css`.

## [0.41.1] — 2026-11-14 (PR #269 merged)

### Added

- [wip] (PR #269) GH-267 (WU1): a share link can carry the sender's tile labels (`&l=`), and opening one asks whether to use them for this game, with the sender's labels previewed behind the prompt. Nothing builds such a link yet; the Share dialog's toggle is WU2. ADR-0005 is amended; the harness gets modes.js and mode=shared-labels.

## [0.41.0] — 2026-11-14 (PR #268 merged)

### Changed

- [test] (PR #268) GH-267 (WU0): scenario stubs for sharing tile labels in the share link, plus the analytics plan and the Shared labels glossary term.

## [0.41.0] — 2026-11-08 (PR #266 merged)

### Added

- [user] (PR #266) GH-262: the game opens and plays without a connection once you've opened it online. The footer tells you when a new version is ready, with a bold underlined Update link. Update reloads at once, or asks first when there is unsaved progress. Saves are untouched, and a new version is never applied by itself.
- [app] (PR #266) GH-262: the page registers `offline-worker.js` and follows the waiting worker. `AppUpdates`, `WebUpdateFlows` and `DomAppUpdates` carry the update state; `WebGame` is split, and its dialog code moves into `WebDialogFlows`.
- [non-user] (PR #266) GH-262 (WU2): the harness sets `update=ready`; `serve.py` returns 404 for a variant with no worker. The debrief adds a `/note stop` "Where we stopped" section for handoffs between sessions.
## [0.40.1] — 2026-11-08 (PR #264 merged)

### Added

- [wip] (PR #264) GH-262 (WU1): the offline worker and its build, not registered by the page yet. The new `:web:offline` module builds `offline-worker.js`; `generateOfflineManifest` lists the shipped files with their hashes and `checkOfflineManifest` fails the build when the list and the distribution disagree; the web harness gets `mode=offline`.

## [0.40.0] — 2026-11-08 (PR #263 merged)

### Changed

- [test] (PR #263) GH-262 (WU0): scenario stubs for offline play and the update notice, plus the analytics plan and the Update notice glossary term.

## [0.40.0] — 2026-11-08 (PR #261 merged)

### Changed

- [user] (PR #261) GH-260: on 5x5 and bigger boards, Mordie no longer keeps searching for a shorter solution in the background, so a game there stays light on your device. Its answer comes as quickly as before.
- [app] (PR #261) GH-260: `BestSolutionSolver` skips the exact search on 5x5 and bigger; the exact search runs only on 3x3 and 4x4.
- [non-user] (PR #261) GH-260: `BestSolutionSolver.done` is set once the solver is done, and the background search ends with it.

## [0.39.1] — 2026-11-08 (PR #259 merged)

### Changed

- [meta] (PR #259) GH-258: the curfew block message says to create `.claude/curfew.env`, and `curfew.sh` creates that file when it is missing (with the curfew hours in it) instead of only naming it.

## [0.39.0] — 2026-11-06 (PR #254 merged)

### Added

- [user] (PR #254) GH-251: you can delete a save from the Load and Restore lists, after a confirmation. Each save has a trash icon; it opens "Delete 'foo'?" with focus on Cancel (Escape cancels too). After a delete the list shows again with focus on the next save's trash icon. Deleting the last save returns to the game, or at startup opens the new-game size picker. A corrupted or unsolvable save can be deleted too.
- [non-user] (PR #254) GH-251 (WU2/2): WebDialog.DeleteSave and a Load loop in WebDialogFlows shared by Load and the restore dialogs; WebModal.ask(leadsOn) skips the dialog-less frame between chained dialogs; Focus.SaveChoice/DeleteSave/DeleteCancel replace FirstSave; the harness page takes saves=, corrupt= and restore=1; 13 web scenarios cover the flows. GH-251 is complete (WU0 #252, WU1 #253, WU2 #254).

## [0.38.1] — 2026-11-06 (PR #253 merged)

### Changed

- [wip] (PR #253) GH-251 (WU1/2): the viewmodel can delete a save and tracks it. SaveRepository.delete and KeyValueStore.remove (a corrupted save goes too), GameViewModel.deleteSave and the save_deleted event, SaveInfo.analyticsState, and startup_restore_decision reports all_deleted when every save on offer was deleted. No dialog offers it yet (WU2), so nothing a player sees changes.

## [0.38.1] — 2026-11-06 (PR #252 merged)

### Changed

- [test] (PR #252) GH-251 (WU0): scenario stubs for deleting saves from the Load and restore dialogs.

## [0.38.1] — 2026-11-05 (PR #249 merged)

### Added

- [meta] (PR #249) GH-248: a soft curfew warns, in the terminal and to Claude, at :00, :15, :30 and :45 in the hour before the hard curfew, once per mark a day and firmer each time; at the last mark Claude steers toward wrapping up and the warning says when the block ends. A `CURFEW_START` or `CURFEW_END` that is not an hour now switches both curfews off instead of blocking every prompt.

## [0.38.0] — 2026-11-02 (PR #247 merged)

### Added

- [user] (PR #247) GH-243: sharing a board with a link is done. A Share button (key 7 in keyboard mode) opens "Share this board" with the link to the board Mordie started from (or the current board when the start is unknown), a QR code in the app's colours, and Copy link ("Copied!", with a selected-field fallback when the browser refuses the clipboard). Opening such a link starts that board as a fresh game; bad links show a notice.

## [0.37.3] — 2026-11-02

### Changed

- [wip] (PR #246) GH-243 WU2: opening a share link. A #b= link at startup starts that board at once (no restore prompt or size picker, a fresh Mordie race, the player's own labels, status "Started a shared 5x5 board."), and a link pasted into an open tab starts at once or, over unsaved moves, asks "Open the shared board?" first; a bad link shows "Can't open this board". Adds GameViewModel.newGameFrom, PageAddress, WebShareFlows, the shared_board_opened event and ADR-0005; the Labels intents moved into WebLabelsDialog. No Share button yet (WU3).

## [0.37.2] — 2026-11-02 (PR #245 merged)

### Changed

- [wip] (PR #245) GH-243 (WU1/3): the encoders behind sharing a board with a link are added: a board as a short code (`storage.BoardLinkFormat`), a QR code encoder with its SVG path (`web.qr`), and share links built and read (`web.ShareLink`). Nothing in the page uses them yet, so nothing a player sees changes.

## [0.37.1] — 2026-11-02 (PR #244 merged)

### Changed
- [test] (PR #244) GH-243 (WU0): scenario stubs for sharing a board with a link (opening a link, the Share dialog), plus the analytics plan and the Share link glossary term.

## [0.37.1] — 2026-11-02 (PR #242 merged)

### Changed

- [non-user] (PR #242) GH-241: the text save format is marked deprecated (`TextSaveFormat`, `@Deprecated`); it is still read, so saves in the old text format keep loading and nothing a player sees changes. ARCHITECTURE, PRODUCT_SPEC (Feature 4) and ADR-0004 describe the deprecation.

## [0.37.0] — 2026-11-02 (PR #240 merged)

### Changed

- [user] (PR #240) GH-237: Saves are written in a compact packed format: a short run of characters instead of readable text, so even a 9x9 game with Mordie's whole solution fits in under 1 KB. Saves in the old text format still load; an older build can't read a newer save.
- [non-user] (PR #240) GH-237 (WU2/2): SaveFileCodec.encode writes the packed format only; the text format is read-only (TextSaveFormat), and the browser save repository, the save scenarios and the fuzz tests cover the new format.

## [0.36.2] — 2026-11-02 (PR #239 merged)

### Changed

- [wip] (PR #239) GH-237 (WU1/2): the packed save format (a marker, then base64url of a bit stream; boards as Lehmer codes, the solution last) is added and read by SaveFileCodec.decode, beside the old text format; nothing writes it yet, so no save changes.
- [non-user] (PR #239) GH-237 (WU1/2): SaveFileCodec splits into TextSaveFormat, PackedSaveFormat, SaveRules and SaveBits in shared/storage; the new tests include a fuzz test over damaged saves.

## [0.36.1] — 2026-11-02 (PR #238 merged)

### Changed

- [meta] (PR #238) GH-220: research on a smaller save format. A 9x9 save is about 2.1 KB as text, 72% of it Mordie's solution; a marker character plus base64url of a bit-packed stream (boards as Lehmer codes, moves as one number each, the solution last) brings every size under about 610 characters, while deflate and entropy coding gain nothing worth their code. Adds ADR-0004 (proposed) and the follow-up ticket GH-237.

## [0.36.0] — 2026-11-02 (PR #236 merged)

### Changed

- [user] (PR #236) GH-225: Mordie now plays 6x6 and the very large 7x7 to 9x9 boards too: Give Up, its lines and endings, and Mordie's solution work on every size, and saves of those sizes keep Mordie's answer.
- [non-user] (PR #236) GH-225: the sit-out is gone (Mordie.MAX_SIDE, sitOut, SitsOut, MordieHooks.tooBig); a loaded board already played on with no Mordie data is still sat out through clear(); the solution screen's CSS gives the board more room on a 320x568 portrait phone and fits a landscape SE (568x320) with a 5x5 or bigger board; the harness no longer skips solution cases.

## [0.35.0] — 2026-11-02 (PR #235 merged)

### Changed
- [user] (PR #235) GH-224: Saved games keep Mordie's best answer so far: loading one picks up where Mordie left off, and a won game reloads with the right ending.
- [non-user] (PR #235) GH-224 (WU2/2): loading an unproven save starts only the exact search, above R and from the kept solution (the fast solver is skipped); the search factory, the worker protocol and BestSolutionSolver carry the kept solution, and the GH-222 downgrade-to-searching is gone.

## [0.34.1] — 2026-11-01 (PR #234 merged)

### Changed
- [wip] (PR #234) GH-224 (WU1/2): saves keep whether Mordie's answer is proven shortest (line 9, `unproven <R>`); a solved save reloads with the right ending.

## [0.34.0] — 2026-11-01 (PRs #232, #233 merged)

### Changed
- [test] (PR #233) GH-224 (WU0): scenario stubs for saves keeping Mordie's best solution, plus the analytics notes for the ticket.
- [user] (PR #232) GH-228: The terminal version is gone: Mordovorot is played in the browser.
- [non-user] (PR #232) GH-228 (WU4/4): the docs, the product spec and the analytics catalogue describe a browser-only project; Features 3, 5, 6 and 7 are retired, the dead analytics events and values are marked "Retired — GH-228", and docs/glossary/TERMINAL.md is deleted.
- [non-user] (PR #229–#231) GH-228: the terminal app, its tests and the terminal-only code in the shared modules (Exit, launch flags, mode switching) are removed.

## [0.33.3] — 2026-11-01 (PR #231 merged)

### Changed
- [wip] (PR #231) GH-228 (WU3/4): remove the terminal-only code from the shared modules (Exit hook, Exit prompts, launch-flag parameters, terminal row helpers).

## [0.33.2] — 2026-11-01 (PR #230 merged)

### Changed
- [wip] (PR #230) GH-228 (WU2/4): the terminal app is deleted (src/, the TUI, GameSession, file repositories and their tests); the root project now only aggregates shared/ and web, and the run commands, README and skill config point at the browser. Terminal code in shared/* goes in WU3, the docs in WU4.

## [0.33.1] — 2026-11-01 (PR #229 merged)

### Changed
- [wip] (PR #229) GH-228 (WU1/4): the shared viewModel tests (save/load, startup restore, current save name, queries, unsolvable load, message ordering) move from the terminal app's tests into shared/viewmodel, so the terminal can be removed in WU2 without losing coverage. No app change.

## [0.33.0] — 2026-11-01 (PR #227 merged)

### Changed
- [user] (PR #227) GH-223: Mordie now says when its answer may not be the shortest: `Found one in N moves, but maybe there's a shorter one! Can you beat it?`. When the exact search finds a shorter solution, it announces `Wait, I found a shorter one: N moves now! Can you beat it?`. Beating an answer that was not proven shortest has its own ending, `You beat me! N moves vs your M. Mine may not have been the shortest.`; `Are you a machine?` stays for a proven answer.
- [non-user] (PR #227) GH-223: `Mordie.onShift` returns a `MordieCheck` (`Revealed` / `Shortened`); new `MordieLine.FoundUnproven` / `Shorter` and `MordieResult.BEAT_MORDIE`; new analytics event `mordie_shorter_found` and `board_solved.mordie_result` value `beat_mordie` (see `docs/ANALYTICS_EVENTS.md`); the terminal reserves Mordie's rows for the unproven line, and the web's very short landscape panel keeps three lines for Mordie.

## [0.32.0] — 2026-11-01 (PR #226 merged)

### Changed
- [user] (PR #226) GH-222: Mordie now runs a fast search alongside the exact search and keeps the best solution found so far. Give Up is available from the first check on every board size, 5x5 included. Mordie lowers its move count when the exact search finds a shorter solution. A solution not yet proven shortest is saved as still searching. Until GH-223, some wording may name a fast, longer move count.
- [non-user] (PR #226) GH-222: BestSolutionSolver keeps the best of the fast solver and the exact search; `giveUp` freezes the best answer; analytics events carry a proven flag (see the GH-222 note in `docs/ANALYTICS_EVENTS.md`).

## [0.31.0] — 2026-11-01 (PR #221 merged)

### Changed
- [user] (PR #221) GH-218: In the browser, Mordie keeps thinking while the tab is in the background, and the page stays smoother while it thinks.

## [0.30.5] — 2026-11-01 (PR #219 merged)

### Changed
- [app] (PR #219) GH-213: ThreeCycleSolver, a fast steppable solver for Mordie in `shared/mordie`, runs alongside the exact search (see GH-116 research). Adds the ARCHITECTURE entry, the glossary rows and the measurements note.

## [0.30.4] — 2026-11-01 (PR #217 merged)

### Changed
- [meta] (PR #217) GH-211: research on where and when Mordie thinks. Recommends running the browser's search in a Web Worker at today's 10 ms / 10 ms duty cycle: it keeps about 100% of its speed in a hidden tab in Firefox (the page's loop falls to about 2%) and about 20% in Safari (the page's loop falls to 1% or less). Kotlin/Wasm and shared-memory threads are not recommended. Adds the Web hosting section to CONSTRAINTS, the RESEARCH.md countdown rule for checks that need the user's browser, and the GH-211 note.

## [0.30.3] — 2026-11-01 (PR #212 merged)

### Changed
- [meta] (PR #212) GH-116: research on Mordie's fast solvers. Recommends an Amano-style 3-cycle solver in `shared/mordie`, run alongside the exact search; the Shell-sort and table-based IDA* options are not recommended. Adds the Backend section to CONSTRAINTS, the Exact search and Fast solver glossary rows, the one-question-per-ticket rule in RESEARCH.md, and the GH-116 debrief note.

## [0.30.2] — 2026-10-31 (PR #210 merged)

### Changed
- [meta] (PR #210) GH-187: the glossary is split into per-domain files under `docs/glossary/`, with `docs/GLOSSARY.md` as the index; brief, ship, checkup, onboard and AGENTS.md point at the split files; six stale definitions are brought in line with the spec; the GH-187 debrief note.

## [0.30.1] — 2026-10-31 (PR #209 merged)

### Changed
- [test] (PR #209) GH-186: the web harness skips the solution screen where Mordie sits out (6x6 today) with a `SKIP … (no Mordie)` line instead of shifting for 32 s.

## [0.30.0] — 2026-10-31 (PR #208 merged)

### Added
- [user] (PR #208) GH-207: The browser game offers very large boards, 7x7 to 9x9, in their own section of the New game dialog.

## [0.29.2] — 2026-10-31 (PR #206 merged)

### Changed
- [app] (PR #206) GH-201: the web's screen-reader and focus code is untangled from the game code. `web.a11y` no longer imports the game's types (Focus and the page's fallback focus move to web, Escape-to-cancel moves out of the key listener), and the board grid and every ARIA write now live in `web.a11y`. Boundary tests pin both rules. No behaviour change.

## [0.29.0] — 2026-10-31 (PR #204 merged)

### Added
- [user] (PR #204) GH-200: Keyboard play on non-Latin keyboard layouts. On the web any non-Latin layout plays by key position; the terminal knows Ukrainian and Russian, and its Save names accept Cyrillic.

## [0.28.1] — 2026-10-31 (PR #203 merged)

### Changed
- [app] (PR #203) GH-179: the screen-reader announcer, focus-ring styles and dialog focus code move from the web keyboard code into a new `web.a11y` package. No behaviour change.

## [0.28.0] — 2026-10-30 (PR #199 merged)

### Added
- [user] (PR #199) GH-171: Web: keyboard play, now on the public site. Keyboard mode and the Controls dialog (mode and layout remembered), digits for the toolbar, a selected tile with select and shift keys in both layouts, key hints, the solution screen's keys, and for screen readers `Now <tile>` after a shift and 0 to read the board. Letter keys need a Latin keyboard layout (GH-200).

## [0.27.3] — 2026-10-30 (PR #198 merged)

### Changed
- [wip] (PR #198) GH-171: Web: the board from the keyboard (selection, select and shift keys, outlines, key hints), on localhost only until the ticket's last WU (WU3/4).

## [0.27.2] — 2026-10-30 (PR #197 merged)

### Changed
- [wip] (PR #197) GH-171: Web: the Controls dialog and digit toolbar, on localhost only until the ticket's last WU (WU2/4).

## [0.27.1] — 2026-10-30 (PR #196 merged)

### Changed
- [wip] (PR #196) GH-171 (WU1/4): the terminal's keyboard key logic moves to shared code (`Direction`, `TileSelection`, the new `KeyScheme`), so the web can use it from WU2. The terminal behaves the same.

## [0.27.0] — 2026-10-30 (PR #194 merged)

### Added
- [user] (PR #194) GH-170: terminal keyboard mode on the new keyboard scheme (ADR-0003): one selected tile (reverse video, its row pale yellow, its column light grey), digits 1-6 for the toolbar and Esc for Exit, and the Controls dialog (`[ Controls 6 ]` / 6 in both modes) to pick the input mode and the keyboard layout. The left-handed layout selects with H/J/K/L or the arrows and shifts with A/D (row) and W/S (column); it is remembered in saves/preferences. Left-handed solves send board_solved without shift_keys.

## [0.26.4] — 2026-10-30 (PR #193 merged)

### Changed
- [wip] (PR #193) GH-170 (WU2/4): the terminal's Controls dialog replaces the mode switch: `[ Controls 6 ]` / 6 in both modes opens it with Play with (Mouse / Keyboard) and the key list; OK with the other mode marked switches mode keeping the game, Cancel/Escape change nothing. New analytics: screen_controls_dialog, dialog_cancelled {controls}, input_mode_switched trigger controls_dialog.

## [0.26.3] — 2026-10-29 (PR #192 merged)

### Changed
- [wip] (PR #192) GH-170 (WU1/4): terminal keyboard mode selects one tile: W/A/S/D move it, H/L and ←/→ shift its row, K/J and ↑/↓ its column; the tile is drawn in reverse video with its row pale yellow and its column light grey. Digits replace the F-keys on the toolbar (1 New, 2 Save, 3 Load, 4 Labels, 5 Give Up, 6 mode switch until WU2's Controls dialog), and the solution screen adds H/L and K/J.

## [0.26.2] — 2026-10-29 (PR #190 merged)

### Changed
- [meta] (PR #190) GH-189: a Controls dialog and a left-handed layout, recorded as an amendment to ADR-0003; the glossary gains the controls and handedness terms; the GH-189 debrief note.

## [0.26.1] — 2026-10-29 (PR #188 merged)

### Changed
- [meta] (PR #188) GH-169: one keyboard scheme for the terminal and the web, recorded in ADR-0003; the glossary gains the keyboard-scheme terms; the GH-169 debrief note.

## [0.26.0] — 2026-10-29 (PR #185 merged)

### Changed
- [user] (PR #185) GH-168: The web game's text follows the text size set in your browser or on your phone, and the page scrolls when it no longer fits.

## [0.25.2] — 2026-10-28 (PR #184 merged)

### Changed
- [wip] (PR #184) GH-168 WU2: the web layout gives way to larger text: past 16px tiles the page scrolls vertically, button rows wrap, and the columns beside the board in landscape never squeeze it below 16px tiles. No change at the standard text size.

## [0.25.1] — 2026-10-28 (PR #183 merged)

### Added
- [wip] (PR #183) GH-168 (WU1/3): the web harness measures the game at a larger browser font size: `measure.sh` and `styles_diff.sh` take `--text-size=<percent>` (50-400, set in the throwaway Chrome profile), and `fit=scroll` checks a page allowed to scroll at larger text (nothing past a side, no sideways scroll, labels inside their tiles, tiles at least 16px).

## [0.25.0] — 2026-10-28 (PR #181 merged)

### Added
- [user] (PR #181) GH-167: Screen readers can read the web board: the tiles as a grid, and a Read board button that says it row by row, letters in the phonetic alphabet.
- [non-user] The words live in `Announcements.board`; the DOM grid is `DomBoardGrid.kt`; `report=keys` hears the cells as said, and a Letters flow in `keys_check.sh`.

## [0.24.0] — 2026-10-26 (PR #178 merged)

### Added
- [user] (PR #178) GH-166: screen readers in the browser game now announce shifts, drags, the win, status messages, new games, loads and the solution screen's steps. Announcements are polite and don't move focus. Mordie is never read.
- [non-user] The wording lives in `Announcements.kt`; `WebState.announcement` feeds a `#announcer` polite live region through `DomAnnouncer`; `WebDialogFlows` is split out of `WebGame`; `ShowMessage.loadedSave` and `SolutionState.moves` carry the load and solution data; `report=keys` prints `said`.

## [0.23.1] — 2026-10-26 (PR #177 merged)

### Changed
- [user] (PR #177) GH-165: the browser game's text, buttons and tile labels are easier to read. They meet WCAG AA contrast in light and dark, and dark mode uses the same paler tiles with near-black labels.
- [non-user] The colours moved to `palette.css`; `ColourContrastStylesTest` checks every contrast pair and every tile of every board.
- [meta] The GH-165 debrief: brief offers a primer for concepts new to the project, and plan proposes a Research WU.

## [0.23.0] — 2026-10-26 (PR #176 merged)

### Added
- [user] (PR #176) GH-164: in the browser game, a button pressed from the keyboard keeps focus after the page updates, instead of focus jumping back to the start of the page. When the button goes away or can't be pressed any more (a winning arrow, the first or last solution step), focus moves to the next sensible button, and holding Enter presses a button only once.
- [non-user] The focus fallbacks live in `fallbackFocus` (`web/src/commonMain/kotlin/web/PageFocus.kt`); `Focus` gains the arrows, Prev and Restart; the keyboard harness gains an `R-` (held key) step and four new `keys_check.sh` flows.
- [meta] FEATURE.md step 10.0: manual checklists as numbered steps, one action per line, naming the browser; the GH-164 debrief note.

## [0.22.1] — 2026-10-26 (PR #175 merged)

### Added
- [test] (PR #175) GH-174: the web harness gains `report=keys`, which plays keys and clicks against the game in headless Chrome and reports, after each, where focus is, its role and accessible name, the open dialog, the focus ring and what is `inert`; `scripts/web/harness/keys_check.sh` plays GH-163's dialog flows and diffs them against `tests/keys_expected.txt` (exit 0 as expected, 1 differences, 2 a failed build or timeout).
- [meta] FEATURE.md step 10.0 points to `report=keys` and `keys_check.sh`; the GH-174 debrief note.

## [0.22.0] — 2026-10-25 (PR #173 merged)

### Added
- [user] (PR #173) GH-163: dialogs in the browser game work from the keyboard. When a dialog opens, focus goes to its first control; Tab and Shift+Tab stay inside it; Escape does what its Cancel button does; and the game behind it doesn't respond until it closes. Typing with an input method and holding Escape no longer dismiss a dialog by accident.

## [0.21.1] — 2026-10-25 (PR #172 merged)

### Added
- [test] (PR #172) GH-162: a guard test keeps the web's reduced-motion rule in place, so every web animation and transition still stops when the system asks for reduced motion, and no stylesheet can outrank that rule. The game itself is unchanged.

## [0.21.0] — 2026-10-25 (PR #161 merged)

### Added
- [user] (PR #161) GH-160: 6x6 boards in the terminal game and the browser. Mordie sits 6x6 out for now ("6x6 is too much for me, you're on your own!") and Give Up isn't shown there. Letters labels only go up to 5x5, so a 6x6 board shows numbers instead and keeps your choice for smaller boards; a 6x6 save with Letters asks you to pick other labels.
- [non-user] serve_lan.sh rebuilds the web bundle when it isn't from the current commit; /plan now checks touched files against the size guideline.

## [0.20.8] — 2026-10-25 (PR #159 merged)

### Added
- [test] (PR #159) GH-156: `scripts/web/harness/styles_diff.sh` compares every element's computed styles in the branch's web build against a master build, case by case, and lists each element whose styles differ, with old and new values; repeated changes are folded and the entries numbered. It builds both bundles itself (the master bundle is rebuilt when master moves), and exits 0 when nothing differs, 1 when something does, 2 on error.
- [non-user] The phone-fit harness folder is renamed to `scripts/web/harness/`; `measure.sh` shares its code through `lib.sh`, and `harness.html` gains `report=styles`.
- [ci] The tests workflow gets a `web_harness` job.
- [meta] The workflow docs point to the harness, and FEATURE.md gains a "Sizing the choice" rule (GH-156 debrief).

## [0.20.7] — 2026-10-25 (PR #158 merged)

### Changed
- [user] (PR #158) GH-149: on phones and tablets, pinching no longer zooms the web game's page, and tapping into the save name no longer zooms in either; desktop zoom still works.
- [meta] The plan skill shows a plan summary and each decision in the session before asking (GH-149 debrief).

## [0.20.6] — 2026-10-24 (PR #157 merged)

### Fixed
- [user] (PR #157) GH-148: on phones held sideways, the web game now fits the screen with no scrolling; the board shrinks to fit beside the controls, and small phones get a tighter layout.
- [non-user] The phone-fit rules move to their own sheet, fit.css; the phone-fit harness checks every edge and has a landscape preset; serve_lan.sh runs under macOS's bash 3.2 and prints a QR code when qrencode is installed.

## [0.20.5] — 2026-10-24 (PR #155 merged)

### Changed
- [app] (PR #155) GH-153: the web client's styles.css is split into styles.css, board.css, dialogs.css and solution.css (linked in that order), every rule moved verbatim; the game looks and behaves the same.

## [0.20.4] — 2026-10-24 (PR #154 merged)

### Fixed
- [app] (PR #154) GH-152: the Kotlin/JS build tools' lockfile now locks patched body-parser 2.4.0 (webpack dev server) and fast-uri 3.1.9 (webpack's ajv) (Dependabot alerts #5–#9). Build tooling only; the game and web.js are unchanged.

## [0.20.3] — 2026-10-24 (PR #151 merged)

### Fixed
- [user] (PR #151) GH-147: on phones held upright the web game now fits the screen with no scrolling — the tiles shrink to fit, the toolbar stays on one row and the footer is one short line.

## [0.20.2] — 2026-10-24 (PR #146 merged)

### Fixed
- [user] (PR #146) GH-145: on touch screens a double tap no longer zooms the page and text no longer gets selected or shows the iOS long-press callout on the board; pinch-zoom still works, and the save name field stays editable.

## [0.20.1] — 2026-10-24 (PR #144 merged)

### Fixed
- [app] (PR #144) GH-137: the Kotlin/JS test runner's mocha now gets patched serialize-javascript 7.1.4 and diff 8.0.4 through yarn resolutions in the root build script (Dependabot alerts #1–#3); the withdrawn braces advisory (#4) is dismissed. Build tooling only; the game and web.js are unchanged.

## [0.20.0] — 2026-10-24 (PR #143 merged)

### Added
- [user] (PR #143) GH-139 (WU3/3): choose how tiles are labelled — numbers, numbers from 0, pairs, pairs from 0, letters or letter pairs — in a Tile labels dialog, in the terminal (`[ Labels ]`, F4) and now in the browser (`[ Labels ]`, with a live preview); the choice is remembered, and a save keeps its own labels (WU1–WU2).

## [0.19.2] — 2026-10-24 (PR #142 merged)

### Added
- [wip] (PR #142) GH-139 (WU2/3): tile labels in the terminal: `[ Labels ]` / `[Labels F4]` on the second row, F4, the Tile labels dialog, and the board drawn in the chosen labels.

## [0.19.1] — 2026-10-24 (PR #141 merged)

### Added
- [wip] (PR #141) GH-139 (WU1/3): a save keeps its tile labels (line 8) and the chosen labels are remembered as a preference (`saves/preferences` in the terminal, `localStorage` in the browser); the viewmodel, analytics and both clients' wiring are in place, with nothing drawn yet.

## [0.19.0] — 2026-10-24 (PR #138 merged)

### Added
- [user] (PR #138) GH-111 (WU3/3): play the browser version at https://lutsenko-yuriy.github.io/mordovorot/ — every green merge to `master` publishes it; a footer shows the version and credits Loopover's creator, and on touch screens the board drops the arrows for dragging (WU1–WU2).
- [ci] (PR #138) GH-111: `build.yml` builds the production web bundle on every run and, after a green `master` build, its `deploy` job publishes it to GitHub Pages.

## [0.18.3] — 2026-10-24 (PR #136 merged)

### Changed
- [wip] (PR #136) GH-111: the README's Credits also link carykh's video introducing Loopover and credit Janis Pritzkau, who made loopover.xyz.

## [0.18.2] — 2026-10-19 (PR #135 merged)

### Changed
- [wip] (PR #135) GH-111 (WU2/3): on touch screens the arrows are hidden (screen readers still reach them) and the board grows into their room.

## [0.18.1] — 2026-10-19 (PR #134 merged)

### Changed
- [wip] (PR #134) GH-111 (WU1/2): a footer at the bottom of the web page with the app version (stamped from build.gradle.kts) and the Loopover credit (Cary Huang, links to the original and loopover.xyz, in a new tab); app_launched on web gains app_version and host (public_site/localhost/other); the page sizes to the dynamic viewport on phones. Publishing on GitHub Pages follows in WU2.

## [0.18.0] — 2026-10-18 (PR #132 merged)

### Added
- [user] (PR #132) GH-126 (WU5/5): Give Up and Mordie's solution on all three clients — `[ Give Up ]` (F8 in keyboard mode) dimmed until Mordie finds its solution, then a Yes / No confirmation; `[ Mordie's solution ]` after a win; the solution screen on the original arrangement with a numbered step list, stepped by hand with Prev / Next / Restart; saves reopen the screen. WU5 adds the web's wide/tall solution layouts, the current-step highlight and auto-scroll, and fixes a blank page on a fresh browser from WU4.

## [0.17.5] — 2026-10-18 (PR #131 merged)

### Changed
- [wip] (PR #131) GH-126 (WU4/5): Give Up and the solution screen in the web (the Give Up button, disabled until Found it!, then the Yes / No confirmation, or Mordie's solution after a win; Prev / Next / Restart slide one tile per shift; the step list marks the current step; arrows, drags and Moves are off on the screen); the web's look follows in WU5.

## [0.17.4] — 2026-10-18 (PR #130 merged)

### Changed
- [wip] (PR #130) GH-126 (WU3/5): Give Up and the solution screen in the terminal (the Give Up row and F8, the confirmation, the step list with wheel and W/S scrolling); Mordie's solution is now stepped by hand with Prev / Next / Restart instead of a timed replay, and Give Up is hidden on the solution screen; the web follows in WU4-5.

## [0.17.3] — 2026-10-18 (PR #129 merged)

### Changed
- [wip] (PR #129) GH-126 (WU2/5): Give Up and the solution screen in the shared viewModel (the button states, the screen on the original arrangement, the step list and replay, analytics, Save/Load of the screen); the terminal and web views follow in WU3-5.

## [0.17.2] — 2026-10-18 (PR #128 merged)

### Changed
- [wip] (PR #128) GH-126 (WU1/5): Mordie keeps the moves of the solution it found, and saves store them (line 6) plus a solution-screen flag (line 7); old saves load as before, with no solution.

## [0.17.1] — 2026-10-18 (PR #125 merged)

### Changed
- [app] (PR #125) GH-124: `./gradlew :web:serve -t` rebuilds the browser game on change and can run alongside `check`/`build` (serve's outputs go to `build-serve/`; the Kotlin daemon gets 2 GB); a bare `serve` fails fast with the `-t` hint.

## [0.17.0] — 2026-10-18 (PR #123 merged)

### Added
- [user] (PR #123) GH-110 (WU7/7): Mordie's lines appear and disappear like chat messages in the browser; the browser client is now complete and playable on localhost:8080 with tiles, drag interactions, saves, and Mordie's responses.

## [0.16.13] — 2026-10-18 (PR #122 merged)

### Changed
- [wip] (PR #122) GH-110 (WU6/7): drag tiles in the browser - press a tile and drag; the row or column locks, follows the pointer with wrap-around, and snaps to the nearest tile on release as one move.

## [0.16.12] — 2026-10-18 (PR #121 merged)

### Changed
- [wip] (PR #121) GH-110 (WU5/7): saves in the browser - Save, Load and the startup restore over localStorage (the terminal's save format and name rules), the can't-be-solved dialog without Exit, status messages, and the browser's leave-site prompt while progress is unsaved.

## [0.16.11] — 2026-10-18 (PR #120 merged)

### Changed
- [wip] (PR #120) GH-110 (WU4/7): playable web board on localhost:8080 - WebGame over the shared viewmodel, arrow shifts, New with the size picker, Moves, Mordie's lines and the solved state, plain DOM renderer, web analytics wiring (platform: web, input_method: rich_ui, app_launched {mode, layout}).

## [0.16.10] — 2026-10-18 (PR #119 merged)

### Changed
- [wip] (PR #119) GH-110 (WU3/7): shared hooks for the web client. Every event gets a `platform` tag (`terminal` on the terminal). Shift sources: `PointerShift` and `GameShiftSources`, which add `board_solved.shift_input` on the web. Multi-step `shiftRow`/`shiftColumn` count as one move and check for solved once. `UnsavedProgress`/`hasUnsavedProgress` for the leave-site prompt. The terminal behaves the same apart from the new property.

## [0.16.9] — 2026-10-18 (PR #118 merged)

### Changed
- [wip] (PR #118) GH-110 (WU2/7): the save text format (SaveFileCodec), the save-name rules (SaveNames) and SaveFileFormatException move into :shared:storage so the browser client can share the terminal's saves (behaviour unchanged); the web dev server no longer opens a browser tab by itself.

## [0.16.8] — 2026-10-18 (PR #117 merged)

### Changed
- [test] (PR #117) GH-110 (WU0/7): 31 browser scenario stubs (startup, play, save/load, unsaved progress, drag, analytics) in `web/src/commonTest/kotlin/web/scenario/`, made green by WU4–WU6; `docs/ANALYTICS_EVENTS.md` records the approved web analytics (`platform`, `input_method: rich_ui`, `app_launched.layout`, `board_solved.shift_input`).

## [0.16.7] — 2026-10-18 (PR #115 merged)

### Changed
- [wip] (PR #115) GH-110 (WU1/7): the `:web` Kotlin Multiplatform module is added with `jvm()` + `js { browser(); nodejs() }` targets, webpack dev server on port 8080, and a placeholder page; no behaviour change.

## [0.16.6] — 2026-10-17 (PR #114 merged)

### Changed
- [test] (PR #114) GH-103 (WU2/2): the shared modules' tests moved from `jvmTest` to `commonTest` and now run on Node.js too (186 tests on JS; `runBlocking` → `runTest`), with one JVM-only cross-thread test kept in mordie's `jvmTest`.
- [non-user] GH-103: the Node.js test runner's per-test timeout is raised from Mocha's 2 s default to 30 s; the 3x3 solver test went past 2 s on a CI runner.
- [non-user] Debrief workflow changes: bounded CI wait in ship (poll checks every 30s, max 30 times), checking on long-running subagents, `/note` front matter, debrief opens with the ticket's notes. No behaviour change.

## [0.16.5] — 2026-10-17 (PR #113 merged)

### Changed
- [wip] (PR #113) GH-103 (WU1/2): the shared modules get a real `js { nodejs() }` target (Node.js test task, `kotlin-js-store/yarn.lock`), `:shared:testing` becomes multiplatform, and `kotlinx-coroutines-test` joins the version catalog; no behaviour change.

## [0.16.4] — 2026-10-17 (PR #112 merged)

### Changed
- [app] GH-109: Kotlin 2.4.21 (from 1.9.24), kotlinx-coroutines 1.11.0 and Gradle 9.7.1, with versions now in `gradle/libs.versions.toml`; no behaviour change.

## [0.16.3] — 2026-10-17 (PR #108 merged)

### Changed
- [meta] (PR #108) GH-107: Alert when the session is waiting on the user — desktop + spoken alert (Notification/Stop hook with toggles in .claude/alert.env).

## [0.16.3] — 2026-10-17 (PR #106 merged)

### Changed
- [app] (PR #106) GH-41 (WU3/3): the shared viewmodel moves into :shared:viewmodel - the game's platform-independent code (board, analytics, save contract, Mordie, viewmodel minus Exit and session control) now lives in five Kotlin Multiplatform modules; no behaviour change.

## [0.16.2] — 2026-10-17 (PR #105 merged)

### Changed
- [wip] (PR #105) GH-41 (WU2/3): board_model, analytics, the storage contract and mordie move into Kotlin Multiplatform modules (:shared:core/analytics/storage/mordie, jvm() + compile-only js(IR)) with shared test doubles in :shared:testing; the documented test command is now ./gradlew check; no behaviour change.

## [0.16.1] — 2026-10-17 (PR #104 merged)

### Changed
- [wip] (PR #104) GH-41 (WU1/3): split Exit and session control out of the shared viewmodel (GameViewModel + UnsolvableSaveExit hook, catchingNonCancellation); no behaviour change.

## [0.16.0] — 2026-10-17 (PR #102 merged)

### Added
- [user] GH-101: Keyboard mode now selects a row or column with WASD and shifts it with HJKL or the arrow keys; the arrows are gone and the selected line is highlighted, with key hints on either side of the board.

## [0.15.0] — 2026-10-17 (PR #100 merged)

### Added
- [user] GH-99: The Save dialog now opens with the name of the game you last loaded or saved already filled in, so saving your progress is just Enter.

## [0.14.8] — 2026-10-17 (PR #98 merged)

### Changed
- [app] (PR #98) GH-78 (WU8/8): the size and unsolvable-save dialogs get their own controllers, and two routers take over answering viewmodel requests and toolbar buttons, leaving `TuiView` with just its event loop and shifts. This completes 0.14.1–0.14.7: `TuiView` (460 → 102 lines) and `ViewModelImpl` (377 → 83 lines) are split by feature into use cases and dialog controllers, and `AppWiring.kt` is the one composition root, with no production class defaulting to a real implementation. No behaviour change.
- [meta] (PR #98) GH-78 debrief: new `docs/workflows/REFACTOR.md` for behaviour-preserving multi-WU tickets (no user questions between plan approval and debrief); `plan` proposes it and checks the changelog tag list; `ship` merges only on fully passed checks; `audit` never checks out in the shared working tree.

## [0.14.7] — 2026-10-17 (PR #97 merged)

### Changed
- [wip] (PR #97) GH-78 (WU7/8): the Save, Exit, Load and startup Restore dialogs move out of `TuiView` into their own controllers (`view.tui.dialog`); `TuiView` routes toolbar clicks and viewmodel requests to them (339 lines down to 194). No behaviour change; the size and unsolvable dialogs and the routers follow in WU8.

## [0.14.6] — 2026-10-17 (PR #96 merged)

### Changed
- [wip] (PR #96) GH-78 (WU6/8): first TUI split - the TUI's shared drawing state (last-drawn layouts, the pending status message, the solved flag), repaint, and the one dialog loop move from `TuiView` into a new `TuiScreen`; the dialog loop now resets keyboard focus itself. No behaviour change; the dialog controllers follow in WU7.

## [0.14.5] — 2026-10-17 (PR #95 merged)

### Changed
- [wip] (PR #95) GH-78 (WU5/8): the startup sequence (restore prompt or size prompt, then Mordie) moves into `StartupRestoreUseCase`, which completes the viewmodel split. `ViewModelImpl` is now a thin facade that keeps the shifts and the queries and hands every other flow to its use case (368 lines down to 83). No behaviour change; the TUI split starts in WU6.

## [0.14.4] — 2026-10-17 (PR #94 merged)

### Changed
- [wip] (PR #94) GH-78 (WU4/8): the load, unsolvable-save (repair / new game / exit) and exit flows move out of `ViewModelImpl` into `LoadGameUseCase`, `ResolveUnsolvableSaveUseCase` and `ExitGameUseCase`; `ViewModelImpl` no longer touches the saves directly. No behaviour change; the startup sequence follows in WU5.

## [0.14.3] — 2026-10-17 (PR #93 merged)

### Changed
- [wip] (PR #93) GH-78 (WU3/8): first viewmodel split - the request channel (`UiRequestChannel`), the save listings (`SaveCatalog`) and the new-game and save flows (`NewGameUseCase`, `SaveGameUseCase`) move out of `ViewModelImpl` into their own classes, wired once in `buildViewModel`. No behaviour change; load, unsolvable-save and exit follow in WU4.

## [0.14.2] — 2026-10-17 (PR #92 merged)

### Changed
- [wip] (PR #92) GH-78 (WU2/8): one composition root - `AppWiring.kt` is now the only production code that constructs collaborators; `ViewModelImpl` gets `MordieHooks` injected, `TuiView` takes its view model, mode switcher and renderer as constructor parameters (`TuiView.create` is gone), `GameSession` narrows to the mode, Mordie and a view builder, and no production class defaults to a real implementation any more. No behaviour change; the viewmodel split starts in WU3.

## [0.14.1] — 2026-10-17 (PR #91 merged)

### Changed
- [wip] (PR #91) GH-78 (WU1/8): tests now build `ViewModelImpl`, `TuiView` and `GameSession` only through `testViewModel`/`testTuiView`/`testGameSession` builders with fake defaults, and `FakeViewModelUi.drive` times out after 10s instead of hanging. Test-only - no production change; WU2 moves all wiring into one composition root.

## [0.14.0] — 2026-10-17 (PR #89 merged)

### Added
- [user] (PR #89) GH-83 (WU4/4): Mordie, a computer opponent, races you to the shortest solution of the board you started with. A magenta `Mordie:` line under `Moves:` greets you, reports how far its search has got every 20 shifts (skipped when nothing has changed), and announces when it has found the shortest solution. The solved title then says how you did: you beat it, matched it, lost to it, or (hand-edited saves only) "Are you a machine?". Saves keep Mordie's progress; older saves still load. This completes 0.13.1–0.13.4.

## [0.13.4] — 2026-10-17 (PR #88 merged)

### Added
- [wip] (PR #88) GH-83 (WU3/4): Mordie wired into the game - one search per session that survives mode switches and stops on exit; it starts on new game, Repair and startup, resumes from or restores a save, and sits out a loaded board that already has moves. Saves store its state; new `mordie_solution_found` event and `board_solved` gains `mordie_result`/`mordie_moves`. Nothing on screen yet - the TUI lands in WU4.

## [0.13.3] — 2026-10-16 (PR #87 merged)

### Added
- [wip] (PR #87) GH-83 (WU2/4): Mordie's opponent state machine (shift-driven line: opening, progress every 20 shifts, "hard" from 60, found revealed at the next 5-shift check; live-state outcome incl. the "Are you a machine?" case), its text with singular "1 move", and the save format - lines 4-5 store the original arrangement and `<N> found|searching`; older saves still load. Not wired into the game yet - that lands in WU3.

## [0.13.2] — 2026-10-16 (PR #86 merged)

### Added
- [wip] (PR #86) GH-83 (WU1/4): Mordie's search engine - an admissible move-metric heuristic, a steppable IDA* solver (optimal against a full 3x3 BFS; O(depth) memory, resumable above a saved N) and a throttled background search (~half a core, cancellable). Not wired into the game yet - Mordie's state, text and save format land in WU2.

## [0.13.1] — 2026-10-16 (PR #84 merged)

### Changed
- [meta] (PR #84) GH-82: credited Loopover and its creator Cary Huang in README; described Mordovorot as "a terminal version of Loopover" in README, AGENTS.md, PRODUCT_SPEC.md, and skill_router.toml.

## [0.13.0] — 2026-10-15 (PR #80 merged)

### Removed
- [user] (PR #80) GH-79: console mode removed - the game only runs as a terminal UI. A launch with no terminal prints "No interactive terminal found - Mordovorot only runs as a terminal UI." and exits; --console prints a notice and starts the TUI; the TUI's Console button and F8 are gone; a failed mode switch stays in the current mode. Saves are unaffected.

## [0.12.0] — 2026-10-15 (PR #77 merged)

### Added
- [user] (PR #77) GH-74: loading a save that can't be solved (3x3/5x5) now offers repair (two tiles swapped, save rewritten), a new game, or exit - console prompt and a TUI "Can't be solved" dialog; new games are always solvable (since 0.11.1).

## [0.11.1] — 2026-10-15 (PR #76 merged)

### Fixed
- [wip] (PR #76) GH-74 (WU1/2): new games on 3x3/5x5 boards are always solvable (parity-fixed shuffle); saves that can't be solved are marked `unsolvable` in every save listing, and `load` accepts the marked form. Loading such a save still restores it as-is - the repair / new game / exit choice lands in WU2.

## [0.11.0] — 2026-10-15

### Added
- [user] (PR #73) GH-67: console `help` command lists all commands or shows one command's usage; `help` hint printed at console start; specific error messages with usage lines for rejected commands.

## [0.10.0] — 2026-10-15

### Added
- [user] (PR #72) GH-66: console shows solved-state message and final board; congratulations prompt and play-again option follow. Board state is reset between games.

## [0.9.2] — 2026-10-14

### Changed
- [app] (PR #71) GH-64: extract shared runModal dialog-loop helper in TuiView; Save/Load/Exit/Size dialogs route Escape/Cancel/end-of-input through it so dialog_cancelled is tracked exactly once. No user-visible behaviour change.

## [0.9.1] — 2026-10-14

### Changed
- [app] (PR #70) GH-65: add catchingNonControl exception-catch helper; route five non-control catch sites through it for consistency. No user-visible behaviour change.

## [0.9.0] — 2026-10-14

### Added
- [user] (PR #69) GH-62: move counter — a move is a run of consecutive shifts on one row/column; shown as `Moves: N` (console: after the board; TUI: under the title), kept across mode switches, saved as the save file's third line (older saves load as 0), and a `board_solved` analytics event.
- [meta] (PR #61) GH-60: add `bookmarks:` frontmatter to GH notes; align README test comments; run notes index check in CI
- [wip] HAB-278 WU22: port YAB onboarding remote/README/CHANGELOG handling and skill_router fixes; session start reads [providers].pm (PR #59)
- [meta] (PR #58) HAB-278 WU11: README refresh — installDist launcher for the TUIs, --mouse/--keyboard/--console/--size flags, onboarding test command, /onboard prerequisites (python3 vs 3.11+), launch-from-root and config-push hint.
- [meta] (PR #57) HAB-278 WU10: ran /onboard — filled skill_router.toml [project]/pm=github, TECH_STACK/CODE_STYLE/CONSTRAINTS/MODEL_TIERS docs, removed unused .mcp.json, synced build.gradle.kts version to 0.8.1.

## [0.8.1] — 2026-10-05 (PR #56 merged)

### Added
- [wip] HAB-278 (WU9, Habit Loop ticket): port the `/onboard` skill and onboarding gate from yuriys-agentic-boyz (`scripts/onboard/`, `skills/configure/onboard/`, committed `.claude/settings.json` hooks, empty `[project]` config shape) and delete `setup.sh`. Until `/onboard` runs (WU10) the gate keeps the clone in onboarding mode. CI runs the onboard test suite via `tests.yml` (template-state tests skip once the sentinel is gone).

## [0.8.0] — 2026-09-16 (PR #55 merged)

### Added
- [user] GH-44 (WU5/5): load auto-resizes to match a save's size instead of rejecting a mismatch — `BoardModel.restoreState` now derives `squareSide` from the restored state's own length, so loading a differently-sized save resizes the board and restores it, both at startup and via the mid-game `load`/Load dialog. This completes GH-44: the board is adjustable 3x3-5x5 (default 4x4) via `--size=N`, the startup prompt, `size <N>`/`[ New ]` mid-session; save-listing surfaces show each save's size; and a mismatched load resizes rather than rejects.

## [0.7.8] — 2026-09-16 (PR #54 merged)

### Added
- [wip] GH-44 (WU4/5): save size visibility — every save-listing surface (startup restore prompts, the console `load` not-found message, the TUI Load dialog) now shows each save's board size alongside its name, e.g. `foo (5x5)`, so a mismatch is visible before picking a save. `ViewModel.listSaves()` returns `SaveInfo` (name + nullable size) instead of bare names. A size-mismatched load still gets rejected rather than auto-resized - that lands in WU5, the final WU.

## [0.7.7] — 2026-09-16 (PR #53 merged)

### Added
- [wip] GH-44 (WU3/5): `size <N>` console command and the TUI `[ New ]` toolbar button/F9 shortcut - both start a fresh game at a chosen size (3-5) mid-session, opening the same size picker the startup prompt uses. Keyboard-mode arrow cursor now resets when the board's side changes mid-session. Still no save-size visibility in the restore/Load prompts, and a size-mismatched load still gets rejected rather than auto-resized - those land in WU4/WU5.

## [0.7.6] — 2026-09-15 (PR #52 merged)

### Added
- [wip] GH-44 (WU2/4): startup size prompt — `ViewModelImpl.restoreOnStartup` raises `UiRequest.ChooseBoardSize` once it's established nothing was restored (no saves, declined, blank/EOF, failed load); console answers with a text prompt, the TUI with a new `Dialog.Kind.SIZE` picker (buttons-only, like `EXIT`). `--size=N` at launch now bypasses the restore prompt entirely too, not just the size prompt - the flag is the answer no matter what saves exist. Still no `size <N>`/`[ New ]` mid-session entry points - those land in WU3.

## [0.7.5] — 2026-09-15 (PR #51 merged)

### Added
- [wip] GH-44 (WU1/3): board-size domain layer — `board_model.BoardSize` (valid range 3-5, default 4), `BoardModel.newGame(side)` (the only way the board's side changes; `resetGame()` keeps reshuffling at the current size), and a `--size=N` launch flag (`Main.kt`'s `resolveBoardSize`) that's tracked on `app_launched.board_size`. `BoardModel.SQUARE_SIDE` renamed to `squareSide` since it's no longer constructor-fixed. `ViewModel.newGame(size, trigger)` delegates to the board and tracks `new_game_size_selected`. No player-visible entry point yet — the startup size prompt (WU2) and `size <N>`/`[ New ]` surfaces (WU3) land next.

## [0.7.4] — 2026-09-15 (PR #47 merged)

### Changed
- [app] GH-42 (WU4/4): mechanical rename closing the Presenter→ViewModel redesign: `presenter.Presenter`/`presenter.PresenterImpl` → `viewmodel.ViewModel`/`viewmodel.ViewModelImpl`, package rename `presenter` → `viewmodel`, and all references (classes, variables, KDoc, test doubles, test files, docs: AGENTS.md, README.md, docs/ARCHITECTURE.md) to match. Also replaced `MVP (Model-View-Presenter)` with `MVVM (Model-View-ViewModel)` in documentation. No user-visible behaviour change.

## [0.7.3] — 2026-09-15 (PR #46 merged)

### Changed
- [wip] GH-42 (WU3/4): collapse `Presenter`/`ConsolePresenter`/`TuiPresenter` into one `Presenter`, and `BasePresenter`/`ConsolePresenterImpl`/`TuiPresenterImpl` into one `PresenterImpl` — it holds no `View` reference at all now. The console session loop (`displayBoard`/`processCommand`/the solved check) moved from the old `ConsolePresenterImpl.play()` into `ViewImpl.play()`, alongside its own `UiRequest`-draining handler coroutine, matching the shape `TuiView.play()` already had. No user-visible behaviour change.

## [0.7.2] — 2026-09-15 (PR #45 merged)

### Changed
- [wip] GH-42 (WU2/4): `UiRequest`/`ask()` request-response channel — `Presenter` no longer calls `showMessage`/`confirmRestore`/`chooseSaveToRestore`/`confirmSaveBeforeExit`/`promptSaveName` directly on its `View`; it raises a `UiRequest<R>` on a `Channel.RENDEZVOUS` (`Presenter.uiRequests`) and suspends until the View answers. `ViewImpl`/`TuiView` each gain a request-handler coroutine draining that channel alongside their own event loop. `saveGame`/`loadGame`/`exitGame`/`offerStartupRestore` gain a `CancellationException`-before-catch-all guard so a cancelled coroutine isn't misread as a failed save/load. No user-visible behaviour change.

## [0.7.1] — 2026-09-15 (PR #43 merged)

### Changed
- [wip] GH-42 (WU1/4): coroutines dependency + suspend propagation, no design change — adds `kotlinx-coroutines-core` (the project's first third-party runtime dependency) and `kotlinx-coroutines-test`; `main()` wraps in `runBlocking`; `GameSession.run()`, `View`'s prompt methods, and `Presenter.saveGame()`/`loadGame()`/`exitGame()` become `suspend`, ahead of WU2's request channel. `BasePresenter` still holds its `View` reference at this point. No user-visible behaviour change.

## [0.7.0] — 2026-09-15 (PR #40 merged)

### Added
- [app] GH-30 (WU4/4): keyboard mode's F7/F8 function keys request a runtime switch to mouse/console mode, mirroring the mouse toolbar's `[Mouse F7]`/`[Console F8]` row (added in WU3) and reaching the same injected `ModeSwitcher`. Both stay live even when solved, matching F5/F6/Escape. `TerminalInputParser` decodes `ESC[19~` as the new `FunctionKey(8)`. This completes GH-30: from console, mouse, or keyboard mode, the player can switch to any other mode mid-game — via console `mouse`/`keyboard` commands (WU2), the mouse toolbar's mode row (WU3), or keyboard F7/F8 (WU4) — without losing the board.

## [0.6.3] — 2026-09-15 (PR #38 merged)

### Changed
- [wip] GH-30 (WU3/4): TUI toolbar mode buttons — mouse mode's toolbar gains `[ Keyboard ]`/`[ Console ]` buttons on a row below `[ Save ] [ Load ] [ Exit ]`, switching mode without losing the current game (the TUI counterpart of WU2's console `mouse`/`keyboard` commands). Reached via an injected `ModeSwitcher`, mirroring `ViewImpl`'s WU2 wiring. `BoardLayout`'s Save/Load/Exit button positions now look themselves up by `HitTarget` instead of a fixed index.

## [0.6.2] — 2026-09-15 (PR #37 merged)

### Changed
- [wip] GH-30 (WU2/4): console `mouse`/`keyboard` commands — lets the user switch from the line-based console UI to the mouse-driven or keyboard-driven TUI mid-game without losing the board, via `ViewImpl`'s new `mouse`/`keyboard` commands reaching an injected `ModeSwitcher`. If there's no interactive terminal to switch into, the command is rejected with an on-screen message and play continues in console mode. Also hardens `GameSession`'s mode-switch loop: a rebuild that fails outright (e.g. a missing `stty`) now falls back to console instead of crashing and losing the in-progress game.

## [0.6.1] — 2026-09-14 (PR #36 merged)

### Changed
- [wip] GH-30 (WU1/4): session loop + mode-switch plumbing — extracts `GameSession` out of `main()` so a running session can rebuild its View/presenter/analytics stack around a different `InputMode` mid-session instead of the process just ending; adds `ModeSwitchRequestedException`/`ModeSwitcher`/`ModeSwitcherImpl` (the single place that checks for an interactive terminal and tracks `input_mode_switched`), a shared `SessionControlException` marker base, and renames `LaunchMode` to `InputMode`. Not yet reachable from any UI — no `mouse`/`keyboard` console command (WU2), no TUI toolbar buttons (WU3), no F7/F8 shortcuts (WU4) call `ModeSwitcher.switchTo` yet.

## [0.6.0] — 2026-09-14 (PR #34 merged)

### Added
- [wip] GH-18 (WU1/5): decode arrow/Tab/BackTab/function keys in the TUI input parser — extends `TerminalInputParser` to recognize ESC sequences for arrow keys (`→`/`←`/`↑`/`↓`), Tab/BackTab, and function keys (F1–F12), converting them to `TerminalEvent.KeyPress` — not yet wired to the UI, still unreachable until WU2/3 routes these events through the board screen.
- [wip] GH-18 (WU2/5): cursor ring + dialog focus geometry and rendering in the TUI view layer
- [wip] GH-18 (WU3/5): TuiInput strategy extraction in the TUI view layer (no behaviour change)
- [wip] GH-18 (WU4/5): `--keyboard` launch mode + board navigation — `KeyboardInput` driver wires arrow keys to `ArrowCursor`, Enter/Space activates shifts, F5/F6/Esc open dialogs; `LaunchMode` gains `KEYBOARD` with `--keyboard`/`--mouse` flags, fixes missing `input_method` property on view events, dialog focus driven by Tab/arrow keys
- [app] GH-18 (WU5/5): keyboard dialog navigation test coverage, docs, and audit fixes — completes the keyboard-only TUI: Tab/arrow-key focus cycling and typing work across Save/Load/Exit dialogs and the startup restore prompt, with the yellow cursor and light-blue toolbar shortcuts (F5 Save, F6 Load, Esc Exit) documented in `docs/PRODUCT_SPEC.md` as Feature 7. This completes GH-18: `--keyboard` is now a fully playable alternative to the default mouse-driven TUI, with `--console` and a non-interactive terminal both still falling back to the line-based console UI.

## [0.5.1] — 2026-09-11 (PR #27 merged)

### Changed
- [app] GH-23: splits `Presenter` into a shared core plus `ConsolePresenter`/`TuiPresenter` sub-interfaces, with `BasePresenter` (shared domain-mutation flows) and `ConsolePresenterImpl`/`TuiPresenterImpl` replacing the single `PresenterImpl` — `ViewImpl` now depends only on `ConsolePresenter`, `TuiView` only on `TuiPresenter`. Test doubles and presenter test files restructured to match (`FakePresenter` split into `FakeConsolePresenter`/`FakeTuiPresenter`; `PresenterImpl*Test.kt` renamed/split per production class). Pure internal refactor - no user-visible behavior change.

## [0.5.0] — 2026-09-11 (PR #25 merged)

### Added
- [wip] GH-3 (WU1/5): launch-mode resolution (`--console` opt-in, default mouse TUI once it exists, automatic fallback to console with no interactive terminal) and its `app_launched`/`input_method` analytics plumbing — no user-visible behavior change yet, still runs the console UI either way until WU3.
- [wip] GH-3 (WU2/5): terminal layer (`Terminal`, `AnsiTerminal`, `TerminalEvent`, `TerminalInputParser`, `FakeTerminal`) — decodes raw terminal bytes (SGR-1006 and legacy X10 mouse reports, single-byte keys) into events; not wired into the app yet, still unreachable until WU3 builds the board screen on top of it.
- [wip] GH-3 (WU3/5): board screen (`BoardLayout`, `HitTarget`, `ScreenState`, `ScreenRenderer`, `TuiView`) — a mouse-playable 4x4 board with the 16 shift arrows, now wired as the default `LaunchMode.MOUSE` UI. Save/Load/Exit toolbar buttons render but are inert (no dialogs yet), and there's no Congratulations screen — both land in WU4/WU5.
- [wip] GH-3 (WU4/5): Save/Load/Exit dialogs and the startup restore prompt (`Dialog`, `DialogLayout`, `TuiView`'s modal loops) — the mouse-driven TUI now has full feature parity with the console UI (save, load, exit with save-before-quitting, restoring a save at launch), plus their `dialog_cancelled`/`screen_*_dialog` analytics. Still no Congratulations screen — a solved board disables the arrows with nothing to hand off to yet; that lands in WU5.
- [app] GH-3 (WU5/5): Congratulations screen — once the board is solved, the title switches to `Congratulations ✓`, the shift arrows dim and stop responding to clicks, and the toolbar (Save/Load/Exit) stays fully live, with `screen_congratulations` firing once on the transition. Loading a different, unsolved save from this screen re-enables the arrows and title immediately. This completes GH-3: the mouse-driven TUI is now the default launch experience, with `--console` opting back into the line-based console UI.

## [0.4.0] — 2026-09-10 (PR #15 merged)

### Added
- [app] GH-12: `exit`/`quit` command, with a save-before-quitting prompt (`save_command_used`/`exit_command_used` analytics) that re-prompts on an unusable name and aborts the quit — rather than losing the session — if the save attempt itself fails.

## [0.3.0] — 2026-09-10 (PR #14 merged)

### Added
- [app] GH-6 (WU1/4): line-based console input reader with EOF termination for play mode.
- [app] GH-6 (WU2/4): storage package (SaveRepository/SavedBoard/FileSaveRepository/SaveFileFormatException) + BoardModel.restoreState — persistence layer, not yet wired to the UI.
- [app] GH-6 (WU3/4): `save <file-name>` / `load <file-name>` console commands, wired view → presenter → storage, with `save_command_used`/`load_command_used` analytics events.
- [app] GH-6 (WU4/4): startup restore prompt — on launch, offers to resume an existing save (a yes/no question for exactly one save, a name prompt for two or more, re-prompting on an unrecognized name), with `startup_restore_prompt_shown`/`startup_restore_decision` analytics events.

## [0.2.0] — 2026-09-10 (PR #11 merged)

### Changed
- [app] GH-10: 1-based tile values and row/column indices

## [0.1.1] — 2026-09-10 (PR #5 merged)

### Added
- [test] GH-4: automated test coverage for `board_model` and `presenter` (37 tests), independent of any view/UI implementation.
- [ci] GH-4: GitHub Actions workflow running `./gradlew build` on push/PR.

### Fixed
- [app] GH-4: fix an off-by-one in the board shift bounds check (`shiftLeft`/`shiftRight`/`shiftUp`/`shiftDown`) that let an out-of-range index through and crashed instead of raising a clear error.
- [app] GH-4: fix `./gradlew run` not receiving keyboard input (the `application` plugin doesn't wire stdin by default).

### Changed
- [meta] GH-4: adopt Gradle as the project's build tool; replace the hand-rolled board shuffle with Kotlin's stdlib `IntArray.shuffle()`.

## [0.1.0] — 2026-09-10 (PR #1 merged)

### Added
- [meta] GH-2: adopt the yuriys-agentic-boyz multi-skill AI workflow (`.claude/commands`, `skills/`, `docs/`, `scripts/skill_router`, `styles/`), adapted to this project's Kotlin stack and GitHub Issues, with a calibrated model-tier mapping in `docs/MODEL_TIERS.md`.
