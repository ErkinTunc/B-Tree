
package btree;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BTreeConfigurationTest {

    // ----------------- Constants -----------------

    private static final int KEY_COUNT = 100;

    // ----------------- Default Configuration -----------------

    @Test
    @DisplayName("Default configuration supports insertion and search")
    void shouldSupportDefaultConfiguration() {
        BTree tree = new BTree();

        tree.insert("Paris", "75");

        assertEquals("75", tree.search("Paris"));
    }

    // ----------------- Valid Configuration -----------------

    @ParameterizedTest
    @ValueSource(ints = {3, 4, 5, 16, 128})
    @DisplayName("Tree supports different split thresholds")
    void shouldSupportDifferentSplitThresholds(int splitThreshold) {
        BTree tree = new BTree(splitThreshold);

        for (int i = 0; i < KEY_COUNT; i++) {
            tree.insert("Key" + i, "Value" + i);
        }

        for (int i = 0; i < KEY_COUNT; i++) {
            assertEquals("Value" + i, tree.search("Key" + i));
        }
    }

    // ----------------- Invalid Configuration -----------------

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 1, 2})
    @DisplayName("Split thresholds below three are rejected")
    void shouldRejectInvalidSplitThresholds(int splitThreshold) {
        assertThrows(IllegalArgumentException.class, () -> new BTree(splitThreshold));
    }

    // ----------------- Instance Independence -----------------

    @Test
    @DisplayName("Trees with different configurations remain independent")
    void shouldKeepTreeInstancesIndependent() {
        BTree smallTree = new BTree(3);
        BTree largeTree = new BTree(128);

        for (int i = 0; i < KEY_COUNT; i++) {
            smallTree.insert("Key" + i, "Small" + i);
            largeTree.insert("Key" + i, "Large" + i);
        }

        for (int i = 0; i < KEY_COUNT; i++) {
            assertEquals("Small" + i, smallTree.search("Key" + i));
            assertEquals("Large" + i, largeTree.search("Key" + i));
        }

        smallTree.insert("ExclusiveKey", "SmallOnly");

        assertEquals("SmallOnly", smallTree.search("ExclusiveKey"));
        assertNull(largeTree.search("ExclusiveKey"));
    }
}
