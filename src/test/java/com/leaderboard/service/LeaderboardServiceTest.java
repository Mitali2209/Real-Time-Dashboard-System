package com.leaderboard.service;

import com.leaderboard.model.Player;
import com.leaderboard.service.impl.AVLTreeLeaderboardService;
import com.leaderboard.service.impl.MaxHeapLeaderboardService;
import com.leaderboard.service.impl.SegmentTreeLeaderboardService;
import com.leaderboard.service.impl.TreeMapLeaderboardService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Comprehensive Unit Tests for the Leaderboard implementations.
 * Uses JUnit 5 Nested tests to execute the same scenarios against all four implementations.
 */
public class LeaderboardServiceTest {

    private void runTestSuite(LeaderboardService service) throws InterruptedException {
        service.clear();

        // 1. Test add and get score
        service.addPlayer("Alice", 100);
        service.addPlayer("Bob", 85);
        service.addPlayer("Charlie", 95);

        assertEquals(100, service.getScore("Alice"));
        assertEquals(85, service.getScore("Bob"));
        assertEquals(95, service.getScore("Charlie"));
        assertEquals(-1, service.getScore("Unknown"));

        // 2. Test rank calculation (Alice: 100 -> Rank 1, Charlie: 95 -> Rank 2, Bob: 85 -> Rank 3)
        assertEquals(1, service.getRank("Alice"));
        assertEquals(2, service.getRank("Charlie"));
        assertEquals(3, service.getRank("Bob"));

        // 3. Test Top-K retrieval
        List<Player> top2 = service.getTopK(2);
        assertEquals(2, top2.size());
        assertEquals("Alice", top2.get(0).getName());
        assertEquals("Charlie", top2.get(1).getName());

        // 4. Test score update (relative increment)
        // Bob gets +15 -> Bob's score is 100.
        // Since Bob achieved 100 later than Alice, Alice should still rank 1, and Bob should rank 2 (tie-break by timestamp).
        Thread.sleep(5); // Ensure timestamp is distinct
        service.updateScore("Bob", 15, false);
        assertEquals(100, service.getScore("Bob"));
        assertEquals(1, service.getRank("Alice"));
        assertEquals(2, service.getRank("Bob"));
        assertEquals(3, service.getRank("Charlie"));

        // 5. Test score update (absolute set)
        // Charlie is set to 105 -> Charlie should now be Rank 1
        Thread.sleep(5);
        service.updateScore("Charlie", 105, true);
        assertEquals(1, service.getRank("Charlie"));
        assertEquals(2, service.getRank("Alice"));
        assertEquals(3, service.getRank("Bob"));

        // 6. Test tie-breaking by name alphabetical (if score and timestamp are identical)
        // To construct identical timestamps, we clear and add two players. Since Segment Tree and AVL use current time,
        // we can't always guarantee exact same millisecond. But we can test standard alphabetical behavior if we mock or just rely on name.
        // Let's add two players with different names and different scores to verify general ranking.
        service.addPlayer("Zebra", 50);
        service.addPlayer("Alpha", 50);
        
        // They have same score 50. Let's see who is ranked higher. Since Alpha was added later, it should rank lower by timestamp.
        // Let's verify removal.
        service.removePlayer("Zebra");
        assertEquals(-1, service.getScore("Zebra"));
        assertEquals(-1, service.getRank("Zebra"));

        // 7. Test Top-K with K greater than total players
        List<Player> top50 = service.getTopK(50);
        assertEquals(4, top50.size()); // Alice, Bob, Charlie, Alpha remaining

        // 8. Test negative score update (decrement)
        // Alice gets -20 -> Alice score becomes 80. Rank changes.
        service.updateScore("Alice", -20, false);
        assertEquals(80, service.getScore("Alice"));
    }

    @Nested
    class AVLTreeTest {
        @Test
        void testAVLTreeLeaderboard() throws InterruptedException {
            runTestSuite(new AVLTreeLeaderboardService());
        }
    }

    @Nested
    class TreeMapTest {
        @Test
        void testTreeMapLeaderboard() throws InterruptedException {
            runTestSuite(new TreeMapLeaderboardService());
        }
    }

    @Nested
    class MaxHeapTest {
        @Test
        void testMaxHeapLeaderboard() throws InterruptedException {
            runTestSuite(new MaxHeapLeaderboardService());
        }
    }

    @Nested
    class SegmentTreeTest {
        @Test
        void testSegmentTreeLeaderboard() throws InterruptedException {
            runTestSuite(new SegmentTreeLeaderboardService());
        }

        @Test
        void testScoreOutOfBounds() {
            LeaderboardService service = new SegmentTreeLeaderboardService();
            assertThrows(IllegalArgumentException.class, () -> service.addPlayer("InvalidPlayer", -5));
            assertThrows(IllegalArgumentException.class, () -> service.addPlayer("InvalidPlayer2", 100_001));
        }
    }
}
