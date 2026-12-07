package com.nickesqueda;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
class TreeNode<T extends Comparable<T>> {
  private T value;
  private int height;
  private TreeNode<T> left;
  private TreeNode<T> right;

  TreeNode(T value) {
    this.value = value;
    this.height = 1;
    this.left = null;
    this.right = null;
  }
}
