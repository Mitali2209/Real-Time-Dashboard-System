package com.leaderboard.main;

import com.leaderboard.model.Player;
import com.leaderboard.service.LeaderboardService;
import com.leaderboard.service.impl.MaxHeapLeaderboardService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Random;

public class LeaderboardGuiApp extends JFrame {

    private final LeaderboardService leaderboard;
    private final DefaultTableModel tableModel;
    private final JLabel totalPlayersLabel;

    // Add/Update fields
    private final JTextField addNameField;
    private final JTextField addScoreField;
    private final JCheckBox isAbsoluteCheckbox;

    // Remove fields
    private final JTextField removeNameField;

    // Query fields
    private final JTextField queryNameField;
    private final JLabel queryResultLabel;

    // Telemetry Generator helpers
    private final Random random = new Random();
    private final String[] firstNames = {"Alpha", "Beta", "Gamma", "Delta", "Omega", "Shadow", "Hunter", "Apex", "Viper", "Phoenix"};
    private final String[] lastNames = {"Striker", "Rider", "Slayer", "Ghost", "Ninja", "Reaper", "Knight", "Ranger", "Valor", "Zephyr"};

    public LeaderboardGuiApp() {
        // Initialize Leaderboard Service with PriorityQueue (Max-Heap) engine
        this.leaderboard = new MaxHeapLeaderboardService();
        initializeMockData();

        // Set Frame configuration
        setTitle("ChronoScore: Real-Time Leaderboard System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(950, 600);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(171, 124, 229)); // Purple #AB7CE5
        headerPanel.setLayout(new BoxLayout(headerPanel, BoxLayout.Y_AXIS));
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        JLabel titleLabel = new JLabel("ChronoScore: Real-Time Leaderboard System");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(titleLabel);

        headerPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        JLabel subtitleLabel = new JLabel("Engine: PriorityQueue (Max-Heap) Implementation");
        subtitleLabel.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        subtitleLabel.setForeground(new Color(240, 240, 240));
        subtitleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        headerPanel.add(subtitleLabel);

        add(headerPanel, BorderLayout.NORTH);

        // Main content SplitPane (Left: Controls, Right: Table)
        JPanel mainContentPanel = new JPanel(new BorderLayout(10, 10));
        mainContentPanel.setBorder(new EmptyBorder(10, 15, 10, 15));

        // Left Controls Panel
        JPanel controlsPanel = new JPanel();
        controlsPanel.setLayout(new BoxLayout(controlsPanel, BoxLayout.Y_AXIS));
        controlsPanel.setPreferredSize(new Dimension(340, 0));
        controlsPanel.setBackground(new Color(245, 246, 248));
        controlsPanel.setBorder(new EmptyBorder(5, 5, 5, 5));

        // Section 1: Add/Update Player
        JPanel addPanel = new JPanel(new GridBagLayout());
        addPanel.setBackground(Color.WHITE);
        addPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Add or Update Player",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        addPanel.add(new JLabel("Player Name:"), gbc);
        gbc.gridx = 1;
        addNameField = new JTextField(12);
        addPanel.add(addNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        addPanel.add(new JLabel("Score / Change:"), gbc);
        gbc.gridx = 1;
        addScoreField = new JTextField(12);
        addPanel.add(addScoreField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        isAbsoluteCheckbox = new JCheckBox("Set absolute score", true);
        isAbsoluteCheckbox.setBackground(Color.WHITE);
        isAbsoluteCheckbox.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        addPanel.add(isAbsoluteCheckbox, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton addBtn = new JButton("Add / Update Player");
        addBtn.setBackground(new Color(171, 124, 229));
        addBtn.setForeground(Color.WHITE);
        addBtn.setOpaque(true);
        addBtn.setBorderPainted(false);
        addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        addBtn.setFocusPainted(false);
        addBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addBtn.addActionListener(e -> handleAddOrUpdate());
        addPanel.add(addBtn, gbc);

        controlsPanel.add(addPanel);
        controlsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Section 2: Remove Player
        JPanel removePanel = new JPanel(new GridBagLayout());
        removePanel.setBackground(Color.WHITE);
        removePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Remove Player",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12)
        ));

        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        removePanel.add(new JLabel("Player Name:"), gbc);
        gbc.gridx = 1;
        removeNameField = new JTextField(12);
        removePanel.add(removeNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JButton removeBtn = new JButton("Remove Player");
        removeBtn.setBackground(new Color(255, 107, 107)); // Light Red
        removeBtn.setForeground(Color.WHITE);
        removeBtn.setOpaque(true);
        removeBtn.setBorderPainted(false);
        removeBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        removeBtn.setFocusPainted(false);
        removeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        removeBtn.addActionListener(e -> handleRemove());
        removePanel.add(removeBtn, gbc);

        controlsPanel.add(removePanel);
        controlsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Section 3: Query Player
        JPanel queryPanel = new JPanel(new GridBagLayout());
        queryPanel.setBackground(Color.WHITE);
        queryPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Query Rank & Score",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 12)
        ));

        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0;
        queryPanel.add(new JLabel("Player Name:"), gbc);
        gbc.gridx = 1;
        queryNameField = new JTextField(12);
        queryPanel.add(queryNameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        JButton queryBtn = new JButton("Check Rank & Score");
        queryBtn.setBackground(new Color(171, 124, 229));
        queryBtn.setForeground(Color.WHITE);
        queryBtn.setOpaque(true);
        queryBtn.setBorderPainted(false);
        queryBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        queryBtn.setFocusPainted(false);
        queryBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        queryBtn.addActionListener(e -> handleQuery());
        queryPanel.add(queryBtn, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        queryResultLabel = new JLabel("Result will be shown here", JLabel.CENTER);
        queryResultLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        queryResultLabel.setForeground(new Color(80, 80, 80));
        queryPanel.add(queryResultLabel, gbc);

        controlsPanel.add(queryPanel);
        controlsPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Section 4: System Actions
        JButton clearBtn = new JButton("Clear Leaderboard");
        clearBtn.setBackground(new Color(255, 209, 102)); // Yellow
        clearBtn.setForeground(Color.BLACK);
        clearBtn.setOpaque(true);
        clearBtn.setBorderPainted(false);
        clearBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        clearBtn.setFocusPainted(false);
        clearBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        clearBtn.addActionListener(e -> handleClear());
        clearBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        clearBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        controlsPanel.add(clearBtn);

        mainContentPanel.add(controlsPanel, BorderLayout.WEST);

        // Right Leaderboard Panel
        JPanel leaderboardPanel = new JPanel(new BorderLayout());
        leaderboardPanel.setBackground(Color.WHITE);
        leaderboardPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                "Real-Time Standings (Top 15)",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 14)
        ));

        String[] columnNames = {"Rank", "Player Name", "Score", "Achievement Time"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // read-only
            }
        };

        JTable leaderboardTable = new JTable(tableModel);
        leaderboardTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        leaderboardTable.setRowHeight(28);
        leaderboardTable.setGridColor(new Color(235, 235, 235));

        // Style header
        JTableHeader tableHeader = leaderboardTable.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(new Color(230, 230, 230));
        tableHeader.setForeground(new Color(51, 51, 51));

        // Column Alignment
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        leaderboardTable.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        leaderboardTable.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        leaderboardTable.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(leaderboardTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        leaderboardPanel.add(scrollPane, BorderLayout.CENTER);

        mainContentPanel.add(leaderboardPanel, BorderLayout.CENTER);

        add(mainContentPanel, BorderLayout.CENTER);

        // Status bar panel
        JPanel statusBar = new JPanel(new BorderLayout());
        statusBar.setBorder(new EmptyBorder(5, 15, 5, 15));
        statusBar.setBackground(new Color(230, 230, 230));
        totalPlayersLabel = new JLabel("Total Players: 0");
        totalPlayersLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusBar.add(totalPlayersLabel, BorderLayout.WEST);

        add(statusBar, BorderLayout.SOUTH);

        // Initial table load
        refreshLeaderboardTable();
    }

    private void initializeMockData() {
        leaderboard.clear();
    }

    private void refreshLeaderboardTable() {
        tableModel.setRowCount(0);
        List<Player> topPlayers = leaderboard.getTopK(15);
        int rank = 1;
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm:ss.SSS");
        for (Player p : topPlayers) {
            tableModel.addRow(new Object[]{
                    rank++,
                    p.getName(),
                    p.getScore(),
                    sdf.format(new Date(p.getLastUpdated()))
            });
        }
        // Total players size is the size of getTopK(all)
        int size = leaderboard.getTopK(Integer.MAX_VALUE).size();
        totalPlayersLabel.setText("Total Registered Players: " + size);
    }

    private void handleAddOrUpdate() {
        String name = addNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Player name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int score;
        try {
            score = Integer.parseInt(addScoreField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Score must be a valid integer.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        boolean isAbsolute = isAbsoluteCheckbox.isSelected();

        // Check if player exists to determine operation
        int currentScore = leaderboard.getScore(name);
        if (currentScore == -1) {
            // New player
            leaderboard.addPlayer(name, score);
        } else {
            // Existing player
            leaderboard.updateScore(name, score, isAbsolute);
        }

        addNameField.setText("");
        addScoreField.setText("");
        refreshLeaderboardTable();
    }

    private void handleRemove() {
        String name = removeNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Player name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int existingScore = leaderboard.getScore(name);
        if (existingScore == -1) {
            JOptionPane.showMessageDialog(this, "Player not found on leaderboard.", "Query Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        leaderboard.removePlayer(name);
        removeNameField.setText("");
        refreshLeaderboardTable();
    }

    private void handleQuery() {
        String name = queryNameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Player name cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int score = leaderboard.getScore(name);
        int rank = leaderboard.getRank(name);

        if (rank == -1 || score == -1) {
            queryResultLabel.setText("Player '" + name + "' not found.");
            queryResultLabel.setForeground(Color.RED);
        } else {
            queryResultLabel.setText(String.format("Player: %s | Rank: %d | Score: %d", name, rank, score));
            queryResultLabel.setForeground(new Color(0, 128, 0)); // Green
        }
    }

    // Simulated telemetry method removed

    private void handleClear() {
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to clear the leaderboard?", "Confirm Clear", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            leaderboard.clear();
            refreshLeaderboardTable();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            LeaderboardGuiApp app = new LeaderboardGuiApp();
            app.setVisible(true);
        });
    }
}
