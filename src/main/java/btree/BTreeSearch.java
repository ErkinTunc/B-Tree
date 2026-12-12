
package btree;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides exact, range and normalized prefix searches
 * over the tree structure.
 */
final class BTreeSearch {

    // ----------------- Constructor -----------------

    private BTreeSearch() {
    }

    // ----------------- Exact Search -----------------

    /**
     * Finds the value associated with an exact key.
     *
     * @param node the current subtree root
     * @param key  the key to search for
     * @return the associated value, or null if absent
     */
    static String exact(Node node, String key) {
        if (node.isLeaf) {
            for (int i = 0; i < node.keyCount; i++) {
                if (node.keys[i].equals(key)) {
                    return node.values[i];
                }
            }

            return null;
        }

        int childIndex = node.findChildIndex(key);
        return exact(node.children[childIndex], key);
    }

    // ----------------- Range Search -----------------

    /**
     * Returns values within an inclusive key range.
     *
     * @param root the tree root
     * @param min  the lower boundary
     * @param max  the upper boundary
     * @return matching values ordered by key
     */
    static List<String> range(Node root, String min, String max) {
        List<String> result = new ArrayList<>();
        collectRangeMatches(root, min, max, result);
        return result;
    }

    /**
     * Collects matching values while skipping irrelevant subtrees.
     *
     * @param node   the current node
     * @param min    the lower boundary
     * @param max    the upper boundary
     * @param result the accumulated matching values
     */
    private static void collectRangeMatches(Node node, String min, String max, List<String> result) {
        if (isOutsideRange(node, min, max)) {
            return;
        }

        if (node.isLeaf) {
            for (int i = 0; i < node.keyCount; i++) {
                if (isWithinRange(node.keys[i], min, max)) {
                    result.add(node.values[i]);
                }
            }

            return;
        }

        for (int i = 0; i <= node.keyCount; i++) {
            collectRangeMatches(node.children[i], min, max, result);
        }
    }

    /**
     * Checks whether a subtree can be excluded using its range metadata.
     * Missing metadata prevents pruning.
     *
     * @param node the subtree to inspect
     * @param min  the lower boundary
     * @param max  the upper boundary
     * @return true if the subtree cannot contain matching keys
     */
    private static boolean isOutsideRange(Node node, String min, String max) {
        if (node.minKey == null || node.maxKey == null) {
            return false;
        }

        return node.maxKey.compareTo(min) < 0 || node.minKey.compareTo(max) > 0;
    }

    /**
     * Checks whether a key belongs to an inclusive range.
     *
     * @param key the key to check
     * @param min the lower boundary
     * @param max the upper boundary
     * @return true if the key is within the range
     */
    private static boolean isWithinRange(String key, String min, String max) {
        return key.compareTo(min) >= 0 && key.compareTo(max) <= 0;
    }

    // ----------------- Prefix Search -----------------

    /**
     * Finds entries matching a prefix, ignoring case and accents.
     *
     * @param root   the tree root
     * @param prefix the prefix to search for
     * @return matching entries formatted as "key -> value"
     */
    static List<String> prefix(Node root, String prefix) {
        List<String> result = new ArrayList<>();
        String normalizedPrefix = KeyNormalizer.normalize(prefix);

        collectPrefixMatches(root, normalizedPrefix, result);
        return result;
    }

    /**
     * Collects entries whose normalized keys match the prefix.
     * All leaves must be visited because normalization may change
     * the natural ordering of keys.
     *
     * @param node             the current node
     * @param normalizedPrefix the normalized search prefix
     * @param result           the accumulated matching entries
     */
    private static void collectPrefixMatches(Node node, String normalizedPrefix, List<String> result) {
        if (node == null) {
            return;
        }

        if (node.isLeaf) {
            for (int i = 0; i < node.keyCount; i++) {
                String key = node.keys[i];
                String normalizedKey = KeyNormalizer.normalize(key);

                if (normalizedKey.startsWith(normalizedPrefix)) {
                    result.add(key + " -> " + node.values[i]);
                }
            }

            return;
        }

        for (int i = 0; i <= node.keyCount; i++) {
            collectPrefixMatches(node.children[i], normalizedPrefix, result);
        }
    }
}
