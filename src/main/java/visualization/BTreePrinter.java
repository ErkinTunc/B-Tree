package visualization;

import btree.NodeSnapshot;

import java.util.List;

/**
 * Renders immutable tree snapshots without accessing mutable tree nodes.
 * Supports ASCII tree output and the legacy compact representation.
 */
public final class BTreePrinter {

    // ----------------- Constants -----------------

    private static final String INTERNAL_SEPARATOR = " | ";

    // ----------------- Constructor -----------------

    private BTreePrinter() {
    }

    // ----------------- Tree Printing -----------------

    /**
     * Prints an ASCII representation of a snapshot starting from its root.
     *
     * @param root the root snapshot, or null for a missing root
     */
    public static void print(NodeSnapshot root) {
        if (root == null) {
            System.out.println("[empty tree]");
            return;
        }

        System.out.println("ROOT " + formatNode(root));

        if (!root.isLeaf()) {
            printChildren(root, "");
        }
    }

    /**
     * Recursively prints a subtree with connectors that preserve its position
     * within the parent and the indentation of its descendants.
     *
     * @param node        the current snapshot
     * @param prefix      the indentation inherited from the parent
     * @param isLastChild whether the node is its parent's last child
     */
    private static void printSubtree(NodeSnapshot node, String prefix, boolean isLastChild) {
        String connector = isLastChild ? "\\-- " : "|-- ";

        System.out.println(prefix + connector + formatNode(node));

        if (node.isLeaf()) {
            return;
        }

        String childPrefix = prefix + (isLastChild ? "    " : "|   ");
        printChildren(node, childPrefix);
    }

    /**
     * Prints child snapshots from left to right, marking the last child
     * so its branch terminates correctly.
     *
     * @param node   the parent snapshot
     * @param prefix the indentation for its children
     */
    private static void printChildren(NodeSnapshot node, String prefix) {
        List<NodeSnapshot> children = node.children();

        for (int i = 0; i < children.size(); i++) {
            boolean isLastChild = i == children.size() - 1;
            printSubtree(children.get(i), prefix, isLastChild);
        }
    }

    private static String formatNode(NodeSnapshot node) {
        String type = node.isLeaf() ? "LEAF " : "NODE ";

        return type + "[" + String.join(", ", node.keys()) + "]";
    }

    // ----------------- Compact Representation -----------------

    /**
     * Formats a snapshot using the legacy nested Feuille/Noeud representation.
     * Leaves contain key-value pairs and internal nodes interleave children
     * with their separator keys.
     *
     * @param root the root snapshot
     * @return the compact representation, or "null" for a missing root
     */
    public static String formatCompact(NodeSnapshot root) {
        if (root == null) {
            return "null";
        }

        StringBuilder builder = new StringBuilder();
        appendCompact(root, builder);

        return builder.toString();
    }

    /**
     * Appends a subtree to a shared builder while preserving the original
     * order of entries, separator keys and child snapshots.
     *
     * @param node    the current snapshot
     * @param builder the accumulated compact representation
     */
    private static void appendCompact(NodeSnapshot node, StringBuilder builder) {
        if (node.isLeaf()) {
            builder.append("Feuille(");

            for (int i = 0; i < node.keys().size(); i++) {
                if (i > 0) {
                    builder.append(", ");
                }

                builder.append(node.keys().get(i)).append(": ").append(node.values().get(i));
            }
        } else {
            builder.append("Noeud(");
            appendCompact(node.children().get(0), builder);

            for (int i = 0; i < node.keys().size(); i++) {
                builder.append(INTERNAL_SEPARATOR).append(node.keys().get(i)).append(INTERNAL_SEPARATOR);
                appendCompact(node.children().get(i + 1), builder);
            }
        }

        builder.append(")");
    }
}