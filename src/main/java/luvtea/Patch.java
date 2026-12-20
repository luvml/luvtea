package luvtea;

import static luvtea.Js.*;

import java.util.List;
import java.util.Map;
import luvx.Element_I;
import luvx.Node_I;
import luvx.ftype.*;
import org.teavm.jso.dom.xml.Document;
import org.teavm.jso.dom.xml.Element;
import org.teavm.jso.dom.xml.Node;

/** Brings one kept DOM node up to its tree item. A live property (value, checked, selected) follows the tree only when the tree changed it since the last render, so what the user typed survives. */
final class Patch {
    private Patch() {}

    static void node(Node dom, Object kid, Document doc, boolean pre, App app) {
        if (!(kid instanceof Element_I<?> element)) {
            var t = kid instanceof String s ? s : Kids.commentText(kid);
            if (!t.equals(dom.getNodeValue())) dom.setNodeValue(t);
            return;
        }
        var el = (Element) dom;
        var tag = element.tagName().toLowerCase();
        attributes(el, element.attributes());
        formState(el, tag, element.attributes());
        content(el, element, tag, doc, pre, app);
        Behaviors.apply(el, element.behaviors(), app);
    }

    private static void attributes(Element el, Map<String, String> want) {
        var mine = ownAttributes(el);
        for (var name : mine != null ? mine : attributeNames(el)) if (!want.containsKey(name)) el.removeAttribute(name);
        for (var a : want.entrySet()) if (!a.getValue().equals(el.getAttribute(a.getKey()))) el.setAttribute(a.getKey(), a.getValue());
        setOwnAttributes(el, want.keySet().toArray(new String[0]));
    }

    private static void formState(Element el, String tag, Map<String, String> want) {
        switch (tag) {
            case "input" -> {
                if ("checkbox".equals(want.get("type")) || "radio".equals(want.get("type"))) follow(el, "checked", want.containsKey("checked"));
                else followValue(el, want.getOrDefault("value", ""));
            }
            case "option" -> follow(el, "selected", want.containsKey("selected"));
            default -> { }
        }
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void content(Element el, Element_I<?> element, String tag, Document doc, boolean pre, App app) {
        switch (element.elementType()) {
            case SelfClosingElement_T sc -> { }
            case RawTextElement_T rt -> text(el, rt.rawTextElement().rawTextContent());
            case EscapableRawTextElement_T ert -> {
                var t = ert.escapableRawTextElement().escapableTextContent();
                if (!tag.equals("textarea")) { text(el, t); return; }
                if (!el.hasChildNodes()) el.setTextContent(t);
                followValue(el, t);
            }
            case ContainerElement_T c -> {
                var childPre = pre || tag.equals("pre");
                var kids = Kids.items((List<? extends Node_I<?>>) (List) c.containerElement().childNodes(), childPre);
                if (kids.isEmpty() && !hadKids(el)) return;
                if (!kids.isEmpty()) setHadKids(el);
                Morph.children(el, kids, doc, childPre, app);
            }
        }
    }

    private static void text(Element el, String t) {
        if (!t.equals(el.getTextContent())) el.setTextContent(t);
    }

    private static void followValue(Element el, String wanted) {
        if (wanted.equals(lastRendered(el))) return;
        if (!wanted.equals(value(el))) setValue(el, wanted);
        setLastRendered(el, wanted);
    }

    private static void follow(Element el, String property, boolean wanted) {
        var w = String.valueOf(wanted);
        if (w.equals(lastRendered(el))) return;
        if (flag(el, property) != wanted) setFlag(el, property, wanted);
        setLastRendered(el, w);
    }
}
