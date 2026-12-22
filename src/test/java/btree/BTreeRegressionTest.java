package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BTreeRegressionTest {

    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree();
    }

    // ----------------- Input Validation Tests -----------------

    @Test
    @DisplayName("Insertion rejects a null key")
    void shouldRejectNullKey() {
        assertThrows(NullPointerException.class,
                () -> tree.insert(null, "Value"));
    }

    @Test
    @DisplayName("Insertion rejects a null value")
    void shouldRejectNullValue() {
        assertThrows(NullPointerException.class,
                () -> tree.insert("Key", null));
    }

    // ----------------- Duplicate Key Tests -----------------

    @Test
    @DisplayName("Duplicate key insertion replaces the existing value")
    void shouldReplaceValueForDuplicateKey() {
        tree.insert("Paris", "75");
        tree.insert("Paris", "75000");

        verifySingleEntry("Paris", "75000");
    }

    @Test
    @DisplayName("Duplicate key insertion replaces the existing value after splits")
    void shouldReplaceDuplicateKeyAfterSplits() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");
        tree.insert("E", "5");

        tree.insert("C", "30");

        verifySingleEntry("C", "30");
        assertEquals(List.of("1", "2", "30", "4", "5"),
                tree.searchIntervalle("A", "E"));
        assertEquals(List.of("C -> 30"), tree.prefixSearch("c"));
    }

    // ----------------- Range Metadata Tests -----------------

    @Test
    @DisplayName("Range search finds a new minimum after insertion without a split")
    void shouldUpdateRangeMetadataAfterInsertion() {
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");
        tree.insert("E", "5");

        // Insert a new minimum without triggering a child split.
        tree.insert("A", "1");

        verifySingleEntry("A", "1");
    }

    @Test
    @DisplayName("Range search finds a new maximum after insertion")
    void shouldUpdateMaximumMetadataAfterInsertion() {
        tree.insert("D", "4");
        tree.insert("C", "3");
        tree.insert("B", "2");
        tree.insert("A", "1");

        tree.insert("E", "5");

        verifySingleEntry("E", "5");
    }

    @Test
    @DisplayName("Range search finds a new maximum after insertion without a split")
    void shouldUpdateMaximumMetadataWithoutSplit() {
        BTree widerTree = new BTree(4);
        widerTree.insert("D", "4");
        widerTree.insert("C", "3");
        widerTree.insert("B", "2");
        widerTree.insert("A", "1");

        // The right leaf contains C and D. Adding E does not reach the split threshold.
        widerTree.insert("E", "5");

        assertEquals("5", widerTree.search("E"));
        assertEquals(List.of("5"), widerTree.searchIntervalle("E", "E"));
        assertEquals(List.of("3", "4", "5"),
                widerTree.searchIntervalle("C", "E"));
    }

    // ----------------- Helper Methods -----------------

    /**
     * Verifies that a key has the expected value and exactly
     * one logical entry in a single-key range search.
     *
     * @param key           the key to search for
     * @param expectedValue the expected associated value
     */
    private void verifySingleEntry(String key, String expectedValue) {
        assertEquals(expectedValue, tree.search(key));
        assertEquals(List.of(expectedValue),
                tree.searchIntervalle(key, key));
    }
}