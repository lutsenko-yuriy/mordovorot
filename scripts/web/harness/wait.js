// GH-363: what harness.html, modes.js and keys.js wait with instead of fixed sleeps. A step is done when the
// page has nothing left to do, not after a guessed number of milliseconds: `waitFor` polls a condition, and
// `settled` asks the page whether anything of its own is still pending.

const wait = ms => new Promise(r => setTimeout(r, ms));

/** Polls [condition] every [every] ms until it is truthy; resolves to its value, or `false` after [timeout] ms. */
async function waitFor(condition, timeout = 5000, every = 25) {
    const until = Date.now() + timeout;
    for (;;) {
        const value = condition();
        if (value) return value;
        if (Date.now() >= until) return false;
        await wait(every);
    }
}

/** How long a reload may take, the worker's activation included (Update, GH-262). */
const RELOAD_MS = 20000;

/** A timer longer than this is a page's deliberate pause (the tutorial's 3 s, WebTutorial.PAUSE_MS), not
 *  something a step waits for: a case that wants it says `wait:<ms>`. */
const SHORT_TIMER_MS = 1000;

/** Counts what the page of [win] has pending: its short timers and animation frames. The page calls
 *  `window.setTimeout` and `window.requestAnimationFrame` when it needs them, so wrapping those two on the frame's
 *  window sees it all. A reload gives a new window: [pendingOf] wraps it again the first time it is asked. */
function pendingOf(win) {
    if (win.harnessPending) return win.harnessPending;
    const timerIds = new Set(), frameIds = new Set();
    const setTimeout_ = win.setTimeout.bind(win), clearTimeout_ = win.clearTimeout.bind(win);
    const raf = win.requestAnimationFrame.bind(win), cancelRaf = win.cancelAnimationFrame.bind(win);
    win.setTimeout = (fn, ms = 0, ...args) => {
        if (typeof fn !== "function" || ms > SHORT_TIMER_MS) return setTimeout_(fn, ms, ...args);
        const id = setTimeout_(() => { timerIds.delete(id); fn(...args); }, ms);
        timerIds.add(id);
        return id;
    };
    win.clearTimeout = id => { timerIds.delete(id); clearTimeout_(id); };
    win.requestAnimationFrame = fn => {
        const id = raf(time => { frameIds.delete(id); fn(time); });
        frameIds.add(id);
        return id;
    };
    win.cancelAnimationFrame = id => { frameIds.delete(id); cancelRaf(id); };
    // The harness's own frame waits go through the original, so they are not counted as the page's.
    win.harnessPending = { timers: timerIds, frames: frameIds, raf };
    return win.harnessPending;
}

/** Animations and transitions of [doc] that will end: not an infinite one, such as the tutorial's halo. */
function finiteAnimations(doc) {
    return doc.getAnimations().filter(a => a.playState === "running" && a.effect?.getComputedTiming().iterations !== Infinity);
}

/** [n] animation frames of [win]'s page, or a second: a frame requested on a document that then unloads (a reload)
 *  never comes. */
async function frames(win, n) {
    const { raf } = pendingOf(win);
    for (let i = 0; i < n; i++) await Promise.race([new Promise(r => raf(r)), wait(1000)]);
}

/** Resolves `true` once the page of [win] is loaded and has nothing pending: no short timer, no animation frame, no
 *  animation or transition that will end, and two frames drawn after that; `false` when [timeout] ms pass first, which a
 *  report marks as UNSETTLED. */
async function settled(win, timeout = 5000) {
    await frames(win, 2);
    const idle = await waitFor(() => {
        const pending = pendingOf(win);
        return win.document.readyState === "complete" && !pending.timers.size && !pending.frames.size && !finiteAnimations(win.document).length;
    }, timeout);
    await frames(win, 2);
    return idle;
}
