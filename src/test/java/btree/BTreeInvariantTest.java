
package btree;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BTreeInvariantTest {

    // ----------------- Constants -----------------

    private static final long SEED = 42L;
    private static final int KEY_COUNT = 1_000;

    // ----------------- Invariant Tests -----------------

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5, 16, 128})
    @DisplayName("An empty tree has a valid root")
    void shouldHaveValidEmptyRoot(int splitThreshold) throws ReflectiveOperationException {
        BTree tree = new BTree(splitThreshold);
        Node root = getRoot(tree);

        assertTrue(root.isLeaf);
        assertEquals(0, root.keyCount);

        verifyNode(root, true, splitThreshold);
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5, 16, 128})
    @DisplayName("Tree invariants hold after every randomized insertion")
    void shouldMaintainInvariantsAfterEveryInsertion(int splitThreshold) throws ReflectiveOperationException {
        BTree tree = new BTree(splitThreshold);
        List<Integer> keys = new ArrayList<>();

        for (int i = 0; i < KEY_COUNT; i++) {
            keys.add(i);
        }

        Collections.shuffle(keys, new Random(SEED));

        for (int key : keys) {
            tree.insert("Key" + key, "Value" + key);

            verifyNode(getRoot(tree), true, splitThreshold);
        }
    }

    // ----------------- Helper Methods -----------------

    /**
     * Retrieves the private root without changing the public API.
     *
     * @param tree the tree to inspect
     * @return the current root node
     * @throws ReflectiveOperationException if the root cannot be accessed
     */
    private Node getRoot(BTree tree) throws ReflectiveOperationException {
        Field field = BTree.class.getDeclaredField("root");
        field.setAccessible(true);

        return (Node) field.get(tree);
    }

    /**
     * Recursively verifies the structural invariants of a subtree.
     *
     * @param node           the node to verify
     * @param isRoot         whether the node is the root
     * @param splitThreshold the expected split threshold
     * @return the height of the verified subtree
     */
    private int verifyNode(Node node, boolean isRoot, int splitThreshold) {
        assertNotNull(node);

        verifyNodeCapacity(node, isRoot, splitThreshold);
        verifySortedKeys(node);

        if (node.isLeaf) {
            verifyLeaf(node);
            return 0;
        }

        return verifyInternalNode(node, splitThreshold);
    }

    /**
     * Verifies minimum occupancy and maximum node capacity.
     *
     * @param node           the node to verify
     * @param isRoot         whether the node is the root
     * @param splitThreshold the expected split threshold
     */
    private void verifyNodeCapacity(Node node, boolean isRoot, int splitThreshold) {
        int minimum;

        if (isRoot) {
            minimum = node.isLeaf ? 0 : 1;
        } else {
            minimum = node.isLeaf ? splitThreshold / 2 : (splitThreshold - 1) / 2;
        }

        assertEquals(splitThreshold, node.keys.length);
        assertTrue(node.keyCount >= minimum, "Insufficient node occupancy");
        assertTrue(node.keyCount < splitThreshold, "Node capacity exceeded");
    }

    /**
     * Verifies that all active keys are non-null and strictly sorted.
     *
     * @param node the node to verify
     */
    private void verifySortedKeys(Node node) {
        for (int i = 0; i < node.keyCount; i++) {
            assertNotNull(node.keys[i]);

            if (i > 0) {
                assertTrue(node.keys[i - 1].compareTo(node.keys[i]) < 0, "Keys are not sorted");
            }
        }
    }

    /**
     * Verifies leaf values and range metadata.
     *
     * @param node the leaf node to verify
     */
    private void verifyLeaf(Node node) {
        assertNull(node.children);
        assertNotNull(node.values);
        assertEquals(node.keys.length, node.values.length);

        for (int i = 0; i < node.keyCount; i++) {
            assertNotNull(node.values[i]);
        }

        if (node.keyCount == 0) {
            assertNull(node.minKey);
            assertNull(node.maxKey);
        } else {
            assertEquals(node.keys[0], node.minKey, "Incorrect leaf minimum");
            assertEquals(node.keys[node.keyCount - 1], node.maxKey, "Incorrect leaf maximum");
        }
    }

    /**
     * Verifies child nodes, separator keys, balanced height
     * and internal range metadata.
     *
     * @param node           the internal node to verify
     * @param splitThreshold the expected split threshold
     * @return the height of the subtree
     */
    private int verifyInternalNode(Node node, int splitThreshold) {
        assertNotNull(node.children);
        assertNull(node.values);
        assertEquals(splitThreshold + 1, node.children.length);

        int childHeight = verifyNode(node.children[0], false, splitThreshold);

        for (int i = 1; i <= node.keyCount; i++) {
            Node left = node.children[i - 1];
            Node right = node.children[i];

            assertEquals(childHeight, verifyNode(right, false, splitThreshold), "Unbalanced tree");
            assertEquals(right.minKey, node.keys[i - 1], "Incorrect separator");
            assertTrue(left.maxKey.compareTo(right.minKey) < 0, "Overlapping child ranges");
        }

        assertEquals(node.children[0].minKey, node.minKey, "Incorrect internal minimum");
        assertEquals(node.children[node.keyCount].maxKey, node.maxKey, "Incorrect internal maximum");

        return childHeight + 1;
    }
}
