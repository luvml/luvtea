const q = s => document.querySelector(s), qa = s => [...document.querySelectorAll(s)];
const sleep = ms => new Promise(r => setTimeout(r, ms));
const txt = s => { const e = q(s); if (!e) throw new Error("no element " + s); return e.textContent.trim(); };
async function click(s) { const e = q(s); if (!e) throw new Error("no element " + s); e.click(); await sleep(40); }
async function type(s, v) { const e = q(s); if (!e) throw new Error("no element " + s); e.value = v; e.dispatchEvent(new Event("input", { bubbles: true })); e.dispatchEvent(new Event("change", { bubbles: true })); await sleep(40); }
async function pick(s, v) { const e = q(s); if (!e) throw new Error("no element " + s); e.value = v; e.dispatchEvent(new Event("input", { bubbles: true })); e.dispatchEvent(new Event("change", { bubbles: true })); await sleep(40); }
async function key(s, k) { const e = q(s); if (!e) throw new Error("no element " + s); for (const t of ["keydown", "keyup"]) e.dispatchEvent(new KeyboardEvent(t, { key: k, bubbles: true })); await sleep(40); }
async function fire(s, t, o) { const e = q(s); if (!e) throw new Error("no element " + s); e.dispatchEvent(new MouseEvent(t, Object.assign({ bubbles: t !== "mouseenter" && t !== "mouseleave" }, o))); await sleep(40); }
function px(s, x, y) { return [...q(s).getContext("2d").getImageData(x, y, 1, 1).data].join(","); }
function eq(a, b, w) { if (a !== b) throw new Error((w ? w + ": " : "") + "expected " + JSON.stringify(b) + " got " + JSON.stringify(a)); }
function ok(c, w) { if (!c) throw new Error(w || "check failed"); }
