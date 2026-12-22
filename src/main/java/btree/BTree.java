package btree;

import java.util.List;

import visualization.BTreePrinter;

/**
 * An in-memory tree index supporting insertion, exact search,
 * range search and normalized prefix search.
 *
 * Values are stored in leaves, while internal nodes contain separator keys.
 *
 * @author Erkin Tunc BOYA
 */
public class BTree {

    // ----------------- Constants -----------------

    private static final int DEFAULT_SPLIT_THRESHOLD = 3;

    // ----------------- Fields -----------------

    private Node root;

    // ----------------- Constructor -----------------

    /**
     * Creates an empty tree with the default split threshold.
     */
    public BTree() {
        this(DEFAULT_SPLIT_THRESHOLD);
    }

    /**
     * Creates an empty tree with a configurable split threshold.
     *
     * @param splitThreshold the number of keys that triggers a node split
     * @throws IllegalArgumentException if the threshold is less than 3
     */
    public BTree(int splitThreshold) {
        if (splitThreshold < 3) {
            throw new IllegalArgumentException("Split threshold must be at least 3.");
        }

        this.root = new Node(true, splitThreshold);
    }

    // ----------------- Insertion -----------------

    /**
     * Inserts a key-value pair or replaces an existing value.
     *
     * @param key   the key to insert
     * @param value the associated value
     * @throws NullPointerException if the key or value is null
     */
    public void insert(String key, String value) {
        if (key == null || value == null) {
            throw new NullPointerException("Erreur: clé ou valeur ne doivent pas être null.");
        }

        Node.SplitResult split = insertRecursively(root, key, value);

        if (split != null) {
            root = Node.createRoot(
                    root,
                    split.separatorKey(),
                    split.rightNode());
        }
    }

    /**
     * Inserts an entry into a subtree.
     *
     * @param node  the current node
     * @param key   the key to insert or update
     * @param value the associated value
     * @return the split result, or null if no split occurs
     */
    private Node.SplitResult insertRecursively(
            Node node,
            String key,
            String value) {
        if (node.isLeaf()) {
            node.insertOrReplace(key, value);

            if (node.isFull()) {
                return node.split();
            }

            return null;
        }

        int childIndex = node.findChildIndex(key);

        Node.SplitResult split = insertRecursively(
                node.getChild(childIndex), key, value);

        if (split != null) {
            node.insertSeparatorAt(
                    childIndex,
                    split.separatorKey(),
                    split.rightNode());

            if (node.isFull()) {
                return node.split();
            }
        } else {
            // A child can change its range without splitting.
            node.updateRange();
        }

        return null;
    }

    // ----------------- Search Operations -----------------

    /**
     * Searches for an exact key.
     *
     * @param key the key to search for
     * @return the associated value, or null if absent
     */
    public String search(String key) {
        return BTreeSearch.exact(root, key);
    }

    /**
     * Searches within an inclusive key range.
     *
     * @param min the lower boundary
     * @param max the upper boundary
     * @return matching values ordered by key
     */
    public List<String> searchIntervalle(String min, String max) {
        return BTreeSearch.range(root, min, max);
    }

    /**
     * Searches for a prefix, ignoring case and accents.
     *
     * @param prefix the prefix to search for
     * @return matching entries formatted as "key -> value"
     */
    public List<String> prefixSearch(String prefix) {
        return BTreeSearch.prefix(root, prefix);
    }

    // ----------------- Snapshot -----------------

    /**
     * Creates an immutable snapshot of the current tree structure.
     * Subsequent insertions and value replacements do not modify it.
     * This operation must not run concurrently with tree modifications.
     *
     * @return the snapshot of the root and all its descendants
     */
    public NodeSnapshot snapshot() {
        return root.snapshot();
    }

    // ----------------- Display -----------------

    /**
     * Prints the tree using the external snapshot-based printer.
     * Retained for compatibility with existing callers.
     */
    public void prettyPrint() {
        BTreePrinter.print(snapshot());
    }

    @Override
    public String toString() {
        return BTreePrinter.formatCompact(snapshot());
    }

}