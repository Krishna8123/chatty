package com.example.ChatApp.Controller;

import com.example.ChatApp.Model.ChatMessage;
import com.example.ChatApp.Service.ChatMessageService;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {

    private final ChatMessageService chatMessageService;
    private final SimpMessagingTemplate messagingTemplate;

    // Constructor Injection
    public ChatController(ChatMessageService chatMessageService, SimpMessagingTemplate messagingTemplate) {
        this.chatMessageService = chatMessageService;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Handles public chat messages.
     * Client destination: /app/chat.sendMessage
     * Broker destination: /topic/public
     */
    @MessageMapping("/chat.sendMessage")
    @SendTo("/topic/public") // Send the returned message to all subscribers of /topic/public
    public ChatMessage sendMessage(@Payload ChatMessage chatMessage) {
        // 1. Save the message history to the database
        // 🔑 FIX: Changed save() to the correct sendMessage() method
        chatMessageService.sendMessage(chatMessage);

        // 2. Return the message, which the broker automatically broadcasts
        return chatMessage;
    }

    /**
     * Handles users joining the public chat room.
     * Client destination: /app/chat.addUser
     * Broker destination: /topic/public
     */
    @MessageMapping("/chat.addUser")
    @SendTo("/topic/public")
    public ChatMessage addUser(@Payload ChatMessage chatMessage,
                               SimpMessageHeaderAccessor headerAccessor) {

        // Add username in WebSocket session for tracking
        if (headerAccessor.getSessionAttributes() != null) {
            headerAccessor.getSessionAttributes().put("username", chatMessage.getSender());
        }

        // Save the JOIN event to history (optional)
        // 🔑 FIX: Changed save() to the correct sendMessage() method
        chatMessageService.sendMessage(chatMessage);

        // Broadcast the JOIN message
        return chatMessage;
    }

    /**
     * Handles private messages using SimpMessagingTemplate.
     * Client destination: /app/chat.private.sendMessage
     */
    @MessageMapping("/chat.private.sendMessage")
    public void sendPrivateMessage(@Payload ChatMessage chatMessage) {
        // 1. Save the message history
        // 🔑 FIX: Changed save() to the correct sendMessage() method
        chatMessageService.sendMessage(chatMessage);

        // 2. Use SimpMessagingTemplate to send directly to a user's private queue.
        messagingTemplate.convertAndSendToUser(
                chatMessage.getRecipient(),
                "/topic/private",
                chatMessage
        );
    }
}
