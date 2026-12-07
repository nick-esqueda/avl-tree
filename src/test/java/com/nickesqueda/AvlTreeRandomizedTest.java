package com.nickesqueda;

import static com.nickesqueda.AvlTestSupport.assertContents;
import static com.nickesqueda.AvlTestSupport.heightOf;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

/**
 * Applies seeded random operations to an {@link AvlTree} and to a sorted list that serves as a
 * reference model, checking after every step that the tree is a valid AVL tree holding exactly what
 * the model holds. A failure message names the seed and step so it can be reproduced.
 */
class AvlTreeRandomizedTest {
  private static final int OPERATIONS = 2_000;

  /** Small enough that duplicates and deletes of present values are common. */
  private static final int VALUE_RANGE = 200;

  @ParameterizedTest(name = "seed {0}")
  @ValueSource(longs = {1, 2, 3, 42, 1234, 98765, 20261207})
  void insertsAndDeletesMatchModel(long seed) {
    Random random = new Random(seed);
    AvlTree<Integer> tree = new AvlTree<>();
    List<Integer> model = new ArrayList<>();

    for (int step = 0; step < OPERATIONS; step++) {
      int value = random.nextInt(VALUE_RANGE);
      String operation;
      if (model.isEmpty() || random.nextInt(10) < 6) {
        operation = "insert(" + value + ")";
        tree.insert(value);
        model.add(value);
      } else {
        operation = "delete(" + value + ")";
        tree.delete(value);
        model.remove(Integer.valueOf(value));
      }

      assertContents(tree, model, "seed %d, step %d: %s".formatted(seed, step, operation));
    }
  }

  @ParameterizedTest(name = "seed {0}")
  @ValueSource(longs = {1, 2, 3, 42, 1234, 98765, 20261207})
  void queriesMatchModel(long seed) {
    Random random = new Random(seed);
    AvlTree<Integer> tree = new AvlTree<>();
    List<Integer> model = new ArrayList<>();

    for (int step = 0; step < 300; step++) {
      int value = random.nextInt(VALUE_RANGE);
      tree.insert(value);
      model.add(value);
    }

    String context = "seed " + seed;
    assertEquals(Collections.min(model), tree.getMin(), context + ": min");
    assertEquals(Collections.max(model), tree.getMax(), context + ": max");
    for (int value = -1; value <= VALUE_RANGE; value++) {
      assertEquals(model.contains(value), tree.search(value), context + ": search(" + value + ")");
    }
  }

  @Test
  void deleteInRandomOrderEmptiesTree() {
    List<Integer> values = new ArrayList<>(IntStream.range(0, 500).boxed().toList());
    Collections.shuffle(values, new Random(7));
    AvlTree<Integer> tree = new AvlTree<>();
    values.forEach(tree::insert);

    List<Integer> remaining = new ArrayList<>(values);
    Collections.shuffle(values, new Random(8));
    for (Integer value : values) {
      tree.delete(value);
      remaining.remove(value);
      assertContents(tree, remaining, "after delete(" + value + ")");
    }
  }

  // ---- height guarantee ----

  private static final int LARGE_SIZE = 10_000;

  @Test
  void ascendingInsertsStayLogarithmic() {
    assertLogarithmicAfterInserting(IntStream.range(0, LARGE_SIZE).boxed().toList());
  }

  @Test
  void descendingInsertsStayLogarithmic() {
    assertLogarithmicAfterInserting(IntStream.range(0, LARGE_SIZE).map(i -> LARGE_SIZE - i).boxed().toList());
  }

  @Test
  void randomInsertsStayLogarithmic() {
    assertLogarithmicAfterInserting(new Random(99).ints(LARGE_SIZE).boxed().toList());
  }

  @Test
  void deletesKeepHeightLogarithmic() {
    AvlTree<Integer> tree = new AvlTree<>();
    IntStream.range(0, LARGE_SIZE).forEach(tree::insert);
    IntStream.range(0, LARGE_SIZE).filter(i -> i % 3 != 0).forEach(tree::delete);

    List<Integer> expected = IntStream.range(0, LARGE_SIZE).filter(i -> i % 3 == 0).boxed().toList();
    assertContents(tree, expected, "after deleting two thirds of the values");
    assertHeightWithinAvlBound(tree, expected.size());
  }

  private static void assertLogarithmicAfterInserting(List<Integer> values) {
    AvlTree<Integer> tree = new AvlTree<>();
    values.forEach(tree::insert);
    assertContents(tree, values, "after inserting " + values.size() + " values");
    assertHeightWithinAvlBound(tree, values.size());
  }

  /** An AVL tree with n nodes is never taller than about 1.44 * log2(n + 2) - 0.328. */
  private static void assertHeightWithinAvlBound(AvlTree<Integer> tree, int size) {
    int height = heightOf(tree);
    double bound = 1.4405 * (Math.log(size + 2) / Math.log(2)) - 0.3277;
    assertTrue(height <= bound,
        "height %d exceeds AVL bound %.2f for %d nodes".formatted(height, bound, size));
  }
}
