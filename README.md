# ChronoScore: Real-Time Competitive Leaderboard System

ChronoScore is a highly optimized, real-time gaming leaderboard system implemented in Java. The project simulates a competitive gaming lobby where players are ranked by score, and rankings are updated dynamically as player actions occur. 

This project is built to showcase advanced **Data Structures and Algorithms (DSA)** in a production-style layout. It provides **four alternative engine implementations** of the core leaderboard interface, allowing for direct comparison of time complexities and trade-offs.

---

## 🚀 Key Features
1. **Real-time Ranking**: Compute 1-based ranks dynamically.
2. **Deterministic Tie-Breaking**:
   - **Primary**: Score (Descending).
   - **Secondary**: Achievement Timestamp (Ascending) - First player to reach the score holds the higher rank.
   - **Tertiary**: Player Name (Alphabetical) - Final fallback guarantee.
3. **Four Plug-and-Play Engines**: Compare standard Java structures with custom implementations (AVL Tree & Segment Tree).
4. **Interactive Desktop GUI Dashboard**: Manage players and scores in real-time, query ranks, and reset the board via a clean desktop Swing interface.
5. **Interactive CLI & Telemetry Simulation**: Simulate mock game telemetry and observe ranking adjustments.
6. **Benchmark Suite**: Automatically measure latency of core operations across implementations.

---

## 📊 DSA Implementation Trade-Offs

Let $N$ be the number of active players, $K$ be the number of top players requested, and $M$ be the maximum score range (fixed at $100,000$ for the Segment Tree).

| Operation | Custom AVL Tree (Order Statistics) | Standard `TreeSet` + `HashMap` | `PriorityQueue` (Max-Heap) | Segment Tree (Bounded Range) |
| :--- | :---: | :---: | :---: | :---: |
| **Add Player** | $O(\log N)$ | $O(\log N)$ | $O(\log N)$ | $O(\log M + \log T)$ |
| **Get Score** | $O(1)$ | $O(1)$ | $O(1)$ | $O(1)$ |
| **Get Rank** | $O(\log N)$ | $O(N)$ | $O(N \log N)$ | $O(\log M + T)$ |
| **Update Score** | $O(\log N)$ | $O(\log N)$ | $O(N)$ | $O(\log M + \log T)$ |
| **Get Top-K** | $O(K)$ | $O(K)$ | $O(N + K \log N)$ | $O(\log M + K)$ |
| **Remove Player** | $O(\log N)$ | $O(\log N)$ | $O(N)$ | $O(\log M + \log T)$ |

*Note: $T$ represents the number of players tied at the exact same score.*

### Structural Analysis & Rationale

1. **Custom AVL Order Statistics Tree** *(Recommended)*
   - **Why**: Standard Java structures (like `TreeSet` or `TreeMap`) do not maintain subtree sizes, making it impossible to query a key's index (rank) in less than $O(N)$ time. By custom-building a balanced AVL tree where each node tracks `size` (number of nodes in its subtree), we achieve true $O(\log N)$ ranks and updates.
   - **Top-K**: Takes $O(K)$ time via a partial in-order traversal.

2. **Standard TreeSet + HashMap**
   - **Why**: Serves as our baseline implementation. Although updates are $O(\log N)$, finding the rank of a player requires calling `headSet(player).size()`, which performs a linear traversal ($O(N)$) under the hood.

3. **PriorityQueue (Max-Heap) + HashMap**
   - **Why**: A heap is optimized for retrieving the maximum value ($O(1)$) or extracting top elements. However, finding or removing a specific player in a standard Java `PriorityQueue` requires a linear search ($O(N)$), making score updates and rank lookups extremely inefficient.

4. **Segment Tree (Bounded Range)**
   - **Why**: If player scores are bounded (e.g., $0 \le \text{score} \le 100,000$), we can use a Segment Tree where leaves represent scores. The Segment Tree stores the number of players with each score.
   - **Complexity**: Rank is determined in $O(\log M)$ by running a Range Sum Query over $[S+1, 100,000]$. Secondary tie-breaks are resolved using a score-to-players map.

---

## 📁 Package Structure

```
src/
├── main/
│   └── java/
│       └── com/
│           └── leaderboard/
│               ├── main/
│               │   ├── Main.java         # Interactive CLI App
│               │   ├── Benchmark.java    # Performance benchmark suite
│               │   └── LeaderboardGuiApp.java # Desktop GUI Dashboard
│               ├── model/
│               │   └── Player.java       # Represents a competitor (Comparable)
│               └── service/
│                   ├── LeaderboardService.java # Unified interface
│                   └── impl/
│                       ├── AVLTreeLeaderboardService.java     # Custom AVL Tree Engine
│                       ├── TreeMapLeaderboardService.java     # TreeSet Engine
│                       ├── MaxHeapLeaderboardService.java     # PriorityQueue Engine
│                       └── SegmentTreeLeaderboardService.java # Segment Tree Engine
└── test/
    └── java/
        └── com/
            └── leaderboard/
                └── service/
                    └── LeaderboardServiceTest.java # JUnit 5 verification suite
```

---

## 🛠️ Build & Execution Instructions

Ensure you have **Java 17+** and **Maven** installed.

### 1. Compile the Project
```bash
mvn clean compile
```

### 2. Run Unit Tests
Execute the JUnit 5 test suite to verify ranking, score changes, and tie-breaking:
```bash
mvn test
```

### 3. Launch Interactive CLI
Run the menu-driven simulator to interactively add players, view real-time rank updates, and test different DSA configurations:
```bash
mvn exec:java -Dexec.mainClass="com.leaderboard.main.Main"
```

### 4. Run the Performance Benchmark
Compare all 4 implementations under heavy load ($10,000$ players, $1,000$ random rank queries, and updates):
```bash
mvn exec:java -Dexec.mainClass="com.leaderboard.main.Benchmark"
```

### 5. Launch Real-Time Leaderboard GUI
Run the graphical desktop dashboard to manage players, scores, and view real-time rank updates:
```bash
mvn exec:java -Dexec.mainClass="com.leaderboard.main.LeaderboardGuiApp"
```

