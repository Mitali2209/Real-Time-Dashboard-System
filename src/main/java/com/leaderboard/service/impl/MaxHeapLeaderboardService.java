package com.leaderboard.service.impl;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;

import java.util.*;

/**
 * An implementation of LeaderboardService using a PriorityQueue (Max-Heap) and HashMap.
 * 
 * This service leverages:
 * 1. A HashMap to map playerName to Player for O(1) lookup.
 * 2. A PriorityQueue (Min-Heap based in Java, but because of Player's compareTo, it acts as a Max-Heap)
 *    to fetch the highest scores first.
 * 
 * This demonstrates the classic trade-offs of a heap:
 * - Extremely efficient for finding the max or top elements (if we only keep a size-limited heap).
 * - Very inefficient for arbitrary rank queries and updates (requires O(n) search/removal).
 * 
 * Time Complexities:
 * - addPlayer: O(log n)
 * - updateScore: O(n) - PriorityQueue.remove(Object) is O(n) search
 * - getRank: O(n log n) - requires cloning the heap and popping until we find the player
 * - getTopK: O(n + k log n) - cloning the heap is O(n), and popping k elements is O(k log n)
 * - removePlayer: O(n) - linear scan to find and remove from PriorityQueue
 * - getScore: O(1)
 */
public class MaxHeapLeaderboardService implements LeaderboardService {

    private final Map<String, Player> playerMap;
    private final PriorityQueue<Player> maxHeap;

    public MaxHeapLeaderboardService() {
        this.playerMap = new HashMap<>();
        this.maxHeap = new PriorityQueue<>();
    }

    @Override
    public void addPlayer(String name, int score) {
        if (playerMap.containsKey(name)) {
            throw new IllegalArgumentException("Player already exists: " + name);
        }
        Player player = new Player(name, score);
        playerMap.put(name, player);
        maxHeap.offer(player);
    }

    @Override
    public void updateScore(String name, int scoreChange, boolean isAbsolute) {
        Player player = playerMap.get(name);
        if (player == null) {
            throw new IllegalArgumentException("Player does not exist: " + name);
        }

        // remove is O(n) in Java's PriorityQueue
        maxHeap.remove(player);

        if (isAbsolute) {
            player.setScore(scoreChange);
        } else {
            player.setScore(player.getScore() + scoreChange);
        }
        player.setLastUpdated(System.currentTimeMillis());

        maxHeap.offer(player);
    }

    @Override
    public int getRank(String name) {
        Player player = playerMap.get(name);
        if (player == null) {
            return -1;
        }

        // To find the rank, we must clone the heap and pop elements until we find the target player
        PriorityQueue<Player> tempHeap = new PriorityQueue<>(maxHeap);
        int rank = 1;
        while (!tempHeap.isEmpty()) {
            Player current = tempHeap.poll();
            if (current.getName().equals(name)) {
                return rank;
            }
            rank++;
        }
        return -1;
    }

    @Override
    public List<Player> getTopK(int k) {
        List<Player> topK = new ArrayList<>();
        if (k <= 0 || maxHeap.isEmpty()) {
            return topK;
        }

        // Clone the heap to avoid destroying the main leaderboard structure
        PriorityQueue<Player> tempHeap = new PriorityQueue<>(maxHeap);
        for (int i = 0; i < k && !tempHeap.isEmpty(); i++) {
            topK.add(tempHeap.poll());
        }
        return topK;
    }

    @Override
    public void removePlayer(String name) {
        Player player = playerMap.remove(name);
        if (player != null) {
            maxHeap.remove(player);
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
        maxHeap.clear();
    }

    @Override
    public String getImplementationName() {
        return "PriorityQueue (Max-Heap) + HashMap";
    }
}
