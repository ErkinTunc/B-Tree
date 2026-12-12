
package arbreb;

/**
 * Prints an ASCII representation of the tree structure.
 */
final class BTreePrinter {

    // ----------------- Constructor -----------------

    private BTreePrinter() {
    }

    // ----------------- Tree Printing -----------------

    /**
     * Prints the tree starting from its root.
     *
     * @param root the root node
     */
    static void print(Noeud root) {
        if (root == null) {
            System.out.println("[empty tree]");
            return;
        }

        System.out.println("ROOT " + formatNode(root));

        if (!root.estFeuille) {
            printChildren(root, "");
        }
    }

    /**
     * Recursively prints a subtree with its ASCII connectors.
     *
     * @param node        the current node
     * @param prefix      the indentation inherited from the parent
     * @param isLastChild whether the node is its parent's last child
     */
    private static void printSubtree(Noeud node, String prefix, boolean isLastChild) {
        String connector = isLastChild ? "\\-- " : "|-- ";

        System.out.println(prefix + connector + formatNode(node));

        if (node.estFeuille) {
            return;
        }

        String childPrefix = prefix + (isLastChild ? "    " : "|   ");
        printChildren(node, childPrefix);
    }

    /**
     * Prints the children of an internal node from left to right.
     *
     * @param node   the parent node
     * @param prefix the indentation for its children
     */
    private static void printChildren(Noeud node, String prefix) {
        for (int i = 0; i <= node.taille; i++) {
            boolean isLastChild = i == node.taille;
            printSubtree(node.enfants[i], prefix, isLastChild);
        }
    }

    // ----------------- Node Formatting -----------------

    /**
     * Formats a node with its type and active keys.
     *
     * @param node the node to format
     * @return the formatted node
     */
    private static String formatNode(Noeud node) {
        String type = node.estFeuille ? "LEAF " : "NODE ";
        return type + formatKeys(node);
    }

    /**
     * Formats the active keys as a comma-separated list.
     *
     * @param node the node containing the keys
     * @return the formatted key list
     */
    private static String formatKeys(Noeud node) {
        StringBuilder result = new StringBuilder("[");

        for (int i = 0; i < node.taille; i++) {
            result.append(node.cles[i]);

            if (i < node.taille - 1) {
                result.append(", ");
            }
        }

        return result.append("]").toString();
    }
}
