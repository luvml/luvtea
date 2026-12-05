package luvtea;

import static luvtea.Js.*;

import java.util.ArrayList;
import java.util.List;
import org.teavm.jso.dom.xml.Node;

/** onmount and onunmount. An element is mounted once (expando __luvm); its newest onunmount handlers sit in __luvu and run when the morph removes it or an ancestor. */
final class Life {
    private Life() {}

    private static final List<Runnable> pending = new ArrayList<>();

    static void apply(Node el, List<Lifecycle> handlers, App app) {
        var mounts = new ArrayList<Runnable>();
        var unmounts = new ArrayList<Runnable>();
        for (var h : handlers) (h.mount ? mounts : unmounts).add(h.action);
        setUnmount(el, unmounts.isEmpty() ? null : () -> runAll("onunmount", unmounts, app));
        if (!mounts.isEmpty() && !mounted(el)) {
            setMounted(el);
            pending.add(() -> runAll("onmount", mounts, app));
        }
    }

    /** After a render: the onmount handlers it collected, children before parents. True when any ran. */
    static boolean runPending() {
        if (pending.isEmpty()) return false;
        var now = new ArrayList<>(pending);
        pending.clear();
        for (var r : now) r.run();
        return true;
    }

    /** A node the morph took out of the DOM: every onunmount below it runs, then its own. */
    static void removed(Node n) {
        if (n.getNodeType() != Node.ELEMENT_NODE) return;
        var kids = n.getChildNodes();
        for (var i = 0; i < kids.getLength(); i++) removed(kids.item(i));
        runUnmount(n);
    }

    private static void runAll(String what, List<Runnable> actions, App app) {
        for (var a : actions) {
            try {
                a.run();
            } catch (Throwable t) {
                App.report(app, "luvtea: an " + what + " handler failed: " + t);
            }
        }
    }
}
