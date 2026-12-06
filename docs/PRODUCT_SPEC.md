# Product Specification

<!-- Describe what your product does from the user's perspective.
     The Product Owner agent reads this file to understand intended behaviour.
     Be specific about user-facing features, screens, and flows. -->

## Overview

Mordovorot — A browser version of Loopover, a sliding-row/column puzzle, published at
https://lutsenko-yuriy.github.io/mordovorot/ (Feature 9). It was a terminal game first; that client was dropped in GH-228.

## Voice and wording (GH-274)

Every text the player reads lives in `:shared:texts` under a key, English first, then German and Russian (GH-275). A text with a
number or a name is a function that takes it, so each language can inflect it, and a move count is never preformatted.

**Mordie** is cheerful and chatty: first person, a friendly rival who counts moves aloud and is glad to be beaten. He opens
with `Alright!` or `Okay, so` (the ellipsis only marks the opener), and a friend's progress always opens `Okay, so`. His challenge is `Can you beat it?`; the tutorial's last step asks `Can you beat my results?`, and German and Russian word the first as "faster" (`Schaffst du es schneller?`).
A count of the player's moves always carries its unit (`vs your 12 moves`), and `You beat me!` is only for the plain win.

**Every other text** follows four rules:
- plain and warm, with no jokes;
- contractions always (`couldn't`, never `could not`);
- one wording per meaning (`No saves yet.` everywhere, `Your saves`, one sentence for a board that can't be solved);
- an error says what happened and what to do next, and never blames the player or shows a developer's reason (a damaged save
  reads `'foo' is damaged and can't be loaded. You can delete it in Load.`).
  English asks with `Please` (`Please try again`); German and Russian keep to a plain informal imperative (`Versuche es noch einmal`), which is polite enough in `du` and `ты`, and use `bitte` and `пожалуйста` sparingly.

**German** and **Russian** keep Mordie's voice: informal (`du`, `ты`), short and warm, with the same four rules. A count is
inflected by its own language (`1 Zug, 2 Züge`, `1 ход, 2 хода, 5 ходов`), and quotes are the language's own (`„foo“`, `«foo»`).
A player's own result lines on the solution screen say `Du hast …` in German and stay impersonal in Russian, whose past tense would have to pick a gender. The board is `Brett` and `доска`; `Rätsel` and `головоломка` appear only in Mordie's chatter, not in the lines that report a result. A save is a `Speicherstand` in German, everywhere. Letters and Letter pairs stay Latin on the tiles, and screen readers keep the NATO words. The two Cyrillic schemes and the two Greek ones show in every language; screen readers say Cyrillic with the Russian spelling words and Greek with the letters' names, in the game's language (Feature 11).

The words the glossary lists under "Known aliases to avoid" never appear in a text, and no German or Russian text says `Sie` or `вы`; tests enforce both, and that a translation keeps the name and the count its English text carries and quotes in its own style (GH-397). Screen-reader texts
keep their terse wording while `docs/CONSTRAINTS.md` freezes screen readers.

## Features

### Feature 1 — Board
- The game presents a square board of tiles laid out `n × n`, n being the square side (default 4×4), holding a shuffled permutation of the integers `0..n²-1` internally, **displayed to the player as `1..n²`** (GH-10) by default. The player can pick other tile labels (numbers from 0, pairs, letters) in the Tile labels dialog (GH-139, Feature 11); the board, the solved screen and the solution screen all follow the choice, and the step list keeps `Row …`/`Col …`.
- On starting a new game, the board is reshuffled via a Fisher-Yates shuffle.
- Board sizes are 3×3 to 9×9: 3×3 to 6×6 (6×6 since GH-160), and 7×7 to 9×9 in their own Very large section (GH-207, Feature 9).
- Every new game can be solved (GH-74). On a 4×4 or 6×6 board every arrangement can be solved. On 3×3
  and 5×5 boards, only arrangements an even number of tile swaps away from the solved order can
  be solved. If the shuffle lands on one that can't, two tiles are swapped to fix it. Every board
  that can be solved stays equally likely.
- The board is considered "correct" (solved) when its values are in ascending order.

### Feature 2 — Shifts and moves
- The user can shift any row left or right, cyclically wrapping the value that falls off one end onto the other end.
- The user can shift any column up or down, with the same cyclic wrap-around behavior.
- **Move counter (GH-62):** a *move* is a run of consecutive shifts on the same row or column, in
  either direction - shifting row 1 left, left, then right is one move; row 1, then column 1,
  then row 1 again is three. Row 1 and column 1 are different lines.
  - Shown as `Moves: N` on the row under the title (still there under the solved title).
  - A new game (`[ New ]`, the startup size prompt) starts at `Moves: 0`.
  - Saves store the count; loading restores it, and the next shift always starts a new move. A
    save made before GH-62 loads as `Moves: 0`.

### Feature 3 — Launch (GH-79)
Retired — GH-228. The terminal client was dropped; the browser (Feature 9) is the only client.
The first visit starts with the tutorial (Feature 13).

### Feature 4 — Save and load (GH-6)
- The Save dialog stores the board's current tile arrangement to the browser's storage, creating it or
  overwriting an existing save of that name. The Load dialog restores the board from an existing
  save. Both work at any point in a game. Each save in the Load and `Restore a saved game?`
  lists has a trash icon that deletes it, after a confirmation (GH-251, below).
- A save that can't be loaded (deleted or corrupted since it was listed) leaves the board
  untouched and shows a message instead of crashing. Loading a save whose board size differs
  from the current board resizes the board to match and restores its tiles - it is never
  rejected for a size mismatch (GH-44).
- A save is stored as a short run of characters, not readable text (GH-237): even a 9x9 game with
  Mordie's whole solution fits in under 1 KB. Saves from before that, in the old text format,
  still load. That format is deprecated (GH-241) but not going away yet.
- An older build can't read a newer save (it reports it as corrupted); within the old text
  format, lines an older build doesn't know (GH-224's line 9 was one) were ignored.
- Every place a save's name is listed - the startup restore dialog and the Load dialog - also
  shows that save's board size, e.g. `foo (5x5)`, so a player can tell up front what size
  loading it will resize the board to (GH-44). A save whose size can't be read (corrupted)
  shows its name alone.
- A save that no sequence of shifts can solve (only possible on 3×3/5×5, e.g. a hand-edited or
  pre-GH-74 save) is marked in every listing: `foo (3x3) unsolvable` (GH-74).
- Loading an unsolvable save (mid-game or at startup) doesn't restore it. Instead it opens a
  `Can't be solved` dialog with two choices (GH-74):
  - **Repair** swaps two tiles, which makes the board solvable, and overwrites the save file with
    the result, keeping its move count, then loads it: `Repaired 'foo' (two tiles swapped) and
    loaded it.` If the file can't be rewritten, the repaired board is still loaded with a warning,
    and the save stays marked.
  - **New game** opens the board-size picker.
- **Current save name (GH-99):** the Save dialog opens with the name of the save the game was
  last loaded from or saved to already typed in, so saving back to it is just Enter.
  - A successful load sets it (Load dialog, startup restore, Repair & load), and so does a
    successful save under any name: load `foo`, save as `bar`, and the next Save dialog shows
    `bar`.
  - A new game clears it (`[ New ]`/1, the startup size prompt, New game from the
    `Can't be solved` dialog), as does a fresh launch - it isn't stored anywhere.
  - A failed save or load, or a cancelled dialog, leaves it unchanged.
- Saves are kept in the browser's `localStorage` (Feature 9), in the format above.
- **Startup restore prompt:** on launch, before the first move, the app checks for existing
  saves:
  - No saves — skips straight to the board-size prompt (GH-44), but on a first visit the tutorial comes
    first (Feature 13).
  - One or more saves — opens the Load-shaped "Restore a saved game?" dialog (Feature 9).
    Cancelling it falls through to the board-size prompt.
- **Solution screen saves (GH-126):** a save also stores Mordie's solution once it has found
  one, and whether it was made on the solution screen (Feature 10). Loading a solution-screen
  save, by Load or the startup restore prompt, opens the solution screen again at the start of
  the replay. It also stores how the player's game ended, `gave up` or `solved` and the moves
  made (GH-273); a solution-screen save from before that keeps no result and shows the old line.
- **Tile labels in saves (GH-139):** a save also stores the tile labels it was shown with, and
  loading it (Load, the startup restore, Repair & load) shows them again, ahead of the player's
  preference, until the next new game. A save from before GH-139, or one naming labels this
  build doesn't know, loads with the preference. Older builds still load a new save and ignore
  its labels.
- **A save from a newer version (GH-313):** a save whose first character no version of the format
  here knows is not "damaged": Load says `This save was made by a newer version of the game. Please
  reload the page to update.` (also in German and Russian) and loads nothing.

### Feature 5 — Exit (GH-12)
Retired — GH-228. The terminal client was dropped; the browser (Feature 9) is the only client.

### Feature 6 — Mouse-driven TUI (GH-3)
Retired — GH-228. The terminal client was dropped; the browser (Feature 9) is the only client.

### Feature 7 — Keyboard-only TUI (GH-18)
Retired — GH-228. The terminal client was dropped; the browser (Feature 9) is the only client.

### Feature 8 — Mordie, the computer opponent (GH-83)
- **Search:** when a game starts (`[ New ]`, the startup size prompt), Mordie starts
  searching in the background for the shortest solution of the game's original arrangement,
  counted in moves (Feature 2). The player's moves don't affect it, and the board stays fully
  playable. On 3x3 and 4x4 two solvers run together (GH-222): the fast solver answers almost at
  once, and the exact search looks for the shortest solution and replaces the fast answer when it
  finds a shorter one. On 5x5 and bigger only the fast solver runs (GH-260): the exact search
  never finishes there and only heats the device, so the fast answer stands, and once it is in
  Mordie stops working. Mordie keeps the best solution so far. Mordie's N is the
  longest solution length it has ruled out until a solution exists (a brief window), then the
  length of the best solution, which drops whenever the exact search finds a shorter one. The
  best solution is *proven shortest* once the exact search has finished or has ruled out every
  shorter length. On 5x5 and bigger the fast answer is longer than the minimum, in practice, and
  stays unproven. In the browser the search runs in a
  Web Worker (GH-218), so the page stays smooth while Mordie thinks, and a hidden tab keeps
  searching at whatever rate the browser allows.
- **Mordie plays every board size, 3x3 to 9x9 (GH-225).** Before that it sat 6x6 and the
  browser's 7x7 to 9x9 out (GH-160, GH-207). On 6x6 and larger the fast answer is 130 to 340
  moves long and no exact search runs there (GH-260), so it stays unproven and
  the line is `Found one in N moves, but maybe there's a shorter one!` The only game Mordie
  still sits out is a loaded one already played on that has no Mordie data (below).
- **Mordie's line** sits under `Moves: N`: `Mordie:` in magenta, then the text, word-wrapped to
  about the width of the board and toolbar, each row centered. Its rows are always reserved, so
  the board doesn't move as the line comes and goes. A computer and a touch screen show the same text.
- The line follows the player's **shifts** (not moves, no timer). The count starts at 0 when a
  game starts or a save is loaded, and isn't saved. Progress is checked every 5 shifts:

  | Shifts | Mordie's line |
  |---|---|
  | 0-4 | `Alright! Let's sort this one out!` (after a load, the load line below) |
  | 5-19 | empty |
  | 20-24 | `I've already made N moves and haven't solved it yet!` |
  | 25-39 | empty |
  | ...5 shown, 15 empty, repeating... | |

  - A progress window is skipped (the line stays empty) when N is the same as the last N Mordie
    told the player: its last progress line, 0 for a new game, or the saved N after a load.
  - From the 60th shift on, the progress line starts with `This one is hard! `.
  - When a check finds that Mordie has a solution, the line switches at once, even in an empty
    stretch, and stays until the board is solved or the line below replaces it. If the answer is
    proven shortest (always on 3x3 and 4x4) it is `Got it! I found it in N moves!
    Can you beat it?`; if not, it is `Found one in N moves, but maybe there's a shorter
    one! Can you beat it?` (GH-223).
  - Later checks, every 5 shifts, look at the best solution while it is not proven shortest.
    When the exact search (3x3 and 4x4 only) has found a shorter one, the line switches at once to `Wait, I found a
    shorter one: N moves now! Can you beat it?`, N being the new length, and stays until the next
    drop (the same text with the new N) or the solve. Becoming proven shortest announces nothing.
- **Endings:** when the player solves the board in M moves, the title shows one of these instead
  of `Congratulations ✓`, and the line disappears:
  - Mordie has no solution yet: `You beat me! I was still at N moves.`
  - M = N: `Cool, you matched me! N moves each!`
  - M > N: `Sorry, I beat you this time: N moves vs your M moves.`
  - M < N, N not proven shortest (GH-222, GH-223): `Wow, you found a shorter one: your M moves vs my N moves!
    Mine may not have been the shortest.`
  - M < N, N proven shortest (with a hand-edited save only, so a likely cheat):
    `I made N moves and you made M moves! Are you a machine?`
  - A count of 1 reads `1 move`.
- **Solution screen (GH-126):** Mordie's line reads `Here's how I did it in N moves!` there,
  led by the player's result (GH-273): `You stopped after M moves.` or `You solved it in M moves.`
  (`You didn't try this one yet.` when they gave up with 0 moves) (Feature 10).
- **Saves** also store the original arrangement, Mordie's N and whether it had found its
  solution (older saves still load).
  - Loading a save where Mordie was still searching resumes the search past the saved N, and the
    first line (shifts 0-4) is `Okay, so we stopped when I was at N moves! Where was I?`
    On 5x5 and bigger "resumes" means Mordie finds the fast answer; no exact search follows (GH-260).
  - A game saved while Mordie's answer is not yet proven shortest keeps that answer (GH-224):
    loading it shows the unproven found line at once, with Give Up lit, and on 3x3 and 4x4 only the
    exact search restarts (on 5x5 and bigger nothing restarts), above the longest length it had ruled out and starting from the kept solution. A
    shorter answer it later finds is announced as usual.
  - Loading a save where Mordie had found its solution shows the `Got it!` line at once.
  - A save also keeps whether that solution is proven shortest (GH-224): a solution-screen save of an
    unproven answer reopens it unproven, and a solved save of one reloads with the `You beat me!`
    ending when the player won below it, not `Are you a machine?`. A save with no such flag (made
    before GH-224) reads as proven.
  - Loading a solved save shows its ending, or `Congratulations ✓` if it has no Mordie data.
  - A save with no Mordie data (made before GH-83), or one fixed by Repair (GH-74): if no moves
    have been made on it, Mordie starts fresh from the loaded board. If moves have been made,
    Mordie sits the game out: no line, the solved title is `Congratulations ✓`, and the move
    count is kept. Its N would only cover the moves from the load on, so the race wouldn't be
    fair.

### Feature 9 — Browser client (GH-110)
- **Running it:** the game is published at `https://lutsenko-yuriy.github.io/mordovorot/` (GH-111); for development,
  `./gradlew :web:serve -t` serves it on `http://localhost:8080`. Opening either address starts it. The tab title is `Mordovorot`, and the title appears nowhere else on the page.
- **Same game:** the rules, board sizes 3-6 (and 7-9, below), solvable new games, `Moves: N` and its
  move rule (Feature 2), Save/Load (Feature 4), Mordie (Feature 8) and Give Up with its solution
  screen (Feature 10) work as described in their features. On a computer the keys work too, see "On a computer" below. There are no command-line flags and no Exit.
- **Dialogs from the keyboard (GH-163):** every dialog works without the mouse; the toolbar,
  the arrows and the solution screen's buttons are reached with Tab and pressed with Enter or
  Space, in either mode.
  - **Focus on open:** the size picker on the current board's size, Save on its name field, Load
    and `Restore a saved game?` on the first save (Cancel when there are none), `Delete 'foo'?` on Cancel, `Can't be solved`
    on `Repair & load`, Tile labels on the marked scheme (and on each row picked), Give Up on No, and
    `Save your game first?` (before the tutorial replays, GH-289) on Cancel.
  - **Tab** and Shift+Tab cycle through the open dialog's controls only; the page behind it, the
    footer included, can't be reached, by Tab or by a screen reader. A screen reader names each
    dialog by its title.
  - **Escape** does what the dialog's Cancel does (Give Up: No; Restore: Cancel, so the size picker
    opens; `Save your game first?`: Cancel, which starts no tutorial); `Can't be solved` has no Cancel, and Escape does nothing there.
  - **Focus on close** goes back to the button that opened the dialog, however it closed; to the
    next dialog's default when one leads straight to another (Restore → size picker, Load → `Can't
    be solved`); to `Next ▶` after Give Up → Yes (on a computer: the board); to the start of the page after a startup dialog.
    On a computer a dialog that ends in a new or loaded game puts focus on the board instead, so its keys work
    at once: New → a size, Load → a save, `Can't be solved` → Repair or New game, even when the size picker after
    New game is cancelled, as that game still starts, and Save → a name that saves (GH-277). Cancel and Escape, and
    a Save name that isn't usable, still go back to the button.
  - **A redraw under an open dialog** (GH-289: the tutorial's panel going 3 seconds after step 5, an
    update arriving, a status line) keeps focus on the dialog's control that had it. If that control is
    gone, or focus had already fallen to the page, focus lands on the dialog's default control; it
    never goes to the start of the page behind the dialog.
  - Focus rings show only once a key has been pressed, so a dialog's default control isn't ringed
    for mouse players.
- **Focus after a press (GH-164):** a pressed arrow, toolbar button or solution-screen button keeps
  focus once the page has redrawn, without scrolling the page. When it's gone or disabled, focus
  goes on to the next thing that screen offers:
  - an arrow whose shift solved the board: `Mordie's solution` when shown, else `New`;
  - `Next ▶` at the last step: `◀ Prev`; `◀ Prev` at the first step, and `↻ Restart`: `Next ▶`;
  - `Mordie's solution` after a win: `Next ▶`, as after Give Up → Yes (on a computer: the board);
  - anything else: the start of the page.

  A held Enter presses the focused button once, not once per auto-repeat.
- **On a computer (GH-171, the scheme of ADR-0003; GH-287 dropped the Mouse/Keyboard choice):** where the main
  input isn't touch, the mouse and the keys work together, with nothing to switch on. Where it is touch, the
  arrows stay, and the key hints, the digits, `[ Controls 6 ]` and the selection don't exist (6 and the other digits do nothing).
  - **Controls dialog** (`[ Controls 6 ]`, on its own row under the toolbar, or 6):
    `Keyboard keys ○ Right-handed ○ Left-handed`, the marked layout's key list, `[ OK ] [ Cancel ]`.
    It opens on the marked layout; Tab moves between the group, OK and Cancel, and the arrows move the mark.
    OK applies the layout and puts focus on the board; Cancel or Escape changes nothing and returns focus to the opener.
  - **Toolbar:** every button shows its digit: `[ New 1 ][ Save 2 ][ Load 3 ][ Labels 4 ]`,
    `[ Restart R ]` (GH-349, a letter, no digit), `[ Share 7 ]`, `[ Give Up 5 ]` or `[ Mordie's solution 5 ]` with `[ Hint 8 ]` (GH-332) and `[ Tutorial 9 ]` (GH-289, which was 8 before GH-332) beside it, `[ Controls 6 ]`. The digits work wherever focus
    is, outside dialogs.
  - **Board:** one Tab stop, focused at page load, after a new, loaded or
    saved game and when a dialog opened from it closes. While it has focus, right-handed: W/A/S/D move the selected tile,
    wrapping; H/← L/→ shift its row, K/↑ J/↓ its column. Left-handed: H/J/K/L or the arrows move it;
    A/D shift its row, W/S its column. Letters work in either case, and held keys repeat.
  - **Non-Latin keyboards (GH-200):** on a non-Latin system keyboard layout, a letter key on the board
    or the solution screen does what the Latin key in its position does: the key typing `ц` is W.
    Hints and the key list keep naming the Latin letters. Latin layouts still act by the letter they
    type, so AZERTY and Dvorak work as ever. A known gap: a key that types ASCII punctuation on a
    non-Latin layout (Hebrew's W types `'`) can't be told from a Latin layout's and does nothing.
    Neither do letter keys under an input source that composes (Korean, Japanese kana, Chinese), as
    a key in composition is left to it.
  - **Selection:** a rounded rectangle around the selected row and one around its column, crossing at
    the selected tile, which has a thicker ring. They show after a select or shift key and hide after a press on a
    tile or on an arrow, by mouse or key (a hover changes nothing); hidden at page load. The selection itself is kept
    when they hide, so the next select key moves from where it was, and whether they show carries across a new game,
    a load and a size change. It stays put after a shift, starts on row 1, column 1, survives a new game, a load and
    a size change (clamped), and goes once solved, when the select and shift keys go inert. A shift that solves
    the board passes focus on as an arrow's would.
  - **Mouse:** drags and clicks work as usual. A press on a tile selects it (hiding the outlines) and gives
    the board focus, so after a drag the selection sits on the dragged line. A mouse click on an arrow also hides them and gives the board focus, so the keys work next; an arrow pressed by key keeps its focus.
  - **Key hints:** the keys above what they do, under the board, ordered by hand:
    `W A S D` select, `← → H L` row, `↑ ↓ K J` column; left-handed `A D` row, `W S` column,
    `←↑↓→ H J K L` select. The solution screen shows its own: `← → A D H L` prev/next, `Space Enter`
    next, `R` restart, `↑ ↓ W S K J` scroll.
  - **Solution screen:** Give Up → Yes and `Mordie's solution` put focus on the board, a Tab stop here
    too; the keys of Feature 10 work while it has focus.
  - **0** reads the board, as Read board does, during play, wherever focus is outside dialogs. It has
    no button or hint; the key list names it. Without a screen reader it does nothing you can see or
    hear.
  - **What a screen reader hears:** the reader says the selected cell itself, in VoiceOver
    `delta, column 4, row 2`, on a selection move and when the board takes focus; the page adds
    nothing, so it isn't said twice. A shift, by key or drag, says what it says on touch, then
    the tile now under the selection: `Row 2 left, 5 moves. Now charlie`. The solution screen's board
    is named after the current step, `Board, step 3 of 12: Column 3 up 2`, `Board, start, step 0 of
    12`. Tested only by one sighted developer in VoiceOver, and frozen until volunteers try it (`docs/CONSTRAINTS.md`); NVDA and JAWS are untested, and `NVDA+Space` frees stuck keys.
- **Screen reader announcements (GH-166):** a screen reader is told what just happened, politely
  (after what it's reading) and without moving focus. Always on; nothing shows on the page.
  - **A shift:** `Row 2 left`, `Column 4 up`; with the move count when it starts a new move
    (`Row 2 left, 5 moves`, `1 move` for one). A drag is said once, on release, with how far
    (`Row 2 left 2`); nothing mid-drag, and nothing for a release back where it started.
  - **The win:** only `Solved in M moves`; after it, nothing more from the board.
  - **The status line:** every message, as it appears; the same message twice is said twice.
  - **A new game:** `New 4x4 game`, from New, at startup with no restore (the size picked or
    cancelled), and after `Can't be solved` → New game. Cancel on New says nothing.
  - **A load:** `Loaded 'foo', 5x5, 12 moves`, `Loaded 'foo', 5x5, solved in 14 moves`, or for a
    save on the solution screen `Loaded 'foo', 5x5, solution, 12 moves` (its steps), from Load and
    the startup restore; the status line still shows `Loaded 'foo'.`
  - **The solution screen:** `Solution, 12 moves` on entry; Next and Prev say the step now current
    in words, `Step 3 of 12: Column 3 up 2` (a two-shift step is said again on its second Next);
    Restart, and Prev back to the start, say `Start, step 0 of 12`.
  - Mordie's lines are never said, and the board only when asked (GH-167, below).
- **Board for screen readers (GH-167):** during play, a screen reader can read the board. Nothing
  changes on screen.
  - **A table:** the tiles are a table named `Board`, a row per board row, each tile a cell
    saying its label, plus `in place` when it is home (`5, in place`). Letters are said in the
    phonetic alphabet, so `B` and `D` don't sound alike: `D` is `delta`, `BC` `bravo charlie`. VoiceOver's table keys
    (Ctrl+Option+arrows) go cell by cell. While a line slides or is dragged, the table stays on
    the board as it was before, so a tile pushed past one end is read once.
  - **Read board:** a button, hidden from sight, first in Tab order, that says the board row by
    row through the announcements above, then how many tiles are home: `Row 1: 5, 2, 9, 1. Row
    2: … 3 tiles in place.` (`1 tile in place`, `0 tiles in place`). It uses the labels shown, letters
    phonetically (`Row 1: delta, alpha, …`),
    the Tile labels dialog's preview too. Pressing it changes nothing on the page, and focus
    stays on it. A shift that solves the board while it has focus passes focus on as an arrow's
    would (GH-164).
  - While a dialog is open, neither can be reached. The solved board and the solution screen
    have neither, and read as before.
- **Toolbar:** `[ New ] [ Save ] [ Load ] [ Labels ]`; the player leaves by closing the tab.
  - **New** opens the size picker (3x3, 4x4, 5x5, 6x6); Cancel leaves the current game untouched.
    Below that row is a **Very large** section (GH-207): the line `Harder to solve, and the tiles may
    be too small to use comfortably.` and the buttons 7x7, 8x8, 9x9. There is no confirmation step;
    the section is the warning. The startup picker has it too. Every new game can be solved.
  - **Save** prefills the current save name and warns before overwriting. A blank name counts as
    Cancel. A rejected name (spaces, a path separator, `..`) saves nothing, and the message
    shows on the status line.
  - **Load** lists each save as `foo (5x5)`, marking unsolvable ones; `No saves yet.` when
    there are none.
  - **Delete a save (GH-251):** each row of Load and of `Restore a saved game?` ends in a trash icon
    (named `Delete 'foo'`). It opens `Delete 'foo'?` / `This can't be undone.` with `[ Delete ]
    [ Cancel ]`, focus on Cancel; Escape is Cancel. Cancel shows the list again with focus on that
    row's trash icon. Delete removes the save (a corrupted or unsolvable one too), says `Deleted
    'foo'.` and shows the list again, focus on the trash icon of the row that took its place (the
    previous one when the last went), so a stray second Enter only asks again. Deleting the current save clears the Save dialog's prefilled name (GH-99), and
    never counts as unsaved progress. If it was the last save: mid-game the dialog closes and the
    game carries on (`Deleted 'foo'. No saves left.`); at startup the new-game size picker opens.
    A save that is already gone (`'foo' was already deleted.`) or that storage
    refuses to delete (`Couldn't delete 'foo'. Please try again.`) leaves the list as it was.
  - The `Can't be solved` dialog offers `[ Repair & load ] [ New game ]`, with no Exit.
  - **Labels** opens the Tile labels dialog (GH-139, Feature 11).
  - **Share** opens the Share dialog (GH-243, Feature 12), last in the row.
- **Status line** under the toolbar: messages such as `Saved as 'x'.` and load errors. The next
  action clears it.
- **Saves** are kept in the browser's `localStorage`, one entry per save. Each address has its own: saves on the public site and on `localhost:8080` don't see
  each other (GH-111). They survive reloads and browser restarts.
- **Startup:** with saves, the page opens with `Restore a saved game?` (Cancel opens the size
  picker); without, it opens the size picker, whose Cancel keeps the board already shown.
- **Autosave (GH-338):** leaving the page (closing or reloading the tab, or hiding it, as switching to another app on a phone does) saves the game to the slot
  `Autosave_<label type>_<size>`, like `Autosave_letter_pairs_9x9`: the label type is the tile label scheme's name (`numbers`, `numbers_from_0`, `pairs`,
  `pairs_from_0`, `letters`, `letter_pairs`, `cyrillic_letters`, `cyrillic_letter_pairs`, `greek_letters`, `greek_letter_pairs`), the same in every language, and the size is the
  board side as `9x9`. There is one slot per scheme and size, and each autosave replaces its slot silently, with no warning, status message or announcement.
  It saves what Save saves and leaves the current save name alone. It is always on, with no setting.
  - It saves only a game with unsaved progress (at least one shift since the last New game, successful save or successful load). A game with no moves, a solved
    board, the solution screen and the tutorial's game are not autosaved.
  - An autosave is an ordinary save: `Load` and `Restore a saved game?` list it as `Autosave_pairs_5x5 (5x5)`, and it loads and deletes like any other. Nothing
    restores it by itself.
  - A Save name typed by hand that equals a slot name overwrites that slot, as the next autosave overwrites it.
  - Known limit: two tabs on the same scheme and size share one slot, so the later autosave replaces the earlier. A tab whose autosave was replaced and then closed without a new move writes nothing and does not prompt.
- **Leave-site prompt:** with unsaved progress (at least one shift since the last New game,
  successful save or successful load) that the autosave could not keep (the storage is full or refused it, or the board is solved), closing or reloading the tab shows the browser's own
  "Leave site?" prompt. A successful autosave counts as saved, so there is no prompt. Safari shows it on reload but not when the tab is closed; that is
  Safari's choice, and the page can't change it. The solution screen never prompts: entering it
  discards the player's moves (GH-126). A failed autosave tries again at each leave event.
- **Arrows:** `▲` above and `▼` below each column, `◀`/`▶` at both ends of each row. A click
  shifts the line by one tile, sliding it with wrap-around.
  - **Touch screens (GH-111):** where the main input is touch (phones, tablets), the arrows
    aren't shown and the board grows into their room; dragging is the only way to shift (screen
    readers still find the arrow buttons).
    Touchscreen laptops keep the arrows.
  - **Touch gestures (GH-145):** a double tap doesn't zoom the page, and a long press or a drag
    doesn't select the game's text or offer to copy it. The save name field and the footer stay
    selectable.
  - **No zoom on touch screens (GH-149):** a pinch doesn't zoom the page either, and focusing the
    save name field doesn't zoom into it. Desktop zoom (keys, wheel, trackpad) still works. Players
    who need bigger text get it from their system's text size instead (GH-168).
- **Dragging:** press a tile and drag. Once the pointer has moved a few pixels, the larger
  direction picks the tile's row or column. The line follows the pointer with wrap-around, and
  on release it slides to the nearest whole tile.
  - Each tile of distance is one shift (Mordie counts them all), and the whole drag is one move.
  - A drag of a full loop or more counts modulo the side, keeping its direction: a full loop
    changes nothing.
  - Only where the drag is released counts: passing through the solved arrangement mid-drag
    doesn't solve the board.
  - Releasing at the starting position changes nothing. The toolbar and arrows wait until the
    drag is released.
- **Solved:** the arrows fade out, and neither clicks nor drags shift anything. Mordie's ending,
  or `Congratulations ✓` when Mordie sat the game out, replaces Mordie's text in the same spot.
- **Mordie's lines come and go like chat messages:** the old line rises towards `Moves: N` and
  fades out; only once it has gone does the new one rise into place and fade in, from under the
  toolbar in the wide layout, from just below its spot in the tall one. A change while one is
  moving waits for it, then the latest line follows. `Mordie:` is bold and coloured.
- **Look:** rounded coloured tiles (each row its own hue, darker along the row, so a tile's home
  shows at a glance), real buttons and modal dialogs, in light or dark to match the system.
- **Contrast (GH-165):** text, tile labels, buttons and the Save field's edge meet WCAG AA
  contrast (4.5:1 for text, 3:1 for edges) in light and dark. The tiles are the same pale colours
  in both, with near-black labels. The colours only hint at a tile's home: to colour-blind
  players some rows look alike, so the tile labels carry it.
- **Reduced motion (GH-162):** when the system asks for reduced motion, nothing animates: shifts
  and Mordie's lines appear at once, and dialogs, buttons and the win show without fading or
  glowing; the Tile labels' label wave and group slide (GH-342) change at once too. A change of the setting applies with the tab open.
- **Layout:**
  - **Wider than tall:** the board with its arrows on the left; on the right, top to bottom,
    `Moves: N`, Mordie's text, the toolbar and the status line.
  - **Taller than wide, or square:** top to bottom, `Moves: N`, Mordie's text, the board, the
    toolbar and the status line.
  - The `[ Give Up ]` row sits directly above the toolbar in both (GH-126).
  - **Solution screen (GH-126):** wide puts the step list between the board and the panel, as
    tall as the tiles; tall puts it under the board, a few steps high. Either way it scrolls when
    the steps don't fit, and keeps the current step in view. `[ ◀ Prev ] [ Next ▶ ] [ ↻ Restart ]`
    sit above the toolbar. The board keeps its place, with its arrows hidden, wherever the window's
    height limits the board; where its width does (narrow wide windows), the steps' column takes
    room and the board is smaller there (GH-148).
  - **Wide fits the window (GH-148):** wider than tall, the page is exactly the window's height
    and never scrolls or bounces, as when tall: the tiles shrink to fit beside the panel and above
    the footer, down to 16px, in every browser. Landscape phones get tighter spacing: under 500px
    tall smaller gaps; under 340px tall the panel starts level with the board's top, Mordie's text
    is smaller and keeps two lines, and `Moves` is smaller; under 760px wide the panel, the gap
    and the steps' column are narrower. A dialog taller than the window scrolls inside itself.
  - **Tall fits the window (GH-147):** taller than wide, the page is exactly the window's height
    (the part the browser's own toolbars leave) and never scrolls: the board takes the room the
    rest leaves and its tiles shrink to fit, down to 16px. Pulling the page past its edge neither
    bounces nor refreshes it.
    Browsers without CSS size container queries (before Safari 16, Firefox 110, Chrome 105) keep
    the older estimate, which can scroll on short phones.
  - The toolbar's buttons stay on one row, tighter on screens under 380px wide (GH-147) and on
    wide ones under 760px wide (GH-148).
  - **Larger text (GH-168):** the page's text follows the text size the player set outside the
    game: the browser's font size, Android's text scaling (Chrome for Android 156 and later) or
    iOS Dynamic Type, accessibility sizes included. Tile labels grow with it until they fill
    their tile. A smaller setting leaves the text at the standard size, and a change shows from
    the next page load. Where the larger text no longer fits, the board shrinks down to 16px tiles,
    then the page scrolls vertically; rows of buttons wrap, and the page never scrolls sideways.
    At the standard size the page is as above.
  - The footer sits at the very bottom in both (GH-111).
- **Footer (GH-111):** one small muted line,
  `v<version> · Based on Loopover by Cary Huang (carykh) · original · loopover.xyz`. The version is
  the app's current one, stamped in when the page is built. `original` links to the game on
  OpenProcessing and `loopover.xyz` to the community site, both in a new tab so the game in this
  one is kept. Dialogs cover it like the rest of the page. Taller than wide and under 480px wide
  it is one short line without the links, `v<version> · Based on Loopover by carykh` (GH-147).
  Wider than tall it is one line of fixed height, cut off with `…` if a window is ever too narrow
  for it (GH-148).
  When a new version of the game is ready (see Offline play and updates below), the credit gives way
  to `v<version> · New version available. Update`, in the same place and as short on a phone;
  `Update` is bold and underlined and is a Tab stop like the links (GH-262).
- **Public site / Updates (GH-111):** every merge to `master` whose build and tests pass
  publishes the new version; a failed build leaves the last good one up. GitHub may serve the
  previous version for up to ~10 minutes after that. An open tab keeps the version it loaded
  until it's reloaded; the footer's version shows which one is running.
- **Offline play and updates (GH-262):** once the game has been opened online, it opens and plays
  with no connection, Mordie, Save, Load and Share included: the browser keeps a copy of every file
  of the version it last installed. This works wherever browsers run service workers (the public
  site and `localhost`, not a plain-http address on a network; there the game plays online as
  before), and may not in other browsers on iOS. The browser may clear the copy after about a week
  without a visit (Safari in a tab), and the next visit then needs a connection once. The page
  checks for a new version when it loads, when you come back to its tab, and when a game ends
  (solved, or Give Up -> Yes). When one has been fully downloaded, the footer's notice appears
  (above). An open page never switches version by itself: a new version opens on the visit after
  every tab of the game has been closed, or when you click `Update`.
  - `Update` with no unsaved progress, or with progress the autosave keeps (GH-338), reloads at once. With unsaved progress the autosave could not keep (the same test as the
    leave-site prompt) it opens `Update to the new version?`: `Your moves since the last
    save will be lost.`, with `Cancel` (where focus starts) and `Update`. Escape is Cancel, which
    closes the dialog, puts focus back on `Update` and keeps the game and the notice. The browser's
    own leave-site prompt does not ask a second time.
  - Saves are never touched by an update.
  - While another dialog is open, `Update` does nothing (the page behind a dialog is out of reach).
  - There is no toolbar button, key or key hint for it, and screen readers are not told of the
    notice (they are frozen, `docs/CONSTRAINTS.md`); the button's own name is `Update`.
  - With two tabs open, `Update` in one leaves the notice up in the other, where it only reloads.
    Until it does, that tab runs the old page against the new files (ADR-0006).
- **Installing the game (GH-357):** the game can be installed from the browser's own offer
  (Install in Chrome and Edge or on Android, Add to Dock or Add to Home Screen in Safari): it gets
  its own icon, named `Mordovorot` in every language, and opens in its own window without the
  browser's bars, in either orientation, with the bar coloured like the page in light and dark.
  The icon is the board in miniature: a 3x3 board in the tile colours with the middle row shifted
  half a tile. An installed game is an
  ordinary page load: the same offline copy, footer and update notice (the new version opens once
  every tab and the installed window are closed, or on `Update`).
  - Saves are shared with the browser on Chrome, Edge and Android. An installed copy on iPhone or
    iPad (Add to Home Screen) and on a Mac (Add to Dock) keeps its own storage: it starts with no
    saves and shows the tutorial, and needs one online launch before it plays offline. A game
    moves across with a share link.
  - **Install entry (GH-360):** once the tutorial is done or skipped (or the player has saves),
    the footer offers `Install the game` / `Spiel installieren` / `Установить игру`, bold and
    underlined, after the credit links on wide windows and in the credit's place on phones. It is
    hidden while the tutorial runs (a replay too), while the update notice shows, once the game
    is installed (also from the browser's menu) and in the installed app's own window. In Chrome,
    Edge and on Android (browsers that offer their install prompt) a click opens that prompt; a
    dismissed prompt hides the entry until the browser offers again. In Safari on iPhone, iPad
    and Mac it opens a dialog with the steps (Share, Add to Home Screen; or File, Add to Dock),
    the note that the installed game starts with no saves, and Close. Firefox on a computer and
    other browsers on iOS get no entry. A mouse click on a computer returns focus to the board
    once the prompt is answered or Close is clicked; a key press or Escape returns it to the
    entry, or on to Update, the board or `[ New ]` when the entry is gone. Limits: a Safari tab on
    iPhone, iPad or Mac can't tell the game is already on the Home Screen or in the Dock, so the entry still shows
    there; Safari 17 on macOS before Sonoma has no Add to Dock and can't be told apart; Chrome on an iPad, or on an iPhone with Request Desktop Site, sends Safari's user agent too and
    gets the steps worded for Safari (its own Share menu has Add to Home Screen as well); and an in-app
    Safari view (Reddit, many mail and chat apps) sends Safari's user agent but its share sheet
    has no Add to Home Screen, so the steps don't apply there.
- **Analytics:** every event carries `platform: web` and `input_method`, following the actual input
  in either mode: `keyboard` for key presses, `rich_ui` for mouse and touch; see `docs/ANALYTICS_EVENTS.md`.

### Feature 10 — Give Up and Mordie's solution (GH-126)
- **Give Up:** `[ Give Up ]` sits on its own row, directly above the toolbar, with `[ Hint ]` (Feature 11, GH-332) and `[ Tutorial ]` to its right (Feature 13, GH-289). It is dimmed and
  inert until Mordie has a solution (the moment a found line appears, Feature 8): at the first 5-shift
  check on every size Mordie plays, 5x5 included (GH-222). The solution it shows is the best
  known when the player gives up, which may be longer than the shortest. On a computer: 5. Pressing it asks
  `Give up and see Mordie's solution?` `[ Yes ] [ No ]`: No (or Escape) keeps playing; Yes
  discards the player's moves and opens the solution screen.
- **After a win:** the row shows `[ Mordie's solution ]` instead (on a computer: 5) if Mordie
  had found its solution by then. It opens the solution screen with no confirmation. After the
  `You beat me!` ending the row is empty.
- **Solution screen:**
  - The board goes back to the game's original arrangement and isn't playable: no arrows, no
    drag, no shift keys. `Moves: N` is hidden, Mordie's line reads
    `You stopped after M moves. Here's how I did it in N moves!` or, after a win,
    `You solved it in M moves. Here's how I did it in N moves!` (`1 move` for one; GH-273), and
    the Give Up row is empty. A save from before GH-273 keeps `Here's how I did it in N moves!`.
  - **Step list:** one numbered step per Mordie move, `<n>. Row <i> <→|←> ×<k>` or
    `<n>. Col <i> <↑|↓> ×<k>`, each the shortest way round its line (a tie goes → or ↓). Numbers
    are zero-padded to the total's width (`01.` to `12.`). It sits right of the board (the
    wide web) or below it (the tall web), scrolls when it doesn't fit (the mouse
    wheel; ↑/↓, W/S or K/J on a computer), and keeps the current step
    in view.
  - **Stepping, by hand:** `[ ◀ Prev ] [ Next ▶ ] [ ↻ Restart ]`. Next applies one shift of the
    current step, Prev undoes one, Restart goes back to the original arrangement. Prev and
    Restart are dimmed at the start, Next on the solved board. The step of the last shift made
    is highlighted with a coloured background. Each shift slides one tile, as a player's shift does.
  - **Keys on a computer:** ←/→, A/D or H/L are Prev/Next, Space and Enter are Next too, R is
    Restart, and ↑/↓, W/S or K/J scroll the steps, in both layouts; hints under the board (while the board has focus, GH-171) spell these out.
  - **Toolbar:** New, Save, Load work as before. New and Load leave
    the screen. Saving there saves the solution screen (Feature 4).
  - The replay never counts moves, feeds Mordie, solves the game or sets unsaved progress.
- **Older saves:** a save from before GH-126 that has Mordie's found N but not its solution
  can't show the solution: Give Up stays dimmed, and the after-win row stays empty.

### Feature 11 — Tile labels (GH-139)
- **Schemes**, shown for the 0-based tile N on a side-S board:

  | Scheme | Label | 4x4 solved first row |
  |---|---|---|
  | Numbers (default) | N + 1 | `1 2 3 4` |
  | Numbers from 0 | N | `0 1 2 3` |
  | Pairs | solved row and column, from 1 | `11 12 13 14` |
  | Pairs from 0 | solved row and column, from 0 | `00 01 02 03` |
  | Letters | `A` + N | `A B C D` |
  | Letter pairs | solved row and column as letters | `AA AB AC AD` |
  | Cyrillic letters (GH-313) | the 28 letters `А Б В Г Д Е Ж З И К Л М Н О П Р С Т У Ф Х Ц Ч Ш Щ Э Ю Я` (no ё, й, ъ, ы, ь) | `А Б В Г` |
  | Cyrillic letter pairs (GH-313) | solved row and column as those letters | `АА АБ АВ АГ` |
  | Greek letters (GH-322) | the 24 capitals `Α Β Γ Δ Ε Ζ Η Θ Ι Κ Λ Μ Ν Ξ Ο Π Ρ Σ Τ Υ Φ Χ Ψ Ω`, then the Greek question mark (U+037E, which looks like `;`) as the 25th | `Α Β Γ Δ` |
  | Greek letter pairs (GH-322) | solved row and column as those letters | `ΑΑ ΑΒ ΑΓ ΑΔ` |
  | Pre-reform Russian letters (GH-354) | the 36 labels `А Б В Г Д Е Ж З И Й І К Л М Н О П Р С Т У Ф Х Ц Ч Ш Щ Ъ Ы Ь Ѣ Э Ю Я Ѳ Ѵ`: the 35 letters of the alphabet before the 1918 reform plus Й after И (no Ё); the І is the Cyrillic one, U+0406 | `А Б В Г` |
  | Pre-reform Russian letter pairs (GH-354) | solved row and column as those letters | `АА АБ АВ АГ` |

  Only the text changes: a tile's colour (web) and the step list's `Row …`/`Col …` stay as they are.
- **The dialog:** `Tile labels` (GH-323 grouped it): a preview strip of three tiles showing the marked
  scheme's first three labels (`1 2 3`, `AA AB AC`, `АА АБ АВ`, `ΑΑ ΑΒ ΑΓ`; the same on every board size and hidden from screen readers),
  then six collapsible groups, **Numbers** (Numbers, Pairs), **Numbers from 0** (Numbers from 0, Pairs from 0), **Latin letters** (Letters,
  Letter pairs) **Cyrillic letters** (Cyrillic letters, Cyrillic letter pairs) and **Greek letters** (Greek letters, Greek letter pairs, GH-322) and **Pre-reform Russian** (Pre-reform Russian letters, Pre-reform Russian letter pairs, GH-354); `Zahlen` / `Zahlen ab 0` / `Lateinische Buchstaben` /
  `Kyrillische Buchstaben` / `Griechische Buchstaben` / `Russisch vor 1918` and `Числа` / `Числа с 0` / `Латинские буквы` / `Кириллические буквы` / `Греческие буквы` / `Дореформенный алфавит` in German and Russian. Only the group
  in use is open when the dialog opens; pressing another header opens that group (and focus goes to its marked scheme,
  else its first that fits the board) and closes the open one. Pressing the open group's header does nothing. A group
  lists its two schemes, a single one and its pair, side by side, named `Numbers` or `Letters` and `Pairs` in every group (`Zahlen` / `Buchstaben` / `Paare`, `Числа` / `Буквы` / `Пары`), since the header names the alphabet; the full names (`Cyrillic letter pairs`, `Numbers from 0`) stay in the share prompt, messages and analytics, the marked one `●` and the rest `○`; the mark can sit in a closed
  group and survives OK. Opening a group sends no event. In a group the arrow keys move the mark, and Tab visits the five
  headers and the open group's one radio. Picking a row marks it; OK
  relabels the board at once, Cancel changes nothing. On the web the board already shows the
  marked scheme while the dialog is open, and Cancel puts the old labels back. It opens from `[ Labels ]` (or 4 on a computer, Feature 9), during play,
  after a win and on the solution screen. Escape cancels it (since GH-163).
- **Label wave and group slide (GH-342):** changing the marked scheme in the Tile labels dialog animates. Each tile's
  label fades out while shifting slightly down, and as the next tile's label starts to leave, this tile's new label
  fades in from slightly above, tile after tile in reading order (150 ms per label). On the board the whole wave takes
  600 ms on every size, the gap between tiles shrinking as the board grows; the preview strip's three tiles are 40 ms
  apart. A tile whose text doesn't change stays still. Cancel and Escape wave the board back to the old labels as the
  dialog closes; OK doesn't, as the board already shows the marked scheme. Pressing another group's header slides the
  open group's rows up and out as the new group's rows slide down and in (250 ms), the headers between them gliding; every
  group is as tall as any other, so the dialog's height doesn't change. A new change while one runs completes it at once
  and starts the new one. The wave plays whenever the scheme of the labels changes, not only in the dialog (GH-343): a
  share link's prompt opening, and No or Escape, a new game back to the preference, a load (Repair & load too) and a
  startup restore. OK and Yes don't wave, as the board already shows the labels. When there is no earlier board to
  leave, on a page load or a board of another size, only the arriving half plays: every label fades in from above, tile
  after tile, over the same 600 ms. A move pressed while the wave plays waits for it (GH-343): an arrow click, a board shift key or a solution step is made when the wave ends, a
  clicked arrow still moves focus to the board at once, and only the latest press is kept. A toolbar action or a drag drops it, and a drag
  finishes the wave at once. With reduced motion nothing waits. Screen readers, keys, focus and analytics are as before (a held shift is
  announced and tracked when it is made); the outgoing label is never read.
- **Which labels a game shows:** a loaded save's own labels (Feature 4), or the sender's labels the player
  said Yes to on opening a share link (Feature 12, GH-267), win for that game; then
  the remembered preference; then Numbers. A new game goes back to the preference.
- **Cyrillic letters (GH-313)** work as Letters do: 28 labels fit up to 5x5, so on 6x6 and larger its row is dimmed, reads `up to 5x5`
  (`bis 5x5`, `до 5x5`), Numbers stand in and the preference is kept. A 6x6 save with Cyrillic letters asks for labels with its own
  message (28 letters, 36 tiles), the `letters_save` source. **Cyrillic letter pairs** fit every size up to 9x9. The schemes are named
  `Cyrillic letters` / `Cyrillic letter pairs`, `Kyrillische Buchstaben` / `Kyrillische Buchstabenpaare` and `Кириллические буквы` /
  `Кириллические пары` and sit after Letter pairs, in their own group, so the dialog has eight schemes. They work like the others in the tutorial, saves
  and share links (an old build opens a Cyrillic save with its own labels and a labelled link as a plain board). Screen readers say
  each letter with a Russian spelling word, `АБ` as `Анна Борис`, in every language. Cyrillic pairs have a smaller font cap at
  larger text sizes, as the widest pair (`ЖЖ`) is wider than any Latin one.
- **Greek letters (GH-322)** work as Cyrillic letters do: 25 labels fit up to 5x5, so on 6x6 and larger its row is dimmed, reads `up to 5x5`, Numbers
  stand in and the preference is kept; a 6x6 save with Greek letters asks for labels with its own message (25 labels, 36 tiles), the `letters_save`
  source. **Greek letter pairs** fit every size up to 9x9 (`ΑΑ` to `ΙΙ`). They are named `Greek letters` / `Greek letter pairs`, `Griechische
  Buchstaben` / `Griechische Buchstabenpaare` and `Греческие буквы` / `Греческие пары`, sit in their own group after the Cyrillic one, so the dialog has ten
  schemes, and work like the others in the tutorial, saves and share links (an old build opens a Greek save with its own labels). The 25th label is the
  Greek question mark U+037E, a character of its own that only a 5x5 board shows; it is never written as a semicolon. Screen readers say each letter by its
  name in the game's language, `ΓΑ` as `gamma alpha`, `Gamma Alpha` or `гамма альфа`, and the question mark as `Greek question mark`,
  `griechisches Fragezeichen` or `греческий вопросительный знак`.
- **Pre-reform Russian letters (GH-354)** work as Greek letters do, with 36 labels that fit up to 6x6: on 7x7 and larger the row is dimmed, reads `up to 6x6` (`bis 6x6`, `до 6x6`),
  Numbers stand in and the preference is kept; a 7x7 save with them asks for labels with its own message (`Pre-reform Russian letters don't fit a 7x7 board (36 labels, 49 tiles). Please pick other labels.`, the
  `letters_save` source). **Pre-reform Russian letter pairs** fit every size up to 9x9; a board only uses the first nine letters, `А` to `И`, so its tiles equal the Cyrillic pairs'. The group, in its own place after the Greek
  one, is named `Pre-reform Russian` / `Russisch vor 1918` / `Дореформенный алфавит`, its rows `Letters` and `Pairs`; the schemes `Pre-reform Russian letters` / `Pre-reform Russian letter pairs`, `Russische Buchstaben vor 1918` /
  `Russische Buchstabenpaare vor 1918` and `Дореформенные буквы` / `Дореформенные пары`. They work like the others in the tutorial, saves and share links (an old build opens a save with its own labels and a labelled link as a plain
  board; a 7x7 link opens as a plain board). Screen readers say the letters shared with the Cyrillic scheme by its Russian spelling words and the others by their names, in every language: `Й` `Иван краткий`, `І` `и десятеричное`, `Ъ` `твёрдый знак`,
  `Ы` `еры`, `Ь` `мягкий знак`, `Ѣ` `ять`, `Ѳ` `фита`, `Ѵ` `ижица`. The pairs take the Cyrillic pairs' smaller font cap at larger text sizes.
- **Letters on 7x7 to 9x9 (GH-207)** is dimmed and shown as Numbers just as on 6x6, below.
- **Letters on 6x6 (GH-160):** Letters has 26 labels, too few for 36 tiles. On a 6x6 board its row
  in the dialog is dimmed, and can't be picked. Its limit, `up to 5x5`, shows over the row, in place of its name, on hover,
  keyboard focus or after a press or tap (GH-343), so the row stays one line. The row takes focus, and the arrow keys land on it too,
  but the mark stays where it was; its accessible name still carries the limit. Another row or group, or closing the dialog, hides it.
  A Letters preference shows Numbers on 6x6 and stays Letters, so smaller boards keep letters; OK
  on those Numbers changes nothing. Loading a 6x6 save with Letters (only possible by hand-editing)
  opens the dialog by itself, with `Letters don't fit a 6x6 board (26 letters, 36 tiles). Please pick
  other labels.` above the rows and Numbers marked: OK applies the pick (and makes it the
  preference), Cancel keeps Numbers. Either way the next save stores the labels shown. The
  `Loaded '<name>'.` message follows once the dialog closes.
- **The preference:** OK on a different scheme makes it the preference too. OK on the scheme
  already shown changes nothing, so it doesn't adopt a loaded save's labels. It is kept in `localStorage`, per address
  like the saves. If it can't be written the board still relabels, silently; it just isn't
  remembered. Changing the labels isn't unsaved progress.

### Alphabet hint (GH-332)
- **The button:** `[ Hint ]` (`[ Hint 8 ]` on a computer) sits in the Give Up row, between `[ Give Up ]` (or `[ Mordie's solution ]`) and `[ Tutorial ]`; the row reads
  `[ Give Up 5 ] [ Hint 8 ] [ Tutorial 9 ]`. German `Hinweis`, Russian `Подсказка`. It shows in play and on a won board, and is gone on Mordie's solution screen and during the
  tutorial; it is disabled while a dialog is open and does not depend on the `tutorial` switch. It is **dimmed** and inert for the four number schemes, and when Letters or Cyrillic or Greek
  letters stand in as Numbers on a board too large for them (6x6 and up), or Pre-reform Russian letters (GH-354, 7x7 and up). On phones the row's buttons take the toolbar's padding so the three fit.
- **The dialog:** `Latin alphabet`, `Cyrillic alphabet`, `Greek alphabet` or `Pre-reform Russian alphabet` (`Lateinisches` / `Kyrillisches` / `Griechisches Alphabet` / `Russisches Alphabet vor 1918`; `Латинский` / `Кириллический` /
  `Греческий` / `Дореформенный алфавит`) shows the whole alphabet of the marked scheme in order, on a grid of 7 columns, with `[ OK ]`; Escape or OK closes it and changes nothing. The letters the
  board uses are outlined in normal type, the rest greyed. A pair scheme uses as many letters as the board has rows (`N` on an NxN board); a single-letter scheme uses
  min(N x N, the alphabet's length). Greek's 25th letter, U+037E, is in use only on 5x5 with Greek letters.
- **Keys and focus:** 8 opens it on a computer, with Tutorial moving from 8 to 9; focus goes back to where it was opened, the Hint button for a click and the board for the key. The Controls
  dialog's key list now reads `Give Up 5 · Hint 8 · Tutorial 9` on line 2, with `Controls 6 · Share 7` as a new line 4.
- **Screen readers:** the letters are a list read by the names Read board uses, a greyed one adding `, not on this board`.
- **Analytics:** `screen_alphabet_hint_dialog` (`opened_from` `button` or `shortcut`, `screen`, `labels`, `board_size`) and `dialog_cancelled` with `dialog: alphabet_hint` and `via`.

### Feature 12 — Share a board (GH-243)
Web client only.
- **`[ Share ]`** is the toolbar's fifth button, after Labels; 7 on a computer (ADR-0003). It opens
  **Share this board** during play, after a win and on the solution screen. Escape and Close cancel it.
- **The link** is the page's own address plus `#b=` and the board (ADR-0005): the board Mordie started
  from, or the board as it is when the start is unknown (an old save with moves, a repaired board). No
  moves travel in it. With the dialog's toggle on it also carries the sender's tile labels as a further `&l=`
  part (GH-267, ADR-0005): the labels shown on the board, so a Letters preference on 6x6 sends Numbers. A 9x9 link is about 120 characters on the public site.
- **The dialog:** a line saying anyone who opens the link starts from the same NxN board (`from this NxN
  board as it is now` when the start is unknown); the link in a read-only field (named `Share link`,
  selected when focused); a QR code of the same link, dark brown on the page's light colour in both themes (scanners want dark modules on light); the toggle
  `Include my tile labels (Pairs)`, naming the scheme shown; `[ Copy link ]` and `[ Close ]`. It opens focused on Copy
  link, and Tab stays inside it: the field, the toggles, Copy link, Close.
- **The labels toggle (GH-267):** a switch, off the first time and then as the sender last left it (kept in
  `localStorage` like the other preferences, per address). Flipping it rebuilds the link and the QR code at
  once, puts `Copy link` back (the link copied is now the other one) and keeps focus on the toggle;
  Space and Enter flip it, and a screen reader calls it a check box named by its text.
- **The progress toggle (GH-272):** a second switch below it, `Include my progress (3 moves, not solved)`,
  `(solved in 3 moves)`, `(gave up after 3 moves)` or `(gave up)` for a solution-screen save from before the
  result was kept; `1 move` for one. It works like the labels toggle, remembered under its own key. At 0 moves
  (including Give Up before any move) there is nothing to send: it reads `Include my progress`, is dimmed, shown
  off and skipped by Tab, and a remembered on is kept for the next game with moves. The link then ends in `&p=n3`,
  `&p=s3`, `&p=g3` or `&p=g`, after `&l=` when both are on. Analytics: `share_progress_toggled`,
  `screen_share_dialog.include_progress`, `board_share_link_copied.includes_progress`.
- **Copy link** puts the link on the clipboard. The button then reads `Copied!` and the status line
  says `Link copied.`; the dialog stays open. Where the browser refuses (a page served over plain http
  on a network address has no clipboard), the field is focused with the link selected, and the status
  line says `Couldn't copy the link - it's selected, so copy it yourself.`
- **Opening a link** starts that board at once as a fresh game (Moves 0, its own Mordie race, the
  player's own labels), skipping the restore prompt and size picker; the status line says `Started a
  shared NxN board.` and the address bar is cleaned. In a tab with unsaved moves, the game is autosaved first (GH-338), and `Open the shared
  board?` asks only if that failed or the board is solved.
  - **A result in a link (GH-382):** a link with a speedrun's result (`&r=s83.48`: standard or hidden, whole seconds, moves) opens as the speedrun's race on that board, not as a game of the board (Feature 16); the link's labels and progress are ignored. A result the page can't read is ignored, and the link opens as above. `Solved!`'s `[ Share ]` (Feature 16) makes such a link: the Share dialog titled `Share this result`, with the run's starting board (not the solved one) and its result, no toggles, a note naming the board's size and the time (a hidden start says the board is covered at the start), Copy link and Close.
  - **Tile labels in a link (GH-267):** when a link carries labels that differ from the ones the
    player would otherwise see, the board starts as above and `Use the sender's labels (Pairs)?` asks,
    with Yes focused, `For this game only: your next new game uses your own labels.` and `[ No ] [ Yes ]`.
    The sender's labels show behind it, and the board's labels wave to them as the prompt opens (Feature 11, GH-343). Yes keeps them for this game, as a loaded save's labels are kept
    (Feature 11), and never changes the player's preference; No and Escape put the player's own
    labels back, with the wave. With unsaved moves `Open the shared board?` comes first, then this prompt. Labels equal
    to the player's raise no prompt. Labels the page can't read (an unknown or mis-cased name, Letters on
    6x6 and bigger) are ignored without a word, and a link with none is as before.
  - **The sender's progress in a link (GH-272):** a link can carry how the sender's game stands (ADR-0005, `&p=`).
    Mordie's opening line, for shifts 0-4 of the new game, then says it instead of `Alright! Let's sort this one
    out!`: `Okay, so your friend made N moves and hasn't solved it yet. Can we help?`,
    `Okay, so your friend solved this one in N moves. Can you beat it?`, `Okay, so your friend gave up after N moves, before
    finding the solution. Can we find one?`, or, when the count is unknown, `Okay, so your friend gave
    up before finding the solution. Can we find one?` (`1 move` for one). From shift 5 the usual rules apply.
    A new game, a load or a repair after it shows the usual line, and a save doesn't keep the friend's line.
    Progress the page can't read is ignored without a word. Analytics: `shared_board_opened.progress`.
  - A bad link (not a board, a side outside 3 to 9, or no sequence of shifts solves it)
  shows `Can't open this board`, then the usual startup. Analytics: `shared_board_opened`,
  `shared_labels_accepted`, `screen_shared_labels_dialog`, `screen_share_dialog`, `board_share_link_copied`
  (`docs/ANALYTICS_EVENTS.md`).
- Not shared: Mordie's solution or the sender's moves (only their count, when the toggle is on). A pasted code or file, the native share sheet and
  saving the QR as an image are out of scope.

### Feature 13 — First-launch tutorial (GH-288)
Web client only. On a first visit Mordie walks the player through a short game.
- **When:** at launch, when the `tutorial` preference isn't `seen` and there are no saves (a corrupted entry
  counts as a save). A failed read of the preference counts as seen. Players with no saves who already
  played see it once after the update. Skip and the last step mark it seen. It can be replayed at any time (below, GH-289).
- **The game:** a fixed 4x4 board, `8 1 14 3 / 5 2 7 12 / 11 6 9 10 / 13 16 15 4`, which four shifts solve.
  Moves and Mordie's usual line work as in any game, and Mordie searches it as usual.
- **The panel:** in place of the Give Up row and the toolbar, Mordie's bubble (`Mordie:` and the step's text,
  larger than his line, on the card colour with a rust edge and a tail) above `[ Controls 6 ] [ Labels 4 ]
  [ Skip ]`. On a phone, `[ Labels ] [ Skip ]`: Controls is out of reach on touch. The bubble keeps the
  height of the longest text and ways lines, so the board doesn't change size between steps.
- **The steps** (the 1-based tile named is the one Labels shows). On a computer steps 1 to 4 end their text in a colon or
  full stop and are followed by the ways lines (below):
  1. `Hi there! I'm Mordie. Let's play a short game. Shift the top row one tile left:`
  2. `Lines go round: see tile 14 at the top of the second column? Shift that column one tile up, and 14 comes back in at the bottom:`
  3. `A move is one row or column shifted, however far. Shift the third row two tiles right: still 1 move.` After one of its two tiles: `Once more! It's the same row, so Moves stays at 3.` Either direction counts, as two tiles is half a turn.
  4. `Last one: shift the fourth column one tile down. That solves it!`
  5. `Can you beat my results?`, on the solved board, with Mordie's spot empty.
  6. After 3 seconds the panel goes, the toolbar and Give Up row (`Mordie's solution`) return, and Mordie's ending shows.
  On a phone the texts say `Drag` instead of `Shift`, name dragging only and show no ways lines.
- **The ways (GH-290):** on a computer, steps 1 to 4 list below the text three lines, in this order, for the shift still asked.
  Example, step 2 with the selection on row 1, column 1, right hand:
  - `Drag it up` (`Drag it two tiles right` for two tiles left).
  - `Click its ▲` (`Click its ▶ twice`).
  - `Press D, then K or ↑`: the select keys that bring the selection to the asked row or column, then the shift key, each as the
    letter and the arrow where both work. A row needs only up and down select keys, a column only left and right; the path is
    straight, never round the edge, so at most 3 presses (`once` is left out; `twice`, `three times`). Nothing is said when the
    selection is already on the line. Right hand: select W A S D, shift H/← L/→ K/↑ J/↓. Left hand: select H/← L/→ K/↑ J/↓, shift A D W S.
  - The key line is live: each select key, tile press or shift redraws it with what is left. A hand chosen in Controls takes effect when OK
    closes the dialog, as the Key hints do; marking an option changes nothing. The lines stay under the blocked message and under step 3's
    `Once more!`, naming the arrow already used and the tiles left. The Key hints under the board are unchanged and get no extra highlight.
- **The highlight** (steps 1 to 4): the asked row or column has a dashed rust outline with a pulsing halo
  (still under reduced motion), and on a computer its asked arrow is rust, bold and ringed.
- **Matching:** only the asked shift counts, by drag, arrow or key. A drag counts the short way round; a whole turn is ignored.
  Any other shift is blocked: the board doesn't change (a drag snaps back), Moves stays, and the bubble shows
  `You can do that later. For now shift that row please!` (`column` for a column) until the next shift.
- **Keys on a computer:** select keys work and shift keys go through the same check. 4 and 6 open Labels and
  Controls; 1, 2, 3, 5, 7, 8 and 9 do nothing (their buttons are hidden). 0 reads the board.
- **Replay (GH-289):** `[ Tutorial ]` (`[ Tutorial 9 ]` on a computer, 8 until GH-332 put the Hint before it) sits in the Give Up row, right of `[ Give Up ]`,
  `[ Mordie's solution ]` and `[ Hint ]` and in the same style, or alone when the row has neither (a won board with no solution to
  show). It shows during play and on a won board; it is gone on Mordie's solution screen, while the tutorial runs
  (steps 1 to 5) and with the `tutorial` switch off, and it is disabled while a dialog is open. 9 does the same, on a
  computer, and nothing during the tutorial or on the solution screen.
  - With no unsaved moves the tutorial starts at once on its board, at step 1.
  - With unsaved moves the game is autosaved first (GH-338) and the tutorial starts at once; only if that failed or the board is solved `Save your game first?` opens first: `The tutorial replaces the current game.`, with
    `[ Cancel ] [ Don't save ] [ Save ]`, focus on Cancel. Escape is Cancel.
    - **Cancel** starts nothing and changes nothing; focus goes back to the button or place 9 was pressed.
    - **Don't save** starts the tutorial.
    - **Save** opens the Save dialog as the toolbar's does, prefilled with the current save's name. Once the game is saved the
      tutorial starts; a cancelled Save, a name with spaces or a failed save starts nothing and puts focus back where the replay was started: `[ Tutorial ]`, or where 9 was pressed.
  - The replay is a new game: the current save name is forgotten, and saves are left alone. Focus goes to the board on
    a computer and to the start of the page on touch, as at a first launch.
  - It plays as the first launch does. Skip and the end run the same ways (below), so Skip offers
    `Restore a saved game?` when there are saves, else the size picker. The leave-site prompt is off while it runs.
- **Skip** (any step) marks the tutorial seen and runs the usual startup: a share link in the address opens, else
  `Restore a saved game?` when there are saves, else the size picker. Cancelling the picker keeps the tutorial board
  as an ordinary game.
- **The end** (step 6) marks it seen and opens only a waiting share link. There is no restore and no picker:
  the tutorial board stays the game, and Save, Load and New work.
- **A share link** at launch is left unread in the address until the tutorial ends or is skipped, so a reload halfway
  meets it again. A link opened by hand mid-tutorial waits, and `Open the shared board?` is asked as usual when there are unsaved moves.
- **The leave-site prompt and the Update confirmation** count no progress during steps 1 to 5, since a reload only restarts it.
- **Focus:** at the start (a replay too), the board. Tab goes the arrows and the board, then `[ Controls ] [ Labels ] [ Skip ]`, then the footer.
  The panel's buttons open their dialogs with themselves as opener. On step 5's solved board focus falls to `[ Labels ]`, so a
  held Enter can't skip; once the panel is gone, a gone button's focus falls back as on a won board.
- **Screen readers:** the bubble is plain text, not a live region; shifts that count are announced as always and a blocked one says nothing.
- **Analytics:** `tutorial_started`, `tutorial_step_completed` (with `input`: `drag`, `click` or `key`, of the shift that finished the step, GH-290), `tutorial_ended`, `opened_from: tutorial` for the panel's
  Controls and Labels, and `tutorial: true` on `board_solved` and `mordie_solution_found` (`docs/ANALYTICS_EVENTS.md`).

### Feature 14 — Languages (GH-275)
Web client only. The game is in English, German and Russian; every text the player reads follows the language. Out of scope: more languages, right-to-left scripts, translating the docs or analytics.
- **First visit:** the browser's first language, when it is German or Russian; English for any other. An earlier pick wins over the
  browser, and is remembered per browser (the `language` preference). Nothing is stored until the player picks: an unpicked player
  follows the browser on every visit. The language is not in saves or share links.
- **The picker:** in the page's top right corner. Under 480px wide, or in landscape under 760px, a dropdown showing `EN ▾` that opens
  the phone's own list (`English`, `Deutsch`, `Русский`); elsewhere three toggles `EN DE RU`, the current one pressed, each titled with
  its native name. After the game's controls and before the footer in Tab order; out of reach while a dialog is open. No key shortcut.
- **A switch:** applies at once with no reload. Everything the page words follows: Mordie's line (swapped in place), the toolbar, the
  hints, the tutorial bubble, the footer, the tab title and `<html lang>`. The status line is cleared. A pick while a dialog, a
  toolbar action or a drag is under way is ignored.
- **Stays as it is:** Letters and Letter pairs on the tiles (Latin), the NATO words screen readers speak, and the analytics, which are English. The Cyrillic and Greek labels (GH-313, GH-322) are the same in every language.
- **Layout:** German and Russian words are longer, so on a phone the toolbar wraps to two rows in those languages (the board is about
  15% smaller on the smallest phones). The Give Up row, dialog buttons and tutorial bubble fit; all are checked at phone widths and at 150% text size.
- **Analytics:** `language_changed` and `app_launched.language` (`docs/ANALYTICS_EVENTS.md`).

### Feature 15 — Restart (GH-349)
Puts the current game back to its starting arrangement, with the same size and tile labels.

- **The button:** `[ Restart ]` (`[ Restart R ]` on a computer) sits in the toolbar right after `[ New ]`. It is live once something has moved, on a won board and once a speedrun's clock has started (GH-380); dimmed at the start (and, for a loaded save whose start is unknown, until the first shift); hidden on Mordie's solution screen and during the tutorial; disabled while a dialog is open. Words: Restart / Neustart / Заново.
- **R:** works wherever focus is outside dialogs, on a computer only, with the board's layout rule for non-Latin layouts; a held R is one press; Ctrl/Cmd+R is the browser's reload; nothing while dimmed or hidden or in the tutorial. On the solution screen with the board focused R is the replay's Restart.
- **With moves made** it always opens `Save your game first?` (`The restart replaces the current game.`), `[ Cancel ] [ Don't save ] [ Save ]`, focus on Cancel, Escape is Cancel. There is no autosave of its own.
  - **Cancel** changes nothing; focus goes back to the button, or where R was pressed.
  - **Don't save** restarts. Unsaved progress is cleared.
  - **Save** opens the Save dialog prefilled with the current name; the game restarts only once saved. A cancelled Save, a name with spaces or a failed save restarts nothing.
- **A won board** restarts at once, with no question.
- **What goes back:** the board to the start arrangement (a new game's, a share link's, the one Mordie started from in a loaded save, else the board as loaded with its loaded move count) and Moves to that count; a label wave's held move is dropped. The save name and tile labels are kept. The shift sources count from the restart.
- **Mordie** keeps his search and any solution. His line goes back to the game's opening line until his next check (5 shifts), then his found line returns, with no new found event. After a won board his race resumes and `[ Give Up ]` is live again once he has an answer.
- **Focus** after a restart: the board on a computer, `[ New ]` on touch.
- **Analytics:** `screen_restart_save_dialog`, `game_restarted`, `dialog_cancelled` (`restart_save`), `screen_save_dialog.opened_from = restart`, `board_solved.restart_count` (`docs/ANALYTICS_EVENTS.md`).

### Feature 16 — Speedrun mode (GH-380, GH-381)
A timed way to play in the browser, with a bigger board and nothing to distract.

- **Modes:** `Normal`, `Speedrun` and `Hidden` (a speedrun with a hidden start).
- **Hidden start:** a hidden run's board takes no input and its clock waits until the board is revealed, which starts the clock and counts nothing. It has no Restart, by button or R, and the key hints name none; New gives another unrevealed run. While covered it offers only New and Labels, and no Read board; the cover reads `Tap the board or press any button`, on a computer `Click the board or press any key`.
- **The reveal:** a tap or click on the cover, or any key, which then does nothing else, held too. It leaves the board covered: Tab, Escape, F1–F12, a modifier key alone, the volume, media, browser and launch keys, the menu key, PrintScreen and a key the browser can't name, a key with Ctrl, Alt or Meta or in an IME composition, Enter or Space on a focused button or link, any key on a focused dropdown, and 1 and 4 (New and Labels). The selection stays; on a computer focus goes to the board, unless another control has it. The cover is the board's frame in the board's place, with no tile, arrow or cell under it; it is one Tab stop, and its line is its name.
- **The mode picker** is in the page's top left corner, first in tab order: `Normal`, `Speedrun` and `Hidden` (`Обычный`, `Спидран`, `Скрытый` in Russian) as three buttons, the chosen one marked, or as a dropdown (`Hidden ▾`) where the three would not fit beside the language picker: under 30 text units of width, so larger text keeps the dropdown on wider screens (at 200% text, up to 960px). It shows once the tutorial is done or skipped, and not while it runs, a replay included. The choice, the variant included, is remembered between visits. Where it would cover Moves or the board (phones and small windows), a row above the game is kept for it, so the board is a little smaller on short screens; large windows don't change. It is out of reach under a dialog.
- **Focus** after a click switches the mode to `Normal` goes to the board on a computer; after a key press it stays on the picker's button. Cancel and Escape in the explanation return to it. After Start speedrun's size the board has it on a computer.
- **Switching to a speedrun** opens that variant's explanation (`Speedrun mode` or `Hidden speedrun`) with `[ Cancel ] [ Start speedrun ]`, every time, a switch between the variants included. Start speedrun opens the size picker, keeping the normal game first when it comes from `Normal`; a size switches the mode. A Cancel anywhere leaves the player where they were, a running clock still running. A switch between the variants drops an unfinished run without asking.
- **Keeping the game:** the current save or the autosave slot is used where one already holds the game as it is, otherwise the autosave slot is written. An untouched, solved or given-up board is not kept. If the write fails, `Save your game first?` offers `[ Cancel ] [ Don't save ] [ Save ]`; a cancelled or failed save is Cancel.
- **The screen:** `Moves` with the time beside it (`mm:ss`, running from the first input), the board, and the three buttons. The board is drawn larger where Mordie and the dropped buttons free room (tiles up to 120px instead of 84px). On a computer's wide window it is stacked: Moves and the time on the picker's row, the board with its key hints, then the buttons, which on a short window leaves the board smaller than the normal game's.
- **The animation** (off until GH-394: every change is drawn at once, and what follows describes the animation to come back): switching the mode on or off, and a New that picks another size (in either mode), takes about 0.6 s. A board with as many tiles scales; a bigger count brings a new column in from the right, a new row from below and their corner diagonally; a smaller one sends them out the same ways, shrinking to nothing by halfway. Cells that stay blend into their new colour and label. The buttons a speedrun drops fade out or in; New, Restart and Labels travel to their new places. On a computer's wide window they take turns with the board: switching on, the buttons go first, down and then across under it; switching off, they come back last. A launch, a load, a share link and the tutorial jump as before, and so does everything with reduced motion or in a browser without View Transitions. Keys work meanwhile, and one that redraws the page ends the animation at once; taps and clicks may be ignored until it ends.
- **In the mode** Mordie sits out, nothing is saved or autosaved, and the page never asks before leaving.
- **Switching off** asks nothing and drops an unfinished run. The kept game, the same after any switches between the variants, comes back with its moves and its save name, a reload in between included, saying `Back to your game.` With none kept, a fresh game of the same size starts. A kept save that is gone or can't be read says `Couldn't bring your game back.` and starts a fresh game too.
- **A launch in the mode** opens the size picker, with no restore offer, in the remembered variant.
- **A share link** that opens a board switches either variant off first and opens as a normal game; a link that can't be opened leaves the mode on.
- **A result link** (GH-382, `&r=` in the link, Feature 12) opens that variant's explanation instead, with the line `A friend solved this 5x5 board in 01:23 with 48 moves.` above its text (`Ein Freund hat dieses 5x5-Brett in 01:23 mit 48 Zügen gelöst.`, `Друг решил эту доску 5x5 за 01:23, сделав 48 ходов.`), and `[ Cancel ] [ Start speedrun ]` with focus on Start speedrun. Start speedrun begins the link's board in the link's variant with no size picker (a hidden one covered), keeping the normal game first as the mode picker does, and the status line says `Started a shared NxN board.` From a running speedrun the run is dropped, of the same variant too, and the link's board starts. Cancel and Escape change nothing. With the `speedrun` kill switch off the link opens as a plain game, as one with an unreadable result does. At launch the explanation comes before the restore offer or the size picker, which Cancel goes on to; on a first launch the tutorial runs first and the link waits for its end or its Skip.
- **What stays:** `New`, `Restart` and `Labels`, with their keys, and the board's keys; a computer's key hints list `1 new`, `4 labels`, `R restart` and the board keys. Save, Load, Share, Controls, Give Up, Hint, Tutorial and Mordie are gone, and their digits do nothing.
- **The clock** starts on the first input: a shift, a select key, or on a computer a press on a tile. It never pauses, for a dialog, a hidden tab or another app.
- **Cursor steps** count the presses of a select key.
- **New and Restart** ask nothing. New opens the size picker, where Cancel leaves the clock running. Restart gives the same starting board with the clock and counts at zero, and is live once the clock has started, even if only a selection started it.
- **Solving** stops the clock and the board and opens `Solved!` with Time (`mm:ss`), Moves, Shifts and, on a computer, Cursor steps, with `[ New ] [ Share ] [ Close ]`. Share opens the result's Share dialog (Feature 12, GH-382); its Close and Escape return to `Solved!` with focus on Share. Close, Escape and a cancelled size picker leave the solved board, with focus on Restart, or on New in a hidden run.
- **Analytics:** the GH-380 and GH-381 sections of `docs/ANALYTICS_EVENTS.md`.

