# AVL Tree Development Notes

## Rotations

These rotations are needed to balance the tree after an insert or a deletion. Update heights and check for balance after inserting and deleting.

`balance = (left child height) - (right child height)`

Balance must be within -1 to 1, otherwise that subtree is unbalanced.

### Left-Left - Rotate Right

1. If balance is > 1
2. Save left
3. Set root.left to null
4. Set left.right to root
5. Return left (new root)

### Right-Right - Rotate Left

1. If balance is < -1
2. Save right
3. Set root.right to null
4. Set right.left to root
5. Return right (new root)

### Left-Right  

1. If balance is > 1 and the left has a right child (center node)
2. Perform left rotation on the left child
3. Perform right rotation on the root

### Right-Left

1. If balance is < -1 and the right has a left child (center node)
2. Perform right rotation on the right child
3. Perform left rotation on the root

