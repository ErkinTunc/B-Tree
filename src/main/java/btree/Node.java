package btree;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Represents a leaf or an internal node of the tree.
 * Leaves store key-value pairs, while internal nodes store
 * separator keys and child references.
 */
final class Node {

    // ----------------- Constants -----------------

    private static final String NULL_KEY_MESSAGE = "Erreur: la clé est null.";

    // ----------------- Fields -----------------

    private final boolean isLeaf;
    private final String[] keys;
    private final String[] values;
    private final Node[] children;

    private int keyCount = 0;

    private String minKey;
    private String maxKey;

    // ----------------- Constructor -----------------

    /**
     * Creates a leaf or internal node with the specified storage capacity.
     */
    Node(boolean isLeaf, int splitThreshold) {
        this.isLeaf = isLeaf;
        this.keys = new String[splitThreshold];

        if (isLeaf) {
            this.values = new String[splitThreshold];
            this.children = null;
        } else {
            this.values = null;
            this.children = new Node[splitThreshold + 1];
        }
    }

    /**
     * Creates a new internal root from two subtrees produced by a split.
     * Both children must have the same storage capacity.
     *
     * @param leftChild  the original, now-left subtree
     * @param separator  the promoted separator key
     * @param rightChild the new right subtree
     * @return the initialized root
     */
    static Node createRoot(
            Node leftChild,
            String separator,
            Node rightChild) {
        Node root = new Node(false, leftChild.keys.length);

        root.children[0] = leftChild;
        root.insertSeparatorAt(0, separator, rightChild);

        return root;
    }

    // ----------------- Read Accessors -----------------

    boolean isLeaf() {
        return isLeaf;
    }

    int getKeyCount() {
        return keyCount;
    }

    String getKey(int index) {
        return keys[index];
    }

    String getValue(int index) {
        return values[index];
    }

    Node getChild(int index) {
        return children[index];
    }

    String getMinKey() {
        return minKey;
    }

    String getMaxKey() {
        return maxKey;
    }

    boolean isFull() {
        return keyCount >= keys.length;
    }

    // ----------------- Key Positioning -----------------

    /**
     * Finds the child responsible for the given key.
     * Equal separator keys are routed to the right child.
     */
    int findChildIndex(String key) {
        for (int i = 0; i < keyCount; i++) {
            if (key.compareTo(keys[i]) < 0) {
                return i;
            }
        }

        return keyCount;
    }

    /**
     * Finds the first position containing a key greater than or equal
     * to the given key, or the end of the node if none exists.
     *
     * @throws NullPointerException     if the key is null
     * @throws IllegalArgumentException if the node size is invalid
     */
    int findInsertionIndex(String key) {
        if (key == null) {
            throw new NullPointerException(NULL_KEY_MESSAGE);
        }

        if (keyCount < 0 || keyCount > keys.length) {
            throw new IllegalArgumentException(
                    "Invalid node key count: " + keyCount);
        }

        for (int i = 0; i < keyCount; i++) {
            if (key.compareTo(keys[i]) <= 0) {
                return i;
            }
        }

        return keyCount;
    }

    // ----------------- Insertion -----------------

    /**
     * Inserts a sorted key-value pair into a leaf or replaces an existing value.
     * Replacing a value does not change the key count or the range metadata.
     *
     * @throws IllegalStateException    if this node is not a leaf
     * @throws NullPointerException     if the key is null
     * @throws IllegalArgumentException if the value is null
     *                                  or a new entry cannot fit
     */
    void insertOrReplace(String key, String value) {
        if (!isLeaf) {
            throw new IllegalStateException(
                    "Only a leaf can store key-value pairs.");
        }

        int position = findInsertionIndex(key);

        if (value == null) {
            throw new IllegalArgumentException(
                    "Erreur: valeur ne peut pas être null dans une feuille.");
        }

        if (position < keyCount && keys[position].equals(key)) {
            values[position] = value;
            return;
        }

        ensureCapacity();

        for (int i = keyCount - 1; i >= position; i--) {
            keys[i + 1] = keys[i];
            values[i + 1] = values[i];
        }

        keys[position] = key;
        values[position] = value;

        keyCount++;
        updateRange();
    }

    /**
     * Inserts the separator and right child produced by a child split.
     * The child at position must already exist and the separator must
     * preserve the node's key ordering.
     *
     * @param position   the index of the split child
     * @param separator  the separator key to insert
     * @param rightChild the new right child
     */
    void insertSeparatorAt(
            int position,
            String separator,
            Node rightChild) {
        if (isLeaf) {
            throw new IllegalStateException(
                    "Only an internal node can store separators.");
        }

        if (separator == null) {
            throw new NullPointerException(NULL_KEY_MESSAGE);
        }

        if (position < 0 || position > keyCount) {
            throw new IllegalArgumentException(
                    "Erreur: position " + position
                            + " invalide pour un noeud de keyCount " + keyCount);
        }

        ensureCapacity();

        if (rightChild == null) {
            throw new IllegalArgumentException(
                    "Erreur: enfant ne peut pas être null dans un noeud interne.");
        }

        for (int i = keyCount - 1; i >= position; i--) {
            keys[i + 1] = keys[i];
        }

        // The left child stays in place during insertion.
        for (int i = keyCount; i >= position + 1; i--) {
            children[i + 1] = children[i];
        }

        keys[position] = separator;
        children[position + 1] = rightChild;

        keyCount++;
        updateRange();
    }

    private void ensureCapacity() {
        if (isFull()) {
            throw new IllegalArgumentException("Node is full.");
        }
    }

    // ----------------- Split Operations -----------------

    /**
     * Splits a full node in place, keeping the left half in this node
     * and returning the separator and the newly allocated right node.
     *
     * @return the separator and the new right node
     * @throws IllegalStateException if the node has not reached capacity
     */
    SplitResult split() {
        if (!isFull()) {
            throw new IllegalStateException(
                    "Only a full node can split.");
        }

        return isLeaf ? splitLeaf() : splitInternalNode();
    }

    /**
     * Splits a leaf and copies the first key of the right leaf as separator.
     */
    private SplitResult splitLeaf() {
        int middle = keyCount / 2;

        Node right = new Node(true, keys.length);

        for (int i = middle; i < keyCount; i++) {
            right.keys[i - middle] = keys[i];
            right.values[i - middle] = values[i];
        }

        right.keyCount = keyCount - middle;
        keyCount = middle;

        Arrays.fill(keys, keyCount, keys.length, null);
        Arrays.fill(values, keyCount, values.length, null);

        updateRange();
        right.updateRange();

        return new SplitResult(right.keys[0], right);
    }

    /**
     * Splits an internal node and promotes its median key.
     * The promoted key is excluded from both active key ranges.
     */
    private SplitResult splitInternalNode() {
        int middle = keyCount / 2;
        int rightStart = middle + 1;
        int rightKeyCount = keyCount - rightStart;

        String medianKey = keys[middle];

        Node right = new Node(false, keys.length);

        for (int i = rightStart; i < keyCount; i++) {
            int targetIndex = i - rightStart;

            right.keys[targetIndex] = keys[i];
            right.children[targetIndex] = children[i];
        }

        // An internal node has one more child than key.
        right.children[rightKeyCount] = children[keyCount];

        right.keyCount = rightKeyCount;
        keyCount = middle;

        Arrays.fill(keys, keyCount, keys.length, null);
        Arrays.fill(children, keyCount + 1, children.length, null);

        updateRange();
        right.updateRange();

        return new SplitResult(medianKey, right);
    }

    // ----------------- Range Metadata -----------------

    /**
     * Updates the minimum and maximum keys of a non-empty subtree.
     */
    void updateRange() {
        if (keyCount <= 0) {
            return;
        }

        if (isLeaf) {
            minKey = keys[0];
            maxKey = keys[keyCount - 1];
        } else {
            minKey = children[0].minKey;
            maxKey = children[keyCount].maxKey;
        }
    }

    // ----------------- Snapshot -----------------

    /**
     * Recursively copies the active entries of this subtree.
     * The resulting snapshot does not retain references to mutable nodes.
     *
     * @return an immutable snapshot of the subtree
     */
    NodeSnapshot snapshot() {
        List<String> snapshotKeys = new ArrayList<>(keyCount);

        for (int i = 0; i < keyCount; i++) {
            snapshotKeys.add(keys[i]);
        }

        if (isLeaf) {
            List<String> snapshotValues = new ArrayList<>(keyCount);

            for (int i = 0; i < keyCount; i++) {
                snapshotValues.add(values[i]);
            }

            return new NodeSnapshot(true, snapshotKeys, snapshotValues, List.of());
        }

        List<NodeSnapshot> snapshotChildren = new ArrayList<>(keyCount + 1);

        for (int i = 0; i <= keyCount; i++) {
            snapshotChildren.add(children[i].snapshot());
        }

        return new NodeSnapshot(false, snapshotKeys, List.of(), snapshotChildren);
    }

    // ----------------- Display -----------------

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append(isLeaf ? "Feuille(" : "Noeud(");

        if (!isLeaf) {
            builder.append(children[0]).append(" | ");
        }

        for (int i = 0; i < keyCount; i++) {
            builder.append(keys[i]);
            builder.append(isLeaf ? ": " : " | ");

            if (isLeaf) {
                builder.append(values[i]);
            } else {
                builder.append(children[i + 1]);
            }

            if (i + 1 < keyCount) {
                builder.append(isLeaf ? ", " : " | ");
            }
        }

        builder.append(")");

        return builder.toString();
    }

    // ----------------- Helper Record -----------------

    /**
     * Holds the separator and right node produced by a split.
     */
    record SplitResult(String separatorKey, Node rightNode) {
    }
}