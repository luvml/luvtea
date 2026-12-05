package luvtea;

import java.util.ArrayList;
import luvx.Frag_I;
import luvx.Node_I;
import org.teavm.jso.dom.xml.Node;

/**
 * Makes the DOM under a parent match a luvml tree: rebuild the tree from plain state, call render again.
 * One operation for all three cases: an empty parent (first render), a parent this rendered before (update),
 * and a parent holding server-rendered HTML (it is adopted, and listeners are attached).
 * Elements that still match are kept, so focus, caret, scroll and typed text survive. An element's id is its key.
 * Usually reached through {@link App#mount}, which also redraws after every handler.
 */
public final class DomRenderer {
    private DomRenderer() {}

    public static void render(Node parent, Frag_I<?> tree) {
        render(parent, tree, null);
    }

    /** Then the onmount handlers of the elements this render created or adopted; like a handler they cause one more redraw. */
    static void render(Node parent, Frag_I<?> tree, App app) {
        var nodes = new ArrayList<Node_I<?>>();
        Kids.collect(tree, nodes);
        Morph.children(parent, Kids.items(nodes, false), parent.getOwnerDocument(), false, app);
        if (Life.runPending() && app != null) app.redraw();
    }
}
