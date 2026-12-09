// harness.html's modes (split out of it, GH-267): what each does once the board is up, and the address a mode opens the page on.
// GH-366: also the `storage=full` seeding, which harness.html keeps out of its own length.

/** The fragment the page opens with. mode=shared-labels is a visit to a share link (GH-267) to a 4x4 board that
 *  carries Pairs, which the default Numbers differ from, so the page asks about them. mode=shared-progress (GH-272)
 *  is one that carries the sender's progress, `n12`: no prompt, Mordie's opening line says it. mode=shared-result and
 *  shared-result-hidden (GH-382) carry a speedrun result, `s83.48` or `h83.48`: the page opens that variant's explanation, naming it. */
const modeFragment = mode => ({
    "shared-labels": "#b=TBEQERBJAA&l=pairs",
    "shared-progress": "#b=TBEQERBJAA&p=n12",
    "shared-result": "#b=TBEQERBJAA&r=s83.48",
    "shared-result-hidden": "#b=TBEQERBJAA&r=h83.48",
})[mode] ?? "";

/** Gets the page to the screen [mode] names: the solution screen, a dialog, or neither. */
async function setUpMode(win, mode, step, board) {
    // GH-380: a speedrun on a board of the case's size; speedrun-solved solves it too, so its stats are open (3x3 only).
    // GH-381: mode=hidden starts a Hidden one, its board covered.
    if (mode.startsWith("speedrun") || mode.startsWith("hidden")) {
        await startSpeedrun(win, board, mode.startsWith("hidden") ? "hidden" : "speedrun");
        if (mode === "hidden-solved") {
            // The board is under its cover until it is pressed.
            win.document.querySelector(".cover")?.dispatchEvent(new win.PointerEvent("pointerdown", { bubbles: true, cancelable: true }));
            await settled(win);
        }
        if (mode.endsWith("-solved")) await solve3x3(win);
    }
    if (mode === "tutorial") {
        // GH-288: plays the shifts the steps before [step] ask: row 1 left, column 2 up, row 3 right twice, column 4 down.
        const asked = ["arrow-left-0", "arrow-up-1", "arrow-right-2", "arrow-right-2", "arrow-down-3"];
        const shifts = [0, 1, 2, 4, 5];
        for (const key of asked.slice(0, shifts[step - 1])) {
            win.document.querySelector(`[data-focus="${key}"]`)?.click();
            await settled(win);
        }
    }
    if (mode === "solution") {
        await untilGiveUp(win);
        clickText(win.document, "Give Up");
        await waitFor(() => hasButton(win.document, "Yes"), 2000);
        clickText(win.document, "Yes");
        await waitFor(() => win.document.querySelector(".app.solution"), 5000);
        await settled(win);
    }
    const line = win.document.querySelector(".mordie .line");
    if (line && mode !== "offline") line.innerHTML = `<span class="name">Mordie:</span> ${LONG}`;
    if (mode === "dialog") {
        // By its focus key, not its English text (GH-313): in lang=de and lang=ru the button isn't called Labels, so the dialog never opened.
        win.document.querySelector('[data-focus="labels"]')?.click();
        await waitFor(() => win.document.querySelector(".dialog"), 2000);
        await settled(win);
    }
    if (mode === "alphabet-hint") {
        // GH-332: the Hint button's dialog; pair it with `labels=` for a letter scheme, as under Numbers the button is dimmed and nothing opens.
        win.document.querySelector('[data-focus="alphabet-hint"]')?.click();
        // A dimmed Hint opens nothing, so this waits for the page to be idle, not for a dialog.
        await settled(win);
    }
    if (["delete-save", "deleted-save", "save-over"].includes(mode)) await showSaveName(win, mode);
    if (mode === "share") {
        // One move first (GH-272): at 0 moves the progress toggle is dimmed.
        win.document.querySelector(".arrow")?.click();
        await settled(win);
        clickText(win.document, "Share");
        await waitFor(() => win.document.querySelector(".dialog"), 2000);
        await settled(win);
    }
}

/** GH-412: from the restore dialog (`saves=` and `restore=1`) to a screen that shows the first save's name: `delete-save` opens its delete confirmation,
 *  `deleted-save` confirms it (with two or more saves, the list again with its message; with one, the status line behind the size picker), `save-over` loads it and opens Save, warning before it overwrites. */
async function showSaveName(win, mode) {
    const press = async key => {
        (await waitFor(() => win.document.querySelector(`[data-focus="${key}"]`), 2000))?.click();
        await settled(win);
    };
    if (mode === "save-over") {
        await press("save-0");
        await press("save");
    } else {
        await press("delete-save-0");
        if (mode === "deleted-save") await press("dialog-ok");
    }
}

/** GH-380: picks [mode] (`speedrun` or `hidden`, GH-381) in the mode picker, starts the speedrun and picks a [board]x[board] one. */
async function startSpeedrun(win, board, mode) {
    const press = async key => {
        (await waitFor(() => win.document.querySelector(`[data-focus="${key}"]`), 2000))?.click();
        await settled(win);
    };
    await press(`mode-${mode}`);
    await press("dialog-ok");
    await press(`size-${board}`);
}

/** GH-380: shifts a 3x3 board of numbers to solved by the shortest way, found breadth first. */
async function solve3x3(win) {
    const cells = Array(9);
    for (const tile of win.document.querySelectorAll(".tiles .tile")) {
        // Where it sits and, from where it belongs, which tile it is, whatever its label says.
        const at = name => Number(tile.style.getPropertyValue(name));
        const x = at("--x"), y = at("--y");
        if (x >= 0 && x < 3 && y >= 0 && y < 3) cells[y * 3 + x] = at("--row") * 3 + at("--col") + 1;
    }
    // Where each cell's tile comes from, by the arrow's focus key.
    const moves = [];
    for (let line = 0; line < 3; line++) {
        for (const [dir, step] of [["left", 1], ["right", 2], ["up", 1], ["down", 2]]) {
            const from = [...Array(9).keys()], column = dir === "up" || dir === "down";
            for (let i = 0; i < 3; i++) from[column ? i * 3 + line : line * 3 + i] = column ? ((i + step) % 3) * 3 + line : line * 3 + (i + step) % 3;
            moves.push([`arrow-${dir}-${line}`, from]);
        }
    }
    const start = cells.join(""), came = new Map([[start, null]]), queue = [start];
    for (let head = 0; head < queue.length && !came.has("123456789"); head++) {
        for (const [key, from] of moves) {
            const next = from.map(i => queue[head][i]).join("");
            if (!came.has(next)) came.set(next, [queue[head], key]), queue.push(next);
        }
    }
    const path = [];
    for (let at = "123456789"; came.get(at); at = came.get(at)[0]) path.unshift(came.get(at)[1]);
    for (const key of path) {
        win.document.querySelector(`[data-focus="${key}"]`)?.click();
        await settled(win);
    }
}

/** GH-360: the browser's install offer, as Chrome sends it once the game is installable: a `beforeinstallprompt` whose
 *  `prompt()` is stubbed (it counts in `installPrompts`) and whose `userChoice` is dismissed. The page's footer then shows `Install the game`. */
function offerInstall(win) {
    const offer = new win.Event("beforeinstallprompt", { cancelable: true });
    win.installPrompts = 0;
    offer.prompt = () => { win.installPrompts++; return Promise.resolve(); };
    offer.userChoice = Promise.resolve({ outcome: "dismissed" });
    win.dispatchEvent(offer);
}

/** GH-363: shifts until Mordie lights Give Up, within [budget] ms. He reveals his solution at a check every 5 shifts, once his
 *  search (a worker) has found it, so a step is a shift and the page idle, not a guessed pause; the 50 ms only spaces the checks
 *  for the worker. Resolves whether Give Up is lit. */
async function untilGiveUp(win, budget = 30000) {
    const doc = win.document, until = Date.now() + budget;
    const lit = () => doc.querySelector(".give-up button")?.disabled === false;
    for (let i = 0; !lit() && Date.now() < until; i++) {
        const arrows = [...doc.querySelectorAll(".arrow")];
        arrows[i % 2 ? 0 : arrows.length - 1]?.click();
        await settled(win, 2000);
        await wait(50);
    }
    return lit();
}

// GH-366: filler entries of the size the quota still takes, halving until a 1-character one no longer fits. Their keys
// are not the game's (`mordovorot.`), so it never reads them.
function fillStorage() {
    for (let size = 1 << 20, n = 0; size > 0;) {
        try {
            localStorage.setItem(`harness.filler.${n}`, "x".repeat(size));
            n++;
        } catch (e) {
            size >>= 1;
        }
    }
}
