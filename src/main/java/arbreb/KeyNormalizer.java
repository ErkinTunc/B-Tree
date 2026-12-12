
package arbreb;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Normalizes keys for case-insensitive and accent-insensitive searches.
 */
final class KeyNormalizer {

    // ----------------- Constructor -----------------

    private KeyNormalizer() {
    }

    // ----------------- Normalization -----------------

    /**
     * Converts a key to lowercase independently of the system locale
     * and removes Unicode combining marks.
     *
     * @param key the key to normalize
     * @return the normalized key
     * @throws NullPointerException if the key is null
     */
    static String normalize(String key) {
        String lowercaseKey = key.toLowerCase(Locale.ROOT);

        return Normalizer.normalize(lowercaseKey, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
    }
}
