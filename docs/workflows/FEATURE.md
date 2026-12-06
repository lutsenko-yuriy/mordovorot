# Feature Workflow

Use this workflow for new features, enhancements, and planned changes.
For bugs, CI failures, regressions, or infrastructure breakage, use `docs/workflows/TROUBLESHOOT.md` instead.
For research-only tickets (no code change, just an investigation and a decision), use `docs/workflows/RESEARCH.md`.

Follow TDD: write or update tests **before** implementing the feature or fix. Red → Green → Refactor.

@skills/shared/decision-guidelines.md

**Ticket states and parallelism rules:**
- **Brief** → pre-implementation scoping (`/brief`, `/analyze`, `/plan`, `/draft-scenarios` gates from step 1 below) — used when this scoping genuinely spans multiple sessions/days, so it's visible separately from Backlog rather than looking untouched. Skip it for tickets that go straight into a single session's In Progress.
- **In Progress** → active development; only one ticket may be In Progress at a time (Brief does not count against this limit).
- **In Review** → PR/MR is open; code review is happening.
- **In QA / testing** → change is merged; automated and/or human verification is happening on the target environment. A new ticket **may** be picked up while another is In this state.
- **Done** → verification has signed off; the user moves the ticket to Done manually.

Before picking up any new ticket, check the PM tool to confirm no other ticket is In Progress.

## Trivial changes

A ticket is **trivial** when the change is content-only — the kind of edit that would
need nothing from us if this content lived in a CMS instead of the repo (a copy/string
tweak, an asset swap, a single literal value). No logic, no new/changed screen,
no architecture surface. Tag it `[trivial]` and take the short path instead of the full
workflow above:

1. Ticket created (via `/brief` or directly).
2. Change made directly on a feature branch — skip `analyze`/`plan`/`draft-scenarios`,
   same as any change with no user-facing flow.
3. PR/MR opened.
4. `/debrief` — skip the review loop (step 10) entirely; a trivial diff doesn't carry
   architectural or runtime risk worth two review passes.
5. Merge via `/merge-pr`.

If a change *looks* small but touches logic, a new screen, or anything with runtime
behaviour beyond a literal value, it is not trivial — use the full workflow instead.

## Steps

1. **Planning & setup gates** — work through in order; skip any that don't apply. If this scoping is expected to span multiple sessions/days, move the ticket to **Brief** first and back to Backlog/Todo once it's done, before step 1.5 moves it to In Progress:
   1. **Sharpen the spec.** If the ticket lacks a clear spec (no explicit description of behaviour, interaction, or layout), predates the `/brief` skill, or names code or behaviour that has changed since it was written (e.g. classes a later refactor removed): run `/brief` first, before anything else below. With an existing ticket, `/brief` checks the description against the current code and offers to revise it; any earlier plan comment is then superseded and `/plan` re-runs (GH-41).
   2. **Analytics planning.** For features with user-visible screens or interactions: invoke `analyze` and wait for approval.
      ```
      Invoke the analyze skill for GH-XX: <issue title>
      ```
      Identifies trackable moments, proposes events, flags PII concerns. Pure infrastructure or CI changes with no user-facing screens skip this gate.
   3. **Implementation plan.** Required for every non-trivial ticket (anything not tagged `[trivial]`): invoke `plan` and wait for approval, before writing any code — `implement` refuses to start without an approved plan comment. Small changes get a short plan, not no plan.
      ```
      Invoke the plan skill for GH-XX: <issue title>
      ```
      Produces a structured plan (dependencies, models, UI changes, test strategy, ordered phases, work units).
   4. **Feature toggle.** For features introducing new user-facing behaviour: consider a remote-config-style kill-switch (default on) so the feature can be disabled without a release if a critical regression surfaces after shipping. If added, document it before writing any code.
   5. **Create the feature branch** from the latest default branch, before writing any code. Always include the ticket number after `feature/`:
      ```
      git fetch origin
      git checkout -b feature/GH-XX-<short-description> origin/main
      ```
      If the branch already exists, rebase it onto `origin/main` first so the PR/MR diff contains only the new work. **Before merging**, rebase onto `origin/main` again so the branch is current and the merge lands cleanly.
   6. **Draft scenarios.** For every ticket with user-facing flows: invoke `draft-scenarios` and wait for approval.
      ```
      Invoke the draft-scenarios skill for GH-XX: <issue title>
      ```
      Reads the ticket (and any `plan` comment), drafts scenario/integration-test stubs with `// TODO:`-style comments. `implement` fills in driver code per WU and makes them green. Pure infrastructure or CI-only changes with no user-facing flows may skip this gate.
   7. **Motion prototype.** For a new animation or transition: first build a rough, uncommitted
      version of the movement alone, serve it with a slowed copy, and have the user try it on their
      computer and phone. Tests, edge cases and docs follow once the movement is agreed. Size it as
      uncertain until then (GH-380: WU5 was estimated at 40–80 lines, then 180–280, and ended near
      500, with its look settled over several rounds after it was built).

   **A note on CI/infrastructure tickets:** for tickets that bring up a new CI/infrastructure target (a new test job, a new emulator/environment, first real-target timing), expect the scope to balloon once real failures start surfacing — this class of issue can only be caught by running against the real target, not in planning. If it does balloon, split the ticket: merge the CI wiring/job setup on its own once it's mechanically correct, and track scenario/flakiness stabilization as a separate follow-up ticket rather than blocking the original PR/MR on every fix.

   **Multi-WU tickets:** if the approved plan (1.3) contains more than one production work unit, see `docs/workflows/MULTI_WU.md` before continuing — it changes how steps 2–12 below are repeated.

2. For features with user-visible screens or interactions: draft UI/widget tests before writing production code:
   - Create new tests covering each new screen and key user flow.
   - Update any existing tests the new screens or UI changes will affect.
   - Present all new and updated test files to the user and wait for approval.
   - Do not continue to step 3 until the user approves the tests.
3. **TDD micro-cycle** — repeat for each logical unit of work within the WU:
   1. **Red** — Write a small set of failing unit tests for one logical unit of work.
      If the unit is a script/hook whose behavior branches on more than ~2
      independent config/state axes (toggles, malformed input, state-file
      presence/staleness, time gaps, etc.), sketch the combinations as a quick
      table first (per `skills/shared/decision-guidelines.md` #3) — this
      surfaces edge cases before review finds them instead of after.
   2. **Green** — Implement the minimum code to make them pass.
      **Opportunistic changes:** If an idea arises to modify existing or in-flight functionality, write the test for that change first. Never modify observable behaviour without a covering test.
      **Scope-expansion discoveries:** If implementation surfaces a question like "does this pattern/bug exist elsewhere in the app too?", do not revise the current ticket's plan (or add new work units) to investigate app-wide — capture the question via `/note` and schedule a dedicated follow-up ticket after this one ships. Small, directly-related fixes discovered along the way can still be folded in with a quick check — it's broadening the ticket's own charter mid-flight that compounds scope.
      **Mid-ticket add-on requests:** if the user asks for a small extra change while a ticket is open (e.g. more README credits during GH-111), ask once before branching: its own `[trivial]` ticket (with its own debrief), or fold it into the open ticket? Don't decide silently.
      **Sizing the choice:** when offering that choice, or a follow-up ticket for something found in review or while trying the change, size each item the way review will see it: new logic or not, roughly how many lines and files, and whether it would need another review round (new logic does; doc-only doesn't). GH-156: three fixes described in one line each as small cost two extra review rounds.
   3. **Refactor and commit** — Clean up without breaking tests, then commit this micro-cycle as one atomic commit before moving to the next logical unit:
      ```
      git commit -m "feat: <what this logical unit does>"
      ```
      During refactor, look for simple algorithmic improvements that don't hurt readability. Apply them inline; do not defer to a follow-up ticket.

   Each PR/MR accumulates one commit per cycle — reviewable commit-by-commit.
4. Run the project's test suite and linter — fix **all** test failures and warnings/errors before proceeding. A clean lint run is required before committing; do not leave warnings unresolved on the assumption they are pre-existing.
   Also run every other command `.github/workflows/build.yml` runs, such as `python3 scripts/notes/index.py --check` after adding or changing a note. CI should not be the first to find a failure you can run locally (GH-282: a hand-written note left `INDEX.md` stale, and `build` went red).
5. After all TDD micro-cycles are complete, apply formatting in a dedicated commit before opening the PR/MR: run your stack's formatter and, if any files changed, stage and commit them separately with a `style:` prefix. This keeps style changes reviewable in isolation from logic changes.
6. Update documentation if affected by the changes:
   - `AGENTS.md`/`CLAUDE.md` — architecture, conventions, or workflow changed
   - `README.md` — what the app is, the platforms it runs on, or how to run it changed (GH-110)
   - `docs/PRODUCT_SPEC.md` — functionality added, removed, or changed
   - `docs/ARCHITECTURE.md` — code structure or dependencies changed
   - `docs/VERSIONING.md` — versioning process impacted
   - **Sweep for what is now untrue.** Grep `docs/` (`PRODUCT_SPEC.md`, `ARCHITECTURE.md`, `glossary/`) for the names and terms of what the change removes, turns off or alters, and fix every line that still describes the old behaviour. Turning something off counts: GH-381's WU5 disabled GH-380's glides and left the spec and architecture text saying they run, until the audit found it.
7. **Keep the version file in sync with `docs/CHANGELOG.md`.** Before committing, check that the version name in sync with the latest numbered entry in `CHANGELOG.md`. If a new changelog entry was added in this PR/MR and it carries a user-facing/app-changing tag, update the version file accordingly. Do not touch the build number if CI manages it automatically.

   **Never commit a CHANGELOG entry with no classification tag if your project's `docs/VERSIONING.md` requires one.**
8. Commit all changes with a descriptive message.
9. Push to the remote and open a PR/MR — all in parallel, except the checklist gate below which comes first:

   If this ticket's WU0 was a verification checklist rather than integration scenarios (see `docs/workflows/MULTI_WU.md`), and this is the final WU: run every **[agent]** item yourself and ask the user to confirm every **[human]** item now, before doing any of the following. Do not proceed on an unexecuted checklist.

   - Push the branch to the remote.
   - Open a PR/MR.
   - Move the ticket to **In Review**.
   - Inform the user of the PR/MR URL and open it per the browser rule in `docs/CONSTRAINTS.md` (GH-110).
   - The review loop (step 10) starts automatically once the PR/MR is open, unless the user says otherwise beforehand.
10. **Review loop** — starts automatically once the PR/MR is open (see step 9), unless the user asked to hold; repeat until the user explicitly approves:
    0. **Before starting:** smoke-test the change on your own initiative — confirm it builds/boots, then exercise the specific flow the PR/MR touches. Report the result, then proceed into the loop. For the web client, follow the browser rule in `docs/CONSTRAINTS.md`: a headless browser with a throwaway profile, never the user's own (GH-110). Start with a cold load on the empty profile (no saves in `localStorage`) and confirm the page renders, before seeding any state for the flow under test (GH-126).
       Then exercise the flow with the state a player usually has (moves made, a save, a game to
       return to), not only a fresh one, and have scenario tests assert on the first frame after an
       action rather than filtering for the frame they expect (GH-380: switching Speedrun off never
       animated with a kept game; the captures had none, and the test skipped the frame without it).
       When the PR/MR changes how a client looks or responds (a new dialog, button, animation), also start that client for the user right after opening the PR/MR: run its dev server or give the command to launch it (see `AGENTS.md` Common Commands), and invite them to try the flow. A headless screenshot can't show clicks or animation, and GH-139's dialog blink and its instant label preview only surfaced when the user tried it.
       When the PR/MR changes how the web client is built or packaged (a new script, worker or other
       shipped file, a Gradle task that copies one), smoke-test `:web:serve -t` as well as the
       distribution: request each new file from `http://localhost:8080` and expect 200. `serve` moves
       every project's build directory (GH-124), so a copy step can work in `jsBrowserDistribution` and
       find nothing under `serve`. GH-218: the worker returned 404 there, and Mordie stayed at 0 moves,
       until the user tried it.
       Use `scripts/web/serve_check.sh`, which does this on a clean copy, and add each new shipped
       file to its list: a `serve` run over earlier build outputs can pass while a clean checkout
       fails (GH-376).
       When the PR/MR changes the web client's keyboard or screen-reader behaviour (focus, keys,
       ARIA, `inert`), check in headless Chrome everything it can show (where focus lands, what a
       key does, accessible names, what is `inert`) with the harness's `report=keys` and report
       it, and run `scripts/web/harness/keys_check.sh` (see its README, GH-174). Then hand the user a short
       If the page changes by itself on a timer (an auto-advance, a pause that removes a control), also add a `keys_check.sh` case where a dialog opened from that control is still open when the timer fires, then closed: focus must land somewhere, not on the body (GH-288: step 5's 3-second pause removed `[ Labels ]` while its dialog was open, and Escape left focus on the page body).
       checklist in the PR/MR of only what it can't: a numbered list per flow, one key press and
       what to see or hear per line (VoiceOver: Cmd+F5; Control stops its
       speech, and VoiceOver Utility → Speech sets a less tiring voice and rate, GH-166), e.g. "1. Click Save. 2. Press Escape:
       the dialog closes, ring on Save". GH-163: clicking through every dialog with VoiceOver,
       unguided, was the tedious part. Name the browser for each part: Firefox or Safari for
       keys (the user has no Chrome; on macOS turn on System Settings → Keyboard → Keyboard
       navigation first, or Tab skips buttons), Safari for VoiceOver (GH-164). Start the
       checklist with a reload of the page (Cmd+R): the dev server rebuilds on change, but an open
       tab keeps its old bundle. For each press, name the key (Enter after Tab, or VO+Space), so a
       press that says nothing can be told from a stale page (GH-167: Read board said nothing on
       the first pass, then worked). Keep each checklist to about 10 steps; past that, split it
       across PRs or cut what headless already showed (GH-171: 12 steps was already a lot). While
       `docs/CONSTRAINTS.md` freezes screen readers, skip the VoiceOver steps.
       When the PR/MR changes the web client's layout on phones, measure it headless with `scripts/web/harness/measure.sh` (see its README; when it changes the CSS, `styles_diff.sh` there lists every element whose styles changed against master, GH-156; both take `--text-size=<percent>` for a larger browser font size, and `fit=scroll` checks a page allowed to scroll, GH-168; when a routed review agent may run the harness too, give it ports of its own in its arguments, and say in them that it works on a real copy of the bundle (GH-363: one audit's symlinked copy rewrote the real bundle; GH-168: WU2's measurements and the audit's crossed on 8765). Run your own repeated or long harness runs (`keys_check.sh` takes about 150 s) from a script file in the scratchpad that writes a pidfile, and stop the previous loop before starting another: two loops on one machine shared ports and output files and wasted a 13-minute proof (GH-363), then ask the user to try the branch's build on their own phone before opening the PR/MR (GH-147: landscape and pinch-zoom only surfaced there). Auto mode blocks the agent from serving to the local network, so give the user the command to run with `!` (`scripts/web/harness/serve_lan.sh`, which prints the address to open). It rebuilds the bundle when it isn't from the current commit and follows each new commit while it runs (GH-283), so after a fix the user is to re-check, commit it and ask for a reload once the script prints `Serving <commit>`; saving a file starts no build, and a failed build keeps the old bundle (GH-160: the phone showed a Give Up the branch had already hidden).
       Before assuming the agent's container can't build, try it once at the start of the work: `./gradlew --offline :web:jsTest` and `:web:jsBrowserDistribution` ran in GH-360's container, and headless Chromium served the built page for the footer measurements and the keys cases. A module's JVM tests may need a JDK the container lacks (GH-360: JDK 17 missing, 21 present): run them with a temporary `jvmToolchain(21)` in that module's `build.gradle.kts`, never committed. Mark those files `git update-index --skip-worktree`; if one also needs a real change (GH-369: `web/build.gradle.kts`), `git add` on it fails and, in a `&&` chain, stops the commit, so check `git log` after committing, and stage only the real hunk with `git apply --cached <patch of that hunk>`. If it builds, run the tests and the checks locally, write tests before code as usual, and open a normal PR. If the container really can't build (Gradle can't fetch dependencies), CI is the only compile and test run: open the PR as a draft right after the first push to get one, mark it ready once it is green, and say in the PR which headless checks (keys, layout) and which phone check could not run (GH-251, see GH-255; GH-360: the container's build was assumed broken and found working late).
       **Away from keyboard.** When the user says they are away (AFK), don't wait for them to ask to see something: send every screenshot and file they would check (each dialog, board and language the PR touches) with `SendUserFile` as soon as the PR is open, and keep the manual checklist in the PR, not in the chat. Ask no question that can wait; park it in the ticket's parking lot. The user says when they are back (GH-322: the screenshots were sent only after they were asked for).
       When the change moves (an animation, a transition), also record a short clip and send it: headless Chromium with Playwright's `recordVideo`, converted to mp4 with ffmpeg, at real speed and slowed down, with a reduced-motion run if the change has one. When the real page can't be built, record a mock page on the real stylesheets and say so (GH-342). Record clips only when the user says they are away.
    1. Wait for the review skills (`review`, `audit`), any coverage report, and the user to finish leaving comments.
       - **Immediately after invoking each routed skill, confirm its subagent actually spawned** before moving on to anything else. A skill's routing message is an instruction to act on, not content to just read — treat it the same way you'd treat a TODO you haven't checked off.
       - **Check on routed subagents that run long.** If one hasn't reported back within ~10 minutes, check what it should have changed by now (commits, PR state, checks). If it is stuck, stop it and finish the step yourself, then tell the user. Don't wait silently for its completion notice (GH-103).
    2. For each comment: either fix it in a new commit and push, or post a one-sentence explanation of why the fix will not be implemented, threaded under the original comment.
       After a round, present the findings as one numbered list, each item labelled `[review]` or `[audit]`. An item that needs a decision shows its options and a recommendation; an item the agent can simply do is listed as "doing this" and needs no answer. Ask each decision with the question pop-up (AskUserQuestion), after the list, never as the last lines of it, and say in the message that a question is waiting (GH-342: round 1's one decision sat at the bottom of a long message and was missed). One topic per message: an idea from either side that is not a finding goes to the ticket's parking lot (`docs/knowledge/README.md`), not into the same message (GH-323: review findings, design changes and the user's ideas ran together, and it was unclear what answered what).
    3. Check any patch-coverage report. If coverage is below the project threshold, add tests for the uncovered lines where reasonable — skip lines that require disproportionate test infrastructure. Explain skipped lines in a PR/MR comment.
    4. After applying fixes from a review round, assess whether another round is warranted (non-trivial: new files, logic changes, interface changes since the last pass; likely unwarranted: small, self-contained doc/comment-only fixes). State that assessment as a recommendation and ask the user to confirm before launching — or skipping — the next round. Never decide either direction unilaterally, even when the assessment seems clear-cut. If confirmed, re-invoke both review skills and return to step 10.1.
    5. Minor fixes (typos, cosmetic, comment wording) do not require a re-review pass.
    6. If this repo has a slower CI suite (integration/E2E) separate from unit tests, dispatch it and confirm it passes before the loop can close, in addition to any local run. A failure in a scenario this PR/MR's own scope must keep green: keep fixing and re-dispatching until it passes. A failure in a scenario **outside** this PR/MR's scope: re-dispatch up to 3 times; if still red on the 3rd attempt, stop and flag it to the user as flakiness to track separately.
    7. The loop ends only when the user explicitly approves ("LGTM", "looks good", "approved", etc.) and any required CI dispatch (step 10.6, when applicable) has passed.
11. Remind the user to compact context at real boundaries: a merged WU, a shipped ticket, or when the context is clearly large. Not after every planning skill (`brief`, `analyze`, `plan`, `draft-scenarios`) or every commit (GH-222: asked too often).
12. When the user approves the PR/MR, invoke `debrief` on the current feature branch to capture the retrospective before merging:
    ```
    Invoke the debrief skill for GH-XX
    ```
    Since a PR/MR is already open for this branch, debrief commits its knowledge-base entry (and any approved workflow/skill changes) directly onto it instead of opening a separate PR/MR.
13. Then invoke the `merge-pr` skill:
    ```
    Invoke the merge-pr skill for PR/MR #<number>
    ```
    The skill moves the ticket to its post-merge state, adds a CHANGELOG entry, regenerates BACKLOG.md, bumps the version, commits onto the feature branch, pushes, and merges.
14. Clear the context now that the ticket is fully shipped, before starting a new ticket.
15. A new ticket may be picked up while the previous one is still being verified.

For tickets whose approved plan contains more than one production work unit (WU1+), see
`docs/workflows/MULTI_WU.md` — it adds pre-implementation WU types (Research-WU, Scenario-WU,
Checklist-WU), branch/PR-per-WU rules, `[wip]` CHANGELOG tagging, and the WU cycle that repeats
steps 2–12 above for each WU.
