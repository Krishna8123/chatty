package com.example.ChatApp.Service;

import com.example.ChatApp.Model.ChatRoom;
import com.example.ChatApp.Model.User;
import com.example.ChatApp.Repository.ChatRoomRepository;
import com.example.ChatApp.Repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class ChatRoomService {

    private final ChatRoomRepository chatRoomRepository;
    private final UserRepository userRepository;

    public ChatRoomService(ChatRoomRepository chatRoomRepository, UserRepository userRepository) {
        this.chatRoomRepository = chatRoomRepository;
        this.userRepository = userRepository;
    }

    /**
     * Finds a ChatRoom by its ID.
     */
    public Optional<ChatRoom> findById(Long roomId) {
        return chatRoomRepository.findById(roomId);
    }

    /**
     * ✅ Returns all chat rooms a given user participates in (never null).
     */
    /*public List<ChatRoom> findAllByParticipant(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found: " + username));

        List<ChatRoom> chats = chatRoomRepository.findByParticipantsContains(user);
        return chats != null ? chats : Collections.emptyList();
    }*/
    public List<ChatRoom> findAllByParticipant(String username) {
        try {
            User user = userRepository.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found: " + username));

            // Fetch chats where the user is a participant
            List<ChatRoom> chats = chatRoomRepository.findByParticipantsContains(user);

            // Defensive null-safe handling
            if (chats == null || chats.isEmpty()) {
                System.out.println("⚠️ No chats found for user: " + username);
                return Collections.emptyList();
            }

            // Force loading participants to prevent LazyInitializationException
            chats.forEach(chat -> chat.getParticipants().size());

            System.out.println("✅ Chats found for " + username + ": " + chats.size());
            return chats;

        } catch (Exception e) {
            e.printStackTrace();
            System.err.println("❌ Error fetching chats for user: " + username);
            return Collections.emptyList();
        }
    }


    /**
     * Creates a new chat room (either 1-to-1 or group).
     */
    public ChatRoom createRoom(String roomName, boolean isGroup, Set<String> participantUsernames) {
        ChatRoom chatRoom = new ChatRoom();
        chatRoom.setRoomName(roomName);
        chatRoom.setGroup(isGroup);

        Set<User> participants = new HashSet<>();

        for (String username : participantUsernames) {
            userRepository.findByUsername(username).ifPresent(participants::add);
        }

        chatRoom.setParticipants(participants);
        return chatRoomRepository.save(chatRoom);
    }

    public ChatRoom saveRoom(ChatRoom room) {
        return chatRoomRepository.save(room);
    }
}
