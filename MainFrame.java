package com.synora.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import com.synora.history.ChatHistory;

public class MainFrame extends JFrame {
    private final ChatHistory history = new ChatHistory();
    private ChatPanel chatPanel;
    private Sidebar sidebar;
    private String currentConversationId;

    public MainFrame() {
        setTitle("SYNORA — AI Assistant");
        setIconImage(createSynoraIcon());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1180, 760);
        setMinimumSize(new Dimension(850, 580));
        setLocationRelativeTo(null);
        getContentPane().setBackground(Theme.BG);

        if (history.getConversations().isEmpty()) {
            currentConversationId = history.createConversation();
        } else {
            currentConversationId = history.getConversations().get(0).getId();
        }

        chatPanel = new ChatPanel(history, currentConversationId, this::refreshSidebar);
        sidebar = new Sidebar(
    history,
    currentConversationId,
    this::createNewChat,
    this::openConversation,
    this::deleteCurrentChat,
    this::showChats,
    this::showExplore
);

        add(sidebar, BorderLayout.WEST);
        add(chatPanel, BorderLayout.CENTER);
    }

    private void createNewChat() {
        currentConversationId = history.createConversation();
        chatPanel.switchConversation(currentConversationId);
        sidebar.refresh(currentConversationId);
    }

    private void openConversation(String id) {
        currentConversationId = id;
        chatPanel.switchConversation(id);
        sidebar.refresh(id);
    }

    private void refreshSidebar() {
        sidebar.refresh(currentConversationId);
    }
    private void showChats() {
    getContentPane().removeAll();

    add(sidebar, BorderLayout.WEST);
    add(chatPanel, BorderLayout.CENTER);

    revalidate();
    repaint();
}

private void showExplore() {

    getContentPane().removeAll();

    JPanel explorePanel = new JPanel(new BorderLayout(0, 20));
    explorePanel.setBackground(Theme.BG);
    explorePanel.setBorder(
        new javax.swing.border.EmptyBorder(35, 35, 35, 35)
    );

    // Header
    JPanel header = new JPanel();
    header.setOpaque(false);
    header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));

    JLabel title = new JLabel("Explore SYNORA");
    title.setFont(new Font("Segoe UI", Font.BOLD, 27));
    title.setForeground(Theme.TEXT);

    JLabel subtitle = new JLabel(
        "Discover powerful AI tools for your everyday work."
    );
    subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
    subtitle.setForeground(Theme.MUTED);

    header.add(title);
    header.add(javax.swing.Box.createVerticalStrut(8));
    header.add(subtitle);

    explorePanel.add(header, BorderLayout.NORTH);

    // Feature cards
    JPanel cards = new JPanel(new java.awt.GridLayout(0, 2, 18, 18));
    cards.setOpaque(false);

    String[] names = {
        "AI Chat Assistant",
        "AI Writing",
        "Coding Assistant",
        "Study Assistant",
        "Data Analyst"
    };

    String[] descriptions = {
        "Ask questions and explore ideas.",
        "Create emails, resumes and content.",
        "Get help with Java, Python and code.",
        "Learn concepts and prepare for exams.",
        "Explore Excel, SQL and Power BI."
    };

    String[] prompts = {
        "Help me with general questions and everyday tasks.",
        "Help me write professional emails, resumes and content.",
        "Act as my coding assistant. Help me with programming.",
        "Act as my study assistant. Explain concepts simply.",
        "Act as my data analyst assistant. Help me with Excel, SQL and Power BI."
    };

    String[] icons = {"✦", "✎", "⌘", "▤", "▥"};

    for (int i = 0; i < names.length; i++) {

        final String prompt = prompts[i];

        JButton card = new JButton(
            "<html><div style='padding:12px;'>"
            + "<font color='#B99AFF' size='6'>" + icons[i] + "</font><br><br>"
            + "<font color='#FFFFFF' size='5'><b>" + names[i] + "</b></font><br><br>"
            + "<font color='#A9AEC5' size='3'>" + descriptions[i] + "</font><br><br>"
            + "<font color='#B99AFF' size='3'>Explore →</font>"
            + "</div></html>"
        );

        card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setBackground(new Color(30, 32, 57));
        card.setFocusPainted(false);
        card.setBorder(
            BorderFactory.createLineBorder(
                new Color(65, 58, 105), 1
            )
        );
        card.setCursor(
            java.awt.Cursor.getPredefinedCursor(
                java.awt.Cursor.HAND_CURSOR
            )
        );

        card.addActionListener(e -> {
            showChats();
            chatPanel.startFeature(prompt);
        });

        cards.add(card);
    }

    explorePanel.add(cards, BorderLayout.CENTER);

    add(sidebar, BorderLayout.WEST);
    add(explorePanel, BorderLayout.CENTER);

    revalidate();
    repaint();
}
    private void deleteCurrentChat() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Delete this conversation permanently?",
            "Delete chat",
            JOptionPane.YES_NO_OPTION
        );
        if (choice != JOptionPane.YES_OPTION) return;

        history.deleteConversation(currentConversationId);
        if (history.getConversations().isEmpty()) {
            currentConversationId = history.createConversation();
        } else {
            currentConversationId = history.getConversations().get(0).getId();
        }
        chatPanel.switchConversation(currentConversationId);
        sidebar.refresh(currentConversationId);
    }
    private java.awt.Image createSynoraIcon() {

    java.awt.image.BufferedImage image =
        new java.awt.image.BufferedImage(
            64, 64,
            java.awt.image.BufferedImage.TYPE_INT_ARGB
        );

    java.awt.Graphics2D g = image.createGraphics();

    g.setRenderingHint(
        java.awt.RenderingHints.KEY_ANTIALIASING,
        java.awt.RenderingHints.VALUE_ANTIALIAS_ON
    );

    g.setColor(new java.awt.Color(24, 25, 48));
    g.fillRoundRect(0, 0, 64, 64, 18, 18);

    g.setColor(new java.awt.Color(166, 126, 255));

    int[] x = {32, 52, 32, 12};
    int[] y = {9, 32, 55, 32};

    g.fillPolygon(x, y, 4);

    g.setColor(new java.awt.Color(24, 25, 48));

    g.fillPolygon(
        new int[]{32, 43, 32, 21},
        new int[]{20, 32, 44, 32},
        4
    );

    g.dispose();

    return image;
}
}
