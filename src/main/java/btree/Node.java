package btree;

/**
 * Represents a leaf or an internal node of the tree.
 * Leaves store key-value pairs, while internal nodes store
 * separator keys and child references.
 */
final class Node {

    // ----------------- Constants -----------------

    private static final String NULL_KEY_MESSAGE = "Error: key must not be null.";

    // ----------------- Fields -----------------

    final boolean isLeaf;
    final String[] keys;
    final String[] values;
    final Node[] children;

    int keyCount = 0;

    String minKey;
    String maxKey;

    // ----------------- Constructor -----------------

    /**
     * Creates a leaf or internal node with the specified storage capacity.
     *
     * @param isLeaf         whether the node is a leaf
     * @param splitThreshold the number of keys that triggers a split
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

    // ----------------- Key Positioning -----------------

    /**
     * Finds the child responsible for the given key.
     * Equal separator keys are routed to the right child.
     *
     * @param key the key to search for
     * @return the child index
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
     * @param key the key to insert
     * @return the insertion index
     * @throws NullPointerException     if the key is null
     * @throws IllegalArgumentException if the node size is invalid
     */
    int findInsertionIndex(String key) {
        if (key == null) {
            throw new NullPointerException(NULL_KEY_MESSAGE);
        }

        if (keyCount < 0 || keyCount > keys.length) {
            throw new IllegalArgumentException("Invalid node key count: " + keyCount);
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
     * @param key   the key to insert or update
     * @param value the associated value
     * @throws IllegalStateException    if this node is not a leaf
     * @throws NullPointerException     if the key is null
     * @throws IllegalArgumentException if the value is null
     *                                  or a new entry cannot fit
     */
    void insertOrReplace(String key, String value) {
        if (!isLeaf) {
            throw new IllegalStateException("Only a leaf can store key-value pairs.");
        }

        int position = findInsertionIndex(key);

        if (value == null) {
            throw new IllegalArgumentException("Erreur: valeur ne peut pas être null dans une feuille.");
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
     * @throws IllegalStateException    if this node is a leaf
     * @throws NullPointerException     if the separator is null
     * @throws IllegalArgumentException if the position,
     *                                  right child or capacity is invalid
     */
    void insertSeparatorAt(
            int position,
            String separator,
            Node rightChild) {
        if (isLeaf) {
            throw new IllegalStateException("Only an internal node can store separators.");
        }

        if (separator == null) {
            throw new NullPointerException(NULL_KEY_MESSAGE);
        }

        if (position < 0 || position > keyCount) {
            throw new IllegalArgumentException(
                    "Erreur: position " + position + " invalid for a node with keyCount" + keyCount);
        }

        ensureCapacity();

        if (rightChild == null) {
            throw new IllegalArgumentException(
                    "Error: child must not be null. Every internal node needs a valid child node.");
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
        if (keyCount >= keys.length) {
            throw new IllegalArgumentException("Node is full.");
        }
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
}