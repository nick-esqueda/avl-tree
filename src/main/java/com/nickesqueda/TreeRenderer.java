package com.nickesqueda;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.ObjIntConsumer;

/**
 * Renders a binary tree as text, level by level, with each node centered above its children:
 *
 * <pre>
 *       8
 *    ┌──┴──┐
 *    4     12
 *  ┌─┴┐  ┌─┴┐
 *  2  6  10 14
 * </pre>
 *
 * <p>Every position at a given depth gets an equal-width slot, so a missing child leaves a gap
 * instead of shifting its neighbors out of alignment.
 */
final class TreeRenderer<T extends Comparable<T>> {
  private static final String EMPTY_TREE = "(empty)";
  private static final int LABEL_PADDING = 1;

  private static final char HORIZONTAL = '─';
  private static final char LEFT_CORNER = '┌';
  private static final char RIGHT_CORNER = '┐';
  private static final char JOIN_BOTH = '┴';
  private static final char JOIN_LEFT_ONLY = '┘';
  private static final char JOIN_RIGHT_ONLY = '└';

  /** Each level holds one entry per slot, with null placeholders for missing nodes. */
  private final List<List<TreeNode<T>>> levels;
  private final int width;

  TreeRenderer(TreeNode<T> root) {
    this.levels = collectLevels(root);
    this.width = rowWidth();
  }

  String render() {
    if (levels.isEmpty()) {
      return EMPTY_TREE;
    }

    List<String> lines = new ArrayList<>();
    for (int depth = 0; depth < levels.size(); depth++) {
      lines.add(renderLabels(depth));
      if (!isDeepestLevel(depth)) {
        lines.add(renderBranches(depth));
      }
    }
    return String.join("\n", lines);
  }

  // ---- rows ----

  private String renderLabels(int depth) {
    Row row = new Row(width);
    forEachNode(depth, (node, index) -> row.writeCentered(label(node), centerOf(depth, index)));
    return row.toString();
  }

  private String renderBranches(int depth) {
    Row row = new Row(width);
    forEachNode(depth, (node, index) -> drawBranches(row, node, depth, index));
    return row.toString();
  }

  private void drawBranches(Row row, TreeNode<T> node, int depth, int index) {
    boolean hasLeft = node.getLeft() != null;
    boolean hasRight = node.getRight() != null;
    if (!hasLeft && !hasRight) {
      return;
    }

    int parent = centerOf(depth, index);
    int leftEnd = hasLeft ? centerOf(depth + 1, 2 * index) : parent;
    int rightEnd = hasRight ? centerOf(depth + 1, 2 * index + 1) : parent;

    row.fill(leftEnd, rightEnd, HORIZONTAL);
    if (hasLeft) {
      row.put(leftEnd, LEFT_CORNER);
    }
    if (hasRight) {
      row.put(rightEnd, RIGHT_CORNER);
    }
    row.put(parent, junction(hasLeft, hasRight));
  }

  private static char junction(boolean hasLeft, boolean hasRight) {
    if (hasLeft && hasRight) {
      return JOIN_BOTH;
    }
    return hasLeft ? JOIN_LEFT_ONLY : JOIN_RIGHT_ONLY;
  }

  // ---- layout ----

  /** Slots halve in width at each level down, so a node's children sit under its two halves. */
  private int centerOf(int depth, int index) {
    int slotWidth = width >> depth;
    return index * slotWidth + slotWidth / 2;
  }

  /** Wide enough for the deepest level to give every slot room for the longest label. */
  private int rowWidth() {
    if (levels.isEmpty()) {
      return 0;
    }
    int cellWidth = maxLabelWidth() + LABEL_PADDING;
    return cellWidth << (levels.size() - 1);
  }

  private int maxLabelWidth() {
    return levels.stream()
        .flatMap(List::stream)
        .filter(Objects::nonNull)
        .mapToInt(node -> label(node).length())
        .max()
        .orElse(0);
  }

  private boolean isDeepestLevel(int depth) {
    return depth == levels.size() - 1;
  }

  // ---- traversal ----

  private List<List<TreeNode<T>>> collectLevels(TreeNode<T> root) {
    List<List<TreeNode<T>>> result = new ArrayList<>();
    List<TreeNode<T>> level = Collections.singletonList(root);
    while (level.stream().anyMatch(Objects::nonNull)) {
      result.add(level);
      level = childrenOf(level);
    }
    return result;
  }

  private List<TreeNode<T>> childrenOf(List<TreeNode<T>> level) {
    List<TreeNode<T>> children = new ArrayList<>(level.size() * 2);
    for (TreeNode<T> node : level) {
      children.add(node == null ? null : node.getLeft());
      children.add(node == null ? null : node.getRight());
    }
    return children;
  }

  private void forEachNode(int depth, ObjIntConsumer<TreeNode<T>> action) {
    List<TreeNode<T>> level = levels.get(depth);
    for (int index = 0; index < level.size(); index++) {
      TreeNode<T> node = level.get(index);
      if (node != null) {
        action.accept(node, index);
      }
    }
  }

  private String label(TreeNode<T> node) {
    return String.valueOf(node.getValue()) + "(" + node.getHeight() + ")";
  }

  /** A fixed-width line of text that starts blank and is drawn on by column. */
  private static final class Row {
    private final char[] chars;

    Row(int width) {
      this.chars = new char[width];
      Arrays.fill(chars, ' ');
    }

    void put(int column, char c) {
      chars[column] = c;
    }

    /** Fills columns {@code from} through {@code to}, inclusive. */
    void fill(int from, int to, char c) {
      Arrays.fill(chars, from, to + 1, c);
    }

    void writeCentered(String text, int center) {
      int start = center - (text.length() - 1) / 2;
      text.getChars(0, text.length(), chars, start);
    }

    @Override
    public String toString() {
      return new String(chars).stripTrailing();
    }
  }
}
