package com.synora.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;

import com.synora.model.Message;

public class MessageBubble extends JPanel {

    public MessageBubble(Message message) {

        setOpaque(false);
        setLayout(new BorderLayout());

        boolean user = message.getRole().equals("user");

        JPanel card = new JPanel(new BorderLayout(8, 10));

        card.setBackground(
            user
                ? new Color(65, 53, 112)
                : Theme.PANEL
        );

        card.setBorder(
            new EmptyBorder(14, 17, 14, 17)
        );

        // Message heading
        JLabel author = new JLabel(
            user
                ? "YOU  ·  " + message.getTime()
                : "✦ SYNORA  ·  " + message.getTime()
        );

        author.setFont(
            new Font("Segoe UI", Font.BOLD, 11)
        );

        author.setForeground(
            user
                ? new Color(210, 197, 255)
                : Theme.CYAN
        );

        // Message content
        JTextArea body = new JTextArea(
            message.getContent()
        );

        body.setEditable(false);
        body.setLineWrap(true);
        body.setWrapStyleWord(true);

        // Important: Fix narrow message bubble
        body.setColumns(42);

        int length = message.getContent().length();
        int rows = Math.max(1, (int) Math.ceil(length / 42.0));

        body.setRows(Math.min(rows, 30));

        body.setOpaque(false);
        body.setForeground(Theme.TEXT);
        body.setFont(
            new Font("Segoe UI", Font.PLAIN, 14)
        );

        body.setBorder(null);
        body.setFocusable(false);

        body.setMargin(new Insets(2, 0, 2, 0));

        card.add(author, BorderLayout.NORTH);
        card.add(body, BorderLayout.CENTER);

        // Message alignment
        JPanel holder = new JPanel(new BorderLayout());

        holder.setOpaque(false);

        holder.add(
            card,
            user
                ? BorderLayout.EAST
                : BorderLayout.WEST
        );

        holder.setBorder(
            new EmptyBorder(
                6,
                user ? 65 : 0,
                6,
                user ? 0 : 65
            )
        );

        add(holder, BorderLayout.CENTER);
    }
}