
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

        assertEquals("75000", tree.recherche("Paris"));

        assertEquals(
                List.of("75000"),
                tree.rechercheIntervalle("Paris", "Paris"));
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

        assertEquals("1", tree.recherche("A"));

        assertEquals(
                List.of("1"),
                tree.rechercheIntervalle("A", "A"));
    }
}
