package luvtea;

import java.util.function.Supplier;
import luvx.Frag_I;
import org.teavm.jso.dom.xml.Node;

/**
 * A view mounted on a DOM element. Handlers only change plain Java state: after every handler the view is
 * rebuilt and the DOM morphed to it (Mithril's rule). After anything else that changes state (a timer, a
 * promise, a message from the extension) call {@link #redraw()} yourself.
 */
public final class App {
    private final Node root;
    private final Supplier<? extends Frag_I<?>> view;
    private boolean drawing;
    private boolean again;

    private App(Node root, Supplier<? extends Frag_I<?>> view) { this.root = root; this.view = view; }

    public static App mount(Node root, Supplier<? extends Frag_I<?>> view) {
        var app = new App(root, view);
        app.redraw();
        return app;
    }

    /** Rebuilds the view and morphs the DOM to it. Called again while drawing (from a blur during the morph, say), it runs once more afterwards. */
    public void redraw() {
        if (drawing) { again = true; return; }
        drawing = true;
        try {
            do {
                again = false;
                DomRenderer.render(root, view.get(), this);
            } while (again);
        } catch (Throwable t) {
            Js.error("luvtea: the view failed to render: " + t);
        } finally {
            drawing = false;
        }
    }
}
