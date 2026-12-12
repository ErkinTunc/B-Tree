
package btree;

/**
 * Represents a leaf or an internal node of the tree.
 * Leaves store key-value pairs, while internal nodes store
 * separator keys and child references.
 */
final class Node {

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
            throw new NullPointerException("Erreur: la clé est null.");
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
     * Inserts a key and its associated value or right child.
     *
     * @param position the insertion position
     * @param key      the key to insert
     * @param value    the associated value, used in leaves
     * @param child    the right child, used in internal nodes
     * @throws NullPointerException     if the key is null
     * @throws IllegalArgumentException if the insertion is invalid
     */
    void insertAt(int position, String key, String value, Node child) {
        validateInsertion(position, key, value, child);
        shiftRight(position);

        keys[position] = key;

        if (isLeaf) {
            values[position] = value;
        } else {
            children[position + 1] = child;
        }

        keyCount++;
    }

    /**
     * Validates insertion arguments and available node capacity.
     *
     * @param position the insertion position
     * @param key      the key to insert
     * @param value    the value required for a leaf
     * @param child    the child required for an internal node
     * @throws NullPointerException     if the key is null
     * @throws IllegalArgumentException if the insertion is invalid
     */
    private void validateInsertion(int position, String key, String value, Node child) {
        if (key == null) {
            throw new NullPointerException("Erreur: clé est null.");
        }

        if (position < 0 || position > keyCount) {
            throw new IllegalArgumentException(
                    "Erreur: position " + position + " invalide pour un noeud de keyCount " + keyCount);
        }

        if (keyCount >= keys.length) {
            throw new IllegalArgumentException("Node is full.");
        }

        if (isLeaf && value == null) {
            throw new IllegalArgumentException("Erreur: valeur ne peut pas être null dans une feuille.");
        }

        if (!isLeaf && child == null) {
            throw new IllegalArgumentException("Erreur: enfant ne peut pas être null dans un noeud interne.");
        }
    }

    /**
     * Shifts existing entries to make room for an insertion.
     * Requires a valid position and sufficient node capacity.
     *
     * @param position the position to free
     */
    private void shiftRight(int position) {
        for (int i = keyCount - 1; i >= position; i--) {
            keys[i + 1] = keys[i];

            if (isLeaf) {
                values[i + 1] = values[i];
            }
        }

        if (!isLeaf) {
            // The left child stays in place during insertion.
            for (int i = keyCount; i >= position + 1; i--) {
                children[i + 1] = children[i];
            }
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
