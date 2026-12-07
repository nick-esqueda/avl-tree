package com.nickesqueda;

import static com.nickesqueda.AvlTestSupport.assertContents;
import static com.nickesqueda.AvlTestSupport.assertShape;
import static com.nickesqueda.AvlTestSupport.inOrder;
import static com.nickesqueda.AvlTestSupport.treeOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Example-based tests; see {@link AvlTestSupport} for the shape notation used in assertions. */
class AvlTreeTest {

  @Nested
  class Insert {

    @Test
    void intoEmptyTreeBecomesRoot() {
      assertShape("5", treeOf(5));
    }

    @Test
    void withoutImbalanceDoesNotRotate() {
      assertShape("2(1,3)", treeOf(2, 1, 3));
      assertShape("5(3(2,4),8(7,9))", treeOf(5, 3, 8, 2, 4, 7, 9));
    }

    @Test
    void leftLeftRotatesRight() {
      assertShape("2(1,3)", treeOf(3, 2, 1));
    }

    @Test
    void rightRightRotatesLeft() {
      assertShape("2(1,3)", treeOf(1, 2, 3));
    }

    @Test
    void leftRightRotatesLeftThenRight() {
      assertShape("2(1,3)", treeOf(3, 1, 2));
    }

    @Test
    void rightLeftRotatesRightThenLeft() {
      assertShape("2(1,3)", treeOf(1, 3, 2));
    }

    @Test
    void leftLeftInSubtreeReattachesToParent() {
      assertShape("5(2(1,3),8)", treeOf(5, 3, 8, 2, 1));
    }

    @Test
    void rightRightInSubtreeReattachesToParent() {
      assertShape("5(3,9(8,10))", treeOf(5, 3, 8, 9, 10));
    }

    @Test
    void leftRightInSubtreeReattachesToParent() {
      assertShape("5(2(1,3),8)", treeOf(5, 3, 8, 1, 2));
    }

    @Test
    void rightLeftInSubtreeReattachesToParent() {
      assertShape("5(3,9(8,10))", treeOf(5, 3, 8, 10, 9));
    }

    @Test
    void rotationMovesSubtreeBetweenNodes() {
      // Inserting 6 unbalances 5 (right-left). The double rotation moves 7's children: 6 ends up
      // under 5 and 8 keeps 9.
      assertShape("7(5(3,6),8(-,9))", treeOf(5, 3, 8, 7, 9, 6));
    }

    @Test
    void ascendingValuesStayBalanced() {
      assertShape("4(2(1,3),6(5,7))", treeOf(1, 2, 3, 4, 5, 6, 7));
    }

    @Test
    void descendingValuesStayBalanced() {
      assertShape("4(2(1,3),6(5,7))", treeOf(7, 6, 5, 4, 3, 2, 1));
    }

    @Test
    void zigZagValuesStayBalanced() {
      AvlTree<Integer> tree = treeOf(50, 10, 40, 20, 30, 45, 15, 35, 25, 5);
      assertContents(tree, 50, 10, 40, 20, 30, 45, 15, 35, 25, 5);
    }

    @Test
    void negativeValuesAreOrdered() {
      assertContents(treeOf(0, -5, 5, -10, -1, Integer.MIN_VALUE, Integer.MAX_VALUE),
          0, -5, 5, -10, -1, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }
  }

  @Nested
  class Delete {

    @Test
    void leaf() {
      AvlTree<Integer> tree = treeOf(2, 1, 3);
      tree.delete(1);
      assertShape("2(-,3)", tree);
    }

    @Test
    void nodeWithOnlyRightChild() {
      AvlTree<Integer> tree = treeOf(2, 1, 3, 4);
      tree.delete(3);
      assertShape("2(1,4)", tree);
    }

    @Test
    void nodeWithOnlyLeftChild() {
      AvlTree<Integer> tree = treeOf(3, 2, 4, 1);
      tree.delete(2);
      assertShape("3(1,4)", tree);
    }

    @Test
    void nodeWithTwoChildrenIsReplacedBySuccessor() {
      AvlTree<Integer> tree = treeOf(2, 1, 3);
      tree.delete(2);
      assertShape("3(1,-)", tree);
    }

    @Test
    void nodeWithTwoChildrenUsesDeepSuccessor() {
      AvlTree<Integer> tree = treeOf(5, 3, 8, 7, 9, 6);
      assertShape("7(5(3,6),8(-,9))", tree);

      tree.delete(7);
      assertShape("8(5(3,6),9)", tree);
    }

    @Test
    void innerNodeWithTwoChildren() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      tree.delete(2);
      assertShape("4(3(1,-),6(5,7))", tree);
    }

    @Test
    void onlyNodeLeavesEmptyTree() {
      AvlTree<Integer> tree = treeOf(1);
      tree.delete(1);
      assertNull(tree.getRoot());
    }

    @Test
    void missingValueLeavesTreeUnchanged() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      tree.delete(42);
      tree.delete(0);
      assertShape("4(2(1,3),6(5,7))", tree);
    }

    @Test
    void fromEmptyTreeDoesNothing() {
      AvlTree<Integer> tree = new AvlTree<>();
      tree.delete(1);
      assertNull(tree.getRoot());
    }

    @Test
    void everyValueOneByOneEmptiesTree() {
      Integer[] values = {8, 3, 10, 1, 6, 14, 4, 7, 13, 2, 5, 9, 11, 12};
      AvlTree<Integer> tree = treeOf(values);
      List<Integer> remaining = new ArrayList<>(List.of(values));

      for (Integer value : values) {
        tree.delete(value);
        remaining.remove(value);
        assertContents(tree, remaining, "after deleting " + value);
      }
      assertNull(tree.getRoot());
    }

    // ---- rotations triggered by delete ----

    @Test
    void leftLeftRotatesRight() {
      AvlTree<Integer> tree = treeOf(3, 2, 4, 1);
      tree.delete(4);
      assertShape("2(1,3)", tree);
    }

    @Test
    void rightRightRotatesLeft() {
      AvlTree<Integer> tree = treeOf(2, 1, 3, 4);
      tree.delete(1);
      assertShape("3(2,4)", tree);
    }

    @Test
    void leftRightRotatesLeftThenRight() {
      AvlTree<Integer> tree = treeOf(3, 1, 4, 2);
      tree.delete(4);
      assertShape("2(1,3)", tree);
    }

    @Test
    void rightLeftRotatesRightThenLeft() {
      AvlTree<Integer> tree = treeOf(2, 1, 4, 3);
      tree.delete(1);
      assertShape("3(2,4)", tree);
    }

    /** Only a delete can leave the heavy child balanced; that must be a single rotation. */
    @Test
    void balancedLeftChildRotatesRightOnce() {
      AvlTree<Integer> tree = treeOf(5, 3, 8, 2, 4);
      tree.delete(8);
      assertShape("3(2,5(4,-))", tree);
    }

    /** Only a delete can leave the heavy child balanced; that must be a single rotation. */
    @Test
    void balancedRightChildRotatesLeftOnce() {
      AvlTree<Integer> tree = treeOf(5, 3, 8, 7, 9);
      tree.delete(3);
      assertShape("8(5(-,7),9)", tree);
    }

    @Test
    void rotationInSubtreeReattachesToParent() {
      AvlTree<Integer> tree = treeOf(5, 3, 8, 2, 7, 9, 10);
      assertShape("5(3(2,-),8(7,9(-,10)))", tree);

      tree.delete(7);
      assertShape("5(3(2,-),9(8,10))", tree);
    }

    /**
     * Unlike insert, one delete can need rotations at several levels: rebalancing 11 shrinks the
     * right subtree, which then unbalances the root.
     */
    @Test
    void rebalancesAtEveryLevelOnTheWayUp() {
      AvlTree<Integer> tree = treeOf(8, 5, 11, 3, 7, 10, 12, 2, 4, 6, 9, 1);
      assertShape("8(5(3(2(1,-),4),7(6,-)),11(10(9,-),12))", tree);

      tree.delete(12);
      assertShape("5(3(2(1,-),4),8(7(6,-),10(9,11)))", tree);
    }

    @Test
    void rootTriggeringRotation() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7, 8);
      tree.delete(4);
      assertContents(tree, 2, 6, 1, 3, 5, 7, 8);
    }
  }

  @Nested
  class Duplicates {

    @Test
    void areAllKept() {
      assertContents(treeOf(5, 5, 5), 5, 5, 5);
    }

    @Test
    void mixedWithOtherValuesStayOrdered() {
      AvlTree<Integer> tree = treeOf(3, 1, 3, 2, 3, 1, 4, 3);
      assertContents(tree, 3, 1, 3, 2, 3, 1, 4, 3);
    }

    @Test
    void deleteRemovesOneCopyAtATime() {
      AvlTree<Integer> tree = treeOf(5, 5, 5, 4, 6);

      tree.delete(5);
      assertContents(tree, 4, 5, 5, 6);
      tree.delete(5);
      assertContents(tree, 4, 5, 6);
      tree.delete(5);
      assertContents(tree, 4, 6);
    }

    @Test
    void deleteWhenSuccessorIsADuplicate() {
      AvlTree<Integer> tree = treeOf(5, 3, 8, 5);
      assertShape("5(3,8(5,-))", tree);

      tree.delete(5);
      assertShape("5(3,8)", tree);
    }

    @Test
    void manyCopiesTriggerRotationsAndStayBalanced() {
      Integer[] values = Collections.nCopies(50, 7).toArray(Integer[]::new);
      assertContents(treeOf(values), values);
    }

    @Test
    void searchFindsRemainingCopyAfterDelete() {
      AvlTree<Integer> tree = treeOf(5, 5);
      tree.delete(5);
      assertTrue(tree.search(5));
      tree.delete(5);
      assertFalse(tree.search(5));
    }
  }

  @Nested
  class Search {

    @Test
    void emptyTreeFindsNothing() {
      assertFalse(new AvlTree<Integer>().search(1));
    }

    @Test
    void singleNode() {
      AvlTree<Integer> tree = treeOf(5);
      assertTrue(tree.search(5));
      assertFalse(tree.search(4));
      assertFalse(tree.search(6));
    }

    @Test
    void findsEveryInsertedValueAndNothingElse() {
      AvlTree<Integer> tree = new AvlTree<>();
      for (int value = 0; value <= 100; value += 2) {
        tree.insert(value);
      }

      for (int value = -1; value <= 101; value++) {
        assertEquals(value >= 0 && value <= 100 && value % 2 == 0, tree.search(value),
            "search(" + value + ")");
      }
    }

    @Test
    void doesNotFindDeletedValue() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      tree.delete(3);
      tree.delete(4);
      assertFalse(tree.search(3));
      assertFalse(tree.search(4));
      assertTrue(tree.search(5));
    }

    @Test
    void doesNotModifyTree() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      tree.search(3);
      tree.search(42);
      assertShape("4(2(1,3),6(5,7))", tree);
    }
  }

  @Nested
  class MinAndMax {

    @Test
    void emptyTreeReturnsNull() {
      AvlTree<Integer> tree = new AvlTree<>();
      assertNull(tree.getMin());
      assertNull(tree.getMax());
    }

    @Test
    void singleNodeIsBothMinAndMax() {
      AvlTree<Integer> tree = treeOf(5);
      assertEquals(5, tree.getMin());
      assertEquals(5, tree.getMax());
    }

    @Test
    void balancedTree() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      assertEquals(1, tree.getMin());
      assertEquals(7, tree.getMax());
    }

    @Test
    void maxIsInRightSubtreeWithLeftChildren() {
      AvlTree<Integer> tree = treeOf(5, 3, 8, 7, 9);
      assertEquals(3, tree.getMin());
      assertEquals(9, tree.getMax());
    }

    @Test
    void minIsInLeftSubtreeWithRightChildren() {
      AvlTree<Integer> tree = treeOf(5, 2, 8, 1, 3);
      assertEquals(1, tree.getMin());
      assertEquals(8, tree.getMax());
    }

    @Test
    void minAndMaxAreRootWhenOneSideIsEmpty() {
      AvlTree<Integer> tree = treeOf(2, 1);
      assertEquals(2, tree.getMax());

      tree = treeOf(1, 2);
      assertEquals(1, tree.getMin());
    }

    @Test
    void negativeValues() {
      AvlTree<Integer> tree = treeOf(-3, -10, 0, -7, 4);
      assertEquals(-10, tree.getMin());
      assertEquals(4, tree.getMax());
    }

    @Test
    void updateAfterDeletingMinAndMax() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      tree.delete(1);
      tree.delete(7);
      assertEquals(2, tree.getMin());
      assertEquals(6, tree.getMax());
    }

    @Test
    void doNotModifyTree() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      tree.getMin();
      tree.getMax();
      assertShape("4(2(1,3),6(5,7))", tree);
    }
  }

  @Nested
  class OtherTypes {

    @Test
    void stringsUseTheirNaturalOrder() {
      AvlTree<String> tree = treeOf("pear", "apple", "fig", "banana", "cherry", "Zucchini");

      assertContents(tree, "pear", "apple", "fig", "banana", "cherry", "Zucchini");
      assertEquals("Zucchini", tree.getMin(), "uppercase sorts before lowercase");
      assertEquals("pear", tree.getMax());
      assertTrue(tree.search("fig"));
      assertFalse(tree.search("grape"));
    }

    @Test
    void stringDeleteKeepsOrder() {
      AvlTree<String> tree = treeOf("m", "c", "x", "a", "e", "z");
      tree.delete("c");
      tree.delete("m");
      assertEquals(List.of("a", "e", "x", "z"), inOrder(tree));
      assertContents(tree, "a", "e", "x", "z");
    }
  }

  @Nested
  class NullValues {

    @Test
    void insertIntoEmptyTreeThrowsAndLeavesTreeEmpty() {
      AvlTree<Integer> tree = new AvlTree<>();
      assertThrows(NullPointerException.class, () -> tree.insert(null));
      assertNull(tree.getRoot());
    }

    @Test
    void insertIntoNonEmptyTreeThrowsAndLeavesTreeUnchanged() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      assertThrows(NullPointerException.class, () -> tree.insert(null));
      assertShape("4(2(1,3),6(5,7))", tree);
    }

    @Test
    void searchThrows() {
      assertThrows(NullPointerException.class, () -> new AvlTree<Integer>().search(null));
      assertThrows(NullPointerException.class, () -> treeOf(1, 2, 3).search(null));
    }

    @Test
    void deleteFromEmptyTreeThrows() {
      AvlTree<Integer> tree = new AvlTree<>();
      assertThrows(NullPointerException.class, () -> tree.delete(null));
      assertNull(tree.getRoot());
    }

    @Test
    void deleteFromNonEmptyTreeThrowsAndLeavesTreeUnchanged() {
      AvlTree<Integer> tree = treeOf(4, 2, 6, 1, 3, 5, 7);
      assertThrows(NullPointerException.class, () -> tree.delete(null));
      assertShape("4(2(1,3),6(5,7))", tree);
    }

    @Test
    void treeStillWorksAfterRejectingNull() {
      AvlTree<Integer> tree = new AvlTree<>();
      assertThrows(NullPointerException.class, () -> tree.insert(null));

      tree.insert(2);
      tree.insert(1);
      tree.insert(3);
      assertShape("2(1,3)", tree);
    }
  }
}
