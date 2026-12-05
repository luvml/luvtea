package luvtea;

import java.util.function.Consumer;
import java.util.function.Supplier;
import luvx.Frag_I;
import org.teavm.jso.dom.xml.Node;

/**
 * A view mounted on a DOM element. Handlers only change plain Java state: after every handler the view is
 * rebuilt and the DOM morphed to it (Mithril's rule). Anything else that changes state (a timer, a server's
 * answer, a message from elsewhere) goes through {@link #update(Runnable)}: the change, then a redraw.
 * A failing view, handler or update is reported to the console and to the onError hook, so a page can show it.
 */
public final class App {
    private final Node root;
    private final Supplier<? extends Frag_I<?>> view;
    private final Consumer<String> onError;
    private boolean drawing;
    private boolean again;

    private App(Node root, Supplier<? extends Frag_I<?>> view, Consumer<String> onError) {
        this.root = root;
        this.view = view;
        this.onError = onError;
    }

    public static App mount(Node root, Supplier<? extends Frag_I<?>> view) {
        return mount(root, view, null);
    }

    /** {@code onError} gets every failure as one line, the first render's included: put it in the page's status line. */
    public static App mount(Node root, Supplier<? extends Frag_I<?>> view, Consumer<String> onError) {
        var app = new App(root, view, onError);
        app.redraw();
        return app;
    }

    /** Runs a change made outside a handler (a timer, an answer from the server), then redraws. */
    public void update(Runnable change) {
        try {
            change.run();
        } catch (Throwable t) {
            report("luvtea: an update failed: " + t);
        }
        redraw();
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
            report("luvtea: the view failed to render: " + t);
        } finally {
            drawing = false;
        }
    }

    void report(String message) {
        Js.error(message);
        if (onError == null) return;
        try {
            onError.accept(message);
        } catch (Throwable t) {
            Js.error("luvtea: the onError hook failed: " + t);
        }
    }

    static void report(App app, String message) {
        if (app != null) app.report(message); else Js.error(message);
    }
}
