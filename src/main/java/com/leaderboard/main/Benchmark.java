package com.leaderboard.main;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;
import com.leaderboard.service.impl.AVLTreeLeaderboardService;
import com.leaderboard.service.impl.MaxHeapLeaderboardService;
import com.leaderboard.service.impl.SegmentTreeLeaderboardService;
import com.leaderboard.service.impl.TreeMapLeaderboardService;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Benchmarks the four different Leaderboard DSA implementations.
 */
public class Benchmark {

    private static final int NUM_PLAYERS = 10_000;
    private static final int NUM_QUERIES = 1_000;
    private static final int TOP_K_VAL = 10;
    private static final int MAX_SCORE_LIMIT = 100_000;

    public static void main(String[] args) {
        run();
    }

    public static void run() {
        System.out.println("==================================================================================");
        System.out.println("                         LEADERBOARD PERFORMANCE BENCHMARK                        ");
        System.out.println("==================================================================================");
        System.out.printf("Scale: %d Players | %d Ranks/Updates | %d Top-%d Requests\n",
                NUM_PLAYERS, NUM_QUERIES, NUM_QUERIES, TOP_K_VAL);
        System.out.println("==================================================================================");

        List<LeaderboardService> services = new ArrayList<>();
        services.add(new AVLTreeLeaderboardService());
        services.add(new TreeMapLeaderboardService());
        services.add(new MaxHeapLeaderboardService());
        services.add(new SegmentTreeLeaderboardService());

        // Print header
        System.out.printf("%-35s | %-12s | %-12s | %-12s | %-12s\n",
                "Implementation", "Add (ms)", "GetRank (ms)", "Update (ms)", "Top-K (ms)");
        System.out.println("----------------------------------------------------------------------------------");

        for (LeaderboardService service : services) {
            runBenchmarkForService(service);
        }
        System.out.println("==================================================================================");
    }

    private static void runBenchmarkForService(LeaderboardService service) {
        Random random = new Random(42); // fixed seed for consistency
        List<String> playerNames = new ArrayList<>();
        
        // Generate player names
        for (int i = 0; i < NUM_PLAYERS; i++) {
            playerNames.add("Player_" + i);
        }

        // 1. Benchmark Insertion
        long start = System.currentTimeMillis();
        for (int i = 0; i < NUM_PLAYERS; i++) {
            service.addPlayer(playerNames.get(i), random.nextInt(MAX_SCORE_LIMIT));
        }
        long addTime = System.currentTimeMillis() - start;

        // 2. Benchmark Rank Query
        start = System.currentTimeMillis();
        for (int i = 0; i < NUM_QUERIES; i++) {
            String name = playerNames.get(random.nextInt(NUM_PLAYERS));
            service.getRank(name);
        }
        long rankTime = System.currentTimeMillis() - start;

        // 3. Benchmark Score Updates
        start = System.currentTimeMillis();
        for (int i = 0; i < NUM_QUERIES; i++) {
            String name = playerNames.get(random.nextInt(NUM_PLAYERS));
            // Keep scores within bounded range for SegmentTree
            int change = random.nextInt(10) - 5; // increment/decrement by [-5, 4]
            int currentScore = service.getScore(name);
            if (currentScore + change >= 0 && currentScore + change <= MAX_SCORE_LIMIT) {
                service.updateScore(name, change, false);
            } else {
                service.updateScore(name, 10, true);
            }
        }
        long updateTime = System.currentTimeMillis() - start;

        // 4. Benchmark Top-K
        start = System.currentTimeMillis();
        for (int i = 0; i < NUM_QUERIES; i++) {
            service.getTopK(TOP_K_VAL);
        }
        long topKTime = System.currentTimeMillis() - start;

        // Print results row
        System.out.printf("%-35s | %-12d | %-12d | %-12d | %-12d\n",
                service.getImplementationName(), addTime, rankTime, updateTime, topKTime);
    }
}
