# luvtea guide

luvtea runs a luvml page in the browser: Java compiled to JavaScript by TeaVM. State is plain fields, the view is a method that builds the whole page from them, and after every listener the page is changed to match. Maven set-up and a complete pom: [README](README.md).

## The file

```java
import static luvml.A.*;      // attributes: id(), class_(), value(), disabled() ...
import static luvml.E.*;      // elements: div(), p(), button(), input() ...
import static luvml.Frags.*;  // frags(), if_()
import luvml.Ref;             // only when you use a Ref
import luvtea.App;
import luvx.Frag_I;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSObject;
import org.teavm.jso.browser.Window;
import org.teavm.jso.dom.html.*;   // HTMLElement, HTMLInputElement, HTMLCanvasElement ... (there is no HTMLDivElement: use HTMLElement)
import java.util.*;

public class Counter {
    int count;                                  // state: plain fields
    Frag_I<?> view() {                          // the whole page, from the fields
        return div(p(id("n"), "Count: " + count), button(onclick(() -> count++), "+"));
    }
    public static void main(String[] args) {
        App.mount(Window.current().getDocument().getElementById("app"), new Counter()::view);
    }
}
```

`App.mount(...)` returns the `App`. Anything that changes state outside a listener (a timer, a callback from JavaScript) goes through `app.update(() -> ...)`: the change, then a redraw.

## Attributes and listeners

- Attributes are static methods in `luvml.A`: `id("x")`, `class_("a", "b")`, `value(s)`, `typeText()`, `typeCheckbox()`, `typeRadio()`, `typeSubmit()`, `typePassword()`, `typeRange()`, `name("g")`, `min("0")`, `max("10")`. Every attribute value is a String: `width("100")`, never `width(100)`. Any other attribute: `attr("data-x", "1")`.
- Present or absent: `if_(on, () -> disabled())`, `if_(on, () -> checked())`, `if_(on, () -> selected())`, `if_(on, () -> class_("active"))`. A false condition writes nothing.
- Listeners: `onclick(() -> ...)`, `oninput(e -> text = e.value())`, `onchange(e -> on = e.checked())`, `onkeydown(e -> { if (e.key().equals("Enter")) ... })`, `onsubmit(e -> { e.preventDefault(); ... })`, `on("mouseenter", () -> ...)` for any other event. The event `e` has `value()`, `checked()`, `key()` (not `getKey()`), `preventDefault()`; `e.raw()` is the browser's own event: cast it to `org.teavm.jso.dom.events.MouseEvent` for `getClientX()`, `getClientY()` and `canvas.getBoundingClientRect()` to turn them into canvas coordinates.
- After a listener ends the view runs again and the page follows it. A text input shows what the view says: bind it with `value(text)` and `oninput`, and clear it by clearing the field.

## Lists and several children

A loop builds the children into `frags()`, which goes into the element like any other child. The class `Frags` is not imported (only its static methods are): write `frags()`, not `Frags.frags()`. From luvml 2.8, `ul(id("l"), list)` with any `java.util.List` (or other `Iterable`) of fragments compiles: one attribute or child first, then the collection. A list alone must be a `List<Frag_I<?>>`; for any other list write `ul(frags(list))`. `ul(id("l"), rows)` with `rows` from `frags()` works too.

```java
Frag_I<?> view() {
    var rows = frags();
    for (var s : items) rows.____(li(id("item-" + s), s));
    return div(input(id("filter"), oninput(e -> f = e.value())), ul(id("l"), rows));
}
```

An element's `id` is its key: an element with the same id is kept (its focus, caret, typed text and the element object itself), also when it moves. Give an `id` to anything in a list that can be reordered or removed. `if_(cond, () -> element)` is a child that is there only when the condition holds; a plain Java `if` or `?:` around whole elements works as well.

## Drawing, and widgets of a JavaScript library

A redraw keeps the canvas, and keeps whatever code put inside an element that the view never gave children. Both are yours to fill:

```java
Ref<HTMLCanvasElement> cv = new Ref<>();                        // import luvml.Ref
... canvas(id("cv"), ref(cv), width("100"), height("100"))      // size in the view, not set from code
... onclick(() -> { var c = (CanvasRenderingContext2D) cv.get().getContext("2d"); c.setFillStyle("red"); c.fillRect(10, 10, 20, 20); })
```

(`import org.teavm.jso.canvas.CanvasRenderingContext2D;`.) `ref(r)` fills the `Ref` with the element after every render; `r.get()` is it. For a widget a library builds inside an element, leave the element with no children in the view and create the widget from `ref(box)` in a handler or in `onmount(() -> ...)` (`import static luvtea.Lifecycle.*;`, runs once, after the render that created the element; `onunmount` when it is removed).

## Calling JavaScript

The page's own globals are reached with `@JSBody`; the parameters are named in `params` and used in the script:

```java
@JSBody(params = {"a", "b"}, script = "return mathlib.add(a, b);") static native double add(double a, double b);
@JSBody(params = {"el", "max"}, script = "return new Gauge(el, max);") static native JSObject gauge(HTMLElement el, int max);
@JSBody(params = {"g", "v"}, script = "g.set(v);") static native void set(JSObject g, int v);
```

A JavaScript object with known properties is an interface: `interface Stats extends JSObject { @JSProperty double getMin(); }` (`import org.teavm.jso.JSProperty;`), returned by a `static native Stats stats(double[] xs)` with a `@JSBody`. A JavaScript function that calls back into Java is a `@JSFunctor interface Cb extends JSObject { void call(String k, String v); }` passed as a parameter; call `app.update(...)` inside it. The `extends JSObject` is required: without it the build succeeds and the page fails when the function is called (`Cannot read properties of undefined (reading 'apply')`). Timers: `Window.current().setInterval(() -> app.update(() -> n++), 100)` and `setTimeout`.

## Errors

`App.mount(root, view, onError)` also reports every failure (a view, a handler, an update) to `onError`; without it they go to the console as `luvtea: ...`.
