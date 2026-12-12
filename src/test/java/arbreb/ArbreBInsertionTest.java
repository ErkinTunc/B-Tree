
package arbreb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ArbreBInsertionTest {

    private ArbreB tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new ArbreB();
    }

    // ----------------- Basic Insertion Tests -----------------

    @Test
    @DisplayName("Inserted key returns its associated value")
    void shouldFindInsertedKey() {
        String key = "Paris";
        String value = "76";

        tree.ajouter(key, value);

        assertEquals(value, tree.recherche(key));
    }

    @Test
    @DisplayName("Missing key returns null")
    void shouldReturnNullForMissingKey() {
        tree.ajouter("Paris", "76");

        assertNull(tree.recherche("Lyon"));
    }

    @Test
    @DisplayName("Multiple inserted keys return their associated values")
    void shouldFindMultipleInsertedKeys() {
        tree.ajouter("Lyon", "69");
        tree.ajouter("Paris", "75");

        assertEquals("69", tree.recherche("Lyon"));
        assertEquals("75", tree.recherche("Paris"));
    }

    @Test
    @DisplayName("Keys remain searchable when inserted in unsorted order")
    void shouldSupportUnsortedInsertions() {
        tree.ajouter("Paris", "75");
        tree.ajouter("Bordeaux", "33");
        tree.ajouter("Lyon", "69");
        tree.ajouter("Marseille", "13");
        tree.ajouter("Amiens", "80");

        assertEquals("75", tree.recherche("Paris"));
        assertEquals("33", tree.recherche("Bordeaux"));
        assertEquals("69", tree.recherche("Lyon"));
        assertEquals("13", tree.recherche("Marseille"));
        assertEquals("80", tree.recherche("Amiens"));
    }

    @Test
    @DisplayName("Keys remain searchable when inserted in descending order")
    void shouldSupportDescendingInsertions() {
        for (int i = 9; i >= 0; i--) {
            tree.ajouter("Key" + i, "Value" + i);
        }

        verifySequentialEntries(10);
    }

    // ----------------- Split Tests -----------------

    @Test
    @DisplayName("All inserted keys remain searchable after a leaf split")
    void shouldPreserveKeysAfterLeafSplit() {
        insertSequentialEntries(ArbreB.M);

        verifySequentialEntries(ArbreB.M);
    }

    @Test
    @DisplayName("All inserted keys remain searchable after an internal node split")
    void shouldPreserveKeysAfterInternalSplit() {
        assertEquals(3, ArbreB.M);

        insertSequentialEntries(5);

        verifySequentialEntries(5);
    }

    @Test
    @DisplayName("Missing keys return null after node splits")
    void shouldReturnNullForMissingKeysAfterSplits() {
        tree.ajouter("B", "2");
        tree.ajouter("C", "3");
        tree.ajouter("E", "5");
        tree.ajouter("G", "7");
        tree.ajouter("I", "9");

        assertNull(tree.recherche("A"));
        assertNull(tree.recherche("D"));
        assertNull(tree.recherche("Z"));
    }

    // ----------------- Helper Methods -----------------

    /**
     * Inserts indexed key-value pairs in ascending index order.
     *
     * @param count the number of entries to insert
     */
    private void insertSequentialEntries(int count) {
        for (int i = 0; i < count; i++) {
            tree.ajouter("Key" + i, "Value" + i);
        }
    }

    /**
     * Verifies that every indexed key returns its associated value.
     *
     * @param count the number of entries to verify
     */
    private void verifySequentialEntries(int count) {
        for (int i = 0; i < count; i++) {
            assertEquals("Value" + i, tree.recherche("Key" + i));
        }
    }
}
