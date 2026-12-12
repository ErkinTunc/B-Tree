
package arbreb;

import java.util.List;

/**
 * An in-memory tree index supporting insertion, exact search,
 * range search and normalized prefix search.
 *
 * Values are stored in leaves, while internal nodes contain separator keys.
 *
 * @author Erkin Tunc BOYA
 */
public class ArbreB {

    // ----------------- Fields -----------------

    /** Number of keys that triggers a node split. */
    public static int M = 3;

    private Noeud racine;

    // ----------------- Constructor -----------------

    public ArbreB() {
        this.racine = new Noeud(true);
    }

    // ----------------- Insertion -----------------

    /**
     * Inserts a key-value pair or replaces an existing value.
     *
     * @param key   the key to insert
     * @param value the associated value
     * @throws NullPointerException if the key or value is null
     */
    public void ajouter(String key, String value) {
        if (key == null || value == null) {
            throw new NullPointerException("Erreur: clé ou valeur ne doivent pas être null.");
        }

        SplitResult split = insertRecursively(racine, key, value);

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
    private SplitResult insertRecursively(Noeud node, String key, String value) {
        if (node.estFeuille) {
            int position = node.findInsertionIndex(key);

            if (keyExistsAt(node, key, position)) {
                node.valeurs[position] = value;
                return null;
            }

            node.insertAt(position, key, value, null);

            if (node.taille >= M) {
                return splitLeaf(node);
            }

            node.updateRange();
            return null;
        }

        int childIndex = node.findChildIndex(key);
        SplitResult split = insertRecursively(node.enfants[childIndex], key, value);

        if (split != null) {
            node.insertAt(childIndex, split.separatorKey, null, split.rightNode);

            if (node.taille >= M) {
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
    private boolean keyExistsAt(Noeud node, String key, int position) {
        return position < node.taille && node.cles[position].equals(key);
    }

    // ----------------- Split Operations -----------------

    /**
     * Splits a leaf and promotes a copy of the first key of the right leaf.
     *
     * @param node the leaf to split
     * @return the separator and the new right leaf
     */
    private SplitResult splitLeaf(Noeud node) {
        int keyCount = node.taille;
        int middle = keyCount / 2;

        Noeud right = new Noeud(true);

        for (int i = middle; i < keyCount; i++) {
            right.cles[i - middle] = node.cles[i];
            right.valeurs[i - middle] = node.valeurs[i];
        }

        right.taille = keyCount - middle;
        node.taille = middle;

        node.updateRange();
        right.updateRange();

        return new SplitResult(right.cles[0], right);
    }

    /**
     * Splits an internal node and promotes its median key.
     * The promoted key is excluded from both resulting nodes.
     *
     * @param node the internal node to split
     * @return the median key and the new right node
     */
    private SplitResult splitInternalNode(Noeud node) {
        int keyCount = node.taille;
        int middle = keyCount / 2;
        int rightStart = middle + 1;
        int rightKeyCount = keyCount - rightStart;

        String medianKey = node.cles[middle];
        Noeud right = new Noeud(false);

        for (int i = rightStart; i < keyCount; i++) {
            int targetIndex = i - rightStart;

            right.cles[targetIndex] = node.cles[i];
            right.enfants[targetIndex] = node.enfants[i];
        }

        // An internal node has one more child than key.
        right.enfants[rightKeyCount] = node.enfants[keyCount];

        right.taille = rightKeyCount;
        node.taille = middle;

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
        Noeud newRoot = new Noeud(false);

        newRoot.cles[0] = split.separatorKey;
        newRoot.enfants[0] = racine;
        newRoot.enfants[1] = split.rightNode;
        newRoot.taille = 1;
        newRoot.updateRange();

        racine = newRoot;
    }

    // ----------------- Search Operations -----------------

    /**
     * Searches for an exact key.
     *
     * @param key the key to search for
     * @return the associated value, or null if absent
     */
    public String recherche(String key) {
        return BTreeSearch.exact(racine, key);
    }

    /**
     * Searches within an inclusive key range.
     *
     * @param min the lower boundary
     * @param max the upper boundary
     * @return matching values ordered by key
     */
    public List<String> rechercheIntervalle(String min, String max) {
        return BTreeSearch.range(racine, min, max);
    }

    /**
     * Searches for a prefix, ignoring case and accents.
     *
     * @param prefix the prefix to search for
     * @return matching entries formatted as "key -> value"
     */
    public List<String> recherchePrefixe(String prefix) {
        return BTreeSearch.prefix(racine, prefix);
    }

    // ----------------- Display -----------------

    public void prettyPrint() {
        BTreePrinter.print(racine);
    }

    @Override
    public String toString() {
        return String.valueOf(racine);
    }

    // ----------------- Helper Class -----------------

    /**
     * Holds the separator key and the right node produced by a split.
     */
    private static final class SplitResult {

        private final String separatorKey;
        private final Noeud rightNode;

        private SplitResult(String separatorKey, Noeud rightNode) {
            this.separatorKey = separatorKey;
            this.rightNode = rightNode;
        }

        @Override
        public String toString() {
            return "(" + separatorKey + ", " + rightNode + ")";
        }
    }
}
