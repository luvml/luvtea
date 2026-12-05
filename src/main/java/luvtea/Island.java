package luvtea;

import static luvml.A.*;
import static luvml.E.*;
import static luvml.Frags.*;

import luvx.Frag_I;

/**
 * The server's half of a live piece: its view as HTML, inside an element marked with the island's name, and its state
 * as JSON in a script element beside it. In the browser {@link Islands#state} reads that JSON and {@link Islands#mount}
 * adopts the HTML. {@code island("editor", editor.toJson(), class_(shell), editor.view())}: attributes given here
 * go on the island's element, which the browser keeps; the view fills it.
 */
public final class Island {
    private Island() {}

    public static Frag_I<?> island(String name, String stateJson, Frag_I<?>... content) {
        return frags(
            div(data("island", name)).addContent(content),
            script(attr("type", "application/json"), data("island-state", name), safe(stateJson)));
    }

    /** A JSON text cannot end its script element early: every {@code <} is written as its JSON escape. */
    static String safe(String json) {
        return json.replace("<", "\\u003c");
    }
}
