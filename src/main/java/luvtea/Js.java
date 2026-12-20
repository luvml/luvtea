package luvtea;

import org.teavm.jso.JSBody;
import org.teavm.jso.dom.xml.Node;

/**
 * Every hand-written crossing into JavaScript. Expando fields on elements: __luvh handlers, __luvv last rendered value,
 * __luvp last rendered props, __luvm mounted, __luvu the onunmount handlers, __luva the attribute names luvtea wrote, __luvk set once luvtea has rendered children into it.
 */
final class Js {
    private Js() {}

    /** One dispatcher per element and event type, added once; a render only swaps the Java handler behind it. */
    @JSBody(params = {"el", "type", "l"}, script =
        "var t = el.__luvh || (el.__luvh = {});"
      + "if (!(type in t)) el.addEventListener(type, function(e) { var h = el.__luvh[type]; if (h) h(e); });"
      + "t[type] = l;")
    static native void setHandler(Node el, String type, JsListener l);

    @JSBody(params = {"el"}, script = "var t = el.__luvh; if (t) for (var k in t) t[k] = null;")
    static native void clearHandlers(Node el);

    @JSBody(params = {"el", "p", "v"}, script = "var m = el.__luvp || (el.__luvp = {}); if (m[p] !== v) { el[p] = v; m[p] = v; }")
    static native void followProp(Node el, String p, String v);

    @JSBody(params = {"el", "p", "v"}, script = "var m = el.__luvp || (el.__luvp = {}); if (m[p] !== v) { el[p] = v; m[p] = v; }")
    static native void followProp(Node el, String p, boolean v);

    @JSBody(params = {"el", "p", "v"}, script = "var m = el.__luvp || (el.__luvp = {}); if (m[p] !== v) { el[p] = v; m[p] = v; }")
    static native void followProp(Node el, String p, double v);

    /** The attribute names luvtea wrote on this element at its last render, or null when it has not patched it yet. */
    @JSBody(params = {"el"}, script = "return el.__luva || null;")
    static native String[] ownAttributes(Node el);

    @JSBody(params = {"el", "names"}, script = "el.__luva = names;")
    static native void setOwnAttributes(Node el, String[] names);

    @JSBody(params = {"el"}, script = "var r = []; for (var i = 0; i < el.attributes.length; i++) r.push(el.attributes[i].name); return r;")
    static native String[] attributeNames(Node el);

    @JSBody(params = {"el"}, script = "return el.value;")
    static native String value(Node el);

    @JSBody(params = {"el", "v"}, script = "el.value = v;")
    static native void setValue(Node el, String v);

    @JSBody(params = {"el", "p"}, script = "return !!el[p];")
    static native boolean flag(Node el, String p);

    @JSBody(params = {"el", "p", "v"}, script = "el[p] = v;")
    static native void setFlag(Node el, String p, boolean v);

    @JSBody(params = {"el"}, script = "return el.__luvv === undefined ? null : el.__luvv;")
    static native String lastRendered(Node el);

    @JSBody(params = {"el", "v"}, script = "el.__luvv = v;")
    static native void setLastRendered(Node el, String v);

    @JSBody(params = {"m"}, script = "console.error(m);")
    static native void error(String m);

    @JSBody(params = {"el"}, script = "return !!el.__luvk;")
    static native boolean hadKids(Node el);

    @JSBody(params = {"el"}, script = "el.__luvk = true;")
    static native void setHadKids(Node el);

    @JSBody(params = {"el"}, script = "return !!el.__luvm;")
    static native boolean mounted(Node el);

    @JSBody(params = {"el"}, script = "el.__luvm = true;")
    static native void setMounted(Node el);

    @JSBody(params = {"el"}, script = "return !!el.__luvu;")
    static native boolean hasUnmount(Node el);

    @JSBody(params = {"el", "f"}, script = "el.__luvu = f;")
    static native void setUnmount(Node el, JsAction f);

    @JSBody(params = {"el"}, script = "var f = el.__luvu; if (f) { el.__luvu = null; f(); }")
    static native void runUnmount(Node el);

    @JSBody(params = {"n"}, script = "var s = document.querySelector('script[data-island-state=\"' + n + '\"]'); return s ? s.textContent : null;")
    static native String islandState(String n);

    @JSBody(params = {"n"}, script = "return document.querySelector('[data-island=\"' + n + '\"]');")
    static native Node islandRoot(String n);
}
