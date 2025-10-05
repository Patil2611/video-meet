package com.patil.videochatapplication.videochatapplication.model;

import org.springframework.web.socket.WebSocketSession;
import java.util.*;

public class Room {
    private String roomId;
    private Set<WebSocketSession> participants = new HashSet<>();

    public Room(String roomId) {
        this.roomId = roomId;
    }

    public String getRoomId() {
        return roomId;
    }

    public Set<WebSocketSession> getParticipants() {
        return participants;
    }

    public void addParticipant(WebSocketSession session) {
        participants.add(session);
    }

    public void removeParticipant(WebSocketSession session) {
        participants.remove(session);
    }
}
