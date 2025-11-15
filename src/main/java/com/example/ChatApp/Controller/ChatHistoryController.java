package com.example.ChatApp.Controller;

        import com.example.ChatApp.Model.ChatMessage;
        import com.example.ChatApp.Model.ChatRoom;
        import com.example.ChatApp.Service.ChatMessageService;
        import com.example.ChatApp.Service.ChatRoomService;
        import org.springframework.http.ResponseEntity;
        import org.springframework.web.bind.annotation.*;

        import java.util.List;

@RestController
@RequestMapping("/api/messages")
public class ChatHistoryController {

    private final ChatMessageService chatMessageService;
    private final ChatRoomService chatRoomService;

    public ChatHistoryController(ChatMessageService chatMessageService,
                                 ChatRoomService chatRoomService) {
        this.chatMessageService = chatMessageService;
        this.chatRoomService = chatRoomService;
    }

    @GetMapping("/history/{roomId}")
    public ResponseEntity<?> getChatHistory(@PathVariable Long roomId) {

        ChatRoom room = chatRoomService.findById(roomId)
                .orElse(null);

        if (room == null) {
            return ResponseEntity.status(404).body("Chat room not found.");
        }

        List<ChatMessage> messages = chatMessageService.getMessagesForRoom(room);
        return ResponseEntity.ok(messages);
    }
}
