# luvtea

[luvml](https://github.com/luvml/luvml) in the browser: the same Java view that renders HTML on a server runs in the page, compiled to JavaScript with [TeaVM](https://teavm.org).

```java
package app;

import static luvml.A.*;
import static luvml.E.*;

import luvtea.App;
import luvx.Frag_I;
import org.teavm.jso.browser.Window;

public class Counter {
    int count;

    Frag_I<?> view() {
        return div(p("Count: " + count), button(onclick(() -> count++), "+"));
    }

    public static void main(String[] args) {
        App.mount(Window.current().getDocument().getElementById("app"), new Counter()::view);
    }
}
```

```xml
<dependency>
    <groupId>io.github.luvml</groupId>
    <artifactId>luvtea-dom</artifactId>
    <version>2.6</version>
</dependency>
```

**Requires:** JDK 21+ and TeaVM 0.17. The artifact is called `luvtea-dom` and brings luvml 2.6; declare luvml 2.7 beside it to use the current one.

For an AI or a first page, [luvtea_guide.md](luvtea_guide.md) is the short version: the imports, lists, forms, canvas, calling JavaScript.

The guide was measured with Claude Haiku, a small model: given only the guide, it wrote 49 of 50 pages right in two runs over 25 tasks (state, events, lists, forms, drawing on a canvas, calling a JavaScript library), and 20 of 20 in two runs over ten more tasks kept back until the end. Each page was compiled, built with TeaVM and checked by clicking and typing in a browser. The tasks, the grader and every answer are in [ai-bias](ai-bias).

## A redraw keeps what other code added

In the source, and part of the next release (the released 2.6 does not have it): a redraw removes only the attributes luvtea wrote itself, and leaves alone an element the view never gave children. So `domProp("disabled", true)` stays, a canvas whose size code set is not cleared, and a widget a JavaScript library builds inside an empty element survives. A page that counted on a redraw to remove an attribute that other code had set, or the children of an element its view renders empty, now keeps them.

## A view is plain fields and a method

After every handler the view is built again and the DOM is changed to match it. Elements that still match are kept, so focus, caret, scroll and typed text survive; an element's `id` is its key. Anything else that changes state (a timer, a server's answer) goes through `app.update(() -> ...)`: the change, then a redraw. `App.mount(...)` returns that `app`.

So the view is ordinary Java: `"Count: " + count`, an `if`, a stream over a list. There are no signals, hooks or templates to learn.

## Build it

TeaVM's Maven plugin turns the class with `main` into one JavaScript file. Besides `luvtea-dom` the project needs TeaVM's own libraries, at compile time only:

```xml
<properties>
    <maven.compiler.release>21</maven.compiler.release>
    <teavm.version>0.17.0</teavm.version>
</properties>

<dependencies>
    <dependency><groupId>io.github.luvml</groupId><artifactId>luvtea-dom</artifactId><version>2.6</version></dependency>
    <dependency><groupId>org.teavm</groupId><artifactId>teavm-classlib</artifactId><version>${teavm.version}</version><scope>provided</scope></dependency>
    <dependency><groupId>org.teavm</groupId><artifactId>teavm-jso</artifactId><version>${teavm.version}</version><scope>provided</scope></dependency>
    <dependency><groupId>org.teavm</groupId><artifactId>teavm-jso-apis</artifactId><version>${teavm.version}</version><scope>provided</scope></dependency>
</dependencies>

<build>
    <plugins>
        <plugin>
            <groupId>org.teavm</groupId>
            <artifactId>teavm-maven-plugin</artifactId>
            <version>${teavm.version}</version>
            <executions>
                <execution>
                    <id>counter</id>
                    <goals><goal>compile</goal></goals>
                    <configuration>
                        <targetType>JAVASCRIPT</targetType>
                        <mainClass>app.Counter</mainClass>
                        <entryPointName>counter</entryPointName>
                        <targetDirectory>${project.build.directory}/web/js</targetDirectory>
                        <targetFileName>counter.js</targetFileName>
                        <jsModuleType>UMD</jsModuleType>
                        <minifying>true</minifying>
                        <optimizationLevel>ADVANCED</optimizationLevel>
                    </configuration>
                </execution>
            </executions>
        </plugin>
        <plugin>
            <!-- mvn luvtea:dev: edit, save, and the page reloads -->
            <groupId>io.github.luvml</groupId>
            <artifactId>luvtea-maven-plugin</artifactId>
            <version>2.6</version>
        </plugin>
    </plugins>
</build>
```

`mvn package` writes `target/web/js/counter.js`, and a page starts it:

```html
<div id="app"></div>
<script src="js/counter.js"></script>
<script>counter([]);</script>
```

While you work, `mvn luvtea:dev` rebuilds on every save and reloads the browser: [luvtea-maven-plugin](https://github.com/luvml/luvtea-maven-plugin).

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

`island` is a static import from `luvtea.Island`, which uses only luvml, so the server needs no TeaVM classes; keep browser-only calls in classes the server never loads. `Editor` and `EditorState` are yours: the state travels as a JSON text, written and read by whatever you use for JSON.

## Lifecycle and errors

- `onmount(() -> ...)` (from `luvtea.Lifecycle`) runs once, after the render that created or adopted the element; `onunmount(() -> ...)` when a render removes it or an ancestor. For timers, subscriptions and widgets that must stop with the piece.
- `App.mount(root, view, onError)`: every failure (a view, a handler, an update, a lifecycle handler) is reported to the console and to `onError`, so a page can show it in its status line.

Listeners, refs and DOM properties (`onclick`, `ref`, `domProp`) are luvml's; a markup renderer writes nothing for them. They are described in the [luvml tutorial](https://github.com/luvml/luvml/blob/main/luvml_tutorial.md#listeners-and-luvml-in-the-browser).

## Related Projects

- **[luvml](https://github.com/luvml/luvml)** — the HTML DSL the views are written in
- **[luvs](https://github.com/luvml/luvs)** — CSS in the same style; luvs 2.6 compiles under TeaVM
- **[luvue](https://github.com/luvml/luvue)** — the other way to the browser: luvml writes the template and Vue.js runs it

## License

Apache License 2.0 — see [LICENSE](LICENSE).
