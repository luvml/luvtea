package luvtea;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

/** A Java action kept on a DOM element and called from JavaScript (the onunmount handlers). */
@JSFunctor
interface JsAction extends JSObject {
    void run();
}
