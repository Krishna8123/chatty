package com.example.ChatApp.Controller;

import com.example.ChatApp.Model.ChatRoom;
import com.example.ChatApp.Service.ChatRoomService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.*;

@RestController
@RequestMapping("/api")
public class ChatRoomController {

    private final ChatRoomService chatRoomService;

    public ChatRoomController(ChatRoomService chatRoomService) {
        this.chatRoomService = chatRoomService;
    }
    public static class ChatRoomCreationRequest {
        public String roomName;
        public boolean isGroup;
        public Set<String> recipientUsernames;
    }
    @GetMapping("/chats")
    public ResponseEntity<?> getUserChats(Principal principal) {
        String username = principal.getName();
        System.out.println("📩 Fetching chats for user: " + username);

        try {
            List<ChatRoom> chats = chatRoomService.findAllByParticipant(username);
            System.out.println("✅ Sending chats count: " + chats.size());
            return ResponseEntity.ok(chats);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Failed to fetch chats: " + e.getMessage()));
        }
    }




    @PostMapping("/rooms/create")
    public ResponseEntity<?> createRoom(@RequestBody ChatRoomCreationRequest request, Principal principal) {
        Set<String> participantUsernames = new HashSet<>(request.recipientUsernames);
        participantUsernames.add(principal.getName());

        try {
            ChatRoom newRoom = chatRoomService.createRoom(
                    request.roomName,
                    request.isGroup,
                    participantUsernames
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(
                    Map.of(
                            "message", "Room created successfully.",
                            "roomId", newRoom.getId(),
                            "roomName", newRoom.getRoomName()
                    )
            );
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                    Map.of("error", "Failed to create room: " + e.getMessage())
            );
        }
    }

    @GetMapping("/rooms/{roomId}")
    public ResponseEntity<?> getRoomDetails(@PathVariable Long roomId) {
        return chatRoomService.findById(roomId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> (ResponseEntity) ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Chat room not found.")));
    }
}
