
package arbreb;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArbreBSearchTest {

    private ArbreB tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new ArbreB();
    }

    // ----------------- Exact Search Tests -----------------

    @Test
    @DisplayName("Searching an empty tree returns null")
    void shouldReturnNullWhenTreeIsEmpty() {
        assertNull(tree.recherche("Paris"));
    }

    // ----------------- Range Search Tests -----------------

    @Test
    @DisplayName("Range search returns values within the given boundaries")
    void shouldFindValuesWithinRange() {
        tree.ajouter("Lyon", "69");
        tree.ajouter("Paris", "75");

        List<String> result = tree.rechercheIntervalle("Lyon", "Paris");

        verifyUnorderedMatches(List.of("69", "75"), result);
    }

    @Test
    @DisplayName("Range search returns values across multiple leaves")
    void shouldFindValuesAcrossMultipleLeaves() {
        tree.ajouter("A", "1");
        tree.ajouter("B", "2");
        tree.ajouter("C", "3");
        tree.ajouter("D", "4");
        tree.ajouter("E", "5");
        tree.ajouter("F", "6");
        tree.ajouter("G", "7");

        List<String> result = tree.rechercheIntervalle("B", "F");

        assertEquals(List.of("2", "3", "4", "5", "6"), result);
    }

    @Test
    @DisplayName("Range search returns an empty list when no keys match")
    void shouldReturnEmptyListForUnmatchedRange() {
        tree.ajouter("A", "1");
        tree.ajouter("B", "2");
        tree.ajouter("E", "5");
        tree.ajouter("F", "6");

        List<String> result = tree.rechercheIntervalle("C", "D");

        assertTrue(result.isEmpty());
    }

    // ----------------- Prefix Search Tests -----------------

    @Test
    @DisplayName("Prefix search ignores case and accents")
    void shouldIgnoreCaseAndAccentsInPrefixSearch() {
        tree.ajouter("Évry", "91");
        tree.ajouter("Paris", "75");

        List<String> expected = List.of("Évry -> 91");

        assertEquals(expected, tree.recherchePrefixe("e"));
        assertEquals(expected, tree.recherchePrefixe("E"));
    }

    @Test
    @DisplayName("Normalized prefix search finds matching keys across multiple leaves")
    void shouldFindPrefixMatchesAcrossMultipleLeaves() {
        tree.ajouter("Évry", "91");
        tree.ajouter("Paris", "75");
        tree.ajouter("Evreux", "27");
        tree.ajouter("Lyon", "69");
        tree.ajouter("evian", "74");
        tree.ajouter("Écully", "69");
        tree.ajouter("Bordeaux", "33");

        List<String> result = tree.recherchePrefixe("é");
        List<String> expected = List.of("Évry -> 91", "Evreux -> 27", "evian -> 74", "Écully -> 69");

        verifyUnorderedMatches(expected, result);
    }

    @Test
    @DisplayName("Prefix search returns an empty list when no keys match")
    void shouldReturnEmptyListForUnmatchedPrefix() {
        tree.ajouter("Paris", "75");
        tree.ajouter("Lyon", "69");
        tree.ajouter("Marseille", "13");

        List<String> result = tree.recherchePrefixe("xyz");

        assertTrue(result.isEmpty());
    }

    // ----------------- Helper Methods -----------------

    /**
     * Verifies that the result contains all expected distinct
     * elements without requiring a specific order.
     *
     * @param expected the expected elements, without duplicates
     * @param actual   the actual search results
     */
    private void verifyUnorderedMatches(List<String> expected, List<String> actual) {
        assertEquals(expected.size(), actual.size());

        for (String value : expected) {
            assertTrue(actual.contains(value), "Missing result: " + value);
        }
    }
}
