
package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import btree.BTree;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class BTreeInsertionTest {

    private static final int SPLIT_THRESHOLD = 3;
    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree(SPLIT_THRESHOLD);
    }

    // ----------------- Basic Insertion Tests -----------------

    @Test
    @DisplayName("Inserted key returns its associated value")
    void shouldFindInsertedKey() {
        String key = "Paris";
        String value = "76";

        tree.insert(key, value);

        assertEquals(value, tree.search(key));
    }

    @Test
    @DisplayName("Missing key returns null")
    void shouldReturnNullForMissingKey() {
        tree.insert("Paris", "76");

        assertNull(tree.search("Lyon"));
    }

    @Test
    @DisplayName("Multiple inserted keys return their associated values")
    void shouldFindMultipleInsertedKeys() {
        tree.insert("Lyon", "69");
        tree.insert("Paris", "75");

        assertEquals("69", tree.search("Lyon"));
        assertEquals("75", tree.search("Paris"));
    }

    @Test
    @DisplayName("Keys remain searchable when inserted in unsorted order")
    void shouldSupportUnsortedInsertions() {
        tree.insert("Paris", "75");
        tree.insert("Bordeaux", "33");
        tree.insert("Lyon", "69");
        tree.insert("Marseille", "13");
        tree.insert("Amiens", "80");

        assertEquals("75", tree.search("Paris"));
        assertEquals("33", tree.search("Bordeaux"));
        assertEquals("69", tree.search("Lyon"));
        assertEquals("13", tree.search("Marseille"));
        assertEquals("80", tree.search("Amiens"));
    }

    @Test
    @DisplayName("Keys remain searchable when inserted in descending order")
    void shouldSupportDescendingInsertions() {
        for (int i = 9; i >= 0; i--) {
            tree.insert("Key" + i, "Value" + i);
        }

        verifySequentialEntries(10);
    }

    // ----------------- Split Tests -----------------

    @Test
    @DisplayName("All inserted keys remain searchable after a leaf split")
    void shouldPreserveKeysAfterLeafSplit() {
        insertSequentialEntries(SPLIT_THRESHOLD);

        verifySequentialEntries(SPLIT_THRESHOLD);
    }

    @Test
    @DisplayName("All inserted keys remain searchable after an internal node split")
    void shouldPreserveKeysAfterInternalSplit() {
        insertSequentialEntries(5);

        verifySequentialEntries(5);
    }

    @Test
    @DisplayName("Missing keys return null after node splits")
    void shouldReturnNullForMissingKeysAfterSplits() {
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("E", "5");
        tree.insert("G", "7");
        tree.insert("I", "9");

        assertNull(tree.search("A"));
        assertNull(tree.search("D"));
        assertNull(tree.search("Z"));
    }

    // ----------------- Helper Methods -----------------

    /**
     * Inserts indexed key-value pairs in ascending index order.
     *
     * @param count the number of entries to insert
     */
    private void insertSequentialEntries(int count) {
        for (int i = 0; i < count; i++) {
            tree.insert("Key" + i, "Value" + i);
        }
    }

    /**
     * Verifies that every indexed key returns its associated value.
     *
     * @param count the number of entries to verify
     */
    private void verifySequentialEntries(int count) {
        for (int i = 0; i < count; i++) {
            assertEquals("Value" + i, tree.search("Key" + i));
        }
    }
}
