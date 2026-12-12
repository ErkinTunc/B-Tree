
package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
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
        assertThrows(NullPointerException.class, () -> leaf.findInsertionIndex(null));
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
        assertThrows(NullPointerException.class, () -> leaf.insertAt(0, null, "Value", null));

        assertEquals(0, leaf.keyCount);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 1})
    @DisplayName("Insertion rejects an invalid position")
    void shouldRejectInvalidPosition(int position) {
        assertThrows(IllegalArgumentException.class, () -> leaf.insertAt(position, "A", "Value", null));

        assertEquals(0, leaf.keyCount);
    }

    @Test
    @DisplayName("A full node rejects further insertions")
    void shouldRejectInsertionIntoFullNode() {
        fillLeaf();

        assertThrows(IllegalArgumentException.class, () -> leaf.insertAt(3, "D", "ValueD", null));

        assertEquals(SPLIT_THRESHOLD, leaf.keyCount);
    }

    @Test
    @DisplayName("Leaf insertion requires a non-null value")
    void shouldRejectMissingLeafValue() {
        assertThrows(IllegalArgumentException.class, () -> leaf.insertAt(0, "A", null, null));

        assertEquals(0, leaf.keyCount);
    }

    @Test
    @DisplayName("Internal node insertion requires a right child")
    void shouldRejectMissingInternalChild() {
        Node internal = new Node(false, SPLIT_THRESHOLD);

        assertThrows(IllegalArgumentException.class, () -> internal.insertAt(0, "A", null, null));

        assertEquals(0, internal.keyCount);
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
}
