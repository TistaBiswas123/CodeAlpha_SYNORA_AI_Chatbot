package com.synora.history;

import com.synora.model.Message;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/**
 * Stores each conversation in its own file:
 * data/chats/<conversation-id>.txt
 */
public class ChatHistory {
    private final Path folder = Paths.get("data", "chats");

    public ChatHistory() {
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new IllegalStateException("Cannot create chat storage folder: " + folder.toAbsolutePath(), e);
        }
    }

    public static class Conversation {
        private final String id;
        private final String title;
        private final long updatedAt;

        public Conversation(String id, String title, long updatedAt) {
            this.id = id;
            this.title = title;
            this.updatedAt = updatedAt;
        }
        public String getId() { return id; }
        public String getTitle() { return title; }
        public long getUpdatedAt() { return updatedAt; }
    }

    public synchronized String createConversation() {
        String id = UUID.randomUUID().toString();
        try {
            Files.createFile(pathFor(id));
            return id;
        } catch (IOException e) {
            throw new IllegalStateException("Could not create a new conversation.", e);
        }
    }

    public synchronized void append(String conversationId, Message message) {
        try {
            Files.writeString(
                pathFor(conversationId),
                message.serialize() + System.lineSeparator(),
                StandardOpenOption.CREATE,
                StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            throw new IllegalStateException("Could not save the message.", e);
        }
    }

    public synchronized List<Message> load(String conversationId) {
        Path file = pathFor(conversationId);
        List<Message> messages = new ArrayList<>();
        if (!Files.exists(file)) return messages;

        try {
            for (String line : Files.readAllLines(file)) {
                Message message = Message.parse(line);
                if (message != null) messages.add(message);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not load conversation.", e);
        }
        return messages;
    }

    public synchronized List<Conversation> getConversations() {
        List<Conversation> result = new ArrayList<>();
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(folder, "*.txt")) {
            for (Path file : stream) {
                String id = file.getFileName().toString().replaceFirst("\\.txt$", "");
                List<Message> messages = load(id);
                String title = "New chat";
                for (Message message : messages) {
                    if ("user".equals(message.getRole())) {
                        title = message.getContent().replaceAll("\\s+", " ").trim();
                        if (title.length() > 36) title = title.substring(0, 33) + "...";
                        break;
                    }
                }
                result.add(new Conversation(id, title, Files.getLastModifiedTime(file).toMillis()));
            }
        } catch (IOException e) {
            throw new IllegalStateException("Could not read chat history.", e);
        }
        result.sort((a, b) -> Long.compare(b.getUpdatedAt(), a.getUpdatedAt()));
        return result;
    }

    public synchronized void deleteConversation(String conversationId) {
        try {
            Files.deleteIfExists(pathFor(conversationId));
        } catch (IOException e) {
            throw new IllegalStateException("Could not delete conversation.", e);
        }
    }

    public synchronized void deleteAll() {
        for (Conversation conversation : getConversations()) {
            deleteConversation(conversation.getId());
        }
    }

    private Path pathFor(String id) {
        // Prevent path traversal; IDs are UUID strings created by this class.
        if (id == null || !id.matches("[a-fA-F0-9-]{36}")) {
            throw new IllegalArgumentException("Invalid conversation ID.");
        }
        return folder.resolve(id + ".txt");
    }
}
