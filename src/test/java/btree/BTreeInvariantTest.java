package btree;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class BTreeInvariantTest {

    // ----------------- Constants -----------------

    private static final long SEED = 42L;
    private static final int KEY_COUNT = 1_000;
    private static final int SPLIT_THRESHOLD = 3;

    private static final Field KEYS_FIELD = storageField("keys");
    private static final Field VALUES_FIELD = storageField("values");
    private static final Field CHILDREN_FIELD = storageField("children");

    // ----------------- Invariant Tests -----------------

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5, 16, 128})
    @DisplayName("An empty tree has a valid root")
    void shouldHaveValidEmptyRoot(int splitThreshold) throws ReflectiveOperationException {
        BTree tree = new BTree(splitThreshold);
        Node root = getRoot(tree);

        assertTrue(root.isLeaf());
        assertEquals(0, root.getKeyCount());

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

    @Test
    @DisplayName("A leaf split clears every inactive key and value slot")
    void shouldClearUnusedLeafStorageAfterSplit() throws ReflectiveOperationException {
        BTree tree = new BTree(SPLIT_THRESHOLD);

        for (String key : List.of("A", "B", "C")) {
            tree.insert(key, "Value" + key);
        }

        Node root = getRoot(tree);
        Node left = root.getChild(0);
        Node right = root.getChild(1);

        assertTrue(left.isLeaf());
        assertTrue(right.isLeaf());

        verifyUnusedStorage(left);
        verifyUnusedStorage(right);
    }

    @Test
    @DisplayName("An internal split clears every inactive key and child slot")
    void shouldClearUnusedInternalStorageAfterSplit() throws ReflectiveOperationException {
        BTree tree = new BTree(SPLIT_THRESHOLD);

        for (String key : List.of("A", "B", "C", "D", "E")) {
            tree.insert(key, "Value" + key);
        }

        Node root = getRoot(tree);
        Node left = root.getChild(0);
        Node right = root.getChild(1);

        assertFalse(left.isLeaf());
        assertFalse(right.isLeaf());

        verifyUnusedStorage(left);
        verifyUnusedStorage(right);
    }

    // ----------------- Helper Methods -----------------

    /**
     * Resolves a private storage field for structural assertions only.
     */
    private static Field storageField(String name) {
        try {
            Field field = Node.class.getDeclaredField(name);
            field.setAccessible(true);
            return field;
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Cannot inspect node storage: " + name, e);
        }
    }

    private static Object[] readStorage(Field field, Node node) {
        try {
            return (Object[]) field.get(node);
        } catch (IllegalAccessException e) {
            throw new AssertionError("Cannot read node storage", e);
        }
    }

    /**
     * Retrieves the private root without changing the public API.
     */
    private Node getRoot(BTree tree) throws ReflectiveOperationException {
        Field field = BTree.class.getDeclaredField("root");
        field.setAccessible(true);

        return (Node) field.get(tree);
    }

    /**
     * Recursively verifies the structural invariants of a subtree.
     *
     * @return the height of the verified subtree
     */
    private int verifyNode(Node node, boolean isRoot, int splitThreshold) {
        assertNotNull(node);

        verifyNodeCapacity(node, isRoot, splitThreshold);
        verifySortedKeys(node);
        verifyUnusedStorage(node);

        if (node.isLeaf()) {
            verifyLeaf(node);
            return 0;
        }

        return verifyInternalNode(node, splitThreshold);
    }

    /**
     * Verifies minimum occupancy and maximum node capacity.
     */
    private void verifyNodeCapacity(Node node, boolean isRoot, int splitThreshold) {
        int minimum;

        if (isRoot) {
            minimum = node.isLeaf() ? 0 : 1;
        } else {
            minimum = node.isLeaf() ? splitThreshold / 2 : (splitThreshold - 1) / 2;
        }

        assertEquals(splitThreshold, readStorage(KEYS_FIELD, node).length);
        assertTrue(node.getKeyCount() >= minimum, "Insufficient node occupancy");
        assertTrue(node.getKeyCount() < splitThreshold, "Node capacity exceeded");
    }

    /**
     * Verifies that all active keys are non-null and strictly sorted.
     */
    private void verifySortedKeys(Node node) {
        for (int i = 0; i < node.getKeyCount(); i++) {
            assertNotNull(node.getKey(i));

            if (i > 0) {
                assertTrue(node.getKey(i - 1).compareTo(node.getKey(i)) < 0, "Keys are not sorted");
            }
        }
    }

    /**
     * Verifies that every inactive array slot contains no reference.
     */
    private void verifyUnusedStorage(Node node) {
        int keyCount = node.getKeyCount();

        assertUnusedSlotsNull(KEYS_FIELD, node, keyCount);

        if (node.isLeaf()) {
            assertUnusedSlotsNull(VALUES_FIELD, node, keyCount);
        } else {
            assertUnusedSlotsNull(CHILDREN_FIELD, node, keyCount + 1);
        }
    }

    private void assertUnusedSlotsNull(Field field, Node node, int firstUnused) {
        Object[] storage = readStorage(field, node);
        String message = field.getName() + " contains an inactive reference";

        for (int i = firstUnused; i < storage.length; i++) {
            assertNull(storage[i], message);
        }
    }

    /**
     * Verifies leaf values and range metadata.
     */
    private void verifyLeaf(Node node) {
        Object[] values = readStorage(VALUES_FIELD, node);

        assertNull(readStorage(CHILDREN_FIELD, node));
        assertNotNull(values);
        assertEquals(readStorage(KEYS_FIELD, node).length, values.length);

        for (int i = 0; i < node.getKeyCount(); i++) {
            assertNotNull(node.getValue(i));
        }

        if (node.getKeyCount() == 0) {
            assertNull(node.getMinKey());
            assertNull(node.getMaxKey());
        } else {
            assertEquals(node.getKey(0), node.getMinKey(), "Incorrect leaf minimum");
            assertEquals(node.getKey(node.getKeyCount() - 1), node.getMaxKey(), "Incorrect leaf maximum");
        }
    }

    /**
     * Verifies child nodes, separator keys, balanced height
     * and internal range metadata.
     *
     * @return the height of the verified subtree
     */
    private int verifyInternalNode(Node node, int splitThreshold) {
        Object[] children = readStorage(CHILDREN_FIELD, node);

        assertNotNull(children);
        assertNull(readStorage(VALUES_FIELD, node));
        assertEquals(splitThreshold + 1, children.length);

        int childHeight = verifyNode(node.getChild(0), false, splitThreshold);

        for (int i = 1; i <= node.getKeyCount(); i++) {
            Node left = node.getChild(i - 1);
            Node right = node.getChild(i);

            assertEquals(childHeight, verifyNode(right, false, splitThreshold), "Unbalanced tree");
            assertEquals(right.getMinKey(), node.getKey(i - 1), "Incorrect separator");
            assertTrue(left.getMaxKey().compareTo(right.getMinKey()) < 0, "Overlapping child ranges");
        }

        assertEquals(node.getChild(0).getMinKey(), node.getMinKey(), "Incorrect internal minimum");
        assertEquals(node.getChild(node.getKeyCount()).getMaxKey(), node.getMaxKey(), "Incorrect internal maximum");

        return childHeight + 1;
    }
}