package com.codivora.education.treesandgraphs;

import java.util.Arrays;
import java.util.List;

public final class TreesAndGraphsDemo {

  private TreesAndGraphsDemo() {}

  public static void main(String[] args) {
    TreeNode seven = new TreeNode(7);
    TreeNode four = new TreeNode(4);
    TreeNode six = new TreeNode(6);
    TreeNode two = new TreeNode(2, seven, four);
    TreeNode five = new TreeNode(5, six, two);
    TreeNode zero = new TreeNode(0);
    TreeNode eight = new TreeNode(8);
    TreeNode one = new TreeNode(1, zero, eight);
    TreeNode root = new TreeNode(3, five, one);

    System.out.println("Tree level order: " + LevelOrderTraversal.levelOrder(root));

    TreeNode lca1 = LowestCommonAncestor.lowestCommonAncestor(root, five, one);
    System.out.println("LCA(5, 1) = " + lca1.val);
    TreeNode lca2 = LowestCommonAncestor.lowestCommonAncestor(root, five, four);
    System.out.println("LCA(5, 4) = " + lca2.val);

    System.out.println("Diameter of tree: " + DiameterOfBinaryTree.diameterOfBinaryTree(root));

    int[] preorder = {3, 9, 20, 15, 7};
    int[] inorder = {9, 3, 15, 20, 7};
    TreeNode rebuilt = new TreeBuilder().buildTree(preorder, inorder);
    System.out.println();
    System.out.println("TreeBuilder preorder: " + Arrays.toString(preorder));
    System.out.println("TreeBuilder inorder:  " + Arrays.toString(inorder));
    System.out.println("Rebuilt tree level order: " + LevelOrderTraversal.levelOrder(rebuilt));
    System.out.println();

    char[][] islandGrid = {
      {'1', '1', '0', '0', '0'},
      {'1', '1', '0', '0', '0'},
      {'0', '0', '1', '0', '0'},
      {'0', '0', '0', '1', '1'}
    };
    System.out.println("NumberOfIslands grid: " + charGridToString(islandGrid));
    System.out.println("Island count: " + NumberOfIslands.numIslands(islandGrid));
    System.out.println();

    int[][] courseEdges = {{0, 1}, {0, 2}, {1, 3}, {2, 3}, {3, 4}};
    int[][] cyclicEdges = {{0, 1}, {1, 2}, {2, 0}};
    System.out.println("TopologicalSort edges: " + Arrays.deepToString(courseEdges));
    System.out.println("Valid order: " + TopologicalSort.topologicalSort(5, courseEdges));
    System.out.println("TopologicalSort edges: " + Arrays.deepToString(cyclicEdges));
    System.out.println(
        "Order for a cyclic graph (empty means impossible): "
            + TopologicalSort.topologicalSort(3, cyclicEdges));
    System.out.println();

    int[][] weightedEdges = {{0, 1, 4}, {0, 2, 1}, {2, 1, 2}, {1, 3, 1}, {2, 3, 5}};
    int[] dist = Dijkstra.dijkstra(4, weightedEdges, 0);
    System.out.println("Dijkstra edges (from, to, weight): " + Arrays.deepToString(weightedEdges));
    System.out.println("Shortest distances from node 0: " + Arrays.toString(dist));
    System.out.println();

    int[][] grid = {
      {2, 1, 1},
      {1, 1, 0},
      {0, 1, 1}
    };
    System.out.println("Rotten oranges grid before: " + gridToString(grid));
    int minutes = RottenOranges.orangesRotting(grid);
    System.out.println("Rotten oranges grid after:  " + gridToString(grid));
    System.out.println("Minutes until all oranges rot: " + minutes);

    List<List<Integer>> unsolvableCheck =
        LevelOrderTraversal.levelOrder(new TreeNode(1, null, null));
    System.out.println();
    System.out.println("Single-node tree level order: " + unsolvableCheck);
  }

  private static String gridToString(int[][] grid) {
    StringBuilder builder = new StringBuilder();
    for (int[] row : grid) {
      builder.append(Arrays.toString(row));
    }
    return builder.toString();
  }

  private static String charGridToString(char[][] grid) {
    StringBuilder builder = new StringBuilder();
    for (char[] row : grid) {
      builder.append(Arrays.toString(row));
    }
    return builder.toString();
  }
}
