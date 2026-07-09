package com.leaderboard.service;

import com.leaderboard.model.Player;
import java.util.List;

/**
 * Defines the core operations for a real-time competitive leaderboard.
 */
public interface LeaderboardService {

    /**
     * Adds a new player to the leaderboard.
     *
     * @param name  the unique name of the player
     * @param score the initial score of the player
     */
    void addPlayer(String name, int score);

    /**
     * Updates an existing player's score.
     *
     * @param name        the name of the player to update
     * @param scoreChange the score change value
     * @param isAbsolute  if true, sets the score to scoreChange;
     *                    if false, adds scoreChange (can be positive or negative) to current score
     */
    void updateScore(String name, int scoreChange, boolean isAbsolute);

    /**
     * Retrieves the current rank of a specific player (1-based, 1st is highest).
     *
     * @param name the name of the player
     * @return the player's 1-based rank, or -1 if the player does not exist
     */
    int getRank(String name);

    /**
     * Retrieves the top K players sorted by their rank.
     *
     * @param k the number of top players to retrieve
     * @return a list of top K players
     */
    List<Player> getTopK(int k);

    /**
     * Removes a player from the leaderboard.
     *
     * @param name the name of the player to remove
     */
    void removePlayer(String name);

    /**
     * Gets the score of a player.
     *
     * @param name the name of the player
     * @return the player's current score, or -1 if they do not exist
     */
    int getScore(String name);

    /**
     * Clears all players from the leaderboard.
     */
    void clear();

    /**
     * Gets the name of this implementation for user display.
     *
     * @return implementation name string
     */
    String getImplementationName();
}
