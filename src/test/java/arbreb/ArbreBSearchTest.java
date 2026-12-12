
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

        assertEquals(2, result.size());
        assertTrue(result.contains("69"));
        assertTrue(result.contains("75"));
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
}
