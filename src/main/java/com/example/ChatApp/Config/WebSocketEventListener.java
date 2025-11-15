package com.example.ChatApp.Config;

import com.example.ChatApp.Service.UserService;
import org.springframework.context.event.EventListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.web.socket.messaging.SessionDisconnectEvent;

import java.security.Principal;

@Component
public class WebSocketEventListener {

    private final UserService userService;
    private final SimpMessagingTemplate messagingTemplate; // For broadcasting status updates

    // Constructor Injection
    public WebSocketEventListener(UserService userService, SimpMessagingTemplate messagingTemplate) {
        this.userService = userService;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Handles user connection event (User is now ONLINE).
     * This relies on the Principal being set by WebSocketAuthInterceptor.
     */
    @EventListener
    public void handleWebSocketConnectListener(SessionConnectedEvent event) {
        Principal principal = event.getUser();

        if (principal != null) {
            String username = principal.getName();

            // 1. Update status in database
            userService.updateUserOnlineStatus(username, true);

            // 2. Broadcast status change (clients subscribe to /topic/public/status)
            messagingTemplate.convertAndSend("/topic/public/status", username + " is online");
            System.out.println("User connected: " + username);
        }
    }

    /**
     * Handles user disconnection event (User is now OFFLINE).
     */
    @EventListener
    public void handleWebSocketDisconnectListener(SessionDisconnectEvent event) {
        Principal principal = event.getUser();

        if (principal != null) {
            String username = principal.getName();

            // 1. Update status in database
            userService.updateUserOnlineStatus(username, false);

            // 2. Broadcast status change
            messagingTemplate.convertAndSend("/topic/public/status", username + " is offline");
            System.out.println("User disconnected: " + username);
        }
    }
}
