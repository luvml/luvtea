package luvtea;

import java.util.ArrayList;
import java.util.List;
import luvx.*;
import luvx.ftype.*;

/** The tree side: the nodes a fragment contributes, as the items the morph matches against DOM children. */
final class Kids {
    private Kids() {}

    @SuppressWarnings({"rawtypes", "unchecked"})
    static void collect(Frag_I<?> frag, List<Node_I<?>> out) {
        switch (frag.fragType()) {
            case Attr_T a -> { }
            case Node_T n -> out.add(n.node());
            case Frags_T f -> { for (var x : f.frags().fragments()) collect((Frag_I) x, out); }
        }
    }

    /** Elements and comments as they are; adjacent texts merged into one String, as the HTML parser merges them; doctypes dropped. */
    static List<Object> items(List<? extends Node_I<?>> nodes, boolean pre) {
        var out = new ArrayList<Object>();
        var text = (StringBuilder) null;
        for (var n : nodes) {
            var t = textOf(n, pre);
            if (t != null) {
                if (text == null) text = new StringBuilder();
                text.append(t);
                continue;
            }
            if (text != null) { out.add(text.toString()); text = null; }
            if (!(n.nodeType() instanceof AttributelessNode_T an && an.attributelessNodeType() instanceof Doctype_T)) out.add(n);
        }
        if (text != null) out.add(text.toString());
        return out;
    }

    static String key(Object item) {
        return item instanceof Element_I<?> e ? e.attributes().get("id") : null;
    }

    static String commentText(Object item) {
        return item instanceof Comment_I<?> c ? c.textContent() : "";
    }

    private static String textOf(Node_I<?> n, boolean pre) {
        if (n.nodeType() instanceof AttributelessNode_T an && an.attributelessNodeType() instanceof StringNode_T s) {
            return switch (s.stringNodeType()) {
                case Text_T t -> pre ? t.text().wholeText() : t.text().textContent();
                case CData_T cd -> cd.cdata().textContent();
                case Comment_T c -> null;
            };
        }
        return null;
    }
}
