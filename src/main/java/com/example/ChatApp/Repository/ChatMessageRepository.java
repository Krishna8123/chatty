package com.example.ChatApp.Repository;

import com.example.ChatApp.Model.ChatMessage;
import com.example.ChatApp.Model.ChatRoom; // 🔑 Import the ChatRoom entity
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, Long> {

    /**
     * Retrieves all messages linked to a specific ChatRoom,
     * and orders them chronologically by timestamp.
     * This method directly supports fetching chat history.
     *
     * @param chatRoom The ChatRoom entity to query for.
     * @return A sorted list of messages.
     */
    List<ChatMessage> findByChatRoomOrderByTimestampAsc(ChatRoom chatRoom);
}
