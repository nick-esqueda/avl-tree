package com.nickesqueda;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Builds trees by hand so rendering is tested independently of {@link AvlTree}'s balancing. */
class TreeRendererTest {

  @Test
  void emptyTree() {
    assertEquals("(empty)", render(null));
  }

  @Test
  void avlTreeToStringDelegatesToRenderer() {
    assertEquals("(empty)", new AvlTree<Integer>().toString());
  }

  @Test
  void singleNode() {
    assertEquals(" 5(1)", render(leaf(5)));
  }

  @Test
  void bothChildren() {
    assertEquals(
        lines(
            "    2(2)",
            "  ┌──┴─┐",
            " 1(1) 3(1)"),
        render(node(2, 2, leaf(1), leaf(3))));
  }

  @Test
  void onlyLeftChild() {
    assertEquals(
        lines(
            "    2(2)",
            "  ┌──┘",
            " 1(1)"),
        render(node(2, 2, leaf(1), null)));
  }

  @Test
  void onlyRightChild() {
    assertEquals(
        lines(
            "    2(2)",
            "     └─┐",
            "      3(1)"),
        render(node(2, 2, null, leaf(3))));
  }

  @Test
  void missingNodesLeaveGapsWithoutShiftingNeighbors() {
    TreeNode<Integer> root = node(4, 3, node(2, 2, leaf(1), null), node(6, 2, null, leaf(7)));
    assertEquals(
        lines(
            "         4(3)",
            "     ┌────┴────┐",
            "    2(2)      6(2)",
            "  ┌──┘         └─┐",
            " 1(1)           7(1)"),
        render(root));
  }

  @Test
  void slotsWidenToFitLongestLabel() {
    assertEquals(
        lines(
            "       100(2)",
            "    ┌────┴───┐",
            "  -5(1)   12345(1)"),
        render(node(100, 2, leaf(-5), leaf(12345))));
  }

  @Test
  void linesHaveNoTrailingWhitespace() {
    TreeNode<Integer> root = node(4, 3, node(2, 2, leaf(1), null), leaf(6));
    for (String line : render(root).split("\n")) {
      assertEquals(line.stripTrailing(), line);
    }
  }

  private static String render(TreeNode<Integer> root) {
    return new TreeRenderer<>(root).render();
  }

  private static TreeNode<Integer> leaf(int value) {
    return new TreeNode<>(value);
  }

  private static TreeNode<Integer> node(
      int value, int height, TreeNode<Integer> left, TreeNode<Integer> right) {
    TreeNode<Integer> node = new TreeNode<>(value);
    node.setHeight(height);
    node.setLeft(left);
    node.setRight(right);
    return node;
  }

  private static String lines(String... lines) {
    return String.join("\n", lines);
  }
}
