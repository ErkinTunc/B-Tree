
package btree;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import btree.BTree;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.TreeMap;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BTreeRandomizedTest {

    private static final long SEED = 42L;
    private static final int OPERATION_COUNT = 10_000;
    private static final int MIN_KEY = 1_000;
    private static final int MAX_KEY = 1_999;

    private BTree tree;
    private TreeMap<String, String> reference;

    // ----------------- Setup -----------------

    @BeforeEach
    void setUp() {
        tree = new BTree();
        reference = new TreeMap<>();
    }

    // ----------------- Randomized Tests -----------------

    @Test
    @DisplayName("Tree matches TreeMap across 10,000 seeded randomized operations")
    void shouldMatchTreeMapAcrossRandomizedOperations() {
        Random random = new Random(SEED);

        for (int i = 0; i < OPERATION_COUNT; i++) {
            int operation = random.nextInt(4);
            int first = random.nextInt(MIN_KEY, MAX_KEY + 1);

            String key = "Key" + first;
            String message = "Seed: " + SEED + ", operation: " + i;

            if (operation < 2) {
                insertAndVerify(key, "Value" + i, message);
            } else if (operation == 2) {
                verifyExactSearch(key, message);
            } else {
                int second = random.nextInt(MIN_KEY, MAX_KEY + 1);
                verifyRangeSearch(first, second, message);
            }
        }

        verifyAllKeys();
        verifyRangeSearch(MIN_KEY, MAX_KEY, "Final range verification");
    }

    // ----------------- Helper Methods -----------------

    /**
     * Inserts or updates an entry in both data structures
     * and verifies its associated value.
     *
     * @param key     the key to insert or update
     * @param value   the associated value
     * @param message the assertion failure message
     */
    private void insertAndVerify(String key, String value, String message) {
        reference.put(key, value);
        tree.insert(key, value);

        verifyExactSearch(key, message);
    }

    /**
     * Verifies that an exact search returns the same result
     * as the reference TreeMap, including missing keys.
     *
     * @param key     the key to search for
     * @param message the assertion failure message
     */
    private void verifyExactSearch(String key, String message) {
        assertEquals(reference.get(key), tree.search(key), message);
    }

    /**
     * Compares range search results against the reference TreeMap.
     * Both boundaries are inclusive, regardless of their initial order.
     *
     * @param first   the first range boundary
     * @param second  the second range boundary
     * @param message the assertion failure message
     */
    private void verifyRangeSearch(int first, int second, String message) {
        String min = "Key" + Math.min(first, second);
        String max = "Key" + Math.max(first, second);

        List<String> expected = new ArrayList<>(reference.subMap(min, true, max, true).values());

        assertEquals(expected, tree.searchIntervalle(min, max), message);
    }

    /**
     * Verifies every possible key against the reference TreeMap
     * after the randomized operations are completed.
     */
    private void verifyAllKeys() {
        for (int i = MIN_KEY; i <= MAX_KEY; i++) {
            String key = "Key" + i;
            verifyExactSearch(key, key);
        }
    }

}
