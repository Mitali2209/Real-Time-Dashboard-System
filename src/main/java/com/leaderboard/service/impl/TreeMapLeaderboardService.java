package com.leaderboard.service.impl;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;

import java.util.*;

/**
 * An implementation of LeaderboardService using standard Java collections (TreeSet and HashMap).
 * 
 * This service leverages:
 * 1. A HashMap to map playerName to Player for O(1) lookup.
 * 2. A TreeSet (internally backed by TreeMap) to maintain the sorted order of players.
 * 
 * Time Complexities:
 * - addPlayer: O(log n)
 * - updateScore: O(log n)
 * - getRank: O(n) - TreeSet does not support O(log n) rank lookup; headSet().size() traverses.
 * - getTopK: O(k)
 * - removePlayer: O(log n)
 * - getScore: O(1)
 */
public class TreeMapLeaderboardService implements LeaderboardService {

    private final Map<String, Player> playerMap;
    private final TreeSet<Player> leaderboard;

    public TreeMapLeaderboardService() {
        this.playerMap = new HashMap<>();
        this.leaderboard = new TreeSet<>();
    }

    @Override
    public void addPlayer(String name, int score) {
        if (playerMap.containsKey(name)) {
            throw new IllegalArgumentException("Player already exists: " + name);
        }
        Player player = new Player(name, score);
        playerMap.put(name, player);
        leaderboard.add(player);
    }

    @Override
    public void updateScore(String name, int scoreChange, boolean isAbsolute) {
        Player player = playerMap.get(name);
        if (player == null) {
            throw new IllegalArgumentException("Player does not exist: " + name);
        }

        // Must remove and re-insert because the fields affecting sorting (score/timestamp) will change
        leaderboard.remove(player);

        if (isAbsolute) {
            player.setScore(scoreChange);
        } else {
            player.setScore(player.getScore() + scoreChange);
        }
        player.setLastUpdated(System.currentTimeMillis());

        leaderboard.add(player);
    }

    @Override
    public int getRank(String name) {
        Player player = playerMap.get(name);
        if (player == null) {
            return -1;
        }
        
        // TreeSet headSet(player) returns all elements strictly less than player.
        // In our comparator, "less than" means higher ranking (higher score).
        // Since Java's headSet().size() is an O(n) operation, this is slower than our custom AVL Tree.
        return leaderboard.headSet(player).size() + 1;
    }

    @Override
    public List<Player> getTopK(int k) {
        List<Player> topK = new ArrayList<>();
        if (k <= 0) {
            return topK;
        }
        
        int count = 0;
        for (Player player : leaderboard) {
            topK.add(player);
            count++;
            if (count == k) {
                break;
            }
        }
        return topK;
    }

    @Override
    public void removePlayer(String name) {
        Player player = playerMap.remove(name);
        if (player != null) {
            leaderboard.remove(player);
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
        leaderboard.clear();
    }

    @Override
    public String getImplementationName() {
        return "Standard TreeSet + HashMap";
    }
}
