// GH-174: report=keys for harness.html. Plays steps (keys and clicks) against the game in an iframe and
// reports, after each, what focus, screen readers and the page's inert see, and what the live region
// says (GH-166). Query options: README.md.

/** One line per step, the first for the screen as `mode` left it. */
async function runKeys(win, steps, label) {
    const lines = [`${label} | start - -> ${snapshot(win)}`];
    // The document the previous step started on: wait:reload waits for another one.
    let before = win.document;
    for (const step of steps) {
        let reloaded = true;
        const startedOn = win.document;
        // Emptied, so the step's line shows only what that step says.
        const region = win.document.getElementById("announcer");
        if (region) region.textContent = "";
        const how = play(win, step);
        // GH-289: wait:<ms> lets a page timer longer than settled waits for (the tutorial's 3 s pause, WebTutorial.PAUSE_MS) fire with the screen as the steps left it.
        // GH-363: wait:reload waits for the page to reload, which Update does once the worker is active: nothing settled can see.
        if (step === "wait:reload") reloaded = await waitFor(() => win.document !== before && pendingOf(win) && win.document.readyState === "complete", RELOAD_MS);
        else if (step.startsWith("wait:")) await wait(Number(step.slice(5)));
        before = startedOn;
        // GH-363: the page has nothing pending (wait.js); a page that never goes idle shows in the diff instead of passing silently.
        const idle = await settled(win);
        lines.push(`${label} | ${step} ${how} -> ${snapshot(win)}${reloaded ? "" : " | NO RELOAD"}${idle ? "" : " | UNSETTLED"}`);
    }
    return lines;
}

/** Plays [step]; `page` when the page took the key (preventDefault), `native` when the harness did
 *  what the browser would have, since a synthetic key gets no default action, else `-`. */
function play(win, step) {
    const doc = win.document;
    if (step.startsWith("click:")) {
        clickText(doc, step.slice(6)); // harness.html's
        return "-";
    }
    if (step.startsWith("wait:")) return "-"; // runKeys waits
    // GH-380: a click with a mouse's `detail`, which the Speedrun switch tells from a key's.
    if (step.startsWith("mouse:")) {
        const b = [...doc.querySelectorAll("button")].find(b => heardText(b) === step.slice(6));
        b?.dispatchEvent(new win.MouseEvent("click", { bubbles: true, detail: 1 }));
        return "-";
    }
    // GH-360: fire:appinstalled is the browser saying the game was installed, whoever did it.
    if (step === "fire:appinstalled") {
        win.dispatchEvent(new win.Event("appinstalled"));
        return "-";
    }
    if (step.startsWith("focus:")) {
        doc.querySelector(`[data-focus="${step.slice(6)}"]`)?.focus();
        return "-";
    }
    const shift = step.startsWith("S-");
    // GH-164: R- is a held key's auto-repeat.
    const repeat = step.startsWith("R-");
    const name = shift || repeat ? step.slice(2) : step;
    // GH-200: ц@KeyW is a key that types ц at W's position.
    const [typed, code = ""] = name.split("@");
    const key = { Space: " " }[typed] || typed;
    const target = doc.activeElement || doc.body;
    const event = new win.KeyboardEvent("keydown", { key, code, shiftKey: shift, repeat, bubbles: true, cancelable: true });
    if (!target.dispatchEvent(event)) return "page";
    if (key === "Tab") {
        tab(doc, target, shift);
        return "native";
    }
    if ((key === "Enter" || key === " ") && target.tagName === "BUTTON") {
        target.click();
        return "native";
    }
    return "-";
}

/** Moves focus as Tab would. The page sets no positive tabindex, so the order is the DOM's; past
 *  either end focus leaves the page, as it goes to the browser's own controls. `visibilityProperty`
 *  skips the solution screen's and keyboard mode's arrows, hidden with `visibility` but still laid out. */
function tab(doc, from, back) {
    const order = [...doc.querySelectorAll("button, input, [href], [tabindex]")].filter(el =>
        !el.disabled && el.getAttribute("tabindex") !== "-1" && !el.closest("[inert]")
        && el.checkVisibility({ visibilityProperty: true }));
    const next = order[order.indexOf(from) + (back ? -1 : 1)] || (order.includes(from) ? null : order[back ? order.length - 1 : 0]);
    if (next) next.focus();
    else doc.activeElement?.blur();
}

function snapshot(win) {
    const doc = win.document;
    const el = doc.activeElement === doc.body ? null : doc.activeElement;
    const dialog = doc.querySelector('[role="dialog"]');
    const title = dialog && doc.getElementById(dialog.getAttribute("aria-labelledby"));
    const said = flat(doc.getElementById("announcer")?.textContent);
    const inert = [...doc.querySelectorAll("[inert]")].map(e => e.tagName + [...e.classList].map(c => `.${c}`).join(""));
    return `focus ${el ? describe(doc, el) : "-"} | dialog ${title ? `"${flat(title.textContent)}"` : "-"} `
        + `| ring ${el ? win.getComputedStyle(el).outlineStyle : "-"} `
        + `| keyboard ${doc.querySelector(".app.keyboard") ? "yes" : "no"} | inert ${inert.join(" ") || "-"} `
        + `| said ${said ? `"${said}"` : "-"}` + (new URLSearchParams(location.search).get("grid") ? ` | ${grid(doc)}` : "");
}

/** GH-167: the board as a screen reader's table - its name, rows and cells, how many copies of a
 *  wrapping tile it would read, how many cells say `in place`, and the first row's cells - and
 *  the Read board button: `enabled`, `disabled` or `-`. GH-171: as a grid, its active descendant
 *  too, which must be the selected cell, by row and column. */
function grid(doc) {
    const button = doc.querySelector('[data-focus="read-board"]');
    const read = `read-board ${button ? (button.disabled ? "disabled" : "enabled") : "-"}`;
    const table = doc.querySelector('[role="table"], [role="grid"]');
    if (!table) return `grid -${keptBoard(doc)} | ${read}`;
    const cell = '[role="cell"], [role="gridcell"]';
    const rows = table.querySelectorAll('[role="row"]');
    const cells = table.querySelectorAll(cell);
    const unread = [...table.querySelectorAll(".tile")].filter(t => !t.matches(`${cell}, [aria-hidden="true"]`));
    // What a reader hears from a cell: its text, less what is aria-hidden.
    const heard = c => flat([...c.childNodes].filter(n => !n.getAttribute?.("aria-hidden")).map(n => n.textContent).join(""));
    const home = [...cells].filter(c => heard(c).endsWith("in place")).length;
    const first = [...(rows[0]?.querySelectorAll(cell) || [])].map(heard).join(" / ");
    return `grid ${table.getAttribute("role")} "${table.getAttribute("aria-label")}" rows ${rows.length} cells ${cells.length} `
        + `unread-copies ${unread.length} in-place ${home} row1 "${first}"${active(doc, table, rows)}${keptBoard(doc)} | ${read}`;
}

/** The grid's active descendant by row and column, and the outlined row and column to compare. */
function active(doc, table, rows) {
    const id = table.getAttribute("aria-activedescendant");
    if (!id) return "";
    const cell = doc.getElementById(id);
    const row = [...rows].indexOf(cell?.parentElement);
    const col = cell ? [...cell.parentElement.children].indexOf(cell) : -1;
    const shown = doc.querySelector(".selection")?.getAttribute("style") || "";
    const outlined = /row: (\d+); --selected-col: (\d+)/.exec(shown)?.slice(1).join(",") || "-";
    return ` active ${row},${col} outlined ${outlined}`;
}

/** On keyboard mode's board, whether the frame kept its element and the active cell's: a selection
 *  move, a shift and a replay step must, for VoiceOver (GH-171). */
function keptBoard(doc) {
    const board = doc.querySelector(".tiles[tabindex]");
    if (!board) return "";
    const win = doc.defaultView;
    const cell = doc.getElementById(board.getAttribute("aria-activedescendant")) || board.querySelector(".tile");
    const kept = win.lastBoard === board && win.lastCells?.includes(cell) ? "kept" : "new";
    win.lastBoard = board;
    win.lastCells = [...board.querySelectorAll(".tile")];
    return ` ${kept}`;
}

/** Its data-focus key (or tag and text), role, accessible name and checked state. */
function describe(doc, el) {
    const role = el.getAttribute("role") || { BUTTON: "button", INPUT: "textbox", A: "link" }[el.tagName] || "-";
    const labelledBy = el.getAttribute("aria-labelledby");
    const name = el.getAttribute("aria-label") || (labelledBy && doc.getElementById(labelledBy)?.textContent) || heardText(el);
    const key = el.getAttribute("data-focus") || `${el.tagName} "${flat(el.textContent).slice(0, 20)}"`;
    const digit = el.getAttribute("aria-keyshortcuts");
    return `${key} role ${role} name "${flat(name)}"${el.getAttribute("aria-checked") === "true" ? " checked" : ""}${digit ? ` shortcut ${digit}` : ""}`;
}

const flat = text => (text || "").replace(/\s+/g, " ").trim();
