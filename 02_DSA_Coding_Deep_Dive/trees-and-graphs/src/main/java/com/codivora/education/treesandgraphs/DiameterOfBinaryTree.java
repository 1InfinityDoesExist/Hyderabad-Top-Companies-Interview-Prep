package com.codivora.education.treesandgraphs;

public final class DiameterOfBinaryTree {

  private DiameterOfBinaryTree() {}

  public static int diameterOfBinaryTree(TreeNode root) {
    int[] maxDiameter = {0};
    height(root, maxDiameter);
    return maxDiameter[0];
  }

  private static int height(TreeNode node, int[] maxDiameter) {
    if (node == null) return 0;
    int leftHeight = height(node.left, maxDiameter);
    int rightHeight = height(node.right, maxDiameter);
    maxDiameter[0] = Math.max(maxDiameter[0], leftHeight + rightHeight);
    return 1 + Math.max(leftHeight, rightHeight);
  }
}
