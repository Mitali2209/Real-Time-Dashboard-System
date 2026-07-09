package com.leaderboard.main;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;
import com.leaderboard.service.impl.AVLTreeLeaderboardService;
import com.leaderboard.service.impl.MaxHeapLeaderboardService;
import com.leaderboard.service.impl.SegmentTreeLeaderboardService;
import com.leaderboard.service.impl.TreeMapLeaderboardService;

import java.util.*;

/**
 * Main entry point providing an interactive menu-driven console application.
 */
public class Main {
    private static LeaderboardService activeService;
    private static final Scanner scanner = new Scanner(System.in);
    private static final Random random = new Random();

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("  WELCOME TO CHRONOSCORE REAL-TIME LEADERBOARD   ");
        System.out.println("==================================================");

        // Select initial implementation
        activeService = selectImplementation(null);

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> handleAddPlayer();
                    case "2" -> handleUpdateScore();
                    case "3" -> handleGetRankAndScore();
                    case "4" -> handleGetTopK();
                    case "5" -> handleRemovePlayer();
                    case "6" -> handleGenerateTelemetry();
                    case "7" -> activeService = selectImplementation(activeService);
                    case "8" -> handleRunBenchmark();
                    case "9" -> {
                        running = false;
                        System.out.println("Exiting ChronoScore Leaderboard. Goodbye!");
                    }
                    default -> System.out.println("Invalid option. Please try again.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n--------------------------------------------------");
        System.out.println("Active DSA Engine: " + activeService.getImplementationName());
        System.out.println("--------------------------------------------------");
        System.out.println("1. Add New Player");
        System.out.println("2. Update Player Score");
        System.out.println("3. Get Player Rank & Score");
        System.out.println("4. Get Top-K Players");
        System.out.println("5. Remove Player");
        System.out.println("6. Simulate Game Telemetry (Add Random Players)");
        System.out.println("7. Switch DSA Engine (Data will be preserved)");
        System.out.println("8. Run DSA Performance Benchmark");
        System.out.println("9. Exit");
        System.out.print("Select an option: ");
    }

    private static LeaderboardService selectImplementation(LeaderboardService currentService) {
        System.out.println("\nSelect a DSA Engine Implementation:");
        System.out.println("1. Custom AVL Order Statistics Tree [Rank: O(log n), Top-K: O(K)] (Recommended)");
        System.out.println("2. Standard TreeSet + HashMap       [Rank: O(n),     Top-K: O(K)]");
        System.out.println("3. PriorityQueue (Max-Heap)         [Rank: O(n log n), Top-K: O(n + k log n)]");
        System.out.println("4. Segment Tree (Bounded Range)     [Rank: O(log M), Top-K: O(log M + K)]");
        System.out.print("Enter choice (1-4): ");

        String choice = scanner.nextLine().trim();
        LeaderboardService newService;
        switch (choice) {
            case "1" -> newService = new AVLTreeLeaderboardService();
            case "2" -> newService = new TreeMapLeaderboardService();
            case "3" -> newService = new MaxHeapLeaderboardService();
            case "4" -> newService = new SegmentTreeLeaderboardService();
            default -> {
                System.out.println("Invalid choice. Defaulting to Custom AVL Tree.");
                newService = new AVLTreeLeaderboardService();
            }
        }

        // Migrate data if switching
        if (currentService != null) {
            List<Player> allPlayers = currentService.getTopK(Integer.MAX_VALUE);
            int migratedCount = 0;
            for (Player p : allPlayers) {
                try {
                    newService.addPlayer(p.getName(), p.getScore());
                    migratedCount++;
                } catch (Exception e) {
                    System.out.printf("Could not migrate %s: %s\n", p.getName(), e.getMessage());
                }
            }
            System.out.printf("Engine switched successfully! Migrated %d players.\n", migratedCount);
        } else {
            System.out.println("DSA Engine initialized: " + newService.getImplementationName());
        }
        return newService;
    }

    private static void handleAddPlayer() {
        System.out.print("Enter player name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        System.out.print("Enter initial score: ");
        int score = Integer.parseInt(scanner.nextLine().trim());

        activeService.addPlayer(name, score);
        System.out.printf("Player '%s' added with score %d. Rank: %d\n", name, score, activeService.getRank(name));
    }

    private static void handleUpdateScore() {
        System.out.print("Enter player name: ");
        String name = scanner.nextLine().trim();
        int currentScore = activeService.getScore(name);
        if (currentScore == -1) {
            System.out.println("Player not found.");
            return;
        }

        System.out.println("Current score: " + currentScore);
        System.out.println("Choose update type:");
        System.out.println("1. Relative change (increment / decrement)");
        System.out.println("2. Absolute change (set new score)");
        System.out.print("Choice: ");
        String type = scanner.nextLine().trim();

        System.out.print("Enter score value: ");
        int value = Integer.parseInt(scanner.nextLine().trim());

        boolean isAbsolute = type.equals("2");
        activeService.updateScore(name, value, isAbsolute);
        System.out.printf("Score updated! New score: %d, New Rank: %d\n", activeService.getScore(name), activeService.getRank(name));
    }

    private static void handleGetRankAndScore() {
        System.out.print("Enter player name: ");
        String name = scanner.nextLine().trim();
        int score = activeService.getScore(name);
        if (score == -1) {
            System.out.println("Player not found.");
            return;
        }
        int rank = activeService.getRank(name);
        System.out.printf("Player: %s | Score: %d | Rank: %d\n", name, score, rank);
    }

    private static void handleGetTopK() {
        System.out.print("Enter K (number of top players to retrieve): ");
        int k = Integer.parseInt(scanner.nextLine().trim());
        List<Player> topK = activeService.getTopK(k);

        if (topK.isEmpty()) {
            System.out.println("Leaderboard is empty.");
            return;
        }

        System.out.printf("\n--- Top %d Players ---\n", k);
        for (int i = 0; i < topK.size(); i++) {
            Player p = topK.get(i);
            System.out.printf("%2d. %-15s | Score: %-6d | Last Updated: %d\n", i + 1, p.getName(), p.getScore(), p.getLastUpdated());
        }
    }

    private static void handleRemovePlayer() {
        System.out.print("Enter player name to remove: ");
        String name = scanner.nextLine().trim();
        int score = activeService.getScore(name);
        if (score == -1) {
            System.out.println("Player not found.");
            return;
        }
        activeService.removePlayer(name);
        System.out.printf("Player '%s' removed from the leaderboard.\n", name);
    }

    private static void handleGenerateTelemetry() {
        System.out.print("How many random players to add? ");
        int count = Integer.parseInt(scanner.nextLine().trim());

        String[] firstNames = {"Alpha", "Beta", "Gamma", "Delta", "Omega", "Shadow", "Hunter", "Apex", "Viper", "Phoenix"};
        String[] lastNames = {"Striker", "Rider", "Slayer", "Ghost", "Ninja", "Reaper", "Knight", "Ranger", "Valor", "Zephyr"};

        int added = 0;
        for (int i = 0; i < count; i++) {
            String name = firstNames[random.nextInt(firstNames.length)] + lastNames[random.nextInt(lastNames.length)] + random.nextInt(1000);
            int score = random.nextInt(10000); // within bounds for SegmentTree
            try {
                activeService.addPlayer(name, score);
                added++;
            } catch (Exception ignored) {
                // Ignore duplicates and bounded score errors
            }
        }
        System.out.printf("Telemetry simulation complete. Added %d random players.\n", added);
    }

    private static void handleRunBenchmark() {
        System.out.println("\nLaunching Benchmark Suite...");
        Benchmark.run();
    }
}
