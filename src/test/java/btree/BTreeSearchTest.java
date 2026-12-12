
package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BTreeSearchTest {

    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree();
    }

    // ----------------- Exact Search Tests -----------------

    @Test
    @DisplayName("Searching an empty tree returns null")
    void shouldReturnNullWhenTreeIsEmpty() {
        assertNull(tree.search("Paris"));
    }

    // ----------------- Range Search Tests -----------------

    @Test
    @DisplayName("Range search on an empty tree returns an empty list")
    void shouldReturnEmptyListForRangeOnEmptyTree() {
        assertTrue(tree.searchIntervalle("A", "Z").isEmpty());
    }

    @Test
    @DisplayName("Range search returns values within the given boundaries")
    void shouldFindValuesWithinRange() {
        tree.insert("Lyon", "69");
        tree.insert("Paris", "75");

        List<String> result = tree.searchIntervalle("Lyon", "Paris");

        assertEquals(List.of("69", "75"), result);
    }

    @Test
    @DisplayName("Range search returns values across multiple leaves")
    void shouldFindValuesAcrossMultipleLeaves() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");
        tree.insert("E", "5");
        tree.insert("F", "6");
        tree.insert("G", "7");

        List<String> result = tree.searchIntervalle("B", "F");

        assertEquals(List.of("2", "3", "4", "5", "6"), result);
    }

    @Test
    @DisplayName("Range search returns an empty list when no keys match")
    void shouldReturnEmptyListForUnmatchedRange() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("E", "5");
        tree.insert("F", "6");

        List<String> result = tree.searchIntervalle("C", "D");

        assertTrue(result.isEmpty());
    }

    // ----------------- Prefix Search Tests -----------------

    @Test
    @DisplayName("Prefix search on an empty tree returns an empty list")
    void shouldReturnEmptyListForPrefixOnEmptyTree() {
        assertTrue(tree.prefixSearch("par").isEmpty());
    }

    @Test
    @DisplayName("Prefix search ignores case and accents")
    void shouldIgnoreCaseAndAccentsInPrefixSearch() {
        tree.insert("Évry", "91");
        tree.insert("Paris", "75");

        List<String> expected = List.of("Évry -> 91");

        assertEquals(expected, tree.prefixSearch("e"));
        assertEquals(expected, tree.prefixSearch("E"));
    }

    @Test
    @DisplayName("Normalized prefix search finds matching keys across multiple leaves")
    void shouldFindPrefixMatchesAcrossMultipleLeaves() {
        tree.insert("Évry", "91");
        tree.insert("Paris", "75");
        tree.insert("Evreux", "27");
        tree.insert("Lyon", "69");
        tree.insert("evian", "74");
        tree.insert("Écully", "69");
        tree.insert("Bordeaux", "33");

        List<String> result = tree.prefixSearch("é");
        List<String> expected = List.of("Évry -> 91", "Evreux -> 27", "evian -> 74", "Écully -> 69");

        verifyUnorderedMatches(expected, result);
    }

    @Test
    @DisplayName("Prefix search returns an empty list when no keys match")
    void shouldReturnEmptyListForUnmatchedPrefix() {
        tree.insert("Paris", "75");
        tree.insert("Lyon", "69");
        tree.insert("Marseille", "13");

        List<String> result = tree.prefixSearch("xyz");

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
