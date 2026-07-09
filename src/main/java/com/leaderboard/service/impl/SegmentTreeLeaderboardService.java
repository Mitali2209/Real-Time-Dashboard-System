package com.leaderboard.service.impl;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;

import java.util.*;

/**
 * An implementation of LeaderboardService using a Segment Tree.
 * 
 * This service leverages:
 * 1. A HashMap mapping playerName to Player for O(1) lookup.
 * 2. A Segment Tree to track the count of players at each score in the range [0, 100,000].
 * 3. A HashMap mapping score to TreeSet of Players to break ties efficiently.
 * 
 * Time Complexities:
 * - addPlayer: O(log M + log T) where M is the score range (100,000) and T is the number of tied players.
 * - updateScore: O(log M + log T)
 * - getRank: O(log M + T)
 * - getTopK: O(log M + K)
 * - removePlayer: O(log M + log T)
 * - getScore: O(1)
 */
public class SegmentTreeLeaderboardService implements LeaderboardService {

    private static final int MAX_SCORE = 100_000;
    private final Map<String, Player> playerMap;
    private final Map<Integer, TreeSet<Player>> scoreToPlayersMap;
    private final int[] tree;

    public SegmentTreeLeaderboardService() {
        this.playerMap = new HashMap<>();
        this.scoreToPlayersMap = new HashMap<>();
        // Standard array-based Segment Tree size is 4 * (max_limit + 1)
        this.tree = new int[4 * (MAX_SCORE + 1)];
    }

    private void validateScore(int score) {
        if (score < 0 || score > MAX_SCORE) {
            throw new IllegalArgumentException(
                String.format("SegmentTreeLeaderboard requires scores in the bounded range [0, %d]. Got: %d", MAX_SCORE, score)
            );
        }
    }

    @Override
    public void addPlayer(String name, int score) {
        if (playerMap.containsKey(name)) {
            throw new IllegalArgumentException("Player already exists: " + name);
        }
        validateScore(score);

        Player player = new Player(name, score);
        playerMap.put(name, player);

        // Update Segment Tree (increment count of score by 1)
        update(1, 0, MAX_SCORE, score, 1);

        // Put in the tie-breaker set
        scoreToPlayersMap.computeIfAbsent(score, k -> new TreeSet<>()).add(player);
    }

    @Override
    public void updateScore(String name, int scoreChange, boolean isAbsolute) {
        Player player = playerMap.get(name);
        if (player == null) {
            throw new IllegalArgumentException("Player does not exist: " + name);
        }

        int oldScore = player.getScore();
        int newScore = isAbsolute ? scoreChange : (oldScore + scoreChange);
        validateScore(newScore);

        // 1. Remove from old score details
        update(1, 0, MAX_SCORE, oldScore, -1);
        TreeSet<Player> oldSet = scoreToPlayersMap.get(oldScore);
        if (oldSet != null) {
            oldSet.remove(player);
            if (oldSet.isEmpty()) {
                scoreToPlayersMap.remove(oldScore);
            }
        }

        // 2. Update player attributes
        player.setScore(newScore);
        player.setLastUpdated(System.currentTimeMillis());

        // 3. Insert into new score details
        update(1, 0, MAX_SCORE, newScore, 1);
        scoreToPlayersMap.computeIfAbsent(newScore, k -> new TreeSet<>()).add(player);
    }

    @Override
    public int getRank(String name) {
        Player player = playerMap.get(name);
        if (player == null) {
            return -1;
        }

        int score = player.getScore();
        // Query the Segment Tree for the count of players with scores in range [score + 1, MAX_SCORE]
        int countGreater = query(1, 0, MAX_SCORE, score + 1, MAX_SCORE);

        // Count how many players with the same score have a better tie-break position (earlier timestamp/name)
        int positionInTies = 0;
        TreeSet<Player> ties = scoreToPlayersMap.get(score);
        if (ties != null) {
            for (Player tiePlayer : ties) {
                if (tiePlayer.getName().equals(name)) {
                    break;
                }
                positionInTies++;
            }
        }

        return countGreater + positionInTies + 1;
    }

    @Override
    public List<Player> getTopK(int k) {
        List<Player> topK = new ArrayList<>();
        if (k <= 0) {
            return topK;
        }
        collectTopK(1, 0, MAX_SCORE, k, topK);
        return topK;
    }

    @Override
    public void removePlayer(String name) {
        Player player = playerMap.remove(name);
        if (player != null) {
            int score = player.getScore();
            update(1, 0, MAX_SCORE, score, -1);
            TreeSet<Player> set = scoreToPlayersMap.get(score);
            if (set != null) {
                set.remove(player);
                if (set.isEmpty()) {
                    scoreToPlayersMap.remove(score);
                }
            }
        }
    }

    @Override
    public int getScore(String name) {
        Player player = playerMap.get(name);
        return player != null ? player.getScore() : -1;
    }

    @Override
    public void clear() {
        playerMap.clear();
        scoreToPlayersMap.clear();
        Arrays.fill(tree, 0);
    }

    @Override
    public String getImplementationName() {
        return "Segment Tree (Bounded Scores [0, 100,000])";
    }

    // ==========================================
    // Segment Tree Helper Methods
    // ==========================================

    private void update(int node, int start, int end, int idx, int val) {
        if (start == end) {
            tree[node] += val;
            return;
        }
        int mid = start + (end - start) / 2;
        if (idx <= mid) {
            update(2 * node, start, mid, idx, val);
        } else {
            update(2 * node + 1, mid + 1, end, idx, val);
        }
        tree[node] = tree[2 * node] + tree[2 * node + 1];
    }

    private int query(int node, int start, int end, int l, int r) {
        if (r < start || end < l) {
            return 0;
        }
        if (l <= start && end <= r) {
            return tree[node];
        }
        int mid = start + (end - start) / 2;
        return query(2 * node, start, mid, l, r) + query(2 * node + 1, mid + 1, end, l, r);
    }

    private void collectTopK(int node, int start, int end, int k, List<Player> result) {
        if (result.size() >= k || tree[node] == 0) {
            return;
        }
        if (start == end) {
            TreeSet<Player> players = scoreToPlayersMap.get(start);
            if (players != null) {
                for (Player p : players) {
                    if (result.size() < k) {
                        result.add(p);
                    } else {
                        break;
                    }
                }
            }
            return;
        }
        int mid = start + (end - start) / 2;
        // Traverse right child first (higher scores)
        collectTopK(2 * node + 1, mid + 1, end, k, result);
        // Traverse left child if we still need more players (lower scores)
        if (result.size() < k) {
            collectTopK(2 * node, start, mid, k, result);
        }
    }
}
