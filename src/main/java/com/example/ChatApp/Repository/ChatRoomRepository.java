package com.example.ChatApp.Repository;

import com.example.ChatApp.Model.ChatRoom;
import com.example.ChatApp.Model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ChatRoomRepository extends JpaRepository<ChatRoom, Long> {

    // Finds a room by its unique name
    Optional<ChatRoom> findByRoomName(String name);

    // Finds all ChatRooms where the given user is a participant
    List<ChatRoom> findByParticipantsContains(User user);
}
