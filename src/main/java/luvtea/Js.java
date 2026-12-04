package luvtea;

import org.teavm.jso.JSBody;
import org.teavm.jso.dom.xml.Node;

/** Every hand-written crossing into JavaScript. Expando fields on elements: __luvh handlers, __luvv last rendered value, __luvp last rendered props. */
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
}
