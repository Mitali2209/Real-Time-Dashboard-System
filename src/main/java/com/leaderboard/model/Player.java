package com.leaderboard.model;

import java.util.Objects;

/**
 * Represents a competitor on the leaderboard.
 * 
 * Implements Comparable to establish a strict total ordering for ranking.
 * The ranking criteria (and thus comparison) are:
 * 1. Score (Descending) - Highest score first.
 * 2. Timestamp of last update (Ascending) - Earliest score achievement wins ties.
 * 3. Player Name (Ascending, alphabetical) - Final deterministic tie-breaker.
 */
public class Player implements Comparable<Player> {
    private final String name;
    private int score;
    private long lastUpdated;

    /**
     * Constructs a Player with an initial score and the current epoch timestamp.
     *
     * @param name  the unique identifier of the player
     * @param score the initial score
     */
    public Player(String name, int score) {
        this.name = name;
        this.score = score;
        this.lastUpdated = System.currentTimeMillis();
    }

    /**
     * Constructs a Player with a specified timestamp (useful for simulation or testing).
     *
     * @param name        the unique identifier of the player
     * @param score       the initial score
     * @param lastUpdated the timestamp of the last score achievement/update
     */
    public Player(String name, int score, long lastUpdated) {
        this.name = name;
        this.score = score;
        this.lastUpdated = lastUpdated;
    }

    public String getName() {
        return name;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public long getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(long lastUpdated) {
        this.lastUpdated = lastUpdated;
    }

    /**
     * Compares this player to another player for ordering.
     * 
     * Time Complexity: O(1)
     * 
     * @param other the other player to compare to
     * @return a negative integer, zero, or a positive integer as this player
     *         is less than (higher rank), equal to, or greater than (lower rank) the specified player.
     */
    @Override
    public int compareTo(Player other) {
        if (this == other) {
            return 0;
        }
        
        // 1. Primary: Score descending (higher score is "smaller" in natural ordering / higher in rank)
        if (this.score != other.score) {
            return Integer.compare(other.score, this.score);
        }
        
        // 2. Secondary: Last update timestamp ascending (earlier update is "smaller" / higher in rank)
        if (this.lastUpdated != other.lastUpdated) {
            return Long.compare(this.lastUpdated, other.lastUpdated);
        }
        
        // 3. Tertiary: Alphabetical tie-breaker on unique player names (ascending)
        return this.name.compareTo(other.name);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Player player = (Player) o;
        return Objects.equals(name, player.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name);
    }

    @Override
    public String toString() {
        return String.format("%s (Score: %d, Updated: %d)", name, score, lastUpdated);
    }
}
