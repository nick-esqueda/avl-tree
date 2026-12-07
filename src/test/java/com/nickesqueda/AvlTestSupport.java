package com.nickesqueda;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;

/**
 * Helpers for inspecting an {@link AvlTree}'s internal structure from tests.
 *
 * <p>Shapes are written in a compact pre-order notation: a leaf is just its value, an inner node
 * is {@code value(left,right)}, and a missing child is {@code -}. For example, {@code
 * "3(2(1,-),4)"} is 3 with children 2 and 4, where 2 has only a left child, 1.
 */
final class AvlTestSupport {
  private static final int MAX_RENDERED_HEIGHT = 7;

  private AvlTestSupport() {}

  // ---- building ----

  @SafeVarargs
  static <T extends Comparable<T>> AvlTree<T> treeOf(T... values) {
    AvlTree<T> tree = new AvlTree<>();
    for (T value : values) {
      tree.insert(value);
    }
    return tree;
  }

  // ---- inspecting ----

  static <T extends Comparable<T>> List<T> inOrder(AvlTree<T> tree) {
    List<T> values = new ArrayList<>();
    collectInOrder(tree.getRoot(), values, identitySet());
    return values;
  }

  /** Height measured by walking the tree, independent of the stored {@code height} fields. */
  static <T extends Comparable<T>> int heightOf(AvlTree<T> tree) {
    return measureHeight(tree.getRoot(), identitySet());
  }

  static <T extends Comparable<T>> String shapeOf(AvlTree<T> tree) {
    TreeNode<T> root = tree.getRoot();
    return root == null ? "-" : shapeOf(root, identitySet());
  }

  // ---- asserting ----

  static <T extends Comparable<T>> void assertShape(String expected, AvlTree<T> tree) {
    assertEquals(expected, shapeOf(tree), () -> "tree shape\n" + render(tree));
    assertValidAvl(tree);
  }

  /** Asserts the tree is a valid AVL tree holding exactly {@code expected}, in any order. */
  @SafeVarargs
  @SuppressWarnings("varargs")
  static <T extends Comparable<T>> void assertContents(AvlTree<T> tree, T... expected) {
    assertContents(tree, Arrays.asList(expected), "");
  }

  static <T extends Comparable<T>> void assertContents(
      AvlTree<T> tree, List<T> expected, String context) {
    assertValidAvl(tree, context);
    List<T> sorted = new ArrayList<>(expected);
    Collections.sort(sorted);
    assertEquals(sorted, inOrder(tree), () -> context + "\nin-order contents\n" + render(tree));
  }

  static <T extends Comparable<T>> void assertValidAvl(AvlTree<T> tree) {
    assertValidAvl(tree, "");
  }

  /**
   * Asserts every AVL invariant: values are in BST order, each stored height matches the real
   * height, and every node's subtrees differ in height by at most one.
   *
   * <p>Ordering allows equal values on either side, since a rotation can move a duplicate to the
   * left of an equal value.
   */
  static <T extends Comparable<T>> void assertValidAvl(AvlTree<T> tree, String context) {
    List<String> problems = new ArrayList<>();
    Set<TreeNode<?>> visited = identitySet();
    checkSubtree(tree.getRoot(), problems, visited);

    boolean hasCycle = problems.stream().anyMatch(problem -> problem.startsWith("cycle"));
    if (!hasCycle) {
      List<T> values = inOrder(tree);
      for (int i = 1; i < values.size(); i++) {
        if (values.get(i - 1).compareTo(values.get(i)) > 0) {
          problems.add("out of order: " + values.get(i - 1) + " comes before " + values.get(i));
        }
      }
    }

    if (!problems.isEmpty()) {
      fail(context + "\nAVL invariants violated:\n  " + String.join("\n  ", problems) + "\n" + render(tree));
    }
  }

  // ---- internals ----

  private static <T extends Comparable<T>> int checkSubtree(
      TreeNode<T> node, List<String> problems, Set<TreeNode<?>> visited) {
    if (node == null) {
      return 0;
    }
    if (!visited.add(node)) {
      problems.add("cycle: node " + node.getValue() + " is reachable more than once");
      return 0;
    }

    int leftHeight = checkSubtree(node.getLeft(), problems, visited);
    int rightHeight = checkSubtree(node.getRight(), problems, visited);
    int actualHeight = 1 + Math.max(leftHeight, rightHeight);

    if (node.getHeight() != actualHeight) {
      problems.add(
          "node %s: stored height %d, actual height %d"
              .formatted(node.getValue(), node.getHeight(), actualHeight));
    }
    if (Math.abs(leftHeight - rightHeight) > 1) {
      problems.add(
          "node %s: unbalanced (left height %d, right height %d)"
              .formatted(node.getValue(), leftHeight, rightHeight));
    }
    return actualHeight;
  }

  private static <T extends Comparable<T>> void collectInOrder(
      TreeNode<T> node, List<T> values, Set<TreeNode<?>> visited) {
    if (node == null || !visited.add(node)) {
      return;
    }
    collectInOrder(node.getLeft(), values, visited);
    values.add(node.getValue());
    collectInOrder(node.getRight(), values, visited);
  }

  private static <T extends Comparable<T>> int measureHeight(
      TreeNode<T> node, Set<TreeNode<?>> visited) {
    if (node == null || !visited.add(node)) {
      return 0;
    }
    return 1 + Math.max(measureHeight(node.getLeft(), visited), measureHeight(node.getRight(), visited));
  }

  private static <T extends Comparable<T>> String shapeOf(
      TreeNode<T> node, Set<TreeNode<?>> visited) {
    if (node == null) {
      return "-";
    }
    if (!visited.add(node)) {
      return "<cycle:" + node.getValue() + ">";
    }
    if (node.getLeft() == null && node.getRight() == null) {
      return String.valueOf(node.getValue());
    }
    return node.getValue()
        + "("
        + shapeOf(node.getLeft(), visited)
        + ","
        + shapeOf(node.getRight(), visited)
        + ")";
  }

  /**
   * Renders the tree for failure messages, unless a cycle would make rendering loop forever or the
   * tree is too tall to draw (the renderer's width doubles with every level).
   */
  private static <T extends Comparable<T>> String render(AvlTree<T> tree) {
    List<String> problems = new ArrayList<>();
    checkSubtree(tree.getRoot(), problems, identitySet());
    if (problems.stream().anyMatch(problem -> problem.startsWith("cycle"))) {
      return "(not rendered: tree has a cycle)";
    }

    int height = heightOf(tree);
    if (height > MAX_RENDERED_HEIGHT) {
      return "(not rendered: height " + height + " is too tall to draw)";
    }
    return tree.toString();
  }

  private static Set<TreeNode<?>> identitySet() {
    return Collections.newSetFromMap(new IdentityHashMap<>());
  }
}
