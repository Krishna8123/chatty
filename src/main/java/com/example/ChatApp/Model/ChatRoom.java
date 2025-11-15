package com.example.ChatApp.Model;

        import com.example.ChatApp.Model.User;
        import jakarta.persistence.*;

        import java.util.HashSet;
        import java.util.Set;

@Entity
@Table(name = "chat_rooms")
public class ChatRoom {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String roomName;     // e.g. "Public", "Friends", "Family"
    private boolean isGroup;     // true for group chats, false for 1-to-1

    @ManyToMany
    @JoinTable(
            name = "chatroom_users",
            joinColumns = @JoinColumn(name = "chatroom_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private Set<User> participants = new HashSet<>();

    // 🔑 NEW: Default no-argument constructor required by JPA
    public ChatRoom() {
    }

    // --- Existing Getters and Setters ---

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public boolean isGroup() {
        return isGroup;
    }

    public void setGroup(boolean group) {
        isGroup = group;
    }

    public Set<User> getParticipants() {
        return participants;
    }

    public void setParticipants(Set<User> participants) {
        this.participants = participants;
    }

    public Long getId() {
        return id;
    }
}
