
package arbreb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArbreBInvariantTest {

    private static final long SEED = 42L;
    private static final int KEY_COUNT = 100;

    private ArbreB tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new ArbreB();
    }

    // ----------------- Invariant Tests -----------------

    @Test
    @DisplayName("An empty tree has a valid root")
    void shouldHaveValidEmptyRoot() throws ReflectiveOperationException {
        Noeud root = getRoot();

        assertTrue(root.estFeuille);
        assertEquals(0, root.taille);

        verifyNode(root, true);
    }

    @Test
    @DisplayName("Tree invariants hold after every randomized insertion")
    void shouldMaintainInvariantsAfterEveryInsertion() throws ReflectiveOperationException {
        List<Integer> keys = new ArrayList<>();

        for (int i = 0; i < KEY_COUNT; i++) {
            keys.add(i);
        }

        Collections.shuffle(keys, new Random(SEED));

        for (int key : keys) {
            tree.ajouter("Key" + key, "Value" + key);

            verifyNode(getRoot(), true);
        }
    }

    // ----------------- Helper Methods -----------------

    /**
     * Retrieves the private root without changing the public API.
     *
     * @return the current root node
     * @throws ReflectiveOperationException if the root cannot be accessed
     */
    private Noeud getRoot() throws ReflectiveOperationException {
        Field field = ArbreB.class.getDeclaredField("racine");
        field.setAccessible(true);

        return (Noeud) field.get(tree);
    }

    /**
     * Recursively verifies the structural invariants of a subtree.
     *
     * @param node   the node to verify
     * @param isRoot whether the node is the root
     * @return the height of the verified subtree
     */
    private int verifyNode(Noeud node, boolean isRoot) {
        assertNotNull(node);

        verifyNodeCapacity(node, isRoot);
        verifySortedKeys(node);

        if (node.estFeuille) {
            verifyLeaf(node);
            return 0;
        }

        return verifyInternalNode(node);
    }

    /**
     * Verifies minimum occupancy and maximum node capacity.
     *
     * @param node   the node to verify
     * @param isRoot whether the node is the root
     */
    private void verifyNodeCapacity(Noeud node, boolean isRoot) {
        int minimum;

        if (isRoot) {
            minimum = node.estFeuille ? 0 : 1;
        } else {
            minimum = node.estFeuille ? ArbreB.M / 2 : (ArbreB.M - 1) / 2;
        }

        assertTrue(node.taille >= minimum, "Insufficient node occupancy");
        assertTrue(node.taille < ArbreB.M, "Node capacity exceeded");
    }

    /**
     * Verifies that all active keys are non-null and strictly sorted.
     *
     * @param node the node to verify
     */
    private void verifySortedKeys(Noeud node) {
        for (int i = 0; i < node.taille; i++) {
            assertNotNull(node.cles[i]);

            if (i > 0) {
                assertTrue(node.cles[i - 1].compareTo(node.cles[i]) < 0, "Keys are not sorted");
            }
        }
    }

    /**
     * Verifies leaf values and range metadata.
     *
     * @param node the leaf node to verify
     */
    private void verifyLeaf(Noeud node) {
        assertNull(node.enfants);
        assertNotNull(node.valeurs);

        for (int i = 0; i < node.taille; i++) {
            assertNotNull(node.valeurs[i]);
        }

        if (node.taille == 0) {
            assertNull(node.minKey);
            assertNull(node.maxKey);
        } else {
            assertEquals(node.cles[0], node.minKey, "Incorrect leaf minimum");
            assertEquals(node.cles[node.taille - 1], node.maxKey, "Incorrect leaf maximum");
        }
    }

    /**
     * Verifies child nodes, separator keys, balanced height
     * and internal range metadata.
     *
     * @param node the internal node to verify
     * @return the height of the subtree
     */
    private int verifyInternalNode(Noeud node) {
        assertNotNull(node.enfants);
        assertNull(node.valeurs);

        int childHeight = verifyNode(node.enfants[0], false);

        for (int i = 1; i <= node.taille; i++) {
            Noeud left = node.enfants[i - 1];
            Noeud right = node.enfants[i];

            assertEquals(childHeight, verifyNode(right, false), "Unbalanced tree");
            assertEquals(right.minKey, node.cles[i - 1], "Incorrect separator");
            assertTrue(left.maxKey.compareTo(right.minKey) < 0, "Overlapping child ranges");
        }

        assertEquals(node.enfants[0].minKey, node.minKey, "Incorrect internal minimum");
        assertEquals(node.enfants[node.taille].maxKey, node.maxKey, "Incorrect internal maximum");

        return childHeight + 1;
    }
}
