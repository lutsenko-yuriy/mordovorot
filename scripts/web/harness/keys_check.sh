#!/bin/bash
# GH-174: plays GH-163's dialog flows and GH-164's kept focus from the keyboard in headless Chrome
# (report=keys) and diffs the report against tests/keys_expected.txt, so a change to the page's
# keys, focus, inert or announcements (GH-166) shows up.
#
# Usage: keys_check.sh
#   Builds the bundle first, so it's never stale. Exit 0: as expected; 1: differences, shown as a
#   diff; 2: a failed build or a TIMEOUT. Run by the agent, not CI: it needs Chrome.

set -u

here="$(cd "$(dirname "$0")" && pwd)"
project="$(cd "$here/../../.." && pwd)"
expected="$here/tests/keys_expected.txt"
queries=(
  "report=keys&keys=click:Labels,S-Tab,Tab,Tab,Escape"
  "report=keys&keys=focus:new,Enter,Escape"
  "report=keys&keys=click:Save,Escape"
  # GH-164: focus kept across the redraw, or passed on.
  "report=keys&keys=focus:load,Enter,Escape,Tab"
  "report=keys&keys=focus:arrow-up-0,Enter,Enter,R-Enter,Tab"
  # grid=1 (GH-167): no table and no Read board on the solution screen.
  "report=keys&grid=1&mode=solution&keys=focus:replay-next,Enter,focus:replay-prev,Enter"
  "report=keys&mode=solution&keys=focus:replay-next,Enter,Enter,focus:replay-restart,Enter"
  # GH-166: what the live region says for a new game and a shift.
  "report=keys&keys=click:New,click:5x5,click:▶"
  # GH-167: the board as a table and Read board, pressed, after a shift and under a dialog.
  "report=keys&grid=1&keys=focus:read-board,Enter,click:▶,Enter,click:Labels"
  # Letters, said in the phonetic alphabet by the cells and Read board.
  "report=keys&grid=1&keys=click:Labels,focus:label-group-latin,Enter,Enter,click:OK,focus:read-board,Enter"
  # GH-313: Cyrillic letters, said by the Russian spelling words.
  "report=keys&grid=1&keys=click:Labels,focus:label-group-cyrillic,Enter,Enter,click:OK,focus:read-board,Enter"
  # GH-322: Greek letters, said by their names; the group is the fifth header.
  "report=keys&grid=1&keys=click:Labels,focus:label-group-greek,Enter,Enter,click:OK,focus:read-board,Enter"
  # GH-171: Controls with 6 and with Tab+Enter; its groups' Tab stops and arrows; Escape; OK.
  "report=keys&keys=6,ArrowRight,Tab,ArrowDown,ArrowDown,Tab,Tab,Tab,Escape"
  "report=keys&keys=focus:controls,Enter,ArrowLeft,Enter"
  "report=keys&keys=focus:labels,6,Escape,1,Escape"
  # GH-323: Tile labels' groups: Tab visits the headers and the open group's one radio; an arrow moves the mark inside the open group; a header opens its group with focus on its first scheme.
  "report=keys&keys=click:Labels,Tab,Tab,Tab,Tab,Tab,Tab,Escape"
  "report=keys&keys=click:Labels,ArrowDown,ArrowDown,ArrowUp,focus:label-group-latin,Enter,ArrowDown,Escape"
  # GH-323: a group of 0-based schemes: its header opens it, and its rows are named like the 1-based ones'.
  "report=keys&keys=click:Labels,focus:label-group-numbers_from_0,Enter,ArrowDown,Escape"
  # GH-262: the New version available notice; a shift first (Update with no moves reloads at once). GH-338: Update after a move autosaves and reloads the page, with no dialog, once the worker is active (the page is not idle for that, so wait:reload), so this records the startup restore offering the autosave, not the Update dialog (the case after it, with storage=full, reaches that).
  "report=keys&update=ready&keys=click:▶,focus:update,Enter,wait:reload,Escape,Tab"
  # GH-366: storage=full makes the autosave fail, so Update keeps its question: it opens on Cancel; Escape and Cancel return to Update; OK reloads (the page then starts with no saves).
  "report=keys&update=ready&storage=full&keys=click:▶,focus:update,Enter,Escape,Enter,Tab,Tab,Enter,Enter,Tab,Enter,wait:reload"
  # GH-243: Share opens on Copy link; Tab stays inside it; Escape puts focus back on Share.
  "report=keys&keys=click:Share,Tab,Tab,Tab,Tab,Escape"
  # GH-267: the labels toggle is a check box; Space and Enter flip it, and focus stays on it.
  "report=keys&keys=click:Share,focus:share-labels,Space,Enter,Escape"
  # GH-272: the progress toggle is dimmed and skipped by Tab at 0 moves; after a move it is a Tab stop, and Space and Enter flip it.
  "report=keys&keys=click:Share,Tab,Tab,Tab,Escape"
  "report=keys&keys=click:▶,click:Share,Tab,Tab,Tab,Tab,Escape"
  "report=keys&keys=click:▶,click:Share,focus:share-progress,Space,Enter,Escape"
  # GH-267: a link whose labels differ asks first, focus on Yes; Tab cycles inside; Escape is No; Enter on Yes accepts.
  "report=keys&mode=shared-labels&keys=Tab,Tab,Escape"
  "report=keys&mode=shared-labels&keys=Enter"
  # GH-272: a link that carries progress raises no prompt: the board starts at once, focus stays where it was.
  "report=keys&mode=shared-progress&keys=Tab,Escape"
  # OK in Controls: focus goes to the board, where the digits then work (GH-287: on a computer, whatever opened it).
  "report=keys&keys=6,ArrowRight,click:OK,1,Escape"
  # Each button shows and names its digit, and every digit works (GH-287).
  # GH-332: 8 is the Hint, so the run uses a letter scheme (under Numbers it is dimmed and 8 does nothing); 9 is the tutorial replay.
  "report=keys&labels=letters&keys=focus:new,1,Escape,2,3,Escape,focus:load,3,Escape,focus:save,4,Escape,5,Escape,6,Escape,7,Escape,8,Escape,9"
  # GH-332: a click on Hint opens the alphabet with focus on OK, and Escape or OK returns focus to Hint; 8 from the board returns to the board, where a shift key still works; a dimmed Hint is skipped by Tab and 8 does nothing.
  "report=keys&labels=letters&keys=click:Hint,Escape,focus:alphabet-hint,Enter,Enter"
  "report=keys&labels=letters&keys=focus:board,8,Escape,h"
  "report=keys&keys=click:Hint,8,Tab,Tab"
  "report=keys&layout=left&keys=6,Tab,Escape"
  # A held 2 opens Save once and isn't typed into its name field.
  "report=keys&keys=2,R-2,3"
  # The board: a grid, the selected cell its active descendant. Selects wrap; shifts stay put; a held key repeats.
  "report=keys&grid=1&keys=d,s,w,w,R-a,h,ArrowLeft,l,ArrowUp,j"
  "report=keys&grid=1&layout=left&keys=l,ArrowDown,a,W"
  # Board keys only with focus on the board, which is one Tab stop, the arrows out of the order.
  "report=keys&keys=Tab,S-Tab,Tab,w,focus:new,h,Tab"
  # A dialog from the board returns there; a digit on a footer link returns there.
  "report=keys&keys=2,Escape,6,ArrowLeft,click:OK"
  "report=keys&keys=focus:footer-0,2,Escape"
  # GH-277: a new game from the New button gives the board focus, so its keys work; Escape still returns to New.
  "report=keys&grid=1&keys=focus:board,s,click:New,click:5x5,s,ArrowUp,d,ArrowLeft"
  "report=keys&keys=focus:new,Enter,Escape"
  # 0 reads the board wherever focus is, once per press; not under a dialog.
  "report=keys&grid=1&keys=0,R-0,focus:new,0,2,0,Escape"
  # GH-288: the tutorial's panel. from the last arrow, Tab goes Controls, Labels, Skip, then the footer; 4 and 6 open their dialogs and Escape comes back to the panel's button; 1, 2, 3, 5, 7, 8 and 9 do nothing.
  "report=keys&mode=tutorial&keys=focus:arrow-down-3,Tab,Tab,Tab,Tab"
  "report=keys&mode=tutorial&keys=4,Escape,6,Escape,1,2,3,5,7,8,9"
  "report=keys&mode=tutorial&keys=focus:tutorial-skip,Enter,Escape"
  # Step 5: the solved board's focus falls to Labels, not Skip, so a held Enter can't skip.
  "report=keys&mode=tutorial&step=5&keys=focus:tutorial-labels,Enter,Escape"
  # GH-289: step 6's redraw (3 s after step 5) under an open Labels dialog keeps focus on OK or Cancel, never the page body; Escape then closes it.
  "report=keys&mode=tutorial&step=5&keys=4,focus:dialog-ok,wait:3500,Escape"
  "report=keys&mode=tutorial&step=5&keys=4,focus:dialog-cancel,wait:3500,Escape"
  # GH-289: 9 replays the tutorial at once with no moves, focus on the board. GH-338: after a move it autosaves first and starts at once; the question it used to ask (`Save your game first?`, opening on Cancel) appears only when the autosave fails (the storage=full cases below reach it). Tab goes on from the board.
  "report=keys&keys=9"
  "report=keys&keys=click:▶,9,Tab,Tab,Tab,Escape"
  "report=keys&keys=click:▶,focus:tutorial-replay,Enter,Tab,Tab,Enter,Escape"
  # GH-366: with the autosave failing (storage=full) the replay asks `Save your game first?` again, opening on Cancel; Tab visits Don't save, Save and Cancel; Escape returns to the board (9) or to the Tutorial button (the click).
  "report=keys&storage=full&keys=click:▶,9,Tab,Tab,Tab,Escape"
  "report=keys&storage=full&keys=click:▶,focus:tutorial-replay,Enter,Escape"
  # GH-200: on a non-Latin layout a letter key acts by its position; a Latin one by what it types.
  "report=keys&grid=1&keys=в@KeyD,р@KeyH,ц@KeyW,z@KeyW"
  # The solution screen: the board takes focus and the keys, in place; off the board the keys are nothing.
  "report=keys&grid=1&mode=solution&keys=l,Space,R-Space,Enter,h,r,ArrowDown,w,Tab,l,S-Tab,0"
  "report=keys&layout=left&mode=solution&keys=ArrowRight,d,a,R"
  # GH-275: the language picker is after the game's controls and before the footer; Enter and Space on a toggle switch the language, focus stays on it; under a dialog in German it is inert.
  "report=keys&keys=focus:footer-0,S-Tab"
  "report=keys&keys=focus:language-de,Enter,Space,Tab"
  "report=keys&keys=focus:language-ru,Enter,focus:language-en,Enter"
  # A click on a toggle gives the board focus, so its keys work; a key press leaves focus on the toggle.
  "report=keys&grid=1&keys=click:DE,s,focus:language-ru,Enter,s"
  "report=keys&lang=de&keys=focus:labels,Enter,Escape"
  # GH-275: on a phone the dropdown is the one Tab stop (the toggles are hidden).
  "report=keys&sizes=390x844&keys=focus:language-select,S-Tab,Tab"
  # GH-360: the Install entry is a Tab stop after the credit links (the footer's last control); Enter opens the browser's prompt, which is then spent, so focus falls to the board, not the page body.
  "report=keys&install=prompt&keys=focus:footer-1,Tab,Enter"
  # GH-360: an appinstalled event with focus on the entry (the install made from the browser's menu) leaves focus on the board, not the body; a click on the entry gives the board focus too.
  "report=keys&install=prompt&keys=focus:install,fire:appinstalled"
  "report=keys&install=prompt&grid=1&keys=click:Install the game,s"
  # GH-360: the footer under a dialog is inert, the entry included; Escape returns to the control that opened it.
  "report=keys&install=prompt&keys=click:Labels,Tab,Escape"
  # GH-360: Enter on the entry fires the prompt; focus is on the board after, and Tab goes on from there.
  "report=keys&install=prompt&keys=focus:install,Enter,Tab"
  # GH-380, GH-381: the mode picker stands before the game. Speedrun's explanation opens on Start speedrun, and Escape returns to its toggle.
  "report=keys&keys=click:Speedrun,Escape"
  # GH-380: from the keyboard, Start speedrun and a size leave focus on the board, where a select key works.
  "report=keys&keys=focus:mode-speedrun,Enter,Enter,focus:size-3,Enter,d,S-Tab"
  # GH-380: a mouse click that switches the mode off gives the board focus, so its keys work; Space on a toggle keeps focus there, to be pressed again.
  "report=keys&boards=3&mode=speedrun&keys=mouse:Normal,d"
  "report=keys&boards=3&mode=speedrun&keys=focus:mode-normal,Space,focus:mode-speedrun,Space,Escape"
  # GH-381: on a phone the dropdown is the picker (the toggles are hidden): named Mode.
  "report=keys&sizes=390x844&keys=focus:mode-select"
  # GH-381: Hidden: Space on its toggle opens its explanation, and Escape returns to the toggle; Start and a size leave the board covered, focus on the cover.
  "report=keys&keys=focus:mode-hidden,Space,Escape"
  "report=keys&keys=focus:mode-hidden,Enter,Enter,focus:size-3,Enter"
  "report=keys&keys=mouse:Hidden,click:Start speedrun,click:3x3"
  # GH-381: on the cover Tab goes to New, then Labels; the digits that open a dialog, and Enter on New, leave it covered.
  "report=keys&boards=3&mode=hidden&keys=Tab,Tab"
  "report=keys&boards=3&mode=hidden&keys=focus:new,Enter,Escape,4,Escape"
  # GH-381: a key uncovers the board without moving the selection; the next one moves it; the system's keys leave it covered.
  "report=keys&boards=3&grid=1&mode=hidden&keys=d,d"
  "report=keys&boards=3&grid=1&mode=hidden&keys=Enter,Space"
  "report=keys&boards=3&mode=hidden&keys=MediaPlayPause,F5,Tab"
  # GH-381: Space on Normal leaves a hidden run with no question, and the board comes back.
  "report=keys&boards=3&mode=hidden&keys=focus:mode-normal,Space"
  # GH-381: a hidden run's stats open on New too; Close leaves focus on New, as the run has no Restart.
  "report=keys&boards=3&mode=hidden-solved&keys=Tab,Escape"
  "report=keys&boards=3&mode=hidden-solved&keys=click:Close,Tab"
  # GH-380: in the mode 1 and 4 and R work, the other digits do nothing, and Tab passes only New, Labels and what stands after them.
  "report=keys&boards=3&mode=speedrun&keys=2,3,5,6,7,8,9,1,Escape,4,Escape,r,focus:new,Tab,Tab"
  # GH-380: the stats open on New; Tab stays inside; Escape and Close leave focus on Restart, which R presses too; New opens the size picker.
  "report=keys&boards=3&mode=speedrun-solved&keys=Tab,Tab,Escape"
  "report=keys&boards=3&mode=speedrun-solved&keys=click:Close,r"
  "report=keys&boards=3&mode=speedrun-solved&keys=focus:dialog-ok,Enter,Escape"
  # GH-382: Share on the stats opens the result dialog (no toggles); Escape and Close return to the stats with focus on Share; Tab passes New, Share, Close.
  "report=keys&boards=3&mode=speedrun-solved&keys=Tab,Enter,Escape"
  "report=keys&boards=3&mode=speedrun-solved&keys=focus:stats-share,Enter,click:Close,Tab,Tab,Tab"
  # GH-382: a result link opens the explanation with focus on Start speedrun; Enter starts the race on the board, Escape cancels to the size picker.
  "report=keys&mode=shared-result&keys=Enter,d"
  "report=keys&mode=shared-result&keys=Escape,Escape"
  "report=keys&mode=shared-result-hidden&keys=Enter,Enter"
  "report=keys&mode=shared-result&keys=Tab,Tab,Enter"
  # GH-380: a New of another size glides, and the board still has focus after it, for a select key, in the game and in a speedrun.
  "report=keys&keys=focus:new,Enter,focus:size-5,Enter,d,S-Tab"
  "report=keys&boards=3&mode=speedrun&keys=focus:new,Enter,focus:size-4,Enter,d"
  # GH-251: the restore dialog's rows are each a save then its trash, a corrupt one too; the confirmation opens on Cancel, Tab stays inside, and Escape returns to that row's trash with the list unchanged.
  "report=keys&saves=alpha,beta&corrupt=broken&restore=1&keys=Tab,Tab,Tab,Tab,Tab,focus:delete-save-0,Enter,Tab,Escape"
  # GH-251: deleting says which save went, and focus moves to the trash of the row that took its place, or of the row above for the last one (Space presses both too).
  "report=keys&saves=alpha,beta,gamma&restore=1&keys=focus:delete-save-1,Enter,S-Tab,Enter"
  "report=keys&saves=alpha,beta&restore=1&keys=focus:delete-save-1,Space,S-Tab,Space"
  # GH-251: deleting the last save opens the size picker at startup, and from Load closes the dialog with focus on a control.
  "report=keys&saves=alpha&restore=1&keys=focus:delete-save-0,Enter,S-Tab,Enter"
  "report=keys&saves=alpha&keys=focus:load,Enter,focus:delete-save-0,Enter,S-Tab,Enter,Tab"
  # GH-251: an entry no save decodes is deleted the same way.
  "report=keys&saves=alpha&corrupt=broken&keys=focus:load,Enter,focus:delete-save-1,Enter,S-Tab,Enter"
)

log="$(cd "$project" && ./gradlew -q :web:jsBrowserDistribution 2>&1)" || {
  echo "$log" >&2
  exit 2
}
# GH-363: the random board also shows in `Now <phonetic word>` on a non-grid line (-> `Now W`) and in a Read board
# announcement on a non-grid line (-> `said "BOARD"`); German and Russian `in place` are stripped on grid lines like English.
# mode=solution plays a random board, so its solution's length and steps vary: those lines keep
# only the shape of what's said, e.g. `Step N of N: LINE N DIR N`. So do the play board's tiles
# on grid lines (GH-167): the numbers and phonetic letters said and counted, and which of the first
# row's cells are in place.
actual="$("$here/measure.sh" "${queries[@]}" | perl -pe '
  s/Solved in \K\d+ moves?/N moves/ if /^\S+ (?:speedrun|hidden)/;
  s/said "[^"]*\bNow \K\d+/N/;
  s/(said "[^"]*\bNow )[a-z-]+(?=")/${1}W/;
  s/said "\KRow 1: [^"]*(?=")/BOARD/ unless /\| grid (?:table|grid) /;
  s{(?:said|name) "\K[^"]*}{$& =~ s/\d+/N/gr =~ s/\b(?:Row|Column) N (?:left|right|up|down)\b/LINE N DIR/gr}ge if /^\S+ solution /;
  if (/\| grid (?:table|grid) /) { s{(?:said|row1) "\K[^"]*}{$& =~ s/\d+/N/gr =~ s/\b(?:alpha|bravo|charlie|delta|echo|foxtrot|golf|hotel|india|juliet|kilo|lima|mike|november|oscar|papa|quebec|romeo|sierra|tango|uniform|victor|whiskey|x-ray|yankee|zulu|beta|gamma|epsilon|zeta|eta|theta|iota|kappa|lambda|mu|nu|xi|omicron|pi|rho|sigma|tau|upsilon|phi|chi|psi|omega|Greek question mark)\b/W/gr =~ s/(?:Анна|Борис|Василий|Григорий|Дмитрий|Елена|Женя|Зинаида|Иван|Константин|Леонид|Мария|Николай|Ольга|Павел|Роман|Семён|Тамара|Ульяна|Фёдор|Харитон|Цапля|Человек|Шура|Щука|Эхо|Юрий|Яков)/W/gr =~ s/, (?:in place|an ihrem Platz|на месте)//gr =~ s/\b(tile|move)s?\b/$1s/gr}ge; s/in-place \K\d+/N/ }')"
if grep -q '^TIMEOUT' <<<"$actual"; then
  echo "$actual" >&2
  exit 2
fi
diff -u "$expected" - <<<"$actual" || exit 1
echo "OK: $(wc -l <"$expected" | tr -d ' ') lines as expected"
