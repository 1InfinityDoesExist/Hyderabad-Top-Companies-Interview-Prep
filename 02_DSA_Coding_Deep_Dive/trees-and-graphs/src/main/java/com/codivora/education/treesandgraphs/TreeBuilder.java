package com.codivora.education.treesandgraphs;

import java.util.HashMap;
import java.util.Map;

public final class TreeBuilder {

  private final Map<Integer, Integer> inorderIndex = new HashMap<>();
  private int preIndex = 0;

  public TreeNode buildTree(int[] preorder, int[] inorder) {
    for (int i = 0; i < inorder.length; i++) inorderIndex.put(inorder[i], i);
    return build(preorder, 0, inorder.length - 1);
  }

  private TreeNode build(int[] preorder, int left, int right) {
    if (left > right) return null;
    int rootValue = preorder[preIndex++];
    TreeNode root = new TreeNode(rootValue);
    int mid = inorderIndex.get(rootValue);
    root.left = build(preorder, left, mid - 1);
    root.right = build(preorder, mid + 1, right);
    return root;
  }
}
