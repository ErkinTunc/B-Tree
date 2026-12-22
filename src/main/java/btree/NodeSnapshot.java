package btree;

import java.util.List;

/**
 * An immutable representation of a node and its descendants.
 * Only active entries are included; no mutable Node or array is exposed.
 *
 * @param isLeaf whether the node is a leaf
 * @param keys the active keys in their original order
 * @param values the values associated with leaf keys, empty for internal nodes
 * @param children the child snapshots, empty for leaves
 */
public record NodeSnapshot(boolean isLeaf, List<String> keys, List<String> values, List<NodeSnapshot> children) {

    /**
     * Defensively copies the supplied lists and validates the node shape.
     *
     * @throws NullPointerException if a list or any list element is null
     * @throws IllegalArgumentException if the number of values or children
     *                                  is incompatible with the node type
     */
    public NodeSnapshot {
        keys = List.copyOf(keys);
        values = List.copyOf(values);
        children = List.copyOf(children);

        if (isLeaf) {
            if (values.size() != keys.size() || !children.isEmpty()) {
                throw new IllegalArgumentException("Invalid leaf snapshot.");
            }
        } else if (!values.isEmpty() || children.size() != keys.size() + 1) {
            throw new IllegalArgumentException("Invalid internal node snapshot.");
        }
    }
}