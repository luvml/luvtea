package luvtea;

import java.util.function.Consumer;
import java.util.function.Supplier;
import luvx.Frag_I;

/**
 * The browser's half of {@link Island}. {@code var e = new Editor(new EditorState().fromJson(Islands.state("editor")));}
 * then {@code e.app = Islands.mount("editor", e::view, e::failed);}: the first render adopts the server's HTML (nothing is
 * drawn twice) and attaches the listeners; onmount handlers run after it.
 */
public final class Islands {
    private Islands() {}

    /** The JSON text the server wrote for the island. */
    public static String state(String name) {
        var json = Js.islandState(name);
        if (json == null) throw new IllegalStateException("luvtea: no state for the island " + name);
        return json;
    }

    public static App mount(String name, Supplier<? extends Frag_I<?>> view, Consumer<String> onError) {
        var root = Js.islandRoot(name);
        if (root == null) throw new IllegalStateException("luvtea: no element for the island " + name);
        return App.mount(root, view, onError);
    }

    public static App mount(String name, Supplier<? extends Frag_I<?>> view) {
        return mount(name, view, null);
    }
}
