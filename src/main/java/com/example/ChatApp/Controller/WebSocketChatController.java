package com.example.ChatApp.Controller;

import com.example.ChatApp.Model.ChatMessage; // 🔑 CORRECTED IMPORT
import com.example.ChatApp.Model.ChatRoom;    // 🔑 CORRECTED IMPORT
import com.example.ChatApp.Model.User;        // 🔑 CORRECTED IMPORT
import com.example.ChatApp.Service.ChatMessageService; // 🔑 CORRECTED IMPORT
import com.example.ChatApp.Service.ChatRoomService;    // 🔑 CORRECTED IMPORT
import com.example.ChatApp.Service.UserService;        // 🔑 CORRECTED IMPORT
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
public class WebSocketChatController {

    private final SimpMessagingTemplate messagingTemplate;
    private final ChatMessageService chatMessageService;
    private final UserService userService;
    private final ChatRoomService chatRoomService;

    // Constructor Injection
    public WebSocketChatController(SimpMessagingTemplate messagingTemplate,
                                   ChatMessageService chatMessageService,
                                   UserService userService,
                                   ChatRoomService chatRoomService) {
        this.messagingTemplate = messagingTemplate;
        this.chatMessageService = chatMessageService;
        this.userService = userService;
        this.chatRoomService = chatRoomService;
    }

    /**
     * Handles incoming messages from clients over WebSocket.
     * Client sends to: /app/chat/{roomId}
     */
    @MessageMapping("/chat/{roomId}")
    public void sendRoomMessage(@DestinationVariable Long roomId, @Payload ChatMessage message, Principal principal) {

        // 1. Resolve Sender
        /*User sender = userService.findByUsername(principal.getName())
                .orElseThrow(() -> new RuntimeException("Sender not found: " + principal.getName()));*/

        // message.getSender() is username from WebSocket JSON
        User sender = userService.findByUsername(principal.getName())
                .orElseThrow();

// Save actual user into DB field
        message.setSenderUser(sender);

// Make sure sender string (for WebSocket clients) is set



        // 2. Resolve Chat Room
        ChatRoom room = chatRoomService.findById(roomId)
                .orElseThrow(() -> new RuntimeException("ChatRoom not found: " + roomId));

        // 3. Prepare and Persist Message

        message.setSenderUser(sender);
        message.setSender(sender.getUsername());


        message.setChatRoom(room);
        message.setTimestamp(LocalDateTime.now()); // Set timestamp on the server side

        ChatMessage savedMessage = chatMessageService.sendMessage(message);

        // 4. Broadcast message to all subscribers of the room
        messagingTemplate.convertAndSend("/topic/room/" + roomId, savedMessage);
    }
}
