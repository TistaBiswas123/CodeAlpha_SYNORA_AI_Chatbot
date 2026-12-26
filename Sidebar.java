package com.synora.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

import com.synora.history.ChatHistory;

public class Sidebar extends JPanel {
    private final JPanel conversationList = new JPanel();
    private final ChatHistory history;
    private final Consumer<String> onSelect;
    private final Runnable onNewChat;
    private final Runnable onDelete;
    private final Runnable onChats;
    private final Runnable onExplore;
    private String selectedId;

    public Sidebar(ChatHistory history, String selectedId,
               Runnable onNewChat,
               Consumer<String> onSelect,
               Runnable onDelete,
               Runnable onChats,
               Runnable onExplore) {

    this.history = history;
    this.selectedId = selectedId;
    this.onNewChat = onNewChat;
    this.onSelect = onSelect;
    this.onDelete = onDelete;
    this.onChats = onChats;
    this.onExplore = onExplore;

        setPreferredSize(new Dimension(270, 0));
        setBackground(new Color(15, 17, 30));
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(18, 14, 14, 14));

        // Brand area
        JPanel brandArea = new JPanel();
        brandArea.setOpaque(false);
        brandArea.setLayout(new BoxLayout(brandArea, BoxLayout.Y_AXIS));

        JPanel brand = new JPanel(new FlowLayout(FlowLayout.LEFT, 9, 0));
        brand.setOpaque(false);
        JLabel logo = new JLabel("◈");

        logo.setFont(new Font("Segoe UI Symbol", Font.BOLD, 30));

        logo.setForeground(new Color(166, 126, 255));
        JLabel name = new JLabel("SYNORA");
        name.setFont(new Font("Segoe UI", Font.BOLD, 21));
        name.setForeground(Theme.TEXT);
        brand.add(logo);
        brand.add(name);
        brandArea.add(brand);

        JLabel tagline = new JLabel("  YOUR AI WORKSPACE");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 9));
        tagline.setForeground(new Color(125, 132, 160));
        brandArea.add(Box.createVerticalStrut(3));
        brandArea.add(tagline);
        brandArea.add(Box.createVerticalStrut(25));

        brandArea.add(sectionLabel("WORKSPACE"));
        brandArea.add(Box.createVerticalStrut(8));
        brandArea.add(navItem("▣", "Chats", true));
        brandArea.add(Box.createVerticalStrut(5));
        brandArea.add(navItem("◈", "Explore", false));
        brandArea.add(Box.createVerticalStrut(21));
        brandArea.add(sectionLabel("RECENT CHATS"));

        add(brandArea, BorderLayout.NORTH);

        // Scrollable chat history
        conversationList.setOpaque(false);
        conversationList.setLayout(new BoxLayout(conversationList, BoxLayout.Y_AXIS));
        JScrollPane historyScroll = new JScrollPane(conversationList);
        historyScroll.setBorder(null);
        historyScroll.setOpaque(false);
        historyScroll.getViewport().setOpaque(false);
        historyScroll.getVerticalScrollBar().setUnitIncrement(14);
        historyScroll.getVerticalScrollBar().setPreferredSize(new Dimension(5, 0));
        add(historyScroll, BorderLayout.CENTER);

        // Bottom action and profile area
        JPanel bottom = new JPanel();
        bottom.setOpaque(false);
        bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

        JButton newChat = new JButton("✚   New chat");
        newChat.setAlignmentX(Component.LEFT_ALIGNMENT);
        newChat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        newChat.setForeground(Color.WHITE);
        newChat.setBackground(new Color(125, 76, 220));
        newChat.setFont(new Font("Segoe UI", Font.BOLD, 13));
        newChat.setFocusPainted(false);
        newChat.setBorder(new EmptyBorder(11, 12, 11, 12));
        newChat.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        newChat.addActionListener(e -> onNewChat.run());

        JButton delete = new JButton("⌫   Delete current chat");
        delete.setAlignmentX(Component.LEFT_ALIGNMENT);
        delete.setMaximumSize(new Dimension(Integer.MAX_VALUE, 37));
        delete.setForeground(Theme.MUTED);
        delete.setBackground(new Color(25, 28, 46));
        delete.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        delete.setFocusPainted(false);
        delete.setBorder(new EmptyBorder(9, 12, 9, 12));
        delete.addActionListener(e -> onDelete.run());

        JPanel profile = new JPanel(new BorderLayout(9, 0));
        profile.setOpaque(true);
        profile.setBackground(new Color(28, 29, 49));
        profile.setBorder(new EmptyBorder(10, 10, 10, 10));
        JLabel avatar = new JLabel("T");
        avatar.setOpaque(true);
        avatar.setBackground(new Color(121, 83, 205));
        avatar.setForeground(Color.WHITE);
        avatar.setHorizontalAlignment(SwingConstants.CENTER);
        avatar.setFont(new Font("Segoe UI", Font.BOLD, 14));
        avatar.setPreferredSize(new Dimension(30, 30));
        JLabel user = new JLabel("<html><b> SYNORA User</b><br><font color='#9298B4' size='2'>Personal workspace</font></html>");
        user.setForeground(Theme.TEXT);
        user.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        profile.add(avatar, BorderLayout.WEST);
        profile.add(user, BorderLayout.CENTER);

        bottom.add(newChat);
        bottom.add(Box.createVerticalStrut(7));
        bottom.add(delete);
        bottom.add(Box.createVerticalStrut(12));
        bottom.add(profile);
        add(bottom, BorderLayout.SOUTH);

        refresh(selectedId);
    }

    private JLabel sectionLabel(String text) {
        JLabel label = new JLabel("  " + text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 9));
        label.setForeground(new Color(118, 126, 153));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel navItem(String symbol, String text, boolean active) {

    JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 8));

    item.setOpaque(true);
    item.setBackground(active
            ? new Color(42, 36, 70)
            : new Color(15, 17, 30));

    item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
    item.setAlignmentX(Component.LEFT_ALIGNMENT);

    JLabel icon = new JLabel(symbol);
    icon.setForeground(active ? new Color(188, 159, 255) : Theme.MUTED);

    JLabel label = new JLabel(text);
    label.setForeground(active ? Theme.TEXT : Theme.MUTED);
    label.setFont(new Font("Segoe UI",
            active ? Font.BOLD : Font.PLAIN, 12));

    item.add(icon);
    item.add(label);

    item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

    item.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent e) {
            if (text.equals("Chats")) {
                onChats.run();
            } else if (text.equals("Explore")) {
                onExplore.run();
            }
        }
    });

    return item;
}

    public void refresh(String selectedId) {
        this.selectedId = selectedId;
        conversationList.removeAll();
        List<ChatHistory.Conversation> conversations = history.getConversations();

        if (conversations.isEmpty()) {
            JLabel empty = new JLabel("  Your chats will appear here");
            empty.setForeground(new Color(119, 126, 151));
            empty.setFont(new Font("Segoe UI", Font.ITALIC, 10));
            conversationList.add(Box.createVerticalStrut(13));
            conversationList.add(empty);
        } else {
            for (ChatHistory.Conversation conversation : conversations) {
                boolean active = conversation.getId().equals(selectedId);
                JButton item = new JButton("  " + conversation.getTitle());
                item.setHorizontalAlignment(SwingConstants.LEFT);
                item.setToolTipText(conversation.getTitle());
                item.setFocusPainted(false);
                item.setForeground(active ? Theme.TEXT : new Color(174, 180, 201));
                item.setBackground(active ? new Color(48, 40, 78) : new Color(15, 17, 30));
                item.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                item.setBorder(new EmptyBorder(10, 8, 10, 8));
                item.setAlignmentX(Component.LEFT_ALIGNMENT);
                item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 39));
                item.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                item.addActionListener(e -> onSelect.accept(conversation.getId()));
                conversationList.add(item);
                conversationList.add(Box.createVerticalStrut(3));
            }
        }
        conversationList.revalidate();
        conversationList.repaint();
    }
}
