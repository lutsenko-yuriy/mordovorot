# Tech Stack

## Languages

| Language | Version | Used for |
|---|---|---|
| Kotlin | 2.4.21 (`gradle/libs.versions.toml`), JVM toolchain 17 | Game application code and tests |
| Python | 3.11+ (3.9 for `probe`, which CI no longer tests; CI runs 3.12 in `.github/workflows/tests.yml`) | Agent workflow tooling under `scripts/` |
| Shell | bash | Claude Code hooks: onboarding gate (`scripts/onboard/gate.sh`), session-waiting alert (`scripts/alert/alert.sh`, GH-107), working-hours curfew (`scripts/curfew/curfew.sh`, GH-237, GH-248) |

## Frameworks and libraries

- [kotlinx.coroutines](https://github.com/Kotlin/kotlinx.coroutines) 1.11.0: ViewModel ↔ View request channel
- [kotlin.test](https://kotlinlang.org/api/latest/kotlin.test/) on JUnit 5 (JVM) and Mocha (Node.js)
- [kotlinx-coroutines-test](https://github.com/Kotlin/kotlinx.coroutines/tree/master/kotlinx-coroutines-test) 1.11.0: `runTest` for the shared modules' common tests (test only, GH-103)

## Platforms

- Web browser (GH-110): the `:web` Kotlin/JS client (plain DOM and CSS, no UI framework), published on GitHub Pages at https://lutsenko-yuriy.github.io/mordovorot/ (GH-111), and served on `http://localhost:8080` by `./gradlew :web:serve -t` (the Kotlin plugin's webpack dev server under continuous build, so it rebuilds on change, GH-124; the port is pinned because browser saves are per origin). Mordie's search runs in a Web Worker (GH-218): the `:web:worker` module builds `mordie-worker.js`, which `:web` ships next to `web.js`. The offline worker (GH-262) is a service worker built the same way by the `:web:offline` module into `offline-worker.js`; it caches the whole game so the page opens with no connection. A web app manifest and icons make it installable (GH-357); the icons are committed PNGs, re-rendered from `palette.css` by the dev-only script `scripts/web/icons/render_icons.js` (Node and Playwright's Chromium; CI does not run it)

## Tooling

- **Build / package manager:** Gradle 9.7.1 (wrapper), Kotlin Multiplatform for the `shared/` modules (GH-41: `jvm()` + `js { nodejs() }`; GH-274: `:shared:texts` holds every player-facing text as plain Kotlin interfaces, with no localization library, and its `TextsSnapshotTest` reads the JVM-only `english.txt` by Java reflection,
  GH-103; the Kotlin Gradle plugin downloads Node.js and yarn, `kotlin-js-store/yarn.lock` pins
  the npm packages; a Kotlin upgrade that changes them fails the build until
  `./gradlew kotlinUpgradeYarnLock` is run and the new lock committed; GH-137: yarn resolutions in the
  root `build.gradle.kts` pin patched `serialize-javascript` and `diff` under Mocha); the `:web` module (GH-110) adds
  `js { browser() }`, whose webpack, webpack-cli and webpack-dev-server are build-time npm packages in
  the same lock. `serve` keeps its outputs in each project's `build-serve/` (outside `build/`, so
  `clean` leaves it), and `gradle.properties` gives the shared Kotlin compile daemon 2 GB (`kotlin.daemon.jvmargs`), so
  `check`/`build` can run alongside it (GH-124)
- **Test runner:** `./gradlew check` (JUnit Platform) - runs every shared
  module's common tests on both the JVM (`jvmTest`) and Node.js (`jsNodeTest`, GH-103); Python: `python -m unittest`
- **Linter / formatter:** none configured
- **Agent alert hook (GH-107):** `scripts/alert/alert.sh` runs on Claude Code's `Notification` and `Stop`
  hooks and alerts by macOS notification and `say`. Per-machine toggles go in the gitignored
  `.claude/alert.env` (`YAB_ALERT_NOTIFY`, `YAB_ALERT_SPEAK`, `YAB_ALERT_SUPPRESS_FOCUSED`, all `on` by
  default; set both channels `off` to opt out). The file is per checkout, so an opt-out does not
  carry over to worktrees or fresh clones. Needs `jq`; does nothing off macOS
- **CI:** GitHub Actions: `build.yml` (`./gradlew build :web:jsBrowserDistribution`; on a green `master` push its `deploy` job publishes the web bundle to GitHub Pages, GH-111; it also checks the notes `INDEX.md`, and its `dev-server` job runs `scripts/web/serve_check.sh`, GH-376), `tests.yml` (the Python tests of `scripts/`: onboard, alert, curfew, skill router, checkup, notes and the web harness); Dependabot (`.github/dependabot.yml`) updates GitHub Actions weekly (GH-404)
