
package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BTreeToStringTest {

    // ----------------- Fields -----------------

    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree(3);
    }

    // ----------------- String Representation Tests -----------------

    @Test
    @DisplayName("An empty tree is represented as an empty leaf")
    void shouldRepresentEmptyTree() {
        assertEquals("Feuille()", tree.toString());
    }

    @Test
    @DisplayName("A leaf representation contains sorted key-value pairs")
    void shouldRepresentSingleLeaf() {
        tree.insert("B", "2");
        tree.insert("A", "1");

        assertEquals("Feuille(A: 1, B: 2)", tree.toString());
    }

    @Test
    @DisplayName("An internal node representation contains separators and children")
    void shouldRepresentInternalNode() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");

        String expected = "Noeud(Feuille(A: 1) | B | Feuille(B: 2) | C | Feuille(C: 3, D: 4))";

        assertEquals(expected, tree.toString());
    }
}
