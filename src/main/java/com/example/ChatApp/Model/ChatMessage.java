package com.example.ChatApp.Model;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "chat_messages")
public class ChatMessage {

    // Enum to classify the message's purpose (used for client-side logic)
    public enum MessageType {
        CHAT,
        JOIN,
        LEAVE,
        TYPING
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) // Store enum names as strings in the DB
    private MessageType type;

    @Column(columnDefinition = "TEXT")
    private String content;

    // JPA relationship to the User who sent the message

    //@Transient   // WebSocket JSON → only sends username
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String sender;

    @ManyToOne    // <-- backend sets real User before saving
    @JoinColumn(name = "sender_id")
    private User senderUser;

    public User getSenderUser() {
        return senderUser;
    }

    public void setSenderUser(User senderUser) {
        this.senderUser = senderUser;
    }

    // JPA relationship to the conversation room
    @ManyToOne
    @JoinColumn(name = "chatroom_id")
    private ChatRoom chatRoom;

    // 🔑 FINAL FIX: Transient field for routing private messages.
    // @Transient means JPA will NOT save this to the database.
    @Transient
    private String recipient;

    // --- Constructors ---

    public ChatMessage() {
        this.timestamp = LocalDateTime.now();
    }

    // --- Fields ---
    private LocalDateTime timestamp;

    // --- Getters and Setters ---

    public Long getId() {
        return id;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public ChatRoom getChatRoom() {
        return chatRoom;
    }

    public void setChatRoom(ChatRoom chatRoom) {
        this.chatRoom = chatRoom;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    // 🔑 GETTER/SETTER for the transient recipient field (needed by ChatController)
    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }
}
