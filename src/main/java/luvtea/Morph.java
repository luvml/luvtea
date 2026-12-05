package luvtea;

import static luvtea.Kids.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import luvx.Element_I;
import org.teavm.jso.dom.xml.Document;
import org.teavm.jso.dom.xml.Element;
import org.teavm.jso.dom.xml.Node;

/** Makes a DOM parent's children match a list of items, keeping every child that still matches. An element's id is its key. */
final class Morph {
    private Morph() {}

    static void children(Node parent, List<Object> kids, Document doc, boolean pre, App app) {
        var keyAt = new HashMap<String, Integer>();
        for (var k = 0; k < kids.size(); k++) { var key = key(kids.get(k)); if (key != null) keyAt.put(key, k); }
        var i = 0;
        for (var kid : kids) {
            var current = bringKeyed(parent, i, key(kid), keyAt);
            if (current != null && compatible(current, kid, key(kid))) {
                Patch.node(current, kid, doc, pre, app);
            } else {
                var fresh = create(kid, doc, pre, app);
                if (current == null) parent.appendChild(fresh); else parent.insertBefore(fresh, current);
            }
            i++;
        }
        while (parent.getChildNodes().getLength() > i) remove(parent, parent.getLastChild());
    }

    /**
     * The child at position i, after bringing the element keyed {@code key} there if it sits further down. Moving a node
     * out of the DOM, even for an instant, takes its focus away: so when nothing in between is wanted later, those nodes
     * are removed and the keyed one stays where it is.
     */
    private static Node bringKeyed(Node parent, int i, String key, Map<String, Integer> keyAt) {
        var current = parent.getChildNodes().item(i);
        if (key == null || current == null || key.equals(domKey(current))) return current;
        var found = findKeyed(parent, i + 1, key);
        if (found == null) return current;
        if (nothingWantedBetween(parent, i, found, keyAt)) {
            while (parent.getChildNodes().item(i) != found) remove(parent, parent.getChildNodes().item(i));
        } else {
            parent.insertBefore(found, current);
        }
        return found;
    }

    /** Out of the DOM, then its onunmount handlers, and those of everything inside it, run. */
    private static void remove(Node parent, Node child) {
        parent.removeChild(child);
        Life.removed(child);
    }

    private static boolean nothingWantedBetween(Node parent, int from, Node found, Map<String, Integer> keyAt) {
        var children = parent.getChildNodes();
        for (var j = from; j < children.getLength() && children.item(j) != found; j++) {
            var k = domKey(children.item(j));
            if (k != null && keyAt.containsKey(k) && keyAt.get(k) > from) return false;
        }
        return true;
    }

    private static Node findKeyed(Node parent, int from, String key) {
        var children = parent.getChildNodes();
        for (var j = from; j < children.getLength(); j++) if (key.equals(domKey(children.item(j)))) return children.item(j);
        return null;
    }

    private static boolean compatible(Node dom, Object kid, String key) {
        if (kid instanceof String) return dom.getNodeType() == Node.TEXT_NODE;
        if (kid instanceof Element_I<?> e) {
            return dom.getNodeType() == Node.ELEMENT_NODE && dom.getNodeName().equalsIgnoreCase(e.tagName()) && Objects.equals(key, domKey(dom));
        }
        return dom.getNodeType() == Node.COMMENT_NODE;
    }

    private static Node create(Object kid, Document doc, boolean pre, App app) {
        if (kid instanceof String s) return doc.createTextNode(s);
        if (kid instanceof Element_I<?> e) {
            var el = doc.createElement(e.tagName());
            Patch.node(el, kid, doc, pre, app);
            return el;
        }
        return doc.createComment(commentText(kid));
    }

    private static String domKey(Node n) {
        return n.getNodeType() == Node.ELEMENT_NODE && ((Element) n).hasAttribute("id") ? ((Element) n).getAttribute("id") : null;
    }
}
