package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NodeTest {

    // ----------------- Constants -----------------

    private static final int SPLIT_THRESHOLD = 3;

    // ----------------- Fields -----------------

    private Node leaf;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        leaf = new Node(true, SPLIT_THRESHOLD);
    }

    // ----------------- Key Positioning Tests -----------------

    @Test
    @DisplayName("Insertion index rejects a null key")
    void shouldRejectNullKeyWhenFindingInsertionIndex() {
        assertThrows(NullPointerException.class,
                () -> leaf.findInsertionIndex(null));
    }

    @Test
    @DisplayName("Insertion index remains valid when the node is full")
    void shouldFindInsertionIndexInFullNode() {
        fillLeaf();

        assertEquals(0, leaf.findInsertionIndex("A"));
        assertEquals(1, leaf.findInsertionIndex("B"));
        assertEquals(3, leaf.findInsertionIndex("D"));
    }

    // ----------------- Insertion Validation Tests -----------------

    @Test
    @DisplayName("Insertion rejects a null key")
    void shouldRejectNullKey() {
        assertThrows(NullPointerException.class,
                () -> leaf.insertAt(0, null, "Value", null));

        assertEquals(0, leaf.keyCount);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1})
    @DisplayName("Insertion rejects an invalid position")
    void shouldRejectInvalidPosition(int position) {
        assertThrows(IllegalArgumentException.class,
                () -> leaf.insertAt(position, "A", "Value", null));

        assertEquals(0, leaf.keyCount);
    }

    @Test
    @DisplayName("A full node rejects further insertions")
    void shouldRejectInsertionIntoFullNode() {
        fillLeaf();

        assertThrows(IllegalArgumentException.class,
                () -> leaf.insertAt(3, "D", "ValueD", null));

        assertEquals(SPLIT_THRESHOLD, leaf.keyCount);
    }

    @Test
    @DisplayName("Leaf insertion requires a non-null value")
    void shouldRejectMissingLeafValue() {
        assertThrows(IllegalArgumentException.class,
                () -> leaf.insertAt(0, "A", null, null));

        assertEquals(0, leaf.keyCount);
    }

    @Test
    @DisplayName("Internal node insertion requires a right child")
    void shouldRejectMissingInternalChild() {
        Node internal = new Node(false, SPLIT_THRESHOLD);

        assertThrows(IllegalArgumentException.class,
                () -> internal.insertAt(0, "A", null, null));

        assertEquals(0, internal.keyCount);
    }

    // ----------------- Local Insertion Tests -----------------

    @Test
    @DisplayName("Inserting a leaf entry preserves the association between keys and values")
    void shouldPreserveKeyValuePairsWhenInsertingLeafEntry() {
        leaf.insertAt(0, "A", "ValueA", null);
        leaf.insertAt(1, "C", "ValueC", null);

        leaf.insertAt(1, "B", "ValueB", null);

        assertEquals(3, leaf.keyCount);
        assertEquals("A", leaf.keys[0]);
        assertEquals("ValueA", leaf.values[0]);
        assertEquals("B", leaf.keys[1]);
        assertEquals("ValueB", leaf.values[1]);
        assertEquals("C", leaf.keys[2]);
        assertEquals("ValueC", leaf.values[2]);
    }

    @Test
    @DisplayName("Inserting a separator preserves child order and routes equal keys to the right")
    void shouldPreserveChildOrderAndRoutingWhenInsertingSeparator() {
        Node internal = new Node(false, SPLIT_THRESHOLD);
        Node left = createLeaf("A");
        Node middleLeft = createLeaf("B");
        Node middleRight = createLeaf("D");
        Node right = createLeaf("F");

        internal.children[0] = left;
        internal.insertAt(0, "B", null, middleLeft);
        internal.insertAt(1, "F", null, right);

        internal.insertAt(1, "D", null, middleRight);

        assertEquals(3, internal.keyCount);
        assertEquals("B", internal.keys[0]);
        assertEquals("D", internal.keys[1]);
        assertEquals("F", internal.keys[2]);
        assertSame(left, internal.children[0]);
        assertSame(middleLeft, internal.children[1]);
        assertSame(middleRight, internal.children[2]);
        assertSame(right, internal.children[3]);
        assertEquals(0, internal.findChildIndex("A"));
        assertEquals(1, internal.findChildIndex("B"));
        assertEquals(2, internal.findChildIndex("D"));
        assertEquals(3, internal.findChildIndex("F"));
    }

    // ----------------- Range Metadata Tests -----------------

    @Test
    @DisplayName("An empty node has no range metadata")
    void shouldPreserveEmptyRangeMetadata() {
        leaf.updateRange();

        assertNull(leaf.minKey);
        assertNull(leaf.maxKey);
    }

    // ----------------- Helper Methods -----------------

    /**
     * Fills the leaf to its split threshold.
     */
    private void fillLeaf() {
        leaf.insertAt(0, "A", "ValueA", null);
        leaf.insertAt(1, "B", "ValueB", null);
        leaf.insertAt(2, "C", "ValueC", null);
    }

    /**
     * Creates a leaf containing a single entry for an internal-node fixture.
     */
    private Node createLeaf(String key) {
        Node node = new Node(true, SPLIT_THRESHOLD);
        node.insertAt(0, key, "Value" + key, null);
        node.updateRange();
        return node;
    }
}