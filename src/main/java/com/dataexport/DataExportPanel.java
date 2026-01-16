package com.dataexport;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.PluginPanel;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.io.File;
import java.util.List;
import java.util.Map;

@Slf4j
public class DataExportPanel extends PluginPanel
{
    private final Client client;
    private final ClientThread clientThread;
    private final DataExportService dataExportService;
    private final DataExportConfig config;
    private final ConfigManager configManager;

    private final JLabel playerNameLabel;
    private final JLabel combatLevelLabel;
    private final JLabel totalLevelLabel;
    private final JLabel questPointsLabel;
    private final JLabel bankItemsLabel;
    private final JTextArea statusArea;
    
    // Debouncing timestamps to prevent excessive UI updates
    private volatile long lastSkillUpdate = 0;
    private volatile long lastQuestUpdate = 0;
    private volatile long lastBankUpdate = 0;
    private static final long UPDATE_COOLDOWN_MS = 5000; // 5 second cooldown

    public DataExportPanel(Client client, ClientThread clientThread, DataExportService dataExportService, DataExportConfig config, ConfigManager configManager)
    {
        super(false);
        removeAll();
        this.client = client;
        this.clientThread = clientThread;
        this.dataExportService = dataExportService;
        this.config = config;
        this.configManager = configManager;

        setLayout(new BorderLayout());
        setBackground(ColorScheme.DARK_GRAY_COLOR);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
        mainPanel.setBorder(new EmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Data Export");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        mainPanel.add(titleLabel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 10)));

        // Player Info Label
        JPanel playerInfoLabelPanel = new JPanel();
        playerInfoLabelPanel.setLayout(new BoxLayout(playerInfoLabelPanel, BoxLayout.X_AXIS));
        playerInfoLabelPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
        playerInfoLabelPanel.setMaximumSize(new Dimension(240, 20));
        playerInfoLabelPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel playerInfoLabel = new JLabel("Player Info:");
        playerInfoLabel.setForeground(Color.WHITE);
        playerInfoLabelPanel.add(playerInfoLabel);
        playerInfoLabelPanel.add(Box.createHorizontalGlue());
        
        mainPanel.add(playerInfoLabelPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        // Player Info Section
        JPanel playerInfoPanel = createInfoPanel();
        playerNameLabel = createInfoLabel("Player: Not logged in");
        combatLevelLabel = createInfoLabel("Combat Level: -");
        totalLevelLabel = createInfoLabel("Total Level: -");
        questPointsLabel = createInfoLabel("Quests Completed: -");
        bankItemsLabel = createInfoLabel("Bank Items: -");

        playerInfoPanel.add(playerNameLabel);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        playerInfoPanel.add(combatLevelLabel);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        playerInfoPanel.add(totalLevelLabel);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        playerInfoPanel.add(questPointsLabel);
        playerInfoPanel.add(Box.createRigidArea(new Dimension(0, 3)));
        playerInfoPanel.add(bankItemsLabel);

        mainPanel.add(playerInfoPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Export Buttons Section
        JPanel exportButtonsPanel = createButtonPanel();
        
        JButton exportAllButton = createButton("Export All Data");
        exportAllButton.addActionListener(e -> exportAllData());
        exportButtonsPanel.add(exportAllButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton exportSkillsButton = createButton("Export Skills");
        exportSkillsButton.addActionListener(e -> exportSkills());
        exportButtonsPanel.add(exportSkillsButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton exportQuestsButton = createButton("Export Quests");
        exportQuestsButton.addActionListener(e -> exportQuests());
        exportButtonsPanel.add(exportQuestsButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton exportBankButton = createButton("Export Bank");
        exportBankButton.addActionListener(e -> exportBank());
        exportButtonsPanel.add(exportBankButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton exportInventoryButton = createButton("Export Inventory");
        exportInventoryButton.addActionListener(e -> exportInventory());
        exportButtonsPanel.add(exportInventoryButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton exportDiariesButton = createButton("Export Diaries");
        exportDiariesButton.addActionListener(e -> exportAchievementDiaries());
        exportButtonsPanel.add(exportDiariesButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        JButton refreshButton = createButton("Refresh Data");
        refreshButton.addActionListener(e -> refreshAllData());
        exportButtonsPanel.add(refreshButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton setFolderButton = createButton("Set Export Folder");
        setFolderButton.addActionListener(e -> chooseExportFolder());
        exportButtonsPanel.add(setFolderButton);
        exportButtonsPanel.add(Box.createRigidArea(new Dimension(0, 8)));

        JButton openFolderButton = createButton("Open Export Folder");
        openFolderButton.addActionListener(e -> openExportFolder());
        exportButtonsPanel.add(openFolderButton);

        mainPanel.add(exportButtonsPanel);
        mainPanel.add(Box.createRigidArea(new Dimension(0, 15)));

        // Status Area
        JPanel statusPanel = new JPanel();
        statusPanel.setLayout(new BoxLayout(statusPanel, BoxLayout.Y_AXIS));
        statusPanel.setBackground(ColorScheme.DARK_GRAY_COLOR);
        statusPanel.setMaximumSize(new Dimension(220, Integer.MAX_VALUE));
        statusPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel statusLabel = new JLabel("Status:");
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        statusPanel.add(statusLabel);
        statusPanel.add(Box.createRigidArea(new Dimension(0, 5)));

        statusArea = new JTextArea(8, 20);
        statusArea.setEditable(false);
        statusArea.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        statusArea.setForeground(Color.WHITE);
        statusArea.setBorder(new EmptyBorder(5, 5, 5, 5));
        statusArea.setLineWrap(true);
        statusArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(statusArea);
        scrollPane.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollPane.setPreferredSize(new Dimension(220, 150));
        scrollPane.setMaximumSize(new Dimension(220, 150));
        scrollPane.setMinimumSize(new Dimension(220, 150));
        statusPanel.add(scrollPane);
        
        mainPanel.add(statusPanel);

        add(mainPanel, BorderLayout.NORTH);
        revalidate();
        repaint();
    }

    private JPanel createInfoPanel()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(ColorScheme.DARKER_GRAY_COLOR);
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));
        panel.setMaximumSize(new Dimension(240, Integer.MAX_VALUE));
        panel.setAlignmentX(Component.CENTER_ALIGNMENT);
        return panel;
    }

    private JPanel createButtonPanel()
    {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(ColorScheme.DARK_GRAY_COLOR);
        return panel;
    }

    private JLabel createInfoLabel(String text)
    {
        JLabel label = new JLabel(text);
        label.setForeground(Color.WHITE);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JButton createButton(String text)
    {
        JButton button = new JButton(text);
        Color normalColor = ColorScheme.DARKER_GRAY_COLOR;
        Color hoverColor = new Color(60, 60, 60);
        button.setUI(new BasicButtonUI());
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setMaximumSize(new Dimension(220, 32));
        button.setMinimumSize(new Dimension(220, 32));
        button.setPreferredSize(new Dimension(220, 32));
        button.setBackground(normalColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setRolloverEnabled(false);
        button.setBorderPainted(false);
        button.setMargin(new Insets(0, 0, 0, 0));
        button.setBorder(new EmptyBorder(6, 8, 6, 8));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.addMouseListener(new java.awt.event.MouseAdapter()
        {
            @Override
            public void mouseEntered(java.awt.event.MouseEvent e)
            {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(java.awt.event.MouseEvent e)
            {
                button.setBackground(normalColor);
            }
        });
        return button;
    }

    public void updatePlayerInfo()
    {
        clientThread.invokeLater(() -> {
            if (client.getLocalPlayer() != null)
            {
                // Fetch data on client thread
                Map<String, Object> playerInfo = dataExportService.getPlayerInfo();
                
                // Update UI on Swing thread
                SwingUtilities.invokeLater(() -> {
                    playerNameLabel.setText("Player: " + playerInfo.get("username"));
                    combatLevelLabel.setText("Combat Level: " + playerInfo.get("combatLevel"));
                });
            }
            else
            {
                SwingUtilities.invokeLater(() -> {
                    playerNameLabel.setText("Player: Not logged in");
                    combatLevelLabel.setText("Combat Level: -");
                    totalLevelLabel.setText("Total Level: -");
                    questPointsLabel.setText("Quests Completed: -");
                    bankItemsLabel.setText("Bank Items: -");
                });
            }
        });
    }

    public void updateSkillsData()
    {
        if (client.getLocalPlayer() == null)
        {
            return;
        }
        
        // Debounce updates - only update if enough time has passed
        long currentTime = System.currentTimeMillis();
        if ((currentTime - lastSkillUpdate) < UPDATE_COOLDOWN_MS)
        {
            return;
        }
        
        // Update timestamp immediately to prevent multiple calls
        lastSkillUpdate = currentTime;
        
        clientThread.invokeLater(() -> {
            try
            {
                // Fetch data on client thread
                List<Map<String, Object>> skills = dataExportService.getSkillsData();
                int totalLevel = skills.stream()
                    .mapToInt(skill -> ((Number) skill.get("level")).intValue())
                    .sum();
                
                // Update UI on Swing thread
                SwingUtilities.invokeLater(() -> {
                    totalLevelLabel.setText("Total Level: " + totalLevel);
                });
            }
            catch (Exception e)
            {
                log.error("Error updating skills data", e);
            }
        });
    }

    public void updateQuestData()
    {
        if (client.getLocalPlayer() == null)
        {
            return;
        }
        
        // Debounce updates - only update if enough time has passed
        long currentTime = System.currentTimeMillis();
        if ((currentTime - lastQuestUpdate) < UPDATE_COOLDOWN_MS)
        {
            return;
        }
        
        // Update timestamp immediately to prevent multiple calls
        lastQuestUpdate = currentTime;
        
        clientThread.invokeLater(() -> {
            try
            {
                // Fetch data on client thread
                List<Map<String, Object>> quests = dataExportService.getQuestsData();
                long completedQuests = quests.stream()
                    .filter(quest -> (Boolean) quest.get("isCompleted"))
                    .count();
                
                // Update UI on Swing thread
                SwingUtilities.invokeLater(() -> {
                    questPointsLabel.setText("Quests Completed: " + completedQuests);
                });
            }
            catch (Exception e)
            {
                log.error("Error updating quest data", e);
            }
        });
    }

    public void updateBankData()
    {
        updateBankDataInternal(false);
    }

    public void updateBankDataImmediate()
    {
        updateBankDataInternal(true);
    }

    private void updateBankDataInternal(boolean bypassDebounce)
    {
        if (client.getLocalPlayer() == null)
        {
            return;
        }
        
        // Debounce updates - only update if enough time has passed
        long currentTime = System.currentTimeMillis();
        if (!bypassDebounce && (currentTime - lastBankUpdate) < UPDATE_COOLDOWN_MS)
        {
            return;
        }
        
        // Update timestamp immediately to prevent multiple calls
        lastBankUpdate = currentTime;
        
        clientThread.invokeLater(() -> {
            try
            {
                // Fetch data on client thread
                Map<String, Object> bank = dataExportService.getBankData();
                
                // Update UI on Swing thread
                SwingUtilities.invokeLater(() -> {
                    bankItemsLabel.setText("Bank Items: " + bank.get("totalItems"));
                });
            }
            catch (Exception e)
            {
                log.error("Error updating bank data", e);
            }
        });
    }

    public void refreshAllData()
    {
        try
        {
            // Reset debouncing timers to allow immediate refresh
            lastSkillUpdate = 0;
            lastQuestUpdate = 0;
            lastBankUpdate = 0;
            
            // These update methods now handle their own threading correctly
            updatePlayerInfo();
            updateSkillsData();
            updateQuestData();
            updateBankData();
            
            SwingUtilities.invokeLater(() -> {
                addStatus("Data refreshed successfully");
            });
        }
        catch (Exception e)
        {
            SwingUtilities.invokeLater(() -> {
                addStatus("Error refreshing data: " + e.getMessage());
            });
            log.error("Error refreshing data", e);
        }
    }

    private void exportAllData()
    {
        if (client.getLocalPlayer() == null)
        {
            addStatus("Error: Not logged in");
            return;
        }

        addStatus("Exporting all data...");
        
        // Export is handled on client thread automatically by the service
        dataExportService.exportAllData().thenAccept(result -> {
            if (result.startsWith("Error"))
            {
                addStatus(result);
            }
            else
            {
                addStatus("Successfully exported to:\n" + result);
            }
        }).exceptionally(e -> {
            addStatus("Export failed: " + e.getMessage());
            log.error("Export failed", e);
            return null;
        });
    }

    private void exportSkills()
    {
        if (client.getLocalPlayer() == null)
        {
            addStatus("Error: Not logged in");
            return;
        }

        addStatus("Exporting skills data...");
        
        // Export is handled on client thread automatically by the service
        dataExportService.exportSkillsData().thenAccept(result -> {
            if (result.startsWith("Error"))
            {
                addStatus(result);
            }
            else
            {
                addStatus("Successfully exported to:\n" + result);
            }
        }).exceptionally(e -> {
            addStatus("Export failed: " + e.getMessage());
            log.error("Export failed", e);
            return null;
        });
    }

    private void exportQuests()
    {
        if (client.getLocalPlayer() == null)
        {
            addStatus("Error: Not logged in");
            return;
        }

        addStatus("Exporting quests data...");
        
        // Export is handled on client thread automatically by the service
        dataExportService.exportQuestsData().thenAccept(result -> {
            if (result.startsWith("Error"))
            {
                addStatus(result);
            }
            else
            {
                addStatus("Successfully exported to:\n" + result);
            }
        }).exceptionally(e -> {
            addStatus("Export failed: " + e.getMessage());
            log.error("Export failed", e);
            return null;
        });
    }

    private void exportBank()
    {
        if (client.getLocalPlayer() == null)
        {
            addStatus("Error: Not logged in");
            return;
        }

        addStatus("Exporting bank data...");
        
        // Export is handled on client thread automatically by the service
        dataExportService.exportBankData().thenAccept(result -> {
            if (result.startsWith("Error"))
            {
                addStatus(result);
            }
            else
            {
                addStatus("Successfully exported to:\n" + result);
            }
        }).exceptionally(e -> {
            addStatus("Export failed: " + e.getMessage());
            log.error("Export failed", e);
            return null;
        });
    }

    private void exportInventory()
    {
        if (client.getLocalPlayer() == null)
        {
            addStatus("Error: Not logged in");
            return;
        }

        addStatus("Exporting inventory data...");

        // Export is handled on client thread automatically by the service
        dataExportService.exportInventoryData().thenAccept(result -> {
            if (result.startsWith("Error"))
            {
                addStatus(result);
            }
            else
            {
                addStatus("Successfully exported to:\n" + result);
            }
        }).exceptionally(e -> {
            addStatus("Export failed: " + e.getMessage());
            log.error("Export failed", e);
            return null;
        });
    }

    private void exportAchievementDiaries()
    {
        if (client.getLocalPlayer() == null)
        {
            addStatus("Error: Not logged in");
            return;
        }

        addStatus("Exporting achievement diary data...");

        // Export is handled on client thread automatically by the service
        dataExportService.exportAchievementDiaryData().thenAccept(result -> {
            if (result.startsWith("Error"))
            {
                addStatus(result);
            }
            else
            {
                addStatus("Successfully exported to:\n" + result);
            }
        }).exceptionally(e -> {
            addStatus("Export failed: " + e.getMessage());
            log.error("Export failed", e);
            return null;
        });
    }

    private void openExportFolder()
    {
        try
        {
            File exportDir = new File(config.exportPath());
            if (!exportDir.exists())
            {
                exportDir.mkdirs();
            }
            
            Desktop.getDesktop().open(exportDir);
            addStatus("Opened export folder");
        }
        catch (Exception e)
        {
            addStatus("Error opening folder: " + e.getMessage());
            log.error("Error opening export folder", e);
        }
    }

    private void chooseExportFolder()
    {
        try
        {
            JFileChooser chooser = new JFileChooser();
            chooser.setDialogTitle("Select Export Folder");
            chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
            chooser.setAcceptAllFileFilterUsed(false);

            File current = new File(config.exportPath());
            if (current.exists())
            {
                chooser.setCurrentDirectory(current);
            }

            int result = chooser.showOpenDialog(this);
            if (result == JFileChooser.APPROVE_OPTION)
            {
                File selected = chooser.getSelectedFile();
                String path = selected.getAbsolutePath();
                if (!path.endsWith(File.separator))
                {
                    path += File.separator;
                }

                configManager.setConfiguration("dataexport", "exportPath", path);
                addStatus("Export path set to:\n" + path);
            }
        }
        catch (Exception e)
        {
            addStatus("Error setting export path: " + e.getMessage());
            log.error("Error setting export path", e);
        }
    }

    private void addStatus(String message)
    {
        SwingUtilities.invokeLater(() -> {
            String currentText = statusArea.getText();
            if (!currentText.isEmpty())
            {
                statusArea.setText(currentText + "\n" + message);
            }
            else
            {
                statusArea.setText(message);
            }
            
            // Auto-scroll to bottom
            statusArea.setCaretPosition(statusArea.getDocument().getLength());
        });
    }
}
