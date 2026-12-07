package com.nickesqueda;

public class Main {
  static void main() {
    AvlTree<Integer> demoTree = new AvlTree<>();
    demoTree.insert(2);
    demoTree.insert(3);
    demoTree.insert(4);
    demoTree.insert(8);
    demoTree.insert(1);
    demoTree.insert(7);
    demoTree.insert(4);
    demoTree.insert(3);
    demoTree.insert(1);
    demoTree.insert(1);
    demoTree.insert(2);
    demoTree.insert(2);
    IO.println(demoTree);
    IO.println();
  }
}
