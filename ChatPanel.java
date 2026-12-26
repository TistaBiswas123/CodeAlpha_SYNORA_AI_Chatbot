package com.synora.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

import com.synora.ai.ChatbotEngine;
import com.synora.history.ChatHistory;
import com.synora.model.Message;

public class ChatPanel extends JPanel {
    private final JPanel messages = new JPanel();
    private final JTextField input = new JTextField();
    private final ChatHistory history;
    private final ChatbotEngine bot = new ChatbotEngine();
    private final JScrollPane scroll;
    private final Runnable onHistoryChanged;
    private String conversationId;

    public ChatPanel(ChatHistory history, String conversationId, Runnable onHistoryChanged) {
        this.history = history;
        this.conversationId = conversationId;
        this.onHistoryChanged = onHistoryChanged;

        setBackground(Theme.BG);
        setLayout(new BorderLayout());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG);
        header.setBorder(new EmptyBorder(19, 28, 17, 28));
        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        JLabel title = new JLabel("Chat with SYNORA");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(Theme.TEXT);
        JLabel subtitle = new JLabel("A little intelligence, a lot of possibilities.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        subtitle.setForeground(Theme.MUTED);
        titleBox.add(title);
        titleBox.add(Box.createVerticalStrut(4));
        titleBox.add(subtitle);
        JLabel online = new JLabel("●  ONLINE");
        online.setFont(new Font("Segoe UI", Font.BOLD, 10));
        online.setForeground(new Color(92, 218, 173));
        header.add(titleBox, BorderLayout.WEST);
        header.add(online, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        messages.setOpaque(false);
        messages.setLayout(new BoxLayout(messages, BoxLayout.Y_AXIS));
        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.setBorder(new EmptyBorder(12, 28, 12, 28));
        wrap.add(messages, BorderLayout.NORTH);
        scroll = new JScrollPane(wrap);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Theme.BG);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        JPanel composerArea = new JPanel(new BorderLayout(0, 10));
        composerArea.setBackground(Theme.BG);
        composerArea.setBorder(new EmptyBorder(12, 28, 20, 28));
        JPanel suggestions = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        suggestions.setOpaque(false);
        for (String suggestion : new String[]{"Explain Java OOP", "What is NLP?", "Tell me about SYNORA"}) {
            JButton chip = new JButton(suggestion);
            chip.setFocusPainted(false);
            chip.setForeground(Theme.MUTED);
            chip.setBackground(Theme.PANEL);
            chip.setBorder(new EmptyBorder(7, 11, 7, 11));
            chip.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            chip.addActionListener(e -> { input.setText(suggestion); send(); });
            suggestions.add(chip);
        }

        JPanel composer = new JPanel(new BorderLayout(10, 0));
        composer.setBackground(Theme.PANEL);
        composer.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(57, 65, 100)),
            new EmptyBorder(9, 13, 9, 9)));
        input.setBackground(Theme.PANEL);
        input.setForeground(Theme.TEXT);
        input.setCaretColor(Theme.CYAN);
        input.setFont(Theme.FONT);
        input.setBorder(null);
        input.setToolTipText("Message SYNORA...");
        JButton send = new JButton("➤");
        send.setForeground(Color.WHITE);
        send.setBackground(new Color(119, 87, 225));
        send.setFocusPainted(false);
        send.setBorder(new EmptyBorder(8, 17, 8, 17));
        send.setFont(new Font("Segoe UI", Font.BOLD, 17));
        send.addActionListener(e -> send());
        input.addActionListener(e -> send());
        composer.add(input, BorderLayout.CENTER);
        composer.add(send, BorderLayout.EAST);

        JLabel hint = new JLabel("SYNORA can make mistakes. Verify important information.");
        hint.setHorizontalAlignment(SwingConstants.CENTER);
        hint.setForeground(new Color(111, 120, 151));
        hint.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        composerArea.add(suggestions, BorderLayout.NORTH);
        composerArea.add(composer, BorderLayout.CENTER);
        composerArea.add(hint, BorderLayout.SOUTH);
        add(composerArea, BorderLayout.SOUTH);

        loadConversation();
    }

    private void loadConversation() {
        messages.removeAll();
        List<Message> saved = history.load(conversationId);
        if (saved.isEmpty()) {
            addBubble(new Message("bot",
                "Welcome to SYNORA ✨\\nI'm here to help with programming, concepts, and everyday questions. What would you like to know?"));
        } else {
            for (Message message : saved) addBubble(message);
        }
        messages.revalidate();
        messages.repaint();
    }

    private void send() {
        String text = input.getText().trim();
        if (text.isEmpty()) return;
        input.setText("");

        Message userMessage = new Message("user", text);
        history.append(conversationId, userMessage);
        addBubble(userMessage);

        Message botMessage = new Message("bot", bot.reply(text));
        history.append(conversationId, botMessage);
        addBubble(botMessage);

        onHistoryChanged.run();
    }

    private void addBubble(Message message) {
        messages.add(new MessageBubble(message));
        messages.revalidate();
        messages.repaint();
        SwingUtilities.invokeLater(() ->
            scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum()));
    }

    public void switchConversation(String id) {
        conversationId = id;
        loadConversation();
        input.requestFocusInWindow();
    }

    public void startFeature(String prompt) {
    input.setText(prompt);
    send();
    input.requestFocusInWindow();
}
}
