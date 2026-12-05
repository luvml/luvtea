package luvtea;

import luvx.Listener_I;

/**
 * {@code onmount(() -> ...)} runs once, after the render that created the element or adopted it from the server's HTML;
 * {@code onunmount(() -> ...)} runs when a render removes it. For timers, subscriptions and widgets that must stop when
 * the piece goes away. Like every listener they leave no markup, so the same view still renders on a server.
 */
public final class Lifecycle implements Listener_I<Lifecycle> {
    final boolean mount;
    final Runnable action;

    private Lifecycle(boolean mount, Runnable action) {
        this.mount = mount;
        this.action = action;
    }

    public static Lifecycle onmount(Runnable action) { return new Lifecycle(true, action); }

    public static Lifecycle onunmount(Runnable action) { return new Lifecycle(false, action); }

    @Override public String name() { return mount ? "onmount" : "onunmount"; }
    @Override public String event() { return mount ? "mount" : "unmount"; }
    @Override public void handle(Object event) { action.run(); }
    @Override public Lifecycle self() { return this; }
    @Override public String toString() { return name() + "=<lifecycle>"; }
}
