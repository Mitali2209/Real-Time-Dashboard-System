package com.leaderboard.service.impl;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An implementation of LeaderboardService using a custom Order Statistics AVL Tree.
 * 
 * This service leverages:
 * 1. A HashMap to map playerName to Player for O(1) lookup.
 * 2. A custom Balanced AVL Binary Search Tree where each node maintains the size of its subtree.
 * 
 * Time Complexities:
 * - addPlayer: O(log n)
 * - updateScore: O(log n)
 * - getRank: O(log n)
 * - getTopK: O(k)
 * - removePlayer: O(log n)
 * - getScore: O(1)
 */
public class AVLTreeLeaderboardService implements LeaderboardService {

    private static class AVLTreeNode {
        Player player;
        AVLTreeNode left;
        AVLTreeNode right;
        int height;
        int size; // Total number of nodes in this subtree

        AVLTreeNode(Player player) {
            this.player = player;
            this.height = 1;
            this.size = 1;
        }
    }

    private AVLTreeNode root;
    private final Map<String, Player> playerMap;

    public AVLTreeLeaderboardService() {
        this.root = null;
        this.playerMap = new HashMap<>();
    }

    @Override
    public void addPlayer(String name, int score) {
        if (playerMap.containsKey(name)) {
            throw new IllegalArgumentException("Player already exists: " + name);
        }
        Player player = new Player(name, score);
        playerMap.put(name, player);
        root = insert(root, player);
    }

    @Override
    public void updateScore(String name, int scoreChange, boolean isAbsolute) {
        Player player = playerMap.get(name);
        if (player == null) {
            throw new IllegalArgumentException("Player does not exist: " + name);
        }

        // 1. Remove the player from the AVL Tree first to avoid tree corruption
        root = delete(root, player);

        // 2. Modify score and timestamp
        if (isAbsolute) {
            player.setScore(scoreChange);
        } else {
            player.setScore(player.getScore() + scoreChange);
        }
        player.setLastUpdated(System.currentTimeMillis());

        // 3. Re-insert the updated player into the AVL Tree
        root = insert(root, player);
    }

    @Override
    public int getRank(String name) {
        Player player = playerMap.get(name);
        if (player == null) {
            return -1;
        }
        return findRank(root, player);
    }

    @Override
    public List<Player> getTopK(int k) {
        List<Player> topK = new ArrayList<>();
        if (k <= 0) {
            return topK;
        }
        collectTopK(root, k, topK);
        return topK;
    }

    @Override
    public void removePlayer(String name) {
        Player player = playerMap.remove(name);
        if (player != null) {
            root = delete(root, player);
        }
    }

    @Override
    public int getScore(String name) {
        Player player = playerMap.get(name);
        return player != null ? player.getScore() : -1;
    }

    @Override
    public void clear() {
        root = null;
        playerMap.clear();
    }

    @Override
    public String getImplementationName() {
        return "Custom Order-Statistics AVL Tree";
    }

    // ==========================================
    // AVL Tree Helper Methods
    // ==========================================

    private int height(AVLTreeNode node) {
        return node == null ? 0 : node.height;
    }

    private int size(AVLTreeNode node) {
        return node == null ? 0 : node.size;
    }

    private void updateNode(AVLTreeNode node) {
        if (node != null) {
            node.height = Math.max(height(node.left), height(node.right)) + 1;
            node.size = size(node.left) + size(node.right) + 1;
        }
    }

    private int getBalance(AVLTreeNode node) {
        return node == null ? 0 : height(node.left) - height(node.right);
    }

    private AVLTreeNode rotateRight(AVLTreeNode y) {
        AVLTreeNode x = y.left;
        AVLTreeNode T2 = x.right;

        // Perform rotation
        x.right = y;
        y.left = T2;

        // Update sizes and heights
        updateNode(y);
        updateNode(x);

        return x;
    }

    private AVLTreeNode rotateLeft(AVLTreeNode x) {
        AVLTreeNode y = x.right;
        AVLTreeNode T2 = y.left;

        // Perform rotation
        y.left = x;
        x.right = T2;

        // Update sizes and heights
        updateNode(x);
        updateNode(y);

        return y;
    }

    private AVLTreeNode balance(AVLTreeNode node) {
        int balanceFactor = getBalance(node);

        // Left Left Case
        if (balanceFactor > 1 && getBalance(node.left) >= 0) {
            return rotateRight(node);
        }

        // Left Right Case
        if (balanceFactor > 1 && getBalance(node.left) < 0) {
            node.left = rotateLeft(node.left);
            return rotateRight(node);
        }

        // Right Right Case
        if (balanceFactor < -1 && getBalance(node.right) <= 0) {
            return rotateLeft(node);
        }

        // Right Left Case
        if (balanceFactor < -1 && getBalance(node.right) > 0) {
            node.right = rotateRight(node.right);
            return rotateLeft(node);
        }

        return node;
    }

    private AVLTreeNode insert(AVLTreeNode node, Player player) {
        if (node == null) {
            return new AVLTreeNode(player);
        }

        int cmp = player.compareTo(node.player);
        if (cmp < 0) {
            node.left = insert(node.left, player);
        } else if (cmp > 0) {
            node.right = insert(node.right, player);
        } else {
            // Duplicate item in tree (strictly speaking should not occur with unique players)
            return node;
        }

        updateNode(node);
        return balance(node);
    }

    private AVLTreeNode delete(AVLTreeNode node, Player player) {
        if (node == null) {
            return null;
        }

        int cmp = player.compareTo(node.player);
        if (cmp < 0) {
            node.left = delete(node.left, player);
        } else if (cmp > 0) {
            node.right = delete(node.right, player);
        } else {
            // This is the node to be deleted
            if (node.left == null || node.right == null) {
                AVLTreeNode temp = (node.left != null) ? node.left : node.right;
                if (temp == null) {
                    node = null;
                } else {
                    node = temp; // Copy the contents of the non-empty child
                }
            } else {
                // Node with two children: Get the inorder successor (smallest in the right subtree)
                AVLTreeNode temp = minValueNode(node.right);
                node.player = temp.player;
                // Delete the inorder successor
                node.right = delete(node.right, temp.player);
            }
        }

        if (node == null) {
            return null;
        }

        updateNode(node);
        return balance(node);
    }

    private AVLTreeNode minValueNode(AVLTreeNode node) {
        AVLTreeNode current = node;
        while (current.left != null) {
            current = current.left;
        }
        return current;
    }

    private int findRank(AVLTreeNode node, Player player) {
        if (node == null) {
            return 0; // fallback safety
        }

        int cmp = player.compareTo(node.player);
        if (cmp == 0) {
            return size(node.left) + 1;
        } else if (cmp < 0) {
            return findRank(node.left, player);
        } else {
            return size(node.left) + 1 + findRank(node.right, player);
        }
    }

    private void collectTopK(AVLTreeNode node, int k, List<Player> result) {
        if (node == null || result.size() >= k) {
            return;
        }
        collectTopK(node.left, k, result);
        if (result.size() < k) {
            result.add(node.player);
        }
        collectTopK(node.right, k, result);
    }
}
