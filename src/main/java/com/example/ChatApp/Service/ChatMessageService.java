package com.example.ChatApp.Service;

import com.example.ChatApp.Model.ChatMessage; // 🔑 FIXED: Importing Model from com.example.ChatApp.Model
import com.example.ChatApp.Model.ChatRoom;     // 🔑 FIXED: Importing Model from com.example.ChatApp.Model
import com.example.ChatApp.Repository.ChatMessageRepository; // Assuming Repository is in com.example.ChatApp.Repository
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatMessageService {

    private final ChatMessageRepository chatMessageRepository;

    // Note: Replaced @Autowired with Constructor Injection (Best Practice)
    public ChatMessageService(ChatMessageRepository chatMessageRepository) {
        this.chatMessageRepository = chatMessageRepository;
    }

    /**
     * Saves a ChatMessage entity to the database.
     */
    public ChatMessage sendMessage(ChatMessage message) {
        return chatMessageRepository.save(message);
    }

    /**
     * Retrieves the history of messages for a specific ChatRoom, ordered by timestamp.
     */
    public List<ChatMessage> getMessagesForRoom(ChatRoom chatRoom) {
        return chatMessageRepository.findByChatRoomOrderByTimestampAsc(chatRoom);
    }
}
