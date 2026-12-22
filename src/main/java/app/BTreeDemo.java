
package app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

import btree.BTree;
import visualization.BTreePrinter;

/**
 * Demonstrates the public B-tree API using sample entries
 * and the communes dataset.
 */
public final class BTreeDemo {

    // ----------------- Constants -----------------

    private static final Path DATASET_PATH = Path.of("data", "communes.txt");
    private static final int DISPLAY_LIMIT = 10;

    // Half-Life inspired terminal colors.
    private static final String ORANGE = "\u001B[38;2;255;102;0m";
    private static final String GREEN = "\u001B[38;2;153;204;51m";
    private static final String GRAY = "\u001B[38;2;160;160;160m";
    private static final String RESET = "\u001B[0m";

    // ----------------- Constructor -----------------

    private BTreeDemo() {
    }

    // ----------------- Demo Scenarios -----------------

    /**
     * Demonstrates insertion, node splitting and range search.
     */
    public static void runSimpleDemo() {
        BTree tree = new BTree();

        insertAndPrint(tree, "e", "eclat");
        insertAndPrint(tree, "a", "ajout");
        insertAndPrint(tree, "c", "coucou");
        insertAndPrint(tree, "b", "bouh");
        insertAndPrint(tree, "d", "doudou");
        insertAndPrint(tree, "h", "herbe");
        insertAndPrint(tree, "i", "iris");
        insertAndPrint(tree, "f", "flot");
        insertAndPrint(tree, "g", "girafe");

        printHeader("RANGE SEARCH [c, d]");
        System.out.println(tree.searchIntervalle("c", "d"));
    }

    /**
     * Demonstrates exact and prefix searches using the communes dataset.
     *
     * @throws IOException if the dataset cannot be loaded
     */
    public static void runCommunesDemo() throws IOException {
        BTree tree = new BTree();

        int recordCount = loadDataset(tree);

        printDatasetSummary(recordCount);
        runExactSearchDemo(tree);
        runPrefixSearchDemo(tree, "ch");
    }

    // ----------------- Dataset Loading -----------------

    /**
     * Loads dataset lines into the tree as keys with generated values.
     *
     * @param tree the destination tree
     * @return the number of records read
     * @throws IOException if the dataset cannot be opened
     */
    private static int loadDataset(BTree tree) throws IOException {
        if (!Files.exists(DATASET_PATH)) {
            throw new IOException("Dataset not found: " + DATASET_PATH.toAbsolutePath());
        }

        int recordCount = 0;

        try (Scanner scanner = new Scanner(DATASET_PATH, StandardCharsets.UTF_8)) {
            while (scanner.hasNextLine()) {
                String key = scanner.nextLine();

                tree.insert(key, "record-" + recordCount);
                recordCount++;
            }
        }

        return recordCount;
    }

    // ----------------- Search Demos -----------------

    /**
     * Demonstrates exact searches using predefined keys.
     *
     * @param tree the tree to search
     */
    private static void runExactSearchDemo(BTree tree) {
        printHeader("EXACT SEARCH");

        printExactResult("Chinon", tree.search("Chinon"));
        printExactResult("Mars", tree.search("Mars"));
    }

    /**
     * Demonstrates normalized prefix search.
     *
     * @param tree   the tree to search
     * @param prefix the search prefix
     */
    private static void runPrefixSearchDemo(BTree tree, String prefix) {
        List<String> results = tree.prefixSearch(prefix);

        printHeader("PREFIX SEARCH \"" + prefix + "\"");
        printPrefixResults(results);
    }

    // ----------------- Display Helpers -----------------

    /**
     * Prints the dataset path and number of records read.
     *
     * @param recordCount the number of records read
     */
    private static void printDatasetSummary(int recordCount) {
        printHeader("B-TREE INDEX");

        System.out.printf("%sDataset:%s %s%n", GRAY, RESET, DATASET_PATH);
        System.out.printf("%sRecords:%s %,d%n", GRAY, RESET, recordCount);
    }

    /**
     * Prints prefix matches up to the display limit.
     *
     * @param results the matching entries
     */
    private static void printPrefixResults(List<String> results) {
        if (results.isEmpty()) {
            System.out.println(GRAY + "No matches." + RESET);
            return;
        }

        int limit = Math.min(DISPLAY_LIMIT, results.size());

        for (int i = 0; i < limit; i++) {
            System.out.printf("%s%2d.%s %s%n", ORANGE, i + 1, RESET, results.get(i));
        }

        if (results.size() > limit) {
            System.out.printf("%s... %d more%s%n", GRAY, results.size() - limit, RESET);
        }
    }

    /**
     * Prints an exact search result.
     *
     * @param key   the searched key
     * @param value the associated value
     */
    private static void printExactResult(String key, String value) {
        System.out.printf("%s%-10s%s -> %s%n", GREEN, key, RESET, value);
    }

    /**
     * Inserts an entry and displays the resulting tree structure.
     *
     * @param tree  the destination tree
     * @param key   the key to insert
     * @param value the associated value
     */
    private static void insertAndPrint(BTree tree, String key, String value) {
        tree.insert(key, value);

        System.out.printf("%n%s[ INSERT %s ]%s%n", ORANGE, key, RESET);

        BTreePrinter.print(tree.snapshot());
    }

    /**
     * Prints a formatted section header.
     *
     * @param title the section title
     */
    private static void printHeader(String title) {
        System.out.printf("%n%s=== %s ===%s%n", ORANGE, title, RESET);
    }
}
