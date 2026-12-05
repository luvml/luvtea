# luvtea

[luvml](https://github.com/luvml/luvml) in the browser: the same Java view that renders HTML on a server runs in the page, compiled to JavaScript with [TeaVM](https://teavm.org).

```xml
<dependency>
    <groupId>io.github.luvml</groupId>
    <artifactId>luvtea-dom</artifactId>
    <version>2.6</version>
</dependency>
```

## A view is plain fields and a method

```java
final class Counter {
    int count;
    Frag_I<?> view() {
        return div(p("Count: " + count), button(onclick(() -> count++), "+"));
    }
}

var counter = new Counter();
App.mount(document.getElementById("app"), counter::view);
```

After every handler the view is built again and the DOM is changed to match it. Elements that still match are kept, so focus, caret, scroll and typed text survive; an element's `id` is its key. Anything else that changes state (a timer, a server's answer) goes through `app.update(() -> ...)`: the change, then a redraw.

## Islands: rendered on the server, brought to life in the browser

On the server, write the view and its state:

```java
island("editor", state.toJson(), new Editor(state).view())
```

In the browser, rebuild the object from that state and mount it. The first render adopts the server's HTML, so nothing is drawn twice, and attaches the listeners:

```java
var editor = new Editor(new EditorState().fromJson(Islands.state("editor")));
editor.app = Islands.mount("editor", editor::view, editor::showError);
```

`Island` uses only luvml, so the server needs no TeaVM classes; keep browser-only calls in classes the server never loads.

## Lifecycle and errors

- `onmount(() -> ...)` runs once, after the render that created or adopted the element; `onunmount(() -> ...)` when a render removes it or an ancestor. For timers, subscriptions and widgets that must stop with the piece.
- `App.mount(root, view, onError)`: every failure (a view, a handler, an update, a lifecycle handler) is reported to the console and to `onError`, so a page can show it in its status line.

Listeners, refs and DOM properties (`onclick`, `ref`, `domProp`) are luvml's; a markup renderer writes nothing for them. For a quick edit loop see [luvtea-maven-plugin](https://github.com/luvml/luvtea-maven-plugin).

## License

Apache License 2.0.
