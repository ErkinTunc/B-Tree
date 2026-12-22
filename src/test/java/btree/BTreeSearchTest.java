package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    @DisplayName("A null search key returns null while the root is a leaf")
    void shouldReturnNullForNullKeyBeforeRootSplit() {
        assertNull(tree.search(null));

        tree.insert("A", "1");
        assertNull(tree.search(null));
    }

    @Test
    @DisplayName("A null search key throws when a root separator must be compared")
    void shouldThrowForNullKeyAfterRootSplit() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");

        assertThrows(NullPointerException.class,
                () -> tree.search(null));
    }

    // ----------------- Range Search Tests -----------------

    @Test
    @DisplayName("Range search on an empty tree returns an empty list")
    void shouldReturnEmptyListForRangeOnEmptyTree() {
        assertTrue(tree.rangeSearch("A", "Z").isEmpty());
    }

    @Test
    @DisplayName("Range search returns values within the given boundaries")
    void shouldFindValuesWithinRange() {
        tree.insert("Lyon", "69");
        tree.insert("Paris", "75");

        List<String> result = tree.rangeSearch("Lyon", "Paris");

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

        List<String> result = tree.rangeSearch("B", "F");

        assertEquals(List.of("2", "3", "4", "5", "6"), result);
    }

    @Test
    @DisplayName("Range search returns an empty list when no keys match")
    void shouldReturnEmptyListForUnmatchedRange() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("E", "5");
        tree.insert("F", "6");

        List<String> result = tree.rangeSearch("C", "D");

        assertTrue(result.isEmpty());
    }

    @Test
    @DisplayName("Reversed range boundaries return no matches across multiple leaves")
    void shouldReturnEmptyListForReversedRange() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");
        tree.insert("E", "5");

        assertTrue(tree.rangeSearch("D", "B").isEmpty());
    }

    @Test
    @DisplayName("Null range boundaries on an empty tree return an empty list")
    void shouldReturnEmptyListForNullBoundariesOnEmptyTree() {
        assertTrue(tree.rangeSearch(null, "Z").isEmpty());
        assertTrue(tree.rangeSearch("A", null).isEmpty());
    }

    @Test
    @DisplayName("Comparing null range boundaries in a populated tree throws")
    void shouldThrowWhenComparingNullRangeBoundaries() {
        tree.insert("B", "2");

        assertThrows(NullPointerException.class,
                () -> tree.rangeSearch(null, "Z"));
        assertThrows(NullPointerException.class,
                () -> tree.rangeSearch("A", null));
    }

    // ----------------- Legacy API Compatibility Tests -----------------

    @Test
    @SuppressWarnings("deprecation")
    @DisplayName("The legacy range search alias preserves inclusive range results")
    void shouldPreserveLegacyRangeSearchResults() {
        for (String key : List.of("A", "B", "C", "D", "E")) {
            tree.insert(key, "Value" + key);
        }

        assertEquals(List.of("ValueB", "ValueC", "ValueD"), tree.searchIntervalle("B", "D"));
        assertEquals(tree.rangeSearch("B", "D"), tree.searchIntervalle("B", "D"));
        assertEquals(tree.rangeSearch("D", "B"), tree.searchIntervalle("D", "B"));
        assertEquals(tree.rangeSearch("X", "Z"), tree.searchIntervalle("X", "Z"));
    }

    @Test
    @SuppressWarnings("deprecation")
    @DisplayName("The legacy range search alias preserves empty-tree and null-boundary behavior")
    void shouldPreserveLegacyRangeSearchEdgeCases() {
        assertTrue(tree.searchIntervalle("A", "Z").isEmpty());
        assertTrue(tree.searchIntervalle(null, "Z").isEmpty());
        assertTrue(tree.searchIntervalle("A", null).isEmpty());

        tree.insert("B", "2");

        assertThrows(NullPointerException.class, () -> tree.searchIntervalle(null, "Z"));
        assertThrows(NullPointerException.class, () -> tree.searchIntervalle("A", null));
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
    @DisplayName("Normalized prefix search finds matching keys in original-key order across multiple leaves")
    void shouldFindPrefixMatchesAcrossMultipleLeaves() {
        tree.insert("Évry", "91");
        tree.insert("Paris", "75");
        tree.insert("Evreux", "27");
        tree.insert("Lyon", "69");
        tree.insert("evian", "74");
        tree.insert("Écully", "69");
        tree.insert("Bordeaux", "33");

        List<String> result = tree.prefixSearch("é");
        List<String> expected = List.of(
                "Evreux -> 27",
                "evian -> 74",
                "Écully -> 69",
                "Évry -> 91");

        assertEquals(expected, result);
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

    @Test
    @DisplayName("An empty prefix returns all distinct original keys in sorted order")
    void shouldReturnAllEntriesForEmptyPrefix() {
        tree.insert("École", "1");
        tree.insert("ecole", "2");
        tree.insert("Ecole", "3");
        tree.insert("Paris", "4");

        assertEquals(
                List.of("Ecole -> 3", "Paris -> 4", "ecole -> 2", "École -> 1"),
                tree.prefixSearch(""));
    }

    @Test
    @DisplayName("A null prefix throws even on an empty tree")
    void shouldThrowForNullPrefix() {
        assertThrows(NullPointerException.class,
                () -> tree.prefixSearch(null));

        tree.insert("A", "1");

        assertThrows(NullPointerException.class,
                () -> tree.prefixSearch(null));
    }
}