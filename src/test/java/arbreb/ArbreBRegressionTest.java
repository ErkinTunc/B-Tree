
package arbreb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ArbreBRegressionTest {

    private ArbreB tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new ArbreB();
    }

    // ----------------- Duplicate Key Tests -----------------

    @Test
    @DisplayName("Duplicate key insertion replaces the existing value")
    void shouldReplaceValueForDuplicateKey() {
        tree.ajouter("Paris", "75");
        tree.ajouter("Paris", "75000");

        verifySingleEntry("Paris", "75000");
    }

    @Test
    @DisplayName("Duplicate key insertion replaces the existing value after splits")
    void shouldReplaceDuplicateKeyAfterSplits() {
        tree.ajouter("A", "1");
        tree.ajouter("B", "2");
        tree.ajouter("C", "3");
        tree.ajouter("D", "4");
        tree.ajouter("E", "5");

        tree.ajouter("C", "30");

        verifySingleEntry("C", "30");
    }

    // ----------------- Range Metadata Tests -----------------

    @Test
    @DisplayName("Range search finds a new minimum after insertion without a split")
    void shouldUpdateRangeMetadataAfterInsertion() {
        tree.ajouter("B", "2");
        tree.ajouter("C", "3");
        tree.ajouter("D", "4");
        tree.ajouter("E", "5");

        // Insert a new minimum without triggering a child split.
        tree.ajouter("A", "1");

        verifySingleEntry("A", "1");
    }

    @Test
    @DisplayName("Range search finds a new maximum after insertion")
    void shouldUpdateMaximumMetadataAfterInsertion() {
        tree.ajouter("D", "4");
        tree.ajouter("C", "3");
        tree.ajouter("B", "2");
        tree.ajouter("A", "1");

        tree.ajouter("E", "5");

        verifySingleEntry("E", "5");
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
        assertEquals(expectedValue, tree.recherche(key));
        assertEquals(List.of(expectedValue), tree.rechercheIntervalle(key, key));
    }
}
