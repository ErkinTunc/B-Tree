package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BTreeSnapshotTest {

    // ----------------- Constants -----------------

    private static final int SPLIT_THRESHOLD = 3;

    // ----------------- Fields -----------------

    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree(SPLIT_THRESHOLD);
    }

    // ----------------- Snapshot Structure Tests -----------------

    @Test
    @DisplayName("An empty snapshot contains an empty leaf")
    void shouldSnapshotEmptyTree() {
        NodeSnapshot snapshot = tree.snapshot();

        assertTrue(snapshot.isLeaf());
        assertTrue(snapshot.keys().isEmpty());
        assertTrue(snapshot.values().isEmpty());
        assertTrue(snapshot.children().isEmpty());
    }

    @Test
    @DisplayName("A leaf snapshot contains only active sorted key-value pairs")
    void shouldSnapshotLeaf() {
        tree.insert("B", "2");
        tree.insert("A", "1");

        NodeSnapshot snapshot = tree.snapshot();

        assertTrue(snapshot.isLeaf());
        assertEquals(List.of("A", "B"), snapshot.keys());
        assertEquals(List.of("1", "2"), snapshot.values());
        assertTrue(snapshot.children().isEmpty());
    }

    /**
     * Verifies that a snapshot preserves the complete hierarchy,
     * separator keys and leaf entries after cascading splits.
     */
    @Test
    @DisplayName("A snapshot preserves the complete multi-level tree")
    void shouldSnapshotMultiLevelTree() {
        insertEntries("A", "B", "C", "D", "E");

        NodeSnapshot left = branch("B", leaf("A"), leaf("B"));
        NodeSnapshot rightLeaf = new NodeSnapshot(true, List.of("D", "E"), List.of("ValueD", "ValueE"), List.of());
        NodeSnapshot right = branch("D", leaf("C"), rightLeaf);
        NodeSnapshot expected = branch("C", left, right);

        assertEquals(expected, tree.snapshot());
    }

    // ----------------- Immutability Tests -----------------

    @Test
    @DisplayName("Snapshot collections cannot be modified")
    void shouldPreventSnapshotModification() {
        insertEntries("A", "B", "C");

        NodeSnapshot snapshot = tree.snapshot();
        NodeSnapshot leaf = snapshot.children().get(0);

        assertThrows(UnsupportedOperationException.class, () -> snapshot.keys().add("X"));
        assertThrows(UnsupportedOperationException.class, () -> snapshot.children().clear());
        assertThrows(UnsupportedOperationException.class, () -> leaf.keys().set(0, "X"));
        assertThrows(UnsupportedOperationException.class, () -> leaf.values().set(0, "Updated"));
        assertThrows(UnsupportedOperationException.class, () -> leaf.children().add(leaf));

        assertEquals("ValueA", tree.search("A"));
    }

    /**
     * Verifies that a previously captured snapshot remains independent
     * of subsequent value replacements and structural changes.
     */
    @Test
    @DisplayName("A snapshot remains unchanged after replacements and splits")
    void shouldPreserveSnapshotAfterTreeChanges() {
        insertEntries("A", "B", "C");

        NodeSnapshot snapshot = tree.snapshot();

        NodeSnapshot expected = branch("B", leaf("A"),
                new NodeSnapshot(true, List.of("B", "C"), List.of("ValueB", "ValueC"), List.of()));

        tree.insert("B", "UpdatedB");
        insertEntries("D", "E");

        assertEquals(expected, snapshot);
        assertEquals("UpdatedB", tree.search("B"));
        assertEquals("ValueE", tree.search("E"));
        assertNotEquals(snapshot, tree.snapshot());
    }

    @Test
    @DisplayName("A snapshot defensively copies source lists")
    void shouldDefensivelyCopySourceLists() {
        List<String> keys = new ArrayList<>(List.of("A"));
        List<String> values = new ArrayList<>(List.of("ValueA"));

        NodeSnapshot leaf = new NodeSnapshot(true, keys, values, List.of());
        List<NodeSnapshot> children = new ArrayList<>(List.of(leaf, leaf("B")));
        NodeSnapshot parent = new NodeSnapshot(false, List.of("B"), List.of(), children);

        keys.set(0, "X");
        values.set(0, "Updated");
        children.clear();

        assertEquals(List.of("A"), leaf.keys());
        assertEquals(List.of("ValueA"), leaf.values());
        assertEquals(List.of(leaf, leaf("B")), parent.children());
    }

    // ----------------- Snapshot Validation Tests -----------------

    @Test
    @DisplayName("A snapshot rejects inconsistent node shapes")
    void shouldRejectInconsistentSnapshotShape() {
        assertThrows(IllegalArgumentException.class,
                () -> new NodeSnapshot(true, List.of("A"), List.of(), List.of()));

        assertThrows(IllegalArgumentException.class,
                () -> new NodeSnapshot(true, List.of(), List.of(), List.of(leaf("A"))));

        assertThrows(IllegalArgumentException.class,
                () -> new NodeSnapshot(false, List.of("B"), List.of("ValueB"), List.of(leaf("A"), leaf("B"))));

        assertThrows(IllegalArgumentException.class,
                () -> new NodeSnapshot(false, List.of("B"), List.of(), List.of(leaf("A"))));
    }

    // ----------------- Helper Methods -----------------

    private void insertEntries(String... keys) {
        for (String key : keys) {
            tree.insert(key, "Value" + key);
        }
    }

    private NodeSnapshot leaf(String key) {
        return new NodeSnapshot(true, List.of(key), List.of("Value" + key), List.of());
    }

    private NodeSnapshot branch(String separator, NodeSnapshot left, NodeSnapshot right) {
        return new NodeSnapshot(false, List.of(separator), List.of(), List.of(left, right));
    }
}