window.mathlib = { add: (a, b) => a + b, stats: (xs) => ({ min: Math.min(...xs), max: Math.max(...xs), mean: xs.reduce((s, x) => s + x, 0) / xs.length }) };
window.store = (() => { const m = {}; let cb = null; return { get: k => (k in m ? m[k] : null), set(k, v) { m[k] = v; if (cb) cb(k, v); }, onChange(f) { cb = f; } }; })();
window.Gauge = class { constructor(el, max) { this.el = el; this.max = max; this.set(0); } set(v) { this.el.textContent = v + "/" + this.max; } };
window.__meterDestroyed = 0;
window.Meter = class { constructor(parent) { this.d = document.createElement("div"); this.d.className = "meter"; parent.appendChild(this.d); } setLevel(n) { this.d.style.width = n + "%"; } destroy() { this.d.remove(); window.__meterDestroyed++; } };
window.store.set("lang", "java");
