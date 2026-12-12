
package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BTreePrinterTest {

    // ----------------- Fields -----------------

    private BTree tree;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree(3);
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
        String result = captureOutput(tree::prettyPrint);

        assertEquals("ROOT LEAF []" + System.lineSeparator(), result);
    }

    // ----------------- Tree Structure Tests -----------------

    @Test
    @DisplayName("Printing a single leaf displays its sorted keys")
    void shouldPrintSingleLeaf() {
        tree.insert("B", "2");
        tree.insert("A", "1");

        String result = captureOutput(tree::prettyPrint);

        assertEquals("ROOT LEAF [A, B]" + System.lineSeparator(), result);
    }

    @Test
    @DisplayName("Printing a multi-level tree displays its complete structure")
    void shouldPrintMultiLevelTree() {
        tree.insert("A", "1");
        tree.insert("B", "2");
        tree.insert("C", "3");
        tree.insert("D", "4");
        tree.insert("E", "5");

        String expected = String.join(System.lineSeparator(),
                "ROOT NODE [C]",
                "|-- NODE [B]",
                "|   |-- LEAF [A]",
                "|   \\-- LEAF [B]",
                "\\-- NODE [D]",
                "    |-- LEAF [C]",
                "    \\-- LEAF [D, E]",
                "");

        String result = captureOutput(tree::prettyPrint);

        assertEquals(expected, result);
    }

    // ----------------- Helper Methods -----------------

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
