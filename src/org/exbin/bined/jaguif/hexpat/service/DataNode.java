package org.exbin.bined.jaguif.hexpat.service;

import javax.swing.tree.DefaultMutableTreeNode;
import org.exbin.bined.jaguif.hexpat.service.hexpat.PatternNode;
import org.jspecify.annotations.Nullable;
import org.jspecify.annotations.NullMarked;

/**
 * HexPat processing node.
 */
@NullMarked
public class DataNode extends DefaultMutableTreeNode {

    protected PatternNode node;

    public DataNode(PatternNode node) {
        this.node = node;

        if (!node.isLeaf()) {
            for (PatternNode patternNode : node.children) {
                add(new DataNode(patternNode));
            }
        }
    }

    @Nullable
    public Object getValue() {
        return node.value;
    }

    public String getName() {
        return node.name;
    }

    @Override
    public String toString() {
        return "<html>" + node.name + " : " + node.typeName + "   " + (node.display == null ? "" : node.display)
                + "   <span style=\"color: green\">@0x" + Long.toHexString(node.offset).toUpperCase() + "</span> +" + node.size
                + (node.comment != null ? "   // " + node.comment : "") + "</html>";
    }

    @Nullable
    public Integer posStart() {
        return (int) node.offset;
    }

    @Nullable
    public Integer posEnd() {
        return (int) (node.offset + node.size);
    }

    @Override
    public boolean isLeaf() {
        return node.isLeaf();
    }

    public static boolean isImmediate(Object value, Class<?> cl) {
        return cl.isPrimitive()
                || value instanceof Byte
                || value instanceof Short
                || value instanceof Integer
                || value instanceof Long
                || value instanceof Float
                || value instanceof Double
                || value instanceof String
                || value instanceof Boolean
                || value instanceof byte[];
    }

    public interface FinishListener {

        void processingFinished();
    }
}
