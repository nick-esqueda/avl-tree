package com.nickesqueda;

import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class AvlTree<T extends Comparable<T>> {
  private TreeNode<T> root;

  public boolean search(T value) {
    Objects.requireNonNull(value);
    TreeNode<T> curr = root;
    while (curr != null) {
      int comparison = value.compareTo(curr.getValue());

      if (comparison < 0) {
        curr = curr.getLeft();
      } else if (comparison > 0) {
        curr = curr.getRight();
      } else {
        return true;
      }
    }
    return false;
  }

  public T getMax() {
    if (root == null) {
      return null;
    }
    return getMax(root);
  }

  public T getMin() {
    if (root == null) {
      return null;
    }
    return getMin(root);
  }

  /**
   * <p>Inserts the given value into the AVL Tree in sorted order and
   * rebalances it when necessary. Duplicate values can be inserted.</p>
   *
   * <p>See internal method calls for implementation details.</p>
   *
   * @param value The value to insert into the tree
   */
  public void insert(T value) {
    Objects.requireNonNull(value);
    this.root = insert(value, root);
  }

  /**
   * <p>Deletes the given value from the AVL Tree and rebalances it
   * when necessary.</p>
   *
   * <p> For duplicate values, the first node that appears during traversal
   * will be deleted, leaving the other duplicates.</p>
   *
   * <p>If the value does not exist in the tree, no changes are made.</p>
   *
   * <p>See internal method calls for implementation details.</p>
   *
   * @param value The value to find and delete from the tree
   */
  public void delete(T value) {
    Objects.requireNonNull(value);
    this.root = delete(value, root);
  }

  /**
   * <p>Recursively traverses the tree, looking for the insertion position
   * and inserts the provided value by returning it to the calling stack frame,
   * which sets it as the corresponding child.</p>
   *
   * <p>After inserting and bubbling up from the recursive calls, the height of
   * nodes get updated, and rotations are applied to that subtree based on its
   * balance.</p>
   *
   * @param value The raw value to be inserted
   * @param node The current node during recursion
   * @return The root node (possibly different from what was passed in)
   */
  private TreeNode<T> insert(T value, TreeNode<T> node) {
    if (node == null) {
      log.debug("Inserted node: {}", value);
      return new TreeNode<>(value);
    }

    if (value.compareTo(node.getValue()) < 0) {
      TreeNode<T> newLeft = insert(value, node.getLeft());
      node.setLeft(newLeft);
    } else {
      TreeNode<T> newRight = insert(value, node.getRight());
      node.setRight(newRight);
    }

    updateHeight(node);
    return applyRotation(node);
  }

  /**
   * <p>Recursively traverses the tree, searching for a node with the
   * provided value, and removes it from the tree by one of the below methods.</p>
   *
   * <p>After deletion and while bubbling up from the recursive calls, the height of
   * nodes get updated, and rotations are applied to that subtree based on its
   * balance.</p>
   *
   * <p>Deletion Cases:</p>
   * <ol>
   *   <li>Zero or One Children</li>
   *   <ol>
   *     <li>Returns the remaining child (or null) to the calling stack frame,
   *     effectively removing the node from the subtree</li>
   *   </ol>
   *
   *   <li>Two Children</li>
   *   <ol>
   *     <li>Copies the successor value (the smallest value in the right subtree
   *     of the target node)</li>
   *     <li>Replaces the target node's value with the successor value to
   *     overwrite/"delete" it</li>
   *     <li>Deletes the successor node with a recursive call using the value and
   *     the right subtree</li>
   *   </ol>
   * </ol>
   *
   * @param value The value to delete from the tree
   * @param root The current node during recursion
   * @return The root node (possibly different from what was passed in)
   */
  private TreeNode<T> delete(T value, TreeNode<T> root) {
    if (root == null) {
      return null;
    }

    int comparison = value.compareTo(root.getValue());

    if (comparison < 0) {
      TreeNode<T> newLeft = delete(value, root.getLeft());
      root.setLeft(newLeft);
    } else if (comparison > 0) {
      TreeNode<T> newRight = delete(value, root.getRight());
      root.setRight(newRight);
    } else {
      // One Child or Leaf Node
      if (root.getLeft() == null) {
        return root.getRight();
      } else if (root.getRight() == null) {
        return root.getLeft();
      }

      // Two children
      T successorValue = getMin(root.getRight());
      root.setValue(successorValue);
      TreeNode<T> newRight = delete(successorValue, root.getRight());
      root.setRight(newRight);
    }

    updateHeight(root);
    return applyRotation(root);
  }

  /**
   * <p>Performs rotations on the subtree to balance it, if necessary.
   * Returns the given subtree as-is if it is already balanced.</p>
   *
   * <p>After getting the balance of the root, checks are performed to
   * see if the subtree is not balanced. Cases:</p>
   *
   * <ul>
   *   <li>If the balance is left-heavy (<code>balance > 1</code>)...</li>
   *   <ul><li>Rotate the subtree to the right</li></ul>
   *
   *   <li>If the balance is right-heavy (<code>balance < -1</code>)...</li>
   *   <ul><li>Rotate the subtree to the left</li></ul>
   *
   *   <li>If the balance is left-heavy (<code>balance > 1</code>) AND the left child is right-heavy...</li>
   *   <ul><li>Rotate the left subtree to the left</li></ul>
   *   <ul><li>Rotate the subtree to the right</li></ul>
   *
   *   <li>If the balance is right-heavy (<code>balance < -1</code>) AND the right child is left-heavy...</li>
   *   <ul><li>Rotate the right subtree to the right</li></ul>
   *   <ul><li>Rotate the subtree to the left</li></ul>
   * </ul>
   * @param root The root of the subtree to rotate if necessary
   * @return The root of the newly rotated subtree (possibly a different node than was passed in)
   */
  private TreeNode<T> applyRotation(TreeNode<T> root) {
    int balance = getBalance(root);

    if (balance > 1) {
      if (getBalance(root.getLeft()) < 0) {
        TreeNode<T> newLeft = rotateLeft(root.getLeft());
        root.setLeft(newLeft);
      }
      return rotateRight(root);
    } else if (balance < -1) {
      if (getBalance(root.getRight()) > 0) {
        TreeNode<T> newRight = rotateRight(root.getRight());
        root.setRight(newRight);
      }
      return rotateLeft(root);
    }

    return root;
  }

  /**
   * <p>Rotate the given subtree to the left</p>
   *
   * <p>Steps:</p>
   * <ol>
   *   <li>Save the right child and "center" nodes</li>
   *   <li>Set the root's right child to be the center node</li>
   *   <li>Set the right's left child to be the old root</li>
   *   <li>Update the heights of the center and right nodes</li>
   * </ol>
   * @param root The root of the subtree to rotate
   * @return The new subtree root, which was old root's right child
   */
  private TreeNode<T> rotateLeft(TreeNode<T> root) {
    TreeNode<T> right = root.getRight();
    TreeNode<T> center = root.getRight().getLeft();
    root.setRight(center);
    right.setLeft(root);
    updateHeight(root);
    updateHeight(right);
    return right;
  }

  /**
   * <p>Rotate the given subtree to the right</p>
   *
   * <p>Steps:</p>
   * <ol>
   *   <li>Save the left child and "center" nodes</li>
   *   <li>Set the root's left child to be the center node</li>
   *   <li>Set the left's right child to be the old root</li>
   *   <li>Update the heights of the center and left nodes</li>
   * </ol>
   * @param root The root of the subtree to rotate
   * @return The new subtree root, which was old root's left child
   */
  private TreeNode<T> rotateRight(TreeNode<T> root) {
    TreeNode<T> left = root.getLeft();
    TreeNode<T> center = root.getLeft().getRight();
    root.setLeft(center);
    left.setRight(root);
    updateHeight(root);
    updateHeight(left);
    return left;
  }

  private void updateHeight(TreeNode<T> node) {
    int leftHeight = getNodeHeight(node.getLeft());
    int rightHeight = getNodeHeight(node.getRight());
    int newHeight = 1 + Math.max(leftHeight, rightHeight);
    node.setHeight(newHeight);
  }

  private int getBalance(TreeNode<T> node) {
    int leftHeight = getNodeHeight(node.getLeft());
    int rightHeight = getNodeHeight(node.getRight());
    return leftHeight - rightHeight;
  }

  private int getNodeHeight(TreeNode<T> node) {
    return node != null ? node.getHeight() : 0;
  }

  private T getMax(TreeNode<T> root) {
    if (root.getRight() == null) {
      return root.getValue();
    }
    return getMax(root.getRight());
  }

  private T getMin(TreeNode<T> root) {
    if (root.getLeft() == null) {
      return root.getValue();
    }
    return getMin(root.getLeft());
  }

  TreeNode<T> getRoot() {
    return root;
  }

  /** Renders the tree level by level; see {@link TreeRenderer} for the format. */
  @Override
  public String toString() {
    return new TreeRenderer<>(root).render();
  }
}
