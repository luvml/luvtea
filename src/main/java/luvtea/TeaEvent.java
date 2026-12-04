package luvtea;

import luvml.DomEvent;
import org.teavm.jso.JSBody;
import org.teavm.jso.dom.events.Event;

/** luvml's {@link DomEvent} over the browser's event. */
final class TeaEvent implements DomEvent {
    private final Event event;

    TeaEvent(Event event) { this.event = event; }

    @JSBody(params = {"e"}, script = "var t = e.target; return t && t.value != null ? String(t.value) : '';")
    private static native String targetValue(Event e);

    @JSBody(params = {"e"}, script = "return !!(e.target && e.target.checked);")
    private static native boolean targetChecked(Event e);

    @JSBody(params = {"e"}, script = "return e.key || '';")
    private static native String key(Event e);

    @Override public String value() { return targetValue(event); }
    @Override public boolean checked() { return targetChecked(event); }
    @Override public String key() { return key(event); }
    @Override public void preventDefault() { event.preventDefault(); }
    @Override public void stopPropagation() { event.stopPropagation(); }
    @Override public Object raw() { return event; }
}
