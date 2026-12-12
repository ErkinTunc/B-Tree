
package arbreb;

/**
 * Represents a leaf or an internal node of the tree.
 * Leaves store key-value pairs, while internal nodes store
 * separator keys and child references.
 */
final class Noeud {

    // ----------------- Fields -----------------

    final boolean estFeuille;
    final String[] cles;
    final String[] valeurs;
    final Noeud[] enfants;

    int taille = 0;

    String minKey;
    String maxKey;

    // ----------------- Constructor -----------------

    Noeud(boolean isLeaf) {
        this.estFeuille = isLeaf;
        this.cles = new String[ArbreB.M];

        if (isLeaf) {
            this.valeurs = new String[ArbreB.M];
            this.enfants = null;
        } else {
            this.valeurs = null;
            this.enfants = new Noeud[ArbreB.M + 1];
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
        for (int i = 0; i < taille; i++) {
            if (key.compareTo(cles[i]) < 0) {
                return i;
            }
        }

        return taille;
    }

    /**
     * Finds the first position containing a key greater than or equal
     * to the given key, or the end of the node if none exists.
     *
     * @param key the key to insert
     * @return the insertion index
     * @throws NullPointerException if the key is null
     * @throws IllegalArgumentException if the node size is invalid
     */
    int findInsertionIndex(String key) {
        if (key == null) {
            throw new NullPointerException("Erreur: la clé est null.");
        }

        if (taille < 0 || taille > ArbreB.M) {
            throw new IllegalArgumentException("Erreur: taille du noeud invalide (" + taille + "),ArbreB.M=" + ArbreB.M);
        }

        for (int i = 0; i < taille; i++) {
            if (key.compareTo(cles[i]) <= 0) {
                return i;
            }
        }

        return taille;
    }

    // ----------------- Insertion -----------------

    /**
     * Inserts a key and its associated value or right child.
     *
     * @param position the insertion position
     * @param key      the key to insert
     * @param value    the associated value, used in leaves
     * @param child    the right child, used in internal nodes
     * @throws NullPointerException if the key is null
     * @throws IllegalArgumentException if the insertion is invalid
     */
    void insertAt(int position, String key, String value, Noeud child) {
        validateInsertion(position, key, value, child);
        shiftRight(position);

        cles[position] = key;

        if (estFeuille) {
            valeurs[position] = value;
        } else {
            enfants[position + 1] = child;
        }

        taille++;
    }

    /**
     * Validates insertion arguments and available node capacity.
     *
     * @param position the insertion position
     * @param key      the key to insert
     * @param value    the value required for a leaf
     * @param child    the child required for an internal node
     * @throws NullPointerException if the key is null
     * @throws IllegalArgumentException if the insertion is invalid
     */
    private void validateInsertion(int position, String key, String value, Noeud child) {
        if (key == null) {
            throw new NullPointerException("Erreur: clé est null.");
        }

        if (position < 0 || position > taille) {
            throw new IllegalArgumentException(
                    "Erreur: position " + position + " invalide pour un noeud de taille " + taille);
        }

        if (taille >= ArbreB.M) {
            throw new IllegalArgumentException(
                    "Erreur: le noeud est déjà plein (taille=" + taille + ",ArbreB.M=" + ArbreB.M + ")");
        }

        if (estFeuille && value == null) {
            throw new IllegalArgumentException("Erreur: valeur ne peut pas être null dans une feuille.");
        }

        if (!estFeuille && child == null) {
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
        for (int i = taille - 1; i >= position; i--) {
            cles[i + 1] = cles[i];

            if (estFeuille) {
                valeurs[i + 1] = valeurs[i];
            }
        }

        if (!estFeuille) {
            // The left child stays in place during insertion.
            for (int i = taille; i >= position + 1; i--) {
                enfants[i + 1] = enfants[i];
            }
        }
    }

    // ----------------- Range Metadata -----------------

    /**
     * Updates the minimum and maximum keys of a non-empty subtree.
     */
    void updateRange() {
        if (taille <= 0) {
            return;
        }

        if (estFeuille) {
            minKey = cles[0];
            maxKey = cles[taille - 1];
        } else {
            minKey = enfants[0].minKey;
            maxKey = enfants[taille].maxKey;
        }
    }

    // ----------------- Display -----------------

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder();

        builder.append(estFeuille ? "Feuille(" : "Noeud(");

        if (!estFeuille) {
            builder.append(enfants[0]).append(" | ");
        }

        for (int i = 0; i < taille; i++) {
            builder.append(cles[i]);
            builder.append(estFeuille ? ": " : " | ");

            if (estFeuille) {
                builder.append(valeurs[i]);
            } else {
                builder.append(enfants[i + 1]);
            }

            if (i + 1 < taille) {
                builder.append(estFeuille ? ", " : " | ");
            }
        }

        builder.append(")");

        return builder.toString();
    }
}
