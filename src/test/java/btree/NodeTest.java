package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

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
                () -> leaf.insertOrReplace(null, "Value"));

        assertEquals(0, leaf.getKeyCount());
    }

    @ParameterizedTest
    @ValueSource(ints = { -1, 1 })
    @DisplayName("Insertion rejects an invalid position")
    void shouldRejectInvalidPosition(int position) {
        Node internal = createInternal("A");
        Node right = createLeaf("B");

        assertThrows(IllegalArgumentException.class,
                () -> internal.insertSeparatorAt(position, "B", right));

        assertEquals(0, internal.getKeyCount());
    }

    @Test
    @DisplayName("A full node rejects further insertions")
    void shouldRejectInsertionIntoFullNode() {
        fillLeaf();

        assertThrows(IllegalArgumentException.class,
                () -> leaf.insertOrReplace("D", "ValueD"));

        assertEquals(SPLIT_THRESHOLD, leaf.getKeyCount());
    }

    @Test
    @DisplayName("Leaf insertion requires a non-null value")
    void shouldRejectMissingLeafValue() {
        assertThrows(IllegalArgumentException.class,
                () -> leaf.insertOrReplace("A", null));

        assertEquals(0, leaf.getKeyCount());
    }

    @Test
    @DisplayName("Internal node insertion requires a right child")
    void shouldRejectMissingInternalChild() {
        Node internal = createInternal("A");

        assertThrows(IllegalArgumentException.class,
                () -> internal.insertSeparatorAt(0, "B", null));

        assertEquals(0, internal.getKeyCount());
    }

    @Test
    @DisplayName("An internal node rejects leaf insertion")
    void shouldRejectLeafInsertionOnInternalNode() {
        Node internal = createInternal("A");

        assertThrows(IllegalStateException.class,
                () -> internal.insertOrReplace("B", "ValueB"));

        assertEquals(0, internal.getKeyCount());
    }

    @Test
    @DisplayName("A leaf rejects separator insertion")
    void shouldRejectSeparatorInsertionOnLeaf() {
        Node right = createLeaf("B");

        assertThrows(IllegalStateException.class,
                () -> leaf.insertSeparatorAt(0, "B", right));

        assertEquals(0, leaf.getKeyCount());
    }

    @Test
    @DisplayName("Separator insertion rejects a null key")
    void shouldRejectNullSeparator() {
        Node internal = createInternal("A");
        Node right = createLeaf("B");

        assertThrows(NullPointerException.class,
                () -> internal.insertSeparatorAt(0, null, right));

        assertEquals(0, internal.getKeyCount());
    }

    @Test
    @DisplayName("A full internal node rejects another separator")
    void shouldRejectInsertionIntoFullInternalNode() {
        Node internal = createInternal("A");

        internal.insertSeparatorAt(0, "B", createLeaf("B"));
        internal.insertSeparatorAt(1, "C", createLeaf("C"));
        internal.insertSeparatorAt(2, "D", createLeaf("D"));

        Node right = createLeaf("E");

        assertThrows(IllegalArgumentException.class,
                () -> internal.insertSeparatorAt(
                        SPLIT_THRESHOLD, "E", right));

        assertEquals(SPLIT_THRESHOLD, internal.getKeyCount());
        assertEquals("D", internal.getMaxKey());
    }

    // ----------------- Local Insertion Tests -----------------

    @Test
    @DisplayName("A full leaf can replace a value without growing")
    void shouldReplaceExistingValueInFullLeaf() {
        fillLeaf();

        leaf.insertOrReplace("B", "UpdatedB");

        assertEquals(SPLIT_THRESHOLD, leaf.getKeyCount());

        assertEquals("A", leaf.getKey(0));
        assertEquals("ValueA", leaf.getValue(0));

        assertEquals("B", leaf.getKey(1));
        assertEquals("UpdatedB", leaf.getValue(1));

        assertEquals("C", leaf.getKey(2));
        assertEquals("ValueC", leaf.getValue(2));

        assertEquals("A", leaf.getMinKey());
        assertEquals("C", leaf.getMaxKey());
    }

    @Test
    @DisplayName("Replacing a value rejects null without modifying the entry")
    void shouldRejectNullReplacementValue() {
        leaf.insertOrReplace("A", "ValueA");

        assertThrows(IllegalArgumentException.class,
                () -> leaf.insertOrReplace("A", null));

        assertEquals(1, leaf.getKeyCount());
        assertEquals("ValueA", leaf.getValue(0));
    }

    @Test
    @DisplayName("Inserting a leaf entry preserves key-value associations")
    void shouldPreserveKeyValuePairsWhenInsertingLeafEntry() {
        leaf.insertOrReplace("A", "ValueA");
        leaf.insertOrReplace("C", "ValueC");

        leaf.insertOrReplace("B", "ValueB");

        assertEquals(3, leaf.getKeyCount());

        assertEquals("A", leaf.getKey(0));
        assertEquals("ValueA", leaf.getValue(0));

        assertEquals("B", leaf.getKey(1));
        assertEquals("ValueB", leaf.getValue(1));

        assertEquals("C", leaf.getKey(2));
        assertEquals("ValueC", leaf.getValue(2));

        assertEquals("A", leaf.getMinKey());
        assertEquals("C", leaf.getMaxKey());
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

        internal.insertSeparatorAt(0, "B", middleLeft);
        internal.insertSeparatorAt(1, "F", right);

        internal.insertSeparatorAt(1, "D", middleRight);

        assertEquals(3, internal.getKeyCount());

        assertEquals("B", internal.getKey(0));
        assertEquals("D", internal.getKey(1));
        assertEquals("F", internal.getKey(2));

        assertSame(left, internal.getChild(0));
        assertSame(middleLeft, internal.getChild(1));
        assertSame(middleRight, internal.getChild(2));
        assertSame(right, internal.getChild(3));

        assertEquals(0, internal.findChildIndex("A"));
        assertEquals(1, internal.findChildIndex("B"));
        assertEquals(2, internal.findChildIndex("D"));
        assertEquals(3, internal.findChildIndex("F"));

        assertEquals("A", internal.getMinKey());
        assertEquals("F", internal.getMaxKey());
    }

    // ----------------- Range Metadata Tests -----------------

    @Test
    @DisplayName("An empty node has no range metadata")
    void shouldPreserveEmptyRangeMetadata() {
        leaf.updateRange();

        assertNull(leaf.getMinKey());
        assertNull(leaf.getMaxKey());
    }

    // ----------------- Helper Methods -----------------

    /**
     * Fills the leaf to its split threshold.
     */
    private void fillLeaf() {
        leaf.insertOrReplace("A", "ValueA");
        leaf.insertOrReplace("B", "ValueB");
        leaf.insertOrReplace("C", "ValueC");
    }

    /**
     * Creates an internal node with an initialized left child.
     */
    private Node createInternal(String leftKey) {
        Node node = new Node(false, SPLIT_THRESHOLD);

        node.children[0] = createLeaf(leftKey);

        return node;
    }

    /**
     * Creates a leaf containing a single entry.
     */
    private Node createLeaf(String key) {
        Node node = new Node(true, SPLIT_THRESHOLD);

        node.insertOrReplace(key, "Value" + key);

        return node;
    }
}