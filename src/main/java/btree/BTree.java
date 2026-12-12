
package btree;

import java.util.List;

/**
 * An in-memory tree index supporting insertion, exact search,
 * range search and normalized prefix search.
 *
 * Values are stored in leaves, while internal nodes contain separator keys.
 *
 * @author Erkin Tunc BOYA
 */
public class BTree {

    // ----------------- Fields -----------------

    private static final int DEFAULT_SPLIT_THRESHOLD = 3;

    private final int splitThreshold;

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

        this.splitThreshold = splitThreshold;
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

        SplitResult split = insertRecursively(root, key, value);

        if (split != null) {
            createNewRoot(split);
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
    private SplitResult insertRecursively(Node node, String key, String value) {
        if (node.isLeaf) {
            int position = node.findInsertionIndex(key);

            if (keyExistsAt(node, key, position)) {
                node.values[position] = value;
                return null;
            }

            node.insertAt(position, key, value, null);

            if (node.keyCount >= splitThreshold) {
                return splitLeaf(node);
            }

            node.updateRange();
            return null;
        }

        int childIndex = node.findChildIndex(key);
        SplitResult split = insertRecursively(node.children[childIndex], key, value);

        if (split != null) {
            node.insertAt(childIndex, split.separatorKey, null, split.rightNode);

            if (node.keyCount >= splitThreshold) {
                return splitInternalNode(node);
            }
        }

        node.updateRange();
        return null;
    }

    /**
     * Checks whether a candidate insertion position contains the key.
     *
     * @param node     the node to inspect
     * @param key      the key to check
     * @param position the candidate insertion position
     * @return true if the key exists at the given position
     */
    private boolean keyExistsAt(Node node, String key, int position) {
        return position < node.keyCount && node.keys[position].equals(key);
    }

    // ----------------- Split Operations -----------------

    /**
     * Splits a leaf and promotes a copy of the first key of the right leaf.
     *
     * @param node the leaf to split
     * @return the separator and the new right leaf
     */
    private SplitResult splitLeaf(Node node) {
        int keyCount = node.keyCount;
        int middle = keyCount / 2;

        Node right = new Node(true, splitThreshold);

        for (int i = middle; i < keyCount; i++) {
            right.keys[i - middle] = node.keys[i];
            right.values[i - middle] = node.values[i];
        }

        right.keyCount = keyCount - middle;
        node.keyCount = middle;

        node.updateRange();
        right.updateRange();

        return new SplitResult(right.keys[0], right);
    }

    /**
     * Splits an internal node and promotes its median key.
     * The promoted key is excluded from both resulting nodes.
     *
     * @param node the internal node to split
     * @return the median key and the new right node
     */
    private SplitResult splitInternalNode(Node node) {
        int keyCount = node.keyCount;
        int middle = keyCount / 2;
        int rightStart = middle + 1;
        int rightKeyCount = keyCount - rightStart;

        String medianKey = node.keys[middle];
        	Node right = new Node(false, splitThreshold);

        for (int i = rightStart; i < keyCount; i++) {
            int targetIndex = i - rightStart;

            right.keys[targetIndex] = node.keys[i];
            right.children[targetIndex] = node.children[i];
        }

        // An internal node has one more child than key.
        right.children[rightKeyCount] = node.children[keyCount];

        right.keyCount = rightKeyCount;
        node.keyCount = middle;

        node.updateRange();
        right.updateRange();

        return new SplitResult(medianKey, right);
    }

    /**
     * Creates a new root after the previous root splits.
     *
     * @param split the split result of the previous root
     */
    private void createNewRoot(SplitResult split) {
        Node newRoot = new Node(false, splitThreshold);

        newRoot.keys[0] = split.separatorKey;
        newRoot.children[0] = root;
        newRoot.children[1] = split.rightNode;
        newRoot.keyCount = 1;
        newRoot.updateRange();

        root = newRoot;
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

    // ----------------- Display -----------------

    public void prettyPrint() {
        BTreePrinter.print(root);
    }

    @Override
    public String toString() {
        return String.valueOf(root);
    }

    // ----------------- Helper Class -----------------

    /**
     * Holds the separator key and the right node produced by a split.
     */
    private static final class SplitResult {

        private final String separatorKey;
        private final Node rightNode;

        private SplitResult(String separatorKey, Node rightNode) {
            this.separatorKey = separatorKey;
            this.rightNode = rightNode;
        }

        @Override
        public String toString() {
            return "(" + separatorKey + ", " + rightNode + ")";
        }
    }
}
