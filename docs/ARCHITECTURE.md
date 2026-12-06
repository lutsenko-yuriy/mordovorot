# Architecture

## Related docs

- `docs/TECH_STACK.md` — languages, frameworks, tooling
- `docs/CODE_STYLE.md` — style rules
- `docs/CONSTRAINTS.md` — standing constraints that shape design trade-offs

## Overview

Four layers in the DDD style (GH-369, ADR-0009), with MVVM inside them: the board, Mordie and the
save contracts are the domain; the viewmodel and its use cases are the application; the saves'
codecs and formats, analytics and the browser's own APIs are the infrastructure; the browser UI
is the presentation. The browser is the only client; the terminal client was dropped in GH-228.
The Gradle modules did not change (`:shared:<name>` and `:web`): the layers are packages inside
them, and a test enforces which may import which.

### The layers

| Layer | Packages in `:shared` | Packages in `:web` | What it holds |
|---|---|---|---|
| domain | `domain.board_model`, `domain.mordie`, `domain.storage` | none | The rules of the game and Mordie's reasoning, and the contracts the rest depends on: `SaveRepository`, `PreferenceRepository`, the `Saved*` carriers, the save exceptions, `SaveNames` |
| application | `application.viewmodel`, `application.viewmodel.usecase` | `web.application` | The game flows and what the web client builds on them: the preferences and the share link |
| infrastructure | `infrastructure.storage` (codecs, formats, `BoardLinkFormat`), `infrastructure.mordie` (the real search and its worker messages), `infrastructure.analytics.contracts`, `infrastructure.analytics` (decorators) | `web.infrastructure.contracts` (seams: `AppUpdates`, `AppInstall`, `Clipboard`, `PageAddress`), `web.infrastructure.storage`, `.mordie`, `.browser` (the DOM implementations); the modules `:web:worker` (`worker`) and `:web:offline` (`offline`) | Everything that talks to the outside: storage, the browser, the worker |
| presentation | none | `web.presentation` and `.a11y`, `.drag`, `.qr`, `.tutorial` | The page: `WebGame`, the flows, the DOM renderers, screen-reader support, the QR code, the tutorial |
| composition root | none | `web`: `Launch`, `Host`, `Layout`, `Main`, the generated `BuildInfo` | Wires the layers together, so it may import anything; nothing imports it |
| l10n | `texts` (outside the four layers) | none | Every sentence the player reads, in one module |

A package starts with its layer, and keeps its old name after it (`domain.board_model`, not
`board_model.domain`); in `:web` the layer comes second, so `web.infrastructure.storage` and
`infrastructure.storage` are two packages. Four exceptions: the worker modules (`worker`, `offline`)
count as infrastructure, `web` itself is the composition root, `texts` is outside the four layers, and
tests and the `:shared:testing` support module are outside the layers.

### The rules

- **domain** imports domain and `kotlin.*` only.
- **infrastructure** imports domain, infrastructure and outside libraries only (never application, presentation or `texts`).
- **application** imports domain, infrastructure, `texts` and application; never presentation or the root.
- **presentation** imports presentation, application, `texts` and domain, except `domain.storage` (the
  strict rule of habit-loop: the UI goes through an application service, never to a repository), and
  infrastructure only through `contracts` packages, never an implementation.
- **The composition root** may import any layer, but not `testing`; nothing but tests imports it.
- **`texts`** imports only itself and outside libraries, and only application, presentation and the root import it.
- Outside libraries (`kotlinx.*`, `org.w3c.*`) are free everywhere but domain; no main code imports `testing`.
- A package that maps to no layer fails, and so does a package that differs from its directory.

`LayerBoundaryTest` (`web/src/jvmTest/kotlin/web/layers/`) runs these rules over every main source
set of the project as part of `./gradlew check`, so CI's `build` job runs it; `LayerRulesTest` has
a failing fixture for each rule. `LayerRules` reads imports and names written out in code, and skips
comments and strings. It sees a written-out name only when its last part is capitalised (`web.Launch`, not `web.startWebGame()`). It does not yet see a type that reaches a layer through another file without
an import (an inferred type), which is the compiler's business.

## Directory structure

```
shared/                  # GH-41: the platform-independent game as Kotlin Multiplatform modules
│                          # (`:shared:<name>`), each `jvm()` + `js { nodejs() }` (GH-103), so a
│                          # JVM-only API fails the build. Package names start with their layer (GH-369: `domain.`, `infrastructure.`, ...); main code is in
│                          # `<module>/src/commonMain/kotlin/`, tests in `src/commonTest/kotlin/`
├── core/                # :shared:core
│   └── domain/board_model/   # GH-369: package domain.board_model
│       ├── BoardModel.kt    # Board interface (domain contract)
│       ├── BoardSize.kt     # The valid board side range (MIN 3 / MAX 6 / DEFAULT 4) and its
│       │                      # validation - the one place the range lives (GH-44, GH-160); VERY_LARGE
│       │                      # 7-9 is only reachable through BoardImpl(maxSide), web only (GH-207)
│       ├── Solvability.kt   # Which boards shifts can solve (permutation parity on odd sides)
│       │                      # and the two-tile repair - the one place the rule lives (GH-74)
│       └── BoardImpl.kt     # IntArray-backed board state + shift/reset/newGame/isCorrect logic + move count.
│                              # `squareSide` is a read-only view over a private mutable field:
│                              # `newGame(side)` is the only thing that ever changes it (GH-44),
│                              # `resetGame()` reshuffles at the same size, always to a solvable board (GH-74)
├── analytics/           # :shared:analytics
│   ├── infrastructure/analytics/contracts/  # package infrastructure.analytics.contracts (GH-369)
│   │   └── AnalyticsService.kt             # Analytics abstraction — track(event, properties)
│   └── infrastructure/analytics/  # package infrastructure.analytics: the decorators (GH-369)
│       ├── NoopAnalyticsService.kt         # Default implementation; no SDK wired up yet
│       ├── InputMethodAnalyticsService.kt  # Decorator adding `input_method` to every forwarded
│       │                                     # event, without touching the viewmodel's call sites (GH-3)
│       └── PlatformAnalyticsService.kt     # Decorator adding `platform` (always `web` now)
│                                             # the same way (GH-110)
├── storage/             # :shared:storage - the save contract and the save formats; the browser client does the I/O
│   ├── domain/storage/  # package domain.storage: the contracts and what they carry (GH-369)
│   │   ├── SaveRepository.kt          # Persistence contract: list/exists/save/load/delete
│   │   ├── PreferenceRepository.kt    # Player preferences as plain strings: get/set (GH-139)
│   │   ├── SaveNames.kt               # Which save names are accepted, on every platform (GH-110)
│   │   ├── SaveFileFormatException.kt # Thrown on a malformed save (from the app, GH-110)
│   │   ├── SavedBoard.kt              # Data carrier: square side + tile arrangement (+ optional
│   │   │                                # SavedMordie, GH-83, and the labels' wire name, GH-139)
│   │   ├── SavedMordie.kt             # Original arrangement + Mordie's N + found flag (GH-83);
│   │   │                                # Mordie's solution and the solution-screen flag (GH-126),
│   │   │                                # whether the answer is proven shortest and R (GH-224),
│   │   │                                # and how the player's game ended (GH-273)
│   │   ├── SavedPlayerResult.kt       # Gave up or solved, and the move count (GH-273)
│   │   └── SavedMove.kt               # One step of that solution; mirrors domain.mordie.SolutionMove (GH-126)
│   └── infrastructure/storage/  # package infrastructure.storage: the formats and codecs (GH-369)
│       ├── SaveFileCodec.kt           # The save codec, the one public seam: decode reads the packed and the old text
│       │                                # format, dispatching on the first character; encode writes the packed one only (GH-237). A first character no
│       │                                # version claims is a SaveFromNewerVersionException (GH-313)
│       ├── PackedSaveFormat.kt        # The packed format: `~` + base64url of a bit stream (GH-237, ADR-0004);
│       │                                # its version-specific parts sit behind `Version`, only V1 exists (GH-313)
│       ├── SaveBits.kt                # BitWriter / BitReader, varints and the Lehmer code of a permutation (GH-237)
│       ├── BoardLinkFormat.kt         # A board in a share link: side in 4 bits + Lehmer code, base64url (GH-243, ADR-0005)
│       ├── TextSaveFormat.kt          # The old nine-line text format, read-only from GH-237 on and deprecated (GH-241; `@Deprecated`, no removal date) (GH-110)
│       └── SaveRules.kt               # The checks both formats share: arrangement, solution, ruled-out length (GH-237)
├── mordie/              # :shared:mordie (depends on kotlinx-coroutines-core)
│   ├── domain/mordie/       # GH-83: the computer opponent - pure domain, no project imports (GH-369: package domain.mordie)
│   │   ├── MoveMetricHeuristic.kt   # Admissible lower bound in the GH-62 move metric:
│   │   │                              # ceil(wrong-row tiles/n) + ceil(wrong-column tiles/n)
│   │   ├── IdaStarSolver.kt         # Steppable IDA* (explicit stack, O(depth) memory): ruledOut,
│   │   │                              # solutionLength and its solution (GH-126); can resume
│   │   │                              # above a saved N; max with a PatternDatabase bound (GH-282)
│   │   ├── PatternDatabase.kt       # GH-282: exact distance of row 0 + one more tile, built by BFS in
│   │   │                              # slices; read through its 2*n*n symmetric copies as a lower bound
│   │   ├── SolutionMove.kt          # One move of a solution (row/column, index, amount), shared by
│   │   │                              # both solvers (GH-213)
│   │   ├── ThreeCycleSolver.kt      # Fast, non-minimal solver (GH-213): places tiles one per step
│   │   │                              # with row/column commutator 3-cycles; run by BestSolutionSolver (GH-222)
│   │   ├── BestSolutionSolver.kt    # GH-222: steps ThreeCycleSolver, then IdaStarSolver (up to 4x4 only, GH-260); keeps the
│   │   │                              # best solution so far, its source and whether it is proven shortest;
│   │   │                              # a kept best (GH-224) is the answer from the start and skips the fast solver;
│   │   │                              # builds the PatternDatabase in slices alongside the exact search (GH-282)
│   │   ├── MordieSearch.kt          # MordieSearch / SearchProgress / MordieSearchFactory (+ NONE) -
│   │   │                              # the seam tests replace with FakeMordieSearchFactory;
│   │   │                              # start(original, ruledOut, best) - best is the kept solution (GH-224)
│   │   ├── Mordie.kt                # Opponent state: shift count, 5-shift checks, opening/resume
│   │   │                              # kind, found reveal, a shorter solution announced at a check
│   │   │                              # (MordieCheck, GH-223), frozen outcome, save snapshot (MordieSnapshot.kt);
│   │   │                              # restart() puts the game back to its start, keeping his search (GH-349);
│   │   │                              # plays every board size, 3x3 to 9x9 (GH-225)
│   │   └── MordieLine.kt            # MordieLine (sealed, incl. FoundUnproven / Shorter) /
│   │                                  # MordieCheck / MordieOutcome / MordieResult (incl.
│   │                                  # BEAT_MORDIE) / MordieSnapshot (what a save stores);
│   │                                  # MordieLine.Friend (GH-272): a share link's progress opens the game
│   └── infrastructure/mordie/  # GH-369: the real search and its worker messages (package infrastructure.mordie)
│       ├── BackgroundMordieSearch.kt # The real search: one throttled coroutine on
│       │                               # Dispatchers.Default stepping a BestSolutionSolver until proven (GH-222), or on 5x5+ until the fast answer is in (GH-260), publishing a volatile snapshot;
│       │                               # onSnapshot forwards each one (the browser's worker, GH-218)
│       └── SearchProtocol.kt # GH-218: the page <-> Web Worker messages as plain strings
│                                      # (start: arrangement + saved N + kept solution; progress, with the solution)
├── viewmodel/           # :shared:viewmodel - the game flows (api
│   │                      # dependency on the four modules above + coroutines)
│   └── application/viewmodel/   # GH-369: package application.viewmodel (usecase/: application.viewmodel.usecase)
│       ├── GameViewModel.kt      # The shared viewmodel interface (GH-42 WU3) — shift/newGame/save/load plus the read-only query
│       │                           # surface (listSaves/saveExists/currentSaveName/isSolved/
│       │                           # boardState/squareSide/moveCount) and restoreOnStartup
│                           # and newGameFrom(arrangement), a fresh game on a given solvable board, and
│                           # startingBoard(), the board Mordie started from, null when it sits out (GH-243); newGameFrom's `tutorial` flag (GH-288) marks
│                           # the first-launch tutorial's game, so board_solved and mordie_solution_found say `tutorial`
│       ├── GameViewModelImpl.kt  # Its one implementation (GH-42 WU3, collapsing the earlier
│       │                           # per-client viewmodels). Keeps shifts and the
│       │                           # queries; delegates every other flow to a usecase/ class. All
│       │                           # collaborators are injected, with no defaults (GH-78). Holds no
│       │                           # `View` reference — see the "viewmodel" section below
│       ├── GameViewModelFactory.kt # buildGameViewModel — builds GameViewModelImpl and its use
│       │                             # cases; the only way a platform gets one (GH-41)
│       ├── UiRequest.kt          # Sealed request/response type for the viewmodel→UI
│       │                           # interactions (ShowMessage/ConfirmRestore/ChooseSaveToRestore/
│       │                           # ChooseBoardSize (GH-44)/
│       │                           # ResolveUnsolvableSave (GH-74) + UnsolvableSaveChoice,
│       │                           # ChooseFittingLabels (GH-160)); ShowMessage.loadedSave names
│       │                           # the save a load restored (GH-166),
│       │                           # sent on
│       │                           # GameViewModel.uiRequests (GH-42 WU2)
│       ├── UiRequestChannel.kt   # The rendezvous channel behind uiRequests: ask/showMessage. One
│       │                           # per rebuild, shared by GameViewModelImpl, and every use case
│       │                           # (GH-78, GH-41)
│       ├── CurrentSaveName.kt    # The session's current save name (`var name: String?`): set on
│       │                           # save/load/repair, cleared on new game, prefills the Save dialog.
│       │                           # One per session; never persisted (GH-99)
│       ├── ShiftSource.kt        # What made a shift: ShiftKey {ARROW, HJKL} (GH-101),
│       │                           # PointerShift {ARROW, DRAG} (web, GH-110) or KeyShift (web,
│       │                           # its ShiftKey null when left-handed, GH-171); null for a click
│       ├── GameShiftSources.kt   # Which ShiftSources made this game's shifts, for board_solved.
│       │                           # shift_keys / shift_input. Reset on new game/load/repair; one
│       │                           # per session (GH-101, GH-110)
│       ├── UnsavedProgress.kt    # Whether the game has shifts no save holds: set by a shift,
│       │                           # cleared by new game/save/load/repair and by a successful
│       │                           # autosave (GH-338). Backs the web's leave-site prompt; one per
│       │                           # session (GH-110)
│       ├── AutosaveSlot.kt       # GH-338: the autosave slot's name, `Autosave_<TileLabels.wireName>_NxN`
│       │                           # (nameFor, isAutosave), and AutosaveResult (SKIPPED, SAVED,
│       │                           # FAILED); the `Autosave_` prefix is the same in every language
│       ├── SaveCatalog.kt        # Read-only SaveInfo views of the saves: infos (throws) /
│       │                           # listSaves / saveExists (swallow) / availableSavesMessage (GH-78)
│       ├── CatchingNonCancellation.kt # catchingNonCancellation — the use cases' catch-all: rethrows
│       │                                 # only CancellationException (GH-41)
│       ├── MordieHooks.kt         # GameViewModelImpl's Mordie part: binds it on new game/load/repair/
│       │                             # startup (sits out a loaded board already played on, GH-83), tracks
│       │                             # its analytics, words its line and ending (GH-83)
│       ├── MordieText.kt          # Which Mordie line or ending a game state gets (GH-83); the words are in
│       │                             # `:shared:texts` (GH-274)
│       ├── SolutionScreen.kt      # The session's solution screen: its SolutionReplay, null off it,
│       │                             # and the PlayerResult it was reached with. One per session (GH-126, GH-273)
│       ├── PlayerResult.kt        # How the player's game ended (gave up or solved) and its moves (GH-273)
│       ├── SharedProgress.kt      # What a share link says about the sender's game: Solving, Solved or GaveUp (GH-272)
│       ├── SharedResult.kt        # What a result link says (variant, seconds, moves) and SolvedRun, a solved speedrun's start and result (GH-382)
│       ├── TileLabels.kt          # The twelve label schemes (GH-354 adds the pre-reform Russian two, PREREFORM_ALPHABET, 36 labels, up to 6x6, the І written as an escape; GH-313 adds the Cyrillic two, CYRILLIC_ALPHABET; GH-322 the Greek two and GREEK_ALPHABET, 25 labels, the last one U+037E, written as an escape since every normalisation turns it into a semicolon): wireName (analytics, saves, the
│       │                             # preference), title, maxSide, fits(side), label(tile, side), sampleRow.
│       │                             # NUMBERS is the default (GH-139)
│       ├── TileLabelGroup.kt      # GH-323: the alphabet groups of the Tile labels dialog (Numbers, Numbers from 0, Latin letters, Cyrillic letters, Greek letters (GH-322), Pre-reform Russian (GH-354)),
│       │                             # each an ordered list of its schemes; a test pins that every TileLabels is in exactly one group
│       │                             # GH-332: `alphabet` (LATIN_ALPHABET, CYRILLIC_ALPHABET, GREEK_ALPHABET) and `TileLabels.lettersUsed(side)`
│       ├── AlphabetHint.kt        # GH-332: what the alphabet hint shows for a scheme and a board side: the alphabet in order and how many of its letters the board uses (null for number schemes)
│       ├── TileLabelsPreference.kt # TileLabels over a PreferenceRepository under `tile_labels`;
│       │                             # a failed read is no preference, a failed write is silent (GH-139)
│       ├── Direction.kt           # UP/DOWN/LEFT/RIGHT, what a key can mean (GH-18, shared by GH-171)
│       ├── TileSelection.kt       # A computer's selected tile (GH-170, replaced GH-101's line
│       │                             # selection): (row, col), move with wraparound, clampedTo(side)
│       ├── KeyScheme.kt           # A computer's keys (ADR-0003) per KeyboardLayout: boardKey gives
│       │                             # a BoardKey (select / shift; a left-handed shift has no ShiftKey),
│       │                             # solutionKey a SolutionKey, boardKeyLines the Controls key list's
│       │                             # first lines. The client adapts its own events to it (GH-171)
│       ├── KeyboardLayout.kt      # RIGHT_HANDED (default) / LEFT_HANDED: wireName (the preference
│       │                             # only, never analytics) and title (GH-170)
│       ├── KeyboardLayoutPreference.kt # KeyboardLayout under `keyboard_layout`, like
│       │                             # TileLabelsPreference (GH-170)
│       ├── SessionKeyboardLayout.kt # The session's layout: the preference read once; choose()
│       │                             # applies and writes it. One per session (GH-170)
│       ├── SessionTileLabels.kt   # The session's labels and TileLabelsSource: a save's labels
│       │                             # beat the preference, which beats NUMBERS. One per session,
│       │                             # so a mode switch keeps them; reads the preference once (GH-139).
│       │                             # A scheme that doesn't fit the side shows NUMBERS
│       │                             # (LETTERS_UNAVAILABLE), the preference kept (GH-160).
│       │                             # applyShared() shows a share link's labels for this game
│       │                             # only (SHARED_LINK), the preference untouched (GH-267)
│       ├── SolutionReplay.kt      # Mordie's steps on their own copy of the original arrangement,
│       │                             # stepped one shift at a time (next/previous/restart); the
│       │                             # game's board, moves and Mordie never see it (GH-126)
│       ├── SolutionSteps.kt       # SolutionStep (one step, the shortest way round its line) and
│       │                             # the step list's text, `03. Col 3 ↑ ×1` (GH-126)
│       ├── GameStart.kt           # Where the current game began: arrangement, moves, restarts (GH-349)
│       ├── SolutionState.kt       # What a view draws on the solution screen, plus RestartButton (GH-349) and GiveUpButton
│       │                             # (DIMMED/GIVE_UP/MORDIES_SOLUTION/HIDDEN) (GH-126); its moves,
│       │                             # the steps unformatted (GH-166)
│       └── usecase/               # One class per viewmodel flow, delegated to by GameViewModelImpl
│                                     # (GH-78): NewGameUseCase, SaveGameUseCase, LoadGameUseCase ->
│                                     # ResolveUnsolvableSaveUseCase (repair / new game, GH-74;
│                                     # both return LoadResult, GH-41), DeleteSaveUseCase (deletes a save and
│                                     # tracks save_deleted; not suspend, raises no request, GH-251),
│                                     # AutosaveUseCase (GH-338: not suspend, no request or status; skips
│                                     # with no unsaved moves, on a solved board or the solution
│                                     # screen; else writes what Save writes into the slot, clears
│                                     # UnsavedProgress, keeps the current save name, tracks
│                                     # autosave_written),
│                                     # StartupRestoreUseCase (restore or
│                                     # size prompt, then Mordie; runs once per session), SolutionUseCase (the Give Up row,
│                                     # entering the solution screen, the replay and its
│                                     # analytics, GH-126), RestartGameUseCase (Restart: the button's
│                                     # state, the board back to GameStart, Mordie.restart, game_restarted,
│                                     # GH-349), TileLabelsUseCase (the labels dialog's
│                                     # screen view and OK, GH-139), ControlsDialogUseCase (the
│                                     # Controls dialog's screen view, GH-170); both take `screen`
│                                     # from ScreenName.kt's one rule, SpeedrunUseCase (GH-380: switching
│                                     # the mode, the run's clock and counts, its analytics)
├── texts/               # GH-274 (WU1): :shared:texts - every text the player sees, under stable keys (an
│                          # interface per area: mordie, tutorial, dialogs, status, page, keys, reader), English
│                          # first in `texts.en`; a text with a number or a name is a function of it, so
│                          # each language words plurals and cases itself. `texts()` returns the active
│                          # language (English until GH-275 switched it on). GH-275 adds `texts.de` and `texts.ru`, a `Language`
│                          # enum and one global active language that `SessionLanguage` sets (detected from the
│                          # browser, then the `language` preference; a switch needs no reload); the web client
│                          # adds `DomLanguagePicker` and `WebLanguageFlows`. `english.txt` snapshots every key's output
└── testing/             # :shared:testing - plain JVM module of test doubles shared by every
                           # module's tests: FakeBoardModel / FakeSaveRepository / FakePreferenceRepository /
                           # RecordingAnalyticsService / FakeMordieSearch + FakeMordieSearchFactory /
                           # FakeViewModelUi (scripted UiRequest responder, GH-42 WU2)

web/                     # :web - the browser client (GH-110): `jvm()` + `js { browser(); nodejs() }`.
│                          # DOM-free code in src/commonMain (tested on the JVM and Node.js), the
│                          # page in src/jsMain. `./gradlew :web:serve -t` serves it on localhost:8080;
│                          # `build.yml`'s `deploy` job publishes it to GitHub Pages (GH-111)
├── src/commonMain/kotlin/web/
│   ├── presentation/WebGame.kt       # The browser's View: page intents (onArrow/onDrag*/onNew/onSave/onLoad/dialog answers,
│   │                    # GH-139's onLabels*, GH-163's onEscape, GH-171's onKey and onTilePressed) ->
│   │                    # GameViewModel, a WebState to the WebRenderer after every change; drains
│   │                    # uiRequests; tracks the view-layer analytics (screen views, dialog_cancelled);
│   │                    # sets each frame's announcement (GH-166); GH-338's onPageLeft and autosave(trigger) try the autosave, not while the tutorial
│   │                    # runs or an update is being applied; Update, the share link and the tutorial replay ask only if it failed
│   ├── presentation/WebDialogFlows.kt # WebGame's Save, Load, size and can't-be-solved dialogs over its modal (GH-166); Load is a loop that also runs the Delete confirmation (GH-251); the viewModel's size and unsolvable requests (GH-262)
│   ├── infrastructure/contracts/AppUpdates.kt    # GH-262: the seam to the offline worker (start/check/apply; DomAppUpdates in jsMain, FakeAppUpdates in the harness), CheckTrigger and OFFLINE_WORKER, the worker's fixed relative URL
│   ├── presentation/WebUpdateFlows.kt # GH-262: the New version available notice (ready, update_available), Update and its confirmation (update_applied), the checks' triggers
│   ├── infrastructure/contracts/AppInstall.kt    # GH-360: the seam to the browser's install offer (DomAppInstall in jsMain, FakeAppInstall in the harness) and its types; the two pure functions `safariDevice` (Safari on iPhone, iPad, Mac vs other browsers) and `installEntry` (the footer entry's show rule) moved to `InstallEntry.kt` in `web` (GH-369)
│   ├── presentation/InstallEntry.kt  # GH-360, GH-369: `safariDevice` and `installEntry`, the Install entry's pure rules, moved out of the AppInstall contract file (presentation from WU5)
│   ├── presentation/WebInstallFlows.kt # GH-360: the Install entry (footer part, click -> the browser's prompt or WebDialog.Install, install_* analytics, app_launched.display_mode); the update notice wins the footer
│   ├── presentation/WebSolutionFlows.kt # WebGame's Give Up and the solution screen's replay (GH-126, split out in GH-171)
│   ├── presentation/WebMoves.kt      # GH-343: holds the latest move (arrow, shift key, replay step) while `WebRenderer.waveRemainingMs()` says a label wave runs, makes it when it ends if still allowed; dropped by a toolbar action or a drag
│   ├── presentation/WebShifts.kt     # WebGame's shifts: `line` (one step by arrow or key, checked by the tutorial) and `shift` (renders and says any shift; GH-343 split out of WebGame)
│   ├── presentation/WebDragFlows.kt  # WebGame's drag of a row or column: press, moves, release as one shift (GH-110, split out in GH-288)
│   ├── presentation/WebControlsDialog.kt # The Controls dialog's flow over WebGame's modal and the session's mode (GH-171)
│   ├── presentation/WebAlphabetHint.kt # GH-332: the alphabet hint's flow (`[ Hint 8 ]`, `WebDialog.AlphabetHint`), shaped like WebControlsDialog; its spoken letters
│   ├── application/ShareTogglePreference.kt # GH-267, GH-272: a Share dialog toggle (`Include my tile labels` under `share_labels`, `Include my progress` under `share_progress`), on or off, read once per session
│   ├── presentation/WebSpeedrunFlows.kt # GH-380: Speedrun mode's flows: the explanation, `keepReturnPoint` and its save question, the size picker, switching off and the return, a launch in the mode, a share link leaving it, a result link's explanation and race (`openShared`, GH-382), and a solved run's stats (`WebDialog.SpeedrunStats`, opened by `WebShifts`; its answer is a `StatsChoice`: New, Share or Close, and Share asks `WebShareFlows.askResult` and comes back to the stats, GH-382)
│   ├── application/SpeedrunPreference.kt # GH-380: the remembered mode (`speedrun` = `on`/`off`), the save to come back to (`speedrun_return`) and the save name it had (`speedrun_return_name`)
│   ├── presentation/WebFrames.kt     # `WebFrames`: what `WebGame` shows now, as a WebState (GH-380, split out of WebGame)
│   ├── presentation/WebRestartFlows.kt # GH-349: `[ Restart ]` and R: a won board restarts at once, else the `RestartSave` question (Cancel / Don't save / Save through `saveFlow("restart")`), then `viewModel.restartGame`
│   ├── presentation/WebTutorial.kt   # GH-288: the first-launch tutorial's flow: starts it (switch on, not seen, no saves), checks every shift against the step's (WebShifts.line, WebDragFlows.onEnd), blocks others, the 3 s pause at step 5, Skip, step 6; `guidance()` is the frame's panel (Guidance.kt); GH-289: `offered`, `onReplay` (the `ReplaySave` question, then `begin("replay")`) and `onReplayAnswered` replay it from the Give Up row's `[ Tutorial 9 ]`
│   ├── presentation/Guidance.kt      # GH-288: the panel's step, text, Controls and the asked line (Guidance, TutorialHighlight)
│   ├── application/TutorialPreference.kt # GH-288: whether the first-launch tutorial was seen (`tutorial` = `seen`); a failed read counts as seen
│   ├── presentation/tutorial/        # GH-288: TutorialScript (the tutorial board and its four shifts), TutorialProgress (the step, and what each shift means: counts, done, blocked), TutorialText (which of Mordie's texts a step gets, for a computer and a phone), TutorialWays (GH-290: which drag, click and key lines the asked shift gets, from the selection and the hand); both only pick keys, the words are in :shared:texts (GH-274)
│   ├── presentation/PressedWith.kt   # The session's last input, read per event as input_method (GH-171)
│   ├── application/ShareLink.kt     # GH-243 (WU1): `<page address>#b=<board>` built and read; playable, or rejected
│   │                      # as invalid / unsupported_size / unsolvable. infrastructure.storage.BoardLinkFormat (ADR-0005) holds the board's bits.
│   │                      # GH-267: an optional `&l=<TileLabels.wireName>` part, read as LinkLabels (None, Unreadable or Scheme)
│   │                      # GH-272: an optional `&p=<letter><moves>` part (SharedProgress), read as LinkProgress (None, Unreadable or Sent)
│   │                      # GH-382: an optional `&r=<s|h><seconds>.<moves>` part (SharedResult), read as LinkResult (None, Unreadable or Sent); a readable one makes `l=` and `p=` ignored
│   ├── presentation/qr/              # GH-243 (WU1): a DOM-free QR encoder (byte mode, ECC M, versions 1-10: QrCode, ReedSolomon, QrTables, QrMasks) and its SVG path (QrSvg);
│   │                      # imports only the standard library, a boundary test checks it (as web.presentation.a11y)
│   ├── infrastructure/contracts/Clipboard.kt     # GH-243 (WU3): copy(text, done), which may be refused; DomClipboard (jsMain) tries the async API, then the old copy command on the selected link field
│   ├── infrastructure/contracts/PageAddress.kt   # GH-243 (WU2): the address bar's base, fragment and clearFragment (DomPageAddress in jsMain; a fake in the harness)
│   ├── presentation/WebShareFlows.kt # GH-243 (WU2): opening a link at startup and on hashchange, the Can't open and Open the shared board dialogs, and (GH-267) the Use the sender's labels prompt over the started board, and the labels toggle's flip; (WU3) the Share dialog and Copy link, and a Clipboard seam (DomClipboard in jsMain; a fake in the harness)
│   ├── presentation/WebKeys.kt       # A key outside a dialog to a PageKey: ToolbarButton's digits, 0, or a shared
│   │                    # BoardKey or SolutionKey while the board has focus (GH-171); a non-Latin
│   │                    # key counts as the Latin letter at its position (GH-200)
│   ├── presentation/WebKeyPlay.kt    # WebGame's keys outside dialogs, tile presses and the TileSelection (GH-171)
│   ├── presentation/KeyHints.kt      # The web's Controls key list and the hints under the board, in play and on
│   │                    # the solution screen (GH-171); selectKeys/shiftKeys name a key for the
│   │                    # tutorial's ways lines (GH-290)
│   ├── presentation/WebDialog.kt     # GH-382: the WebDialog types and their helpers, moved out of WebState.kt
│   ├── presentation/WebState.kt      # One frame: tiles (1-based), Moves, Mordie's spot, solved, status, WebDialog,
│   │                    # the dragged line's live offset; the Give Up row, the solution screen and
│   │                    # the replay shift to slide (GH-126); the tile labels and tileTexts (GH-139);
│   │                    # LabelOption.available and Labels.message (GH-160); the one-time focus (GH-163)
│   │                    # and announcement (GH-166); which tiles are home and Read board's words (GH-167)
│   ├── presentation/WebRenderer.kt   # fun interface render(WebState), and scrollSteps (GH-171) - the DOM on the page, a recorder in tests
│   ├── presentation/WebRequestRouter.kt # Answers each UiRequest (exhaustive `when`)
│   ├── presentation/WebLabelsDialog.kt # The Tile labels dialog's intents and flows over WebGame's modal (GH-160; the intents moved here in GH-243) - GH-323 added `onGroupOpened` and the open group (`WebDialog.Labels.open`), and the preview strip's three labels
│   ├── presentation/WebModal.kt      # WebGame's dialog machinery: open/answer a WebDialog, the button that
│   │                    # opened it, the cancel's `via` (GH-163); `ask(leadsOn)` skips the dialog-less frame
│   │                    # between chained dialogs (Load → Delete 'foo'?, GH-251)
│   ├── presentation/DialogFocus.kt   # GH-163: Focus (a FocusTarget: the game's controls by data-focus key), each
│   │                    # dialog's default focus and title; every dialog button has a key (DialogOk,
│   │                    # DialogCancel, GH-289), so a redraw under a dialog finds it again
│   ├── presentation/PageFocus.kt     # GH-164: fallbackFocus - where focus goes when its control is gone or disabled;
│   │                    # under an open dialog, the dialog's default control (GH-289)
│   ├── presentation/Arrow.kt         # Which arrow was clicked, with its viewmodel Direction (GH-201)
│   ├── Layout.kt        # layoutOf(width, height): WIDE (wider than tall) or TALL
│   ├── presentation/Slides.kt        # The eased slide after an arrow shift, a drag release or a replay shift
│   │                    # (GH-126), drawn by WrapPositions
│   ├── presentation/MessageFeed.kt   # Chat-like timing for Mordie's lines: the old one rises out, then the new rises in
│   ├── presentation/LabelWave.kt     # GH-342: timing of the label wave (600 ms on the board, a 40 ms step in the preview, 150 ms per label) and the group slide (250 ms), and the frame rules that start them (`WebState.labelWaveFrom`: any change of scheme, GH-343, arrive-only while `WebState.opening` or when the side changed; `previewWaveFrom`, `labelGroupSlideFrom`)
│   ├── Launch.kt        # startWebGame: the page's wiring (PlatformAnalyticsService "web" wrapped
│   │                    # by InputMethodAnalyticsService "rich_ui"), app_launched {mode, layout,
│   │                    # app_version, host} (GH-111) and tile_labels (GH-139); webBoard(): the
│   │                    # page's BoardImpl(maxSide = 9), shared with WebHarness (GH-207); its
│   │                    # `tutorial` switch is Main.kt's `false` until the panel is drawn (GH-288)
│   ├── infrastructure/browser/TextScale.kt     # GH-168: textScaleOf(root, appleBody): the system text size as a scale, never below 1;
│   │                    # rootFontPx: the root's size for it, null when the default already is
│   ├── Host.kt          # hostOf(hostname): PUBLIC_SITE, LOCALHOST or OTHER - only the bucket is sent (GH-111)
│   ├── presentation/Footer.kt        # footer(version, updateReady, install): the footer line as Text/Link parts, worded as the README's Credits (GH-111); with a new version, the notice and its UpdateLink part (GH-262); with an install entry, the credit flagged and the InstallLink part (GH-360)
│   ├── presentation/a11y/            # GH-179: web.presentation.a11y, screen readers and focus (also in jsMain below). web
│   │   │                # depends on it, not it on web: it imports only the standard library, the DOM
│   │   │                # and a few :shared:viewmodel and :shared:texts types, pinned by A11yBoundaryTest (GH-201). The
│   │   │                # game's ARIA moving in is GH-201's next step; a Gradle module is future work
│   │   ├── Announcements.kt # GH-166 (words in :shared:texts, GH-274): what a screen reader hears - shifts, the win, new game, load,
│   │   │                # solution steps - and the arrows' accessible names; Read board's
│   │   │                # row-by-row words, letters in the phonetic alphabet (GH-167), Cyrillic labels in the Russian spelling words (GH-313), Greek labels by the letters' names in the game's language, `alpha` to `omega`, and the question mark (GH-322), the pre-reform letters the Cyrillic scheme lacks by their traditional names (GH-354)
│   │   └── FocusTarget.kt # GH-201: a control's data-focus key, and whether focus falls back from it
│   ├── presentation/drag/            # LineDrag: one drag in pixels - axis lock past a threshold, live offset,
│   │                    # snap to whole tiles mod the side; WrapPositions: a part-shifted line's tiles
│   └── infrastructure/storage/         # BrowserSaveRepository: one KeyValueStore entry per save under
│                        # `mordovorot.save.<name>`, in SaveFileCodec's format, SaveNames' rules;
│                        # BrowserPreferenceRepository: `mordovorot.pref.<key>` (GH-139)
├── worker/                              # :web:worker (GH-218): Kotlin/JS executable, depends only on
│                                        # :shared:mordie; its Main.kt runs BackgroundMordieSearch in a
│                                        # Web Worker and posts the changed snapshots. Built into
│                                        # mordie-worker.js; its shipToWeb task copies that into :web's
│                                        # generated resources (the worker project writes, because
│                                        # `serve` moves build directories, GH-124), and
│                                        # checkWorkerShipped fails a distribution without it
├── offline/                             # :web:offline (GH-262): Kotlin/JS service worker, stdlib only. Built
│   │                                    # into offline-worker.js, a name that never changes: an installed
│   │                                    # worker only re-checks its own URL
│   ├── src/commonMain/kotlin/offline/OfflineCache.kt # DOM-free: cacheKeyOf (the root, index.html or a
│   │                                    # listed file is answered from the cache; anything else, the source
│   │                                    # map included, goes to the network), staleCaches (older
│   │                                    # `mordovorot-` caches only), the skip-waiting message
│   ├── src/jsMain/kotlin/offline/Main.kt # The worker over `self`: install caches every listed file,
│   │                                    # fetched with `cache: "reload"` and checked against its SHA-256 (a
│   │                                    # mismatch fails the install); activate deletes stale caches and
│   │                                    # doesn't claim clients; fetch is cache first; skip-waiting
│   │                                    # releases a waiting worker
│   └── build.gradle.kts                 # generateOfflineManifest lists :web's bundle and processed
│                                        # resources (no maps, dotfiles or the worker) with their hashes,
│                                        # writes OfflineManifest.kt (cache name `mordovorot-<version>-
│                                        # <first 12 hex of the files' combined hash>`) and manifest.tsv;
│                                        # shipToWeb copies the worker into :web's generated dist inputs.
│                                        # Compiling the worker builds :web's production bundle first
├── src/commonMain/kotlin/web/infrastructure/mordie/WorkerMordieSearch.kt # GH-218: the page's MordieSearch over a SearchPort
│                                        # (one worker per search; cancel terminates it); DOM-free
├── src/jsMain/kotlin/web/infrastructure/mordie/DomSearchPort.kt # GH-218: SearchPort over Worker("mordie-worker.js")
├── src/commonTest/kotlin/web/infrastructure/mordie/WorkerMordieSearchTest.kt # GH-218: with a fake port
├── src/jsMain/kotlin/web/Main.kt       # The page's composition root: BoardImpl, saves and
│                                       # preferences in localStorage, Mordie with the worker search,
│                                       # MainScope, the window's Layout; beforeunload, pagehide and
│                                       # visibilitychange (hidden) call WebGame.onPageLeft (GH-338), and
│                                       # the beforeunload prompt shows only if that autosave failed;
│                                       # the footer, once, outside #app (GH-111); stopPinchZoom;
│                                       # applySystemTextSize first (GH-168)
├── src/jsMain/kotlin/web/presentation/DomGestures.kt # stopPinchZoom: on touch screens, cancels WebKit's pinch
│                                       # events, which iOS fires whatever touch-action says (GH-149)
├── src/jsMain/kotlin/web/presentation/DomRenderer.kt # WebState -> DOM, clicks -> WebGame
│                                       # intents; the page root holds a drag's pointer capture;
│                                       # runs Slides and MessageFeed on animation frames, redrawing
│                                       # only the tiles and Mordie's line; keeps the step list's
│                                       # scroll across frames, the current step in view (GH-126);
│                                       # the board sits in `.stage`, the box the tall layout's
│                                       # tiles are sized from (GH-147)
├── src/jsMain/kotlin/web/presentation/DomBoard.kt   # The board: tiles, arrows and pointer drags -> WebGame, split from DomRenderer (GH-171).
│                                       # Its cells are kept and rewritten across a slide; on a computer, where
│                                       # WebState.keepsBoardFrom says, across a frame too, so a screen reader hears
│                                       # the live region rather than a refocused board
├── src/jsMain/kotlin/web/presentation/DomKeyboardMode.kt # GH-171: the selection's outlines and the key hints, drawn beside the board
├── src/jsMain/kotlin/web/infrastructure/browser/DomTextSize.kt # GH-168: at load, reads the browser's font size and (iPhone/iPad)
│                                       # Dynamic Type from a removed `-apple-system-body` probe; sets
│                                       # `--text-scale`, and the root font size where the default isn't it
├── src/jsMain/kotlin/web/presentation/DomFooter.kt  # fillFooter: the <footer>'s links in a new tab (GH-111), wide-only parts in
│                                       # `.wide-only` (GH-147), the Update button (GH-262), the Install entry and a `.credit` span around the credit (GH-360);
│                                       # drawFooter hands focus on when the control it holds goes away (GH-360); Main creates the empty
│                                       # <footer> and DomRenderer redraws it when WebState.footer changes
├── src/jsMain/kotlin/web/presentation/DomLanguagePicker.kt # GH-275: the language picker in the page's top right corner, outside #app like the
│                                       # footer and kept across frames: `EN DE RU` toggles (aria-pressed, a native-name title) and a
│                                       # native <select> over a visible `EN ▾`; Main creates its element before the <footer> (Tab
│                                       # order), DomRenderer shows the language in it and `setBehindDialog` makes it inert
├── src/jsMain/kotlin/web/infrastructure/browser/DomAppInstall.kt # GH-360: AppInstall over beforeinstallprompt (kept, preventDefault), appinstalled and display-mode: standalone; created first in Main.kt so an early event isn't missed
├── src/jsMain/kotlin/web/infrastructure/browser/DomAppUpdates.kt # GH-262: AppUpdates over navigator.serviceWorker: registers offline-worker.js,
│                                       # ready = a waiting worker beside an active one, apply = skip-waiting message then
│                                       # reload; every failure (no workers, offline, no worker file) is dropped
├── src/jsMain/kotlin/web/presentation/DomQr.kt      # GH-243: the Share dialog's QR code as an inline SVG from QrSvg, hidden from readers
├── src/jsMain/kotlin/web/presentation/DomDialogs.kt  # The modal dialogs, and Escape -> WebGame.onEscape (GH-163, listenForEscape);
│                                       # DomElements.kt: element/text/button helpers, and KeyboardEvent.composing
├── src/commonMain/kotlin/web/presentation/Glide.kt # GH-380: which change a frame glides into, and the cells only one of the two boards has
├── src/commonMain/kotlin/web/presentation/LabelMotion.kt # GH-342: the running label wave and group slide on a clock; hands DomBoard and the labels dialog each cell's old text and CSS `animation-delay` (negative once under way, so the per-frame rebuild resumes it); no animation frames, the browser plays the keyframes
├── src/jsMain/kotlin/web/presentation/DomLabelsDialog.kt # GH-323: the Tile labels dialog's DOM: the preview strip, the group headers (`aria-expanded`) and the open group's two radio options side by side; a row that doesn't fit the board is focusable, and its limit covers it (GH-343)
├── src/jsMain/kotlin/web/presentation/a11y/DomKeyboard.kt # GH-163: Tab wraps inside the open dialog, the page
│                                       # behind it `inert`, applyFocus puts a FocusTarget on the page;
│                                       # keeps the focused control across redraws, else the fallback
│                                       # it is given, and drops held Enter repeats (GH-164)
├── src/jsMain/kotlin/web/presentation/DomPlayKeys.kt # GH-171: keys outside dialogs -> WebGame.onKey, and PressedWith from
│                                       # every keydown and pointerdown, in the capture phase
├── src/jsMain/kotlin/web/presentation/DomSolution.kt # The step list, Prev/Next/Restart and the Give Up row (GH-126), with its `[ Tutorial ]` button (GH-289); GH-332: `[ Hint ]` between them, `[ Tutorial 9 ]`
├── src/jsMain/kotlin/web/presentation/DomSpeedrunDialogs.kt # GH-380: the speedrun explanation (GH-382: a result link's friend line above it), save question and stats (GH-382: with Share)
├── src/jsMain/kotlin/web/presentation/DomModePicker.kt # GH-381 (GH-380's Speedrun switch before it): the mode picker in the top left corner, outside #app and first in <body>, as the language picker is: three toggles or a dropdown; marks `body.speedrun-offered` while it shows
├── src/jsMain/kotlin/web/presentation/DomCover.kt # GH-381: a hidden run's cover, a focusable non-button keyed `board`, whose pointerdown reveals
├── src/jsMain/kotlin/web/presentation/DomMordie.kt # GH-381: Mordie's spot and message feed, split from DomRenderer
├── src/jsMain/kotlin/web/presentation/DomGlide.kt # GH-380: draws a frame that carries a Glide through View Transitions: staged and bent on a computer, with the edge cells' rules (off until GH-394: DomRenderer passes `still` as always true)
├── src/jsMain/kotlin/web/presentation/DomSpeedrunTimer.kt # GH-380: the time beside Moves, rewritten on a 250 ms interval while the clock runs
├── src/jsMain/kotlin/web/presentation/DomToolbar.kt # The toolbar's buttons, those WebState.offers (GH-380), split from DomRenderer
├── src/jsMain/kotlin/web/presentation/DomAlphabetHint.kt # GH-332: the alphabet hint dialog's grid of letters (the board's in an outline, the rest greyed)
├── src/jsMain/kotlin/web/presentation/DomGuidance.kt # GH-288: the tutorial's bubble and buttons (they stand where the toolbar does, and are the
│                                       # element Mordie's arriving line rises from) and the asked line's highlight, placed by DomBoard
├── src/jsMain/kotlin/web/presentation/a11y/DomBoardGrid.kt # GH-167: during play, the tiles as a table for screen
│                                       # readers - a row element per board row, each cell heard as
│                                       # said (`delta, in place`), a wrapped copy aria-hidden - and the hidden Read board
│                                       # button, which says its words through DomAnnouncer. In keyboard
│                                       # mode a grid, one Tab stop, the selected cell its
│                                       # aria-activedescendant; on the solution screen a named group, one Tab stop
├── src/jsMain/kotlin/web/presentation/a11y/DomAria.kt # GH-201: every role and aria- attribute the page sets (dialogs, radios,
│                                       # lists, hidden, shortcuts); A11yBoundaryTest keeps them out of the rest of web
├── src/jsMain/kotlin/web/presentation/a11y/DomAnnouncer.kt # GH-166: says WebState.announcement through #announcer,
│                                       # emptied then refilled after 100 ms so a repeat is re-read
├── src/jsMain/kotlin/web/infrastructure/storage/LocalStorageStore.kt # KeyValueStore over window.localStorage
├── src/jsMain/resources/index.html     # The page: `<title>Mordovorot</title>`, links the
│                                       # sheets below in this order (the cascade relies on it), loads web.js;
│                                       # #announcer, the polite live region, next to #app so no redraw
│                                       # or `inert` touches it (GH-166); the `text-scale` meta, for
│                                       # Chrome for Android's text size (GH-168); GH-357: links the manifest,
│                                       # the favicons and the apple-touch icon, the two `theme-color`
│                                       # metas (--page, light and dark) and the iOS/Android web-app metas
├── src/jsMain/resources/manifest.webmanifest # GH-357: the installable app's manifest (id `mordovorot`, start_url
│                                       # and scope `./`, `standalone`, the light --page colour, three icons); its name
│                                       # and `./` are fixed for good (ADR-0007)
├── src/jsMain/resources/icons/         # GH-357: icon-192/512, icon-maskable-512, apple-touch-icon (180) and
│                                       # favicon-32, committed PNGs; the offline worker lists them with the
│                                       # rest of jsProcessResources. Rendered by scripts/web/icons/render_icons.js
├── src/jsMain/resources/palette.css    # GH-165: the colour tokens, light and dark (one set of tile
│                                       # colours for both); linked first
├── src/jsMain/resources/styles.css     # The look: layout tokens, wide/tall by `orientation` (as layoutOf
│                                       # counts), panel, toolbar, footer; wide: the page is
│                                       # the window's height, the board's room from named column
│                                       # widths and a one-line footer, no size container (GH-148);
│                                       # past 16px tiles the page scrolls and rows wrap (GH-168)
├── src/jsMain/resources/buttons.css    # Buttons and the keyboard focus ring (GH-163), split from
│                                       # styles.css (GH-168)
├── src/jsMain/resources/fit.css        # GH-148: fitting phones: tall, the page is the window's
│                                       # height and tiles fit `.stage` (GH-147), scrolling past 16px
│                                       # tiles (GH-168); wide, the one-line footer and tighter spacing
│                                       # on short and narrow phones
├── src/jsMain/resources/tutorial.css   # GH-288: the bubble (its min-height keeps the board's size from one step to the next), the
│                                       # dashed highlight with its halo, the asked arrow; linked after keyboard.css
├── src/jsMain/resources/keyboard.css   # GH-171: a computer's board: the selection's outlines (hidden until a select or shift key, GH-287),
│                                       # the board's focus ring, the key hints
├── src/jsMain/resources/board.css      # GH-153: tile colours by home row/column, arrows, solve
│                                       # animations; no arrows under `pointer: coarse` (GH-111);
│                                       # tile labels grow with `--text-scale`, capped (GH-168); Cyrillic letter pairs get a smaller cap (GH-313)
├── src/jsMain/resources/dialogs.css    # GH-153: the modal dialogs
├── src/jsMain/resources/labels.css     # GH-323: the Tile labels dialog's preview strip, group headers and scheme rows (moved out of dialogs.css)
├── src/jsMain/resources/toggle.css     # GH-267: the Share dialog's `Include my tile labels` switch
├── src/jsMain/resources/language.css   # GH-275: the picker's corner spot; toggles on wide windows, the dropdown under the phone breakpoint
├── src/jsMain/resources/glide.css      # GH-380: the names, timing and keyframes of a glide between two boards
├── src/jsMain/resources/speedrun.css   # GH-380: the switch, the row kept above the game for it where it would cover it, the bigger
│                                       # board and slimmer panel under `.app.speedrun`, the time and the stats
├── src/jsMain/resources/solution.css   # GH-153: `.app.solution` and the step list (GH-126); its
│                                       # tall `.steps` overrides the base `.steps` by coming later
├── src/commonTest/kotlin/web/scenario/ # GH-110 end to end: WebGame over startWebGame's wiring
│                                       # (WebHarness), recording each WebState (startup, play,
│                                       # save/load, unsaved progress, drag, analytics; GH-126 give up; GH-288 the tutorial,
│                                       # with WebHarness's `firstLaunch` (else it seeds `tutorial=seen`);
│                                       # GH-139 tile labels; GH-166 announcements, as WebHarness.said)
├── src/commonTest/kotlin/web/presentation/FooterTest.kt # GH-111: the footer's wording and links; GH-262: the notice, and the worker's relative URL; GH-360: the install entry, narrow and wide, and the credit flags
├── src/commonTest/kotlin/web/presentation/InstallDetectionTest.kt # GH-360: safariDevice over real user agents (Safari on iPhone, iPad, Mac vs other iOS browsers, Chrome, Firefox, in-app views)
├── src/commonTest/kotlin/web/presentation/InstallEntryTest.kt # GH-360: installEntry's show rule as a table
├── src/commonTest/kotlin/web/scenario/FakeAppInstall.kt # GH-360: the browser's install support, scripted (offer, answer, appinstalled), and the user agents the scenarios use
├── src/commonTest/kotlin/web/scenario/WebInstallScenarioTest.kt # GH-360: when the entry shows, the prompt, the Safari steps, focus
├── src/jvmTest/kotlin/web/LanguageStylesTest.kt # GH-275: the picker shows the toggles on wide windows and the dropdown on phones
├── src/jvmTest/kotlin/web/UpdateNoticeStylesTest.kt # GH-262: the footer's Update looks like a link and keeps a keyboard ring
├── src/commonTest/kotlin/web/HostTest.kt # GH-111: hostOf's buckets
├── src/commonTest/kotlin/web/LayoutTest.kt, SlidesTest.kt, MessageFeedTest.kt, LabelWaveTest.kt, LabelMotionTest.kt (GH-342)
├── src/commonTest/kotlin/web/presentation/a11y/      # AnnouncementsTest (GH-179); DialogFocusTest, PageFocusTest are in web/presentation/ (GH-201)
├── src/commonTest/kotlin/web/infrastructure/browser/TextScaleTest.kt # GH-168: textScaleOf's ratios, floor and bad readings;
│                                       # when rootFontPx leaves the default alone
├── src/commonTest/kotlin/web/presentation/drag/     # LineDragTest, WrapPositionsTest
├── src/commonTest/kotlin/web/presentation/tutorial/ # TutorialScriptTest, TutorialProgressTest, TutorialTextTest (GH-288), TutorialWaysTest (GH-290)
├── src/commonTest/kotlin/web/application/ # ShareLinkTest, ShareLinkResultTest (GH-382), ShareTogglePreferenceTest, TutorialPreferenceTest, SpeedrunPreferenceTest (GH-380) (GH-369: moved with their classes)
├── src/commonTest/kotlin/web/infrastructure/storage/  # BrowserSaveRepositoryTest, BrowserPreferenceRepositoryTest
│                                       # over InMemoryKeyValueStore
├── src/jvmTest/kotlin/web/layers/      # GH-369: LayerRules (which layer may import which), LayerRulesTest (a failing fixture per rule),
│                                       # LayerBoundaryTest (the rules over every main source set; runs in `./gradlew check`)
├── src/jvmTest/kotlin/web/WebManifestTest.kt # GH-357: the manifest's members, relative URLs, colours and icon files
├── src/jvmTest/kotlin/web/Palette.kt   # GH-357: palette.css's tokens, light and dark, for tests that pin a copy
├── src/jvmTest/kotlin/web/AppIconsTest.kt # GH-357: the icon PNGs' sizes, opacity, tile colours (from palette.css) and maskable safe zone
├── src/jvmTest/kotlin/web/IndexPageTest.kt # Pins the title rule (the title appears only in the tab); GH-357: the manifest, icon and theme-colour links
│                                       # and relative asset URLs (GH-111: the public site's sub-path);
│                                       # every sheet linked, in order (GH-153); #announcer (GH-166);
│                                       # the `text-scale` meta (GH-168)
├── src/jvmTest/kotlin/web/presentation/a11y/AnnouncerStylesTest.kt # GH-166: .visually-hidden clips, never hides from
│                                       # screen readers (no display: none or visibility: hidden)
├── src/jvmTest/kotlin/web/presentation/a11y/A11yBoundaryTest.kt # GH-201: nothing in web.presentation.a11y imports another package of web
├── src/jvmTest/kotlin/web/presentation/a11y/KeyboardFocusStylesTest.kt # GH-163: the focus ring waits for the first key
├── src/jvmTest/kotlin/web/BuildInfoTest.kt, CreditsTest.kt # GH-111: the stamped version is the
│                                       # build's; the footer's credit matches the README's
├── src/jvmTest/kotlin/web/PhoneFitStylesTest.kt # GH-147, GH-148: pins the tall and wide fit rules
│                                       # (styles.css, fit.css, solution.css)
├── src/jvmTest/kotlin/web/TextSizeStylesTest.kt # GH-168: text in rem, tile labels' cap; with
│                                       # larger text, rows and step lines wrap, the columns beside
│                                       # the board leave it 16px tiles, never wider than the window
├── src/jvmTest/kotlin/web/ColourContrastStylesTest.kt # GH-165: palette.css's text pairs, non-text
│                                       # edges and every tile label of every board meet WCAG AA
│                                       # in both themes; pins board.css's tile formula (Wcag.kt)
└── build/generated/buildInfo/          # BuildInfo.VERSION, written by :web:generateBuildInfo from
                                        # the root build.gradle.kts's version (GH-111)
```

The root project holds no code (GH-228): it only aggregates the modules. Each `shared/` module
and `web` use KMP's source sets (`src/commonMain/kotlin`, `src/commonTest/kotlin`) — see
"Dependencies" below.

## Layers

The sections below describe each part's design. Inside the layers above, the game is classic MVVM:
`board_model` is an interface + one implementation; the view is the browser's
`web.presentation.WebGame` (no interface: it is the only client).
`viewmodel` (GH-42) is the shared `GameViewModel` interface + one `GameViewModelImpl`
(`:shared:viewmodel`, GH-41),
holding no reference to any `View` — it communicates with whichever `View` is driving it
through a request channel instead of a constructor-injected dependency. Callers should always depend on an interface, not an impl,
to keep layers swappable.

### board_model (domain layer: `domain.board_model`)
Core game state and rules: board array, shifting, reset, and the win check
(`isCorrect`). No dependency on `viewmodel` or `view`.

**Board size (GH-44):** the board stays square, with a side of 3–6 (default 4; 6 since GH-160).
`BoardImpl(maxSide)` widens that limit (default `BoardSize.MAX`); only the web builds it with 9, for
the very large sizes 7–9 (`BoardSize.VERY_LARGE`, GH-207), so a board stops at 6 elsewhere.
`BoardSize` holds that range and its validation — the single place it lives, per
this layer's "range validation lives in `board_model`, the view translates but
does not validate" rule (see the 1-based display dialect note under `view`).
`BoardImpl.newGame(side)` is the only operation that ever changes the side: it
validates first, so an out-of-range value throws with the current board left
untouched, then reallocates and shuffles. `resetGame()` keeps its older meaning —
reshuffle at the same size. Every shuffle is solvable (GH-74): `Solvability`
holds the parity rule, and `resetGame()` swaps tiles 0/1 when the shuffle lands
on an unsolvable board. Nothing resizes an *in-progress* board: every
size-setting surface starts a fresh game instead. The side mutates in place rather than the board instance being swapped.

**Move count (GH-62):** `BoardImpl` owns the move rule — a move is a run of
consecutive shifts on one row or column. Each shift checks bounds first, then
counts a move only if its line differs from the last shift's. `resetGame`/`newGame`
zero the count; `restoreState(state, moveCount)` sets it and clears the last line,
so the first shift after a load always starts a new move.

### mordie (GH-83: the computer opponent; domain layer `domain.mordie`, the real search in `infrastructure.mordie`)
Pure domain: plain `IntArray` arrangements, no dependency on `board_model`,
`storage`, `viewmodel` or `view` (`viewmodel` → `mordie`). `IdaStarSolver` searches the
game's original arrangement for its shortest solution in the GH-62 move metric, with
`MoveMetricHeuristic` as the admissible bound, and, once `BestSolutionSolver` has built it in
slices beside the search, the larger bound of a `PatternDatabase` (GH-282). It runs in slices, so
`BackgroundMordieSearch` can throttle it (about half of one core; the constants sit in
one place for the GH-41 mobile port), and memory stays O(depth). A search started from a
saved N begins at N + 1, so it never re-reports below it. In the browser the search runs in a
Web Worker (GH-218): `SearchProtocol` carries the start and the progress between the page's
`WorkerMordieSearch` and the worker, so the page's timers aren't delayed and a hidden tab keeps
searching. Loading an unproven save (GH-224) starts the search with the kept solution, so the
`BestSolutionSolver` skips the fast solver and goes on from the saved N. `Mordie` turns the player's
shifts into the line state: a check every 5 shifts, a reveal of "found", and the outcome
frozen on solve, using Mordie's live state at that shift. Its `MordieSnapshot` (with the proven flag and R, GH-224) mirrors
`domain.storage.SavedMordie` on purpose, so `mordie` never imports `storage`; `MordieHooks` maps
between the two. The page builds one `Mordie` per session. `GameViewModelImpl` reaches it through `MordieHooks`, which
`buildGameViewModel` builds so it tracks through the decorated analytics.
Mordie plays every board size, 3x3 to 9x9 (GH-225); only a loaded board already played on, with no
Mordie data, is sat out through `Mordie.clear()` (GH-83).
Test builders default to an inert `Mordie(MordieSearchFactory.NONE)`, so unit tests never
leave real searches running.

### viewmodel (GH-42: ViewModel-style, no View reference; application layer `application.viewmodel`)
**Status: landed (WU4/4 of the GH-42 redesign — final WU).** Everything described below is
real and in use; the `presenter` package/naming this superseded is gone.

Mediates between `view`, `board_model`, and `storage`, but never calls into `view`
directly. `GameViewModel` is one interface (shift/newGame/save/load plus the
query surface a View needs — `isSolved`/`boardState`/`squareSide`/`moveCount`/`listSaves`/
`saveExists`), and `GameViewModelImpl` is its one implementation. It keeps the shifts and
queries and delegates each other flow to a use case in `viewmodel.usecase` (GH-78), all
sharing one `UiRequestChannel`. Every collaborator is a constructor param with no
default: `buildGameViewModel` wires them; tests build it through `testViewModel`'s fakes.

The interactions that used to be blocking calls into `View` (`showMessage`,
`confirmRestore`, `chooseSaveToRestore`, and later the size and unsolvable-save prompts)
are now `application.viewmodel.UiRequest<R>` values sent on `ViewModel.uiRequests`, a
`Channel.RENDEZVOUS` the owning `View` drains in a sibling coroutine and answers via
`UiRequest.respond`. `WebGame` hands each to `WebRequestRouter`, which routes it to the
web dialog that answers it; `ShowMessage` becomes the status line. Rendezvous delivery
(the channel has zero buffer, and `UiRequestChannel.ask()` doesn't return until the View has actually
handled the request) is what keeps message/prompt ordering identical to the old
blocking-call behavior. The one invariant that keeps this deadlock-free: a View's
request handler must never call a request-raising `ViewModel` method
(`saveGame`/`loadGame`/`restoreOnStartup`) from inside
itself — only the plain query methods are safe there, and `deleteSave` (GH-251), which is not
`suspend` and raises no request. All of them are `suspend`; a cancelled coroutine resumes them with `CancellationException`, which
each use case's catch-all (`catchingNonCancellation`) rethrows rather than swallows (ordinary
structured-concurrency hygiene).

**Mordie wiring (GH-83).** `ViewModel.mordieLine()` (the text after `Mordie:`, or `null`)
and `mordieEnding()` (the solved title, or `null` → `Congratulations ✓`) are plain
queries. `shift()` calls `mordie.onShift()` and then, on solve, `mordie.onSolved()`;
`newGame` starts Mordie fresh; `saveGame` passes `mordie.snapshot()`. A
successful load binds Mordie through one rule: a solved save with Mordie data gets that
outcome, a solved save without it clears Mordie, a found save resumes found, a searching
save with a solvable original resumes at its N, and anything else (and a Repair) starts
fresh from the loaded board if it has no moves yet, or clears Mordie if it has. All of this
lives in `MordieHooks`. In the web, `WebState` carries the line and the solved title
(`mordieEnding() ?: WebGame.SOLVED_TITLE`). Every `restoreOnStartup` path ends with
`mordie.ensureStarted`, which does nothing once Mordie is bound.

**Give Up and the solution screen (GH-126).** Mordie's search keeps its solution's moves
(`SearchProgress.solution`), `Mordie` holds them, and a found save stores them. `SolutionUseCase`
owns the rest: `giveUpButton()` from Mordie's state and the board, entering the screen
(`giveUp()`, `showSolution()` after a win, or a load of a solution-screen save), and the
replay. On the screen the board holds the original arrangement with 0 moves, which is exactly
what a save there writes; `SolutionReplay` steps its own copy, so a replay never counts moves,
feeds Mordie, fires `board_solved` or sets unsaved progress. While it is open,
`boardState()` is the replay's, `shift()` does nothing and `mordieLine()` says how many moves
Mordie made. `replayNext()`/`replayPrevious()` return the one shift they made, so a view can
animate it. `SolutionScreen` is one per session, like `CurrentSaveName`. The give-up confirmation is the view's, like
`[ New ]`'s size picker, not a `UiRequest`: `WebGame` asks, then
calls the synchronous `giveUp()`. `screen_solution` is tracked here rather than in the views,
since all four ways onto the screen are shared flows.

**Speedrun mode (GH-380).** The run lives in the
viewmodel: `Speedrun` is the session's mode and its `SpeedrunRun` (started by the first input,
frozen at the solve, with shifts and cursor steps), `SpeedrunUseCase` owns switching, the run
and the return to the normal game, and the clock is an injected `() -> Long` (system time in the
web client). In the mode Mordie doesn't search and nothing is autosaved.
The viewmodel part is in: a view reads `speedrun()` (a `SpeedrunState`, `null` off the mode),
switches with `switchSpeedrun`, reports `cursorStep()` and `tileSelected()`, and comes back with
`returnFromSpeedrun`; `SpeedrunTime` words the clock. Before switching on it asks
`keepReturnPoint()` (a `ReturnPoint`) what will bring the normal game back.
On the web `WebSpeedrunFlows` switches between the modes (`GameMode`, which the picker shows as
`WebState.modePicker` and asks for with `onMode`) and shows the stats; `WebFrames` leaves out Mordie, the
Give Up row and the tutorial, and `WebState.offers` says which toolbar buttons the mode keeps
(`ToolbarButton.inSpeedrun`). On the page the mode picker stands outside `#app` (`DomModePicker`), the
time rewrites only itself (`DomSpeedrunTimer`), and the app's `speedrun` class sizes the board
(`speedrun.css`, which also stacks a computer's wide window around the board), so a speedrun coming or going rebuilds a computer's board (`WebState.keepsBoardFrom`). `WebState.glide`, one-time like `focus`, marks the frame after a switch of mode or a New of another size; (Off until GH-394: every change is drawn at once.) `DomGlide` draws that frame inside `document.startViewTransition`, so it lands a frame later, and frames arriving meanwhile replace it; one arriving after it has drawn rebuilds the named elements, which ends the animation early.

**Hidden start (GH-381).** A variant of Speedrun mode: `SpeedrunVariant` on `Speedrun`, switched
with `switchSpeedrun(variant, …)` (`null` is Normal), and `SpeedrunState.covered` until
`revealSpeedrun()` starts the clock; while covered the viewmodel takes no shift, cursor step or
tile press, and a hidden run has no Restart. On the web the mode flows, the remembered variant
(`SpeedrunPreference`) and the events are in, and so is the covered run: `WebState.covered` and
`coverLine`, `WebGame.playable`, `WebSpeedrunFlows.onReveal`, and `WebKeys.reveals`, which reads
the focused control's kind from `KeyPress.target` (`DomPlayKeys`). On the page `DomCover` stands in the board's place
(`DomBoard` draws no tile, arrow or cell while covered, and keeps nothing of the last board; it is a
focusable non-button, as Enter and Space on a button would not reach the reveal), and `DomModePicker`
replaces the Speedrun switch.

### view (presentation layer: `web.presentation`)
UI only: `web.presentation.WebGame` drives the page, renders the board and
calls into `GameViewModel`. Should not manipulate `board_model` directly. The terminal client
(GH-3, GH-18) and the line-based console mode (GH-79) are gone (GH-228).

**1-based display dialect (GH-10):** displayed tile values are 1-based by default;
`board_model` and `storage` stay 0-based. `application.viewmodel.TileLabels` is the single
translation point: `NUMBERS` adds 1, and the other schemes (GH-139) label the 0-based
tile their own way. `WebState.tileTexts` is read from `GameViewModel.tileLabels()` on every frame, so nothing
parses a typed index.
Range validation lives in `board_model` (`BoardImpl`'s bounds check), not `view`.

`BoardImpl.restoreState` and `SaveFileCodec`'s validation errors avoid
stating an explicit numeric range (e.g. "contain each of N tile values
exactly once" rather than "permutation of 0..N-1") so they read correctly
next to the 1-based board when shown in a Load dialog message.

### storage (the contracts in `domain.storage`, the codecs and formats in `infrastructure.storage`)
Persistence for save games and preferences. `SaveRepository` is the contract `viewmodel`
depends on; the web's `BrowserSaveRepository` is the only class that touches the saves, one
`localStorage` entry each (deleted by `KeyValueStore.remove`, without decoding it, so a corrupted save can go too, GH-251), and `BrowserPreferenceRepository` (GH-139) the preferences.
`PreferenceRepository` is a plain string store, so `storage` still knows no viewmodel types;
`application.viewmodel.TileLabelsPreference` gives it a type. The save format (`SaveFileCodec`) and the accepted names (`SaveNames`)
live in `:shared:storage` so every platform reads and writes the same saves (GH-110). No dependency on `board_model`, `viewmodel`, or `view` — it
deals in plain data (`SavedBoard`), not domain objects.

Text save format (the `.save` text of the terminal days, read-only since GH-237 and deprecated since GH-241: `TextSaveFormat` is `@Deprecated`, and `SaveFileCodec.decode` suppresses the warning because old saves must keep loading; no removal date; GH-228 has no import): line 1 is the square side, line 2 the space-separated tile
values, line 3 the move count (GH-62). A missing or blank line 3 (a save from
before GH-62) loads as 0; a non-integer or negative one is a
`SaveFileFormatException`. GH-83 adds two optional lines: line 4 is the original
arrangement and line 5 is `<N> found` or `<N> searching`. A missing or blank line 4 (an
older save, or a GH-74 Repair save) means no Mordie data. Once line 4 is present, a bad
line 4 or 5 is a `SaveFileFormatException`. GH-126 adds two more: line 6 is Mordie's solution on
a found save, space-separated `r<i>:<k>`/`c<i>:<k>` (rotate row i right, or column i down, by k),
and line 7 is `solution` on a save made on the solution screen. A missing or blank line means
neither; a solution that doesn't solve the original in N moves is a `SaveFileFormatException`.
GH-139 adds line 8, the tile labels' wire name, which every save of that era wrote; lines 4-7 are blank
where they don't apply, which older builds already read as "nothing there". A missing or blank
line 8 means no labels, and any other word is kept, so a name this build doesn't know loads with
the preference rather than as a corrupted save.
GH-224 adds line 9, `unproven <R>`, written only for a found answer not proven shortest, R being the
largest length the exact search had ruled out (0 to N-2). A missing line, or a first word this build
doesn't know, reads as proven; `unproven` on a searching save or with R out of range is a
`SaveFileFormatException`. Old builds stop at line 8 and read such a save as proven.

Packed format (GH-237, ADR-0004; the only format written; the text format above is read-only): a save that starts with `~`
is base64url, no padding, of a bit stream: a header (the side in 4 bits, the labels in 3 bits, the status in 2 bits,
the solution-screen and has-solution flags), the labels' name when it is not one of the known ones, the move count
as a varint, the current board and Mordie's original as Lehmer codes (a permutation as digits of shrinking range),
N and, when unproven, R as varints, and last Mordie's solution, one joint number (axis, index, shift) per move.
Every width that depends on the side is read after the side. `SaveFileCodec.decode` sends a save starting with `~`
to the packed reader (V1, behind `PackedSaveFormat.Version` since GH-313, so several versions can be read in parallel), a digit, whitespace or an empty save to the text reader, so old saves keep loading, and any other first character throws `SaveFromNewerVersionException` (a `SaveFileFormatException`), which the loader words as a save from a newer version. The Cyrillic label names (GH-313) are not in V1's list and take its escape (code 7 + UTF-8 name), so older builds load such a save with the preference's labels; and `encode` accepts a side of 2 to 15 only; a save that fails either is a
`SaveFileFormatException`. A 9x9 save with a 340-move solution is about 600 characters (2.1 KB as text).

### analytics (infrastructure layer: `infrastructure.analytics.contracts`, `infrastructure.analytics`)
Cross-cutting: `AnalyticsService` is injected into `viewmodel` (and any layer
that needs to track an event), currently backed by `NoopAnalyticsService`.
`InputMethodAnalyticsService` (GH-3) decorates another `AnalyticsService`,
adding an `input_method` property (`keyboard` or `rich_ui`, the press that fired the event,
GH-171; `mouse` went with the terminal, GH-228) to every forwarded event — the decorator pattern lets the page distinguish events
by input method without `GameViewModelImpl` itself knowing which UI mode is
running. `PlatformAnalyticsService` (GH-110) adds `platform` the same way; it is the
innermost decorator, wrapping the outermost service in `startWebGame`, so
`app_launched` and `input_mode_switched` carry it too. Its value is always `web` now; the property
stays for the mobile clients.

`board_solved` (GH-62) is tracked in `GameViewModelImpl`, not a View: every shift goes
through one private `shift` helper that fires it when the shift turns an unsolved
board into a solved one, so it covers every client. Loads bypass that helper,
so restoring a solved save never fires it. GH-83 adds `mordie_result`/`mordie_moves` to it
and tracks `mordie_solution_found` from the same helper, when a 5-shift check reveals
the solution. `shiftRow`/`shiftColumn` (GH-110, a web drag) run the same helper over several
steps: each is a board shift Mordie counts, and solved is checked once at the end, so a drag
passing through the solved board doesn't fire it. `shift_keys`/`shift_input` follow the solving
shift's `ShiftSource`.

### Composition root (GH-78)
`web`'s `Main.kt` (GH-110) is the only production code that constructs collaborators. Production
classes take every collaborator as a constructor parameter with no real-implementation default;
value defaults (a board side, a flag) are fine. Tests build through `testing/`'s `testViewModel`
and the web scenario harness, which call the same functions with fakes.

It builds the page's
collaborators and hands them to `startWebGame` (`Launch.kt`), which decorates analytics
(`platform: web`, then `input_method` from the last press for everything but `app_launched`), calls
`buildGameViewModel` and starts a `WebGame`. At start, `WebGame` begins the first-launch tutorial
(`WebTutorial`, GH-288) when the switch is on, `tutorial` isn't `seen` and there are no saves; else it runs the
startup (a share link, else `restoreOnStartup`). The tutorial leaves the link in the address until it ends, and Skip runs the startup; a replay (GH-289) starts the same tutorial from the Give Up row, and the tutorial's game re-arms `restoreOnStartup` so its Skip can run the startup again.
`Main.kt` also passes the stamped `BuildInfo.VERSION` and `hostOf(window.location.hostname)` for
`app_launched` (GH-111), and appends the footer to `<body>` once, outside `#app`, which
`DomRenderer` rebuilds (all of it every frame, but for a computer's board, GH-171).
The web scenario tests go through the same `startWebGame` with fakes.

### Board-size surfaces (GH-44)
Two entry points, both of which *start a fresh game* rather than resizing the
running one: a startup prompt raised by
`StartupRestoreUseCase.restoreOnStartup` as `UiRequest.ChooseBoardSize`, and the page's `[ New ]`
button (1 on a computer), which opens the
same picker. (The terminal's `--size=N` flag went with it, GH-228.) Both funnel into `GameViewModel.newGame(size, trigger)` →
`BoardImpl.newGame`, which is also where `new_game_size_selected` is tracked
(only on success). Save/load auto-resizes instead of rejecting a size
mismatch (WU5) — `BoardModel.restoreState` is the second way (besides
`newGame`) the board's side ever changes: it derives `squareSide` from the
restored state's own length, so loading a save of a different size resizes
the board to match rather than requiring a coincidental match. There is no
`size_mismatch` outcome any more; every successful `saves.load()` restores.

**Save size visibility (WU4).** Every surface that lists a save's name — the
startup restore dialog, the mid-game Load dialog, and the "not found"/"no save
named" messages — also shows that save's board size, so a
player can tell up front what size loading it will resize the board to.
`GameViewModel.listSaves()` returns `List<SaveInfo>` (`name` + nullable
`squareSide`, `viewmodel/SaveInfo.kt`) instead of bare names; `squareSide` is
`null` when the save can't be read (corrupted/IO error) rather than dropping
the entry. `UiRequest.ConfirmRestore`/`ChooseSaveToRestore` now carry
`SaveInfo` too. No save-file-format change — `SaveCatalog` derives each
size from `saves.load(name)?.squareSide`, one extra read per save already
being listed.
`SaveInfo.solvable` (GH-74) comes from the same read via `Solvability`;
`display()` appends `UNSOLVABLE_MARK` for a save that can't be solved.
`LoadGameUseCase` never restores an unsolvable save directly: it raises
`UiRequest.ResolveUnsolvableSave` (`atStartup` set from the startup restore) and
acts on the `UnsolvableSaveChoice`. REPAIR writes `Solvability.repaired` back
through `saves.save` and loads it. NEW_GAME raises
`ChooseBoardSize(origin = "unsolvable_save")` mid-game, or returns `LoadResult.NOT_LOADED` at
startup so `restoreOnStartup`'s own size prompt runs.
`ChooseBoardSize.origin` is what the page reports as
`screen_size_dialog.opened_from`. The page answers the unsolvable-save prompt with a
non-cancellable dialog.

The startup restore prompt runs once per session, and the size prompt raises only once it's
established nothing was actually restored (no saves, declined, or a failed load). With 2+ saves,
`restoreOnStartup` matches the answer against save names exactly; the page always answers with a
listed name, so anything else counts as declined (GH-79).

### Computer or touch (GH-3, GH-18, GH-30, GH-171, GH-287)
`WebState.computer` is `!touch`, where touch is `(pointer: coarse)`: a computer shows and takes the keys, digits,
key hints, `[ Controls 6 ]` and the selection, with no mode to choose (GH-287 retired `PlayMode`; an old `input_mode`
in `localStorage` is left unread). The Controls dialog (`[ Controls 6 ]` / 6, GH-170) picks the keyboard layout
alone. The selection (`WebKeyPlay`) drives the grid and the Tab stop; whether its outlines show (`selectionShown`)
follows the last input: a select or shift key shows them, a press on a tile or an arrow hides them, and the
page updates the outlines' `hidden` attribute in place (`docs/ANALYTICS_EVENTS.md`).

## Agent tooling (not part of the game)

`scripts/` holds the Claude Code workflow tooling, tested with Python `unittest` in `tests.yml`. Three
bash hooks are wired in the committed `.claude/settings.json` through `${CLAUDE_PROJECT_DIR}`:
`scripts/onboard/gate.sh` (SessionStart/UserPromptExpansion/PreToolUse, blocks work until `/onboard`
has run) and `scripts/alert/alert.sh` (GH-107: Notification/Stop, a macOS notification and spoken
alert when a session waits on the user, toggled per machine in the gitignored `.claude/alert.env`) and `scripts/curfew/curfew.sh` (GH-237,
GH-248: UserPromptSubmit; a hard curfew blocks prompts 23:00-07:59, a soft one warns the user and Claude
at :00/:15/:30/:45 of the hour before, once per mark per day, kept in the gitignored `.claude/curfew.state`; a non-hour start/end fails open).
`scripts/web/harness/` (GH-147; `phone_fit/` until GH-156) measures the built web game at phone sizes in headless Chrome
(`measure.sh`, see its README; a `landscape` preset and checks on all four edges, GH-148) and serves it to a real phone on the local network (`serve_lan.sh`). `styles_diff.sh` (GH-156)
compares every element's computed styles against a master bundle, so a CSS refactor can show the
game looks the same; its compare logic, `styles_diff.py`, is tested in `tests.yml` too. Its
`report=keys` (GH-174, `keys.js`) plays keys and clicks and reports focus, accessible names, the
ring and `inert` after each; `keys_check.sh` diffs the GH-163 dialog flows against
`tests/keys_expected.txt`, run by the agent rather than CI (it needs Chrome and a bundle).
`--text-size=<percent>` (GH-168) sets the throwaway profile's font size for both scripts, and
`fit=scroll` checks a page allowed to scroll at larger text. `input=keyboard` and `layout=left` (GH-171) seed
the preferences.
`lib.sh`, which both scripts share, is tested in `tests.yml` too (GH-363): the touch variant's portable `sed`, a Chrome profile of its own for each query, and the wait for the server.
No step waits a guessed time (GH-363): `wait.js` has `waitFor` (poll a condition) and `settled` (the page is loaded and has no short timer, animation frame or finite animation pending, counted by wrapping the frame's `setTimeout` and `requestAnimationFrame`); a keys line ends ` | UNSETTLED` when the page never goes idle.

## Dependencies

- **Build tool:** Gradle (Kotlin DSL), via the wrapper (`./gradlew`) — pinned to 9.7.1.
  Versions shared across modules (Kotlin, kotlinx-coroutines) live in the
  `gradle/libs.versions.toml` version catalog (GH-109).
  The root project is an aggregate with no code (GH-228); JVM toolchain 17 for the JVM targets.
- **Kotlin Multiplatform (GH-41).** The `shared/` modules use `kotlin("multiplatform")`, the
  first-party JetBrains plugin (declared once in the root `plugins {}` with `apply false`). Each module
  has a `jvm()` target and a `js { nodejs() }` one: with only `jvm()`, `commonMain` would
  accept `java.lang.Math` and the like, so the JS target is the compiler check that shared
  code stays platform-independent. Since GH-103 it is a real target with a Node.js test task;
  KGP downloads Node.js and yarn, and `kotlin-js-store/yarn.lock` pins the npm packages.
  `:shared:testing` (the test doubles) is multiplatform too, so common tests can use them.
  No `expect`/`actual` — every platform seam is a plain interface. Their tests are in
  `commonTest` and run on both the JVM and Node.js (GH-103); only mordie's
  `BackgroundMordieSearchThreadTest` stays in `jvmTest`, since it reads the search from a
  second thread. `./gradlew check` runs them all. Module graph:
  `core`, `analytics`, `storage`, `mordie` and `texts` depend on no other module; `viewmodel` has an
  `api` dependency on the first four (its public types expose them) and an `implementation`
  dependency on `texts` (GH-274; `api` from GH-275, since the viewmodel sets the language).
  `:web` (GH-110) depends on `viewmodel` and `texts`. Its `browser()` target makes KGP add
  webpack and webpack-dev-server (build time only, pinned in the same `yarn.lock`); the
  browser test task is off, so CI needs no headless browser. `serve` (GH-124) needs `-t`:
  `settings.gradle.kts` fails it fast without, and points every project's build directory to
  `build-serve` (outside `build/`, so `clean` leaves it), so its outputs don't collide with a
  `check`/`build` running alongside; one Kotlin compile daemon serves both, so
  `gradle.properties` sets `kotlin.daemon.jvmargs=-Xmx2g`. Under `-t`, KGP runs every webpack
  task in the background as one shared deployment, so `web/worker/build.gradle.kts` clears the
  plugin's private `isContinuous` flag on the worker's webpack (GH-376);
  `scripts/web/serve_check.sh` checks that a clean copy serves the game.
  **Deployment (GH-111):** `build.yml`'s `deploy` job publishes `:web`'s production bundle
  (`jsBrowserDistribution`) to GitHub Pages after a green `master` build; the repo's Pages
  source is "GitHub Actions". The site lives under `/mordovorot/`, so `index.html` must load
  its assets by relative URLs (`IndexPageTest` pins this).
  **Offline worker (GH-262):** `jsBrowserDistribution` takes `offline-worker.js` from
  `:web:offline:shipToWeb` (the distribution is a `Sync`, so the worker is one of its inputs, not
  written in afterwards), and `checkOfflineManifest`, its finalizer, fails the build when a
  shipped file is missing from the worker's list, a listed file is not shipped or differs from
  its hash, the list names a source map, or the worker is missing or was built for other files.
  The dev server has no worker. The cache name carries the files' hash, so the worker's bytes
  change exactly when a shipped file does, which is how the browser notices a new version.
  **Installable (GH-357):** `checkWebManifest`, a second finalizer, parses the dist's
  `manifest.webmanifest` as JSON (Gradle's bundled `groovy.json.JsonSlurper`) and fails the build
  when the manifest, an icon it names or a manifest/icon link of `index.html` isn't shipped (the
  offline list is already covered by `checkOfflineManifest`). `WebManifestTest` and `AppIconsTest` (jvmTest) pin the manifest's members and
  the icons' sizes, opacity, safe zone and palette colours; `scripts/web/icons/render_icons.js`
  re-renders the icons (ADR-0007).
- **Test framework:** `kotlin("test")` on the JUnit 5 platform (`useJUnitPlatform()`).
  No mocking library — hand-written fakes; doubles of
  shared types are in the `:shared:testing` module.
- **`kotlinx-coroutines-core` (GH-42) — the project's first third-party runtime
  dependency.** Powers `viewmodel`'s View-request channel (see above): `ViewModel`'s
  suspend functions and `Channel`. It cleared the zero-third-party bar because it's the
  JetBrains-maintained concurrency primitive the KMP UI layers need anyway, and it's the
  multiplatform artifact, so the same coordinate resolves per target. The shared modules'
  common tests use `kotlinx-coroutines-test`'s `runTest` (GH-103), since `runBlocking` doesn't
  exist on JS; checkup CHK-2026-10-14-light-2 had dropped it as unused. `withTimeout` guards
  the tests where a deadlock would otherwise hang silently. The page runs on one event loop, so the request/response ordering stays deterministic.
  **One exception (GH-83):** `BackgroundMordieSearch` runs the Mordie search as one
  throttled coroutine on `Dispatchers.Default`. It never touches the UI request channel;
  the event loop only reads its volatile progress snapshot.
- Beyond that, production code has no dependencies past the Kotlin standard library
  (board shuffling uses `kotlin.collections.shuffle()`, not a custom implementation).
