package luvtea;

import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;
import org.teavm.jso.dom.events.Event;

/** One non-generic functor type for every DOM event (a generic one is passed as an object, not a function). */
@JSFunctor
interface JsListener extends JSObject {
    void handle(Event e);
}
