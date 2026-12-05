package luvtea;

import static luvtea.Js.*;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import luvx.Behavior_I;
import luvx.Listener_I;
import luvx.Prop_I;
import luvx.ftype.*;
import org.teavm.jso.dom.xml.Element;

/** Attaches an element's listeners, refs and props. Several listeners for one event all run, in order; after them the app redraws. */
final class Behaviors {
    private Behaviors() {}

    static void apply(Element el, List<Behavior_I<?>> behaviors, App app) {
        var listeners = new LinkedHashMap<String, List<Listener_I<?>>>();
        var life = new ArrayList<Lifecycle>();
        for (var b : behaviors) {
            switch (b.behaviorType()) {
                case Listener_T<?> l when l.listener() instanceof Lifecycle lc -> life.add(lc);
                case Listener_T<?> l -> listeners.computeIfAbsent(l.listener().event(), k -> new ArrayList<>()).add(l.listener());
                case Ref_T<?> r -> r.ref().attach(el);
                case Prop_T<?> p -> prop(el, p.prop());
            }
        }
        if (!life.isEmpty() || hasUnmount(el)) Life.apply(el, life, app);
        clearHandlers(el);
        for (var entry : listeners.entrySet()) {
            var type = entry.getKey();
            var forType = entry.getValue();
            setHandler(el, type, e -> run(type, forType, new TeaEvent(e), app));
        }
    }

    private static void run(String type, List<Listener_I<?>> listeners, TeaEvent event, App app) {
        try {
            for (var l : listeners) l.handle(event);
        } catch (Throwable t) {
            App.report(app, "luvtea: an on" + type + " handler failed: " + t);
        } finally {
            if (app != null) app.redraw();
        }
    }

    private static void prop(Element el, Prop_I<?> p) {
        switch (p.propertyValue()) {
            case Boolean v -> followProp(el, p.property(), v.booleanValue());
            case Number v -> followProp(el, p.property(), v.doubleValue());
            case null -> { }
            default -> followProp(el, p.property(), String.valueOf(p.propertyValue()));
        }
    }
}
