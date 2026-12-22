package visualization;

import btree.BTree;
import btree.NodeSnapshot;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BTreePrinterTest {

    // ----------------- Constants -----------------

    private static final int SPLIT_THRESHOLD = 3;

    // ----------------- Fields -----------------

    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree(SPLIT_THRESHOLD);
    }

    // ----------------- Empty Tree Tests -----------------

    @Test
    @DisplayName("Printing a null root displays an empty tree message")
    void shouldPrintNullRoot() {
        String result = captureOutput(() -> BTreePrinter.print(null));

        assertEquals("[empty tree]" + System.lineSeparator(), result);
    }

    @Test
    @DisplayName("Printing an empty tree displays an empty root leaf")
    void shouldPrintEmptyTree() {
        String result = captureOutput(() -> BTreePrinter.print(tree.snapshot()));

        assertEquals("ROOT LEAF []" + System.lineSeparator(), result);
    }

    // ----------------- Tree Structure Tests -----------------

    @Test
    @DisplayName("Printing a single leaf displays its sorted keys")
    void shouldPrintSingleLeaf() {
        tree.insert("B", "2");
        tree.insert("A", "1");

        String result = captureOutput(() -> BTreePrinter.print(tree.snapshot()));

        assertEquals("ROOT LEAF [A, B]" + System.lineSeparator(), result);
    }

    /**
     * Verifies the complete ASCII hierarchy after cascading splits,
     * including separator keys, indentation and branch connectors.
     */
    @Test
    @DisplayName("Printing a multi-level tree displays its complete structure")
    void shouldPrintMultiLevelTree() {
        insertFiveEntries();

        String expected = String.join(System.lineSeparator(),
                "ROOT NODE [C]",
                "|-- NODE [B]",
                "|   |-- LEAF [A]",
                "|   \\-- LEAF [B]",
                "\\-- NODE [D]",
                "    |-- LEAF [C]",
                "    \\-- LEAF [D, E]",
                "");

        String result = captureOutput(() -> BTreePrinter.print(tree.snapshot()));

        assertEquals(expected, result);
    }

    // ----------------- Compatibility Tests -----------------

    @Test
    @DisplayName("The legacy prettyPrint method preserves the external printer output")
    void shouldPreserveLegacyPrettyPrint() {
        insertFiveEntries();

        String expected = captureOutput(() -> BTreePrinter.print(tree.snapshot()));
        String actual = captureOutput(tree::prettyPrint);

        assertEquals(expected, actual);
    }

    // ----------------- Compact Representation Tests -----------------

    @Test
    @DisplayName("A null snapshot has the legacy null representation")
    void shouldFormatNullSnapshot() {
        assertEquals("null", BTreePrinter.formatCompact(null));
    }

    @Test
    @DisplayName("Compact formatting preserves a multi-level tree")
    void shouldFormatMultiLevelSnapshot() {
        insertFiveEntries();

        String expected = "Noeud(Noeud(Feuille(A: 1) | B | Feuille(B: 2)) | C | "
                + "Noeud(Feuille(C: 3) | D | Feuille(D: 4, E: 5)))";

        assertEquals(expected, BTreePrinter.formatCompact(tree.snapshot()));
        assertEquals(expected, tree.toString());
    }

    /**
     * Verifies that both presentation formats depend exclusively
     * on the captured snapshot rather than the current tree state.
     */
    @Test
    @DisplayName("Rendering a detached snapshot is independent of later tree changes")
    void shouldRenderDetachedSnapshot() {
        tree.insert("A", "1");
        NodeSnapshot snapshot = tree.snapshot();

        tree.insert("A", "Updated");
        tree.insert("B", "2");

        String output = captureOutput(() -> BTreePrinter.print(snapshot));

        assertEquals("ROOT LEAF [A]" + System.lineSeparator(), output);
        assertEquals("Feuille(A: 1)", BTreePrinter.formatCompact(snapshot));
    }

    // ----------------- Helper Methods -----------------

    private void insertFiveEntries() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");
        tree.insert("E", "5");
    }

    /**
     * Captures console output while preserving the original output stream.
     *
     * @param action the operation producing console output
     * @return the captured output
     */
    private String captureOutput(Runnable action) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();

        try (PrintStream capturedOut = new PrintStream(output, true, StandardCharsets.UTF_8)) {
            System.setOut(capturedOut);
            action.run();

            return output.toString(StandardCharsets.UTF_8);
        } finally {
            System.setOut(originalOut);
        }
    }
}