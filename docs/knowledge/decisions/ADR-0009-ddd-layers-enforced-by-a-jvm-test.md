# ADR-0009 — split the code into four layers by package and enforce the import rules with a JVM test

## Status
`accepted`

## Context
The code sat in one flat package per Gradle module (`board_model`, `viewmodel`, `storage`, and a 100-file `web`), so what is implemented where was learned by reading files, and nothing stopped the browser UI from reaching into a save codec or a domain type from importing a library. The user's other apps (habit-loop) use DDD-style layers with a strict rule that the UI never touches a repository. GH-369 asked for the same here, without a rewrite: the depth was decided with the user as packages and rules only, no new Gradle modules, `:shared` and `:web` both, in six behaviour-preserving work units.

## Decision
- **Four layers, named by the first segment of a package:** `domain` (the board, Mordie, the save contracts and carriers), `application` (the viewmodel and its use cases, plus `web.application`), `infrastructure` (save codecs and formats, the real Mordie search, analytics, the browser's APIs, the worker modules) and `presentation` (`web.presentation`). `web` itself is the composition root, which may import anything; `texts` is an l10n module outside the four; tests and `:shared:testing` are outside the rules. In `:web` the layer comes second (`web.infrastructure.storage`), so no two modules share a package.
- **Imports:** domain imports domain and `kotlin.*` only; infrastructure imports domain, infrastructure and outside libraries only; application never imports presentation or the root; presentation imports infrastructure through `contracts` packages only and never `domain.storage`; `texts` imports only itself (and outside libraries), and only application, presentation and the root import it.
- **Enforcement is a JVM test, `LayerBoundaryTest`,** over every main source set, with `LayerRulesTest` holding a failing fixture per rule. It runs in `./gradlew check`, so CI's `build` job runs it with no workflow change, the same mechanism as the older `A11yBoundaryTest` and `QrBoundaryTest`. A package that maps to no layer, or differs from its directory, fails too.
- **The storage split:** the contracts, the `Saved*` carriers, the exceptions and `SaveNames` are domain; the codecs, formats and `BoardLinkFormat` are infrastructure. `internal` declarations stay legal because they are module-scoped.
- **Application may import infrastructure** (habit-loop's does too); only presentation is held to contracts.
- **Left for later (#341):** types in the viewmodel module that are really domain (`Direction`, `PlayerResult`, ...), infrastructure (the three `*Preference` adapters) or presentation (`MordieText`, `SaveInfo` labels).

## Alternatives considered
| Option | Why not chosen |
|---|---|
| New Gradle modules per layer | The compiler would enforce it, but every module and build file changes; packages and a test give most of the value for a fraction of the churn. |
| A Python script run as a Gradle `Exec` task | Needs `python3` for every `check`, and the scripts' own unit tests do not run in CI. |
| A task in the Gradle build script | Testing it needs Gradle TestKit. |
| Module-first package names (`storage.domain`) | An import would not show its layer first. |
| Keep the old package names and map them in a table | Least churn, but an import says nothing about its layer. |
| Texts as part of presentation | Sixteen viewmodel files word their messages with `texts()`; moving the wording out is a behaviour risk, not a refactor. |
| QR as infrastructure | Needs a new `QrEncoder` contract and injection to clear three violations; it is a pure picture encoder with no I/O. |

## Related ticket
GH-369

## Date
2026-12-04
