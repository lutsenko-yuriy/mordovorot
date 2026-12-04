# Code Style

## Base standard

Kotlin: [Kotlin coding conventions](https://kotlinlang.org/docs/coding-conventions.html)
Python: [PEP 8](https://peps.python.org/pep-0008/)
Shell: [Google Shell Style Guide](https://google.github.io/styleguide/shellguide.html)

## Formatting

No formatter configured; CI enforces none. Use IntelliJ's built-in "Kotlin coding conventions" code style when reformatting, and commit formatting separately with a `style:` prefix.

## Linting

None configured for any language (no ktlint/detekt, ruff, or shellcheck).

## Naming and structure

- Packages start with their layer: `domain.*` (board, Mordie, the save contracts), `application.*` (the viewmodel and its use cases), `infrastructure.*` (save codecs, analytics) and the `worker` and `offline` modules (infrastructure too) and, in `:web`, `web.application`, `web.infrastructure.*` and `web.presentation.*`; the rules for which layer may import which are in `docs/ARCHITECTURE.md` and `LayerBoundaryTest` fails a break of them (GH-369)
- Player-facing text lives only in `:shared:texts` (GH-274), under a key; code asks `texts()` for it, never writes a sentence in a literal. A text with a number or a name is a function taking it (`found(moves: Int)`), never preformatted, so each language words plurals and cases itself. Analytics names, `require`/`check` messages, CSS classes and key codes are not texts and stay in code
- Interface + `Impl` pairs (`BoardModel`/`BoardImpl`, `ViewModel`/`ViewModelImpl`)
- Tests mirror the main package path, named class + aspect under test (e.g. `BoardImplShiftTest.kt`); fakes (`Fake*`, `Recording*`) of a shared-module type go in the `:shared:testing` module (`shared/testing/src/commonMain/kotlin/testing/`), so every module's tests can use them; client-only fakes go in that client's own test sources
- Aim to keep source files under ~300 lines. This is a guideline, not a hard limit: a file over it
  is a split candidate worth a look (split it, or note why not in a follow-up ticket), not a rule
  violation.

## Comments

Explain why, not what. If a comment is longer than the method or property it describes, try
to shorten it, but keeping its meaning matters more than brevity.
