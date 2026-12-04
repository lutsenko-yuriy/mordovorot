# Architecture Decision Records

Standing decisions — not experiments, not ticket retrospectives — tracked here. One file per decision under this directory. Mirrors the `docs/experiments/` registry pattern.

## When to write an ADR

Write one when a ticket's research or implementation concludes in a decision that should be discoverable **without knowing which ticket produced it** — e.g. "we chose the MIT licence," "we chose this docs structure." Day-to-day research notes and ticket retrospectives stay in `docs/knowledge/notes/GH-XX.md`; an ADR is the short, dated, standalone record of the *decision itself*, linking back to the ticket note for full rationale.

## Starting an ADR

1. Pick the next sequential `ADR-NNNN` ID from the index table below (4-digit, zero-padded, e.g. `ADR-0001`).
2. Copy `docs/knowledge/decisions/TEMPLATE.md` to `docs/knowledge/decisions/ADR-NNNN-<short-name>.md`, where `<short-name>` is a kebab-case slug (mirrors branch naming, e.g. `feature/GH-XX-<short-description>`).
3. Replace the template's H1 with a one-sentence description of the decision, commit-message style (e.g. "add per-channel distribute toggles to manual dispatch") — not just a noun-phrase title.
4. Fill in Context, Decision, Alternatives considered, Related ticket, and Date. When a decision bullet rests on an external source, cite it inline next to that bullet — not batched into the Context paragraph. Each claim should be verifiable where it's made, without cross-referencing elsewhere in the doc.
5. Add a row to the Index table, using the same one-sentence description in the Description column.

## ID format

`ADR-NNNN` — 4-digit, zero-padded, sequential. Deliberately wider than `docs/experiments/`'s 3-digit `EXP-NNN`: a project can rack up hundreds of tickets within months, and an ADR ID format shouldn't need to change to keep up.

## Statuses

| Status | Meaning |
|---|---|
| `proposed` | Drafted, not yet acted on |
| `accepted` | In effect |
| `rejected` | Considered, not adopted |
| `superseded` | Replaced by a later ADR — link the replacement |

## Index

| ID | Description | Status | Date | Related ticket |
|---|---|---|---|---|
| ADR-0001 | run a two-tier (light/heavy) periodic checkup for non-mechanical code quality dimensions | `accepted` | 2026-09-09 | GH-XX |
| ADR-0002 | build a single-pass dialectical (thesis/antithesis/synthesis) research skill, steelman-bounded, over six other candidate methodologies | `accepted` | 2026-09-09 | GH-XX |
| ADR-0003 | drive both clients with one keyboard scheme: WASD select a tile, HJKL/arrows shift, digits for the toolbar | `accepted` | 2026-10-29 | GH-169 |
| ADR-0004 | store a save as a marker character plus base64url of a bit-packed stream, with Mordie's solution last | `accepted` | 2026-11-02 | GH-220 |
| ADR-0005 | a share link is the page's address plus a `#b=` fragment holding the starting board | `accepted` | 2026-11-02 | GH-243 |
| ADR-0006 | play offline from a cache-first service worker that waits, and let only Update switch versions | `accepted` | 2026-11-08 | GH-262 |
| ADR-0007 | install the game from a manifest whose identity is fixed for good, with icons rendered once from the palette and committed | `accepted` | 2026-11-27 | GH-357 |
| ADR-0008 | stay an installable PWA and list the game in no app store for now | `accepted` | 2026-11-27 | GH-359 |
| ADR-0009 | split the code into four layers by package and enforce the import rules with a JVM test | `accepted` | 2026-12-04 | GH-369 |
