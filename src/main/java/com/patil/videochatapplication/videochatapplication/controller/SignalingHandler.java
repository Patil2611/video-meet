package com.patil.videochatapplication.videochatapplication.controller;

import com.patil.videochatapplication.videochatapplication.model.Room;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.*;
import org.springframework.web.socket.handler.TextWebSocketHandler;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

@Component
public class SignalingHandler extends TextWebSocketHandler {

    private final Map<String, Room> rooms = new ConcurrentHashMap<>();
    private final Map<String, String> sessionToRoom = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        System.out.println("Connected: " + session.getId());
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        String payload = message.getPayload();
        // Expect JSON like { "type": "join", "room": "abc123" } or signaling messages
        if (payload.contains("\"type\":\"join\"")) {
            String roomId = payload.split("\"room\":\"")[1].split("\"")[0];
            Room room = rooms.computeIfAbsent(roomId, Room::new);
            room.addParticipant(session);
            sessionToRoom.put(session.getId(), roomId);
            System.out.println("User joined room: " + roomId);
        } else {
            // Forward messages to all others in the same room
            String roomId = sessionToRoom.get(session.getId());
            if (roomId != null) {
                Room room = rooms.get(roomId);
                for (WebSocketSession participant : room.getParticipants()) {
                    if (!participant.getId().equals(session.getId()) && participant.isOpen()) {
                        participant.sendMessage(message);
                    }
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        String roomId = sessionToRoom.remove(session.getId());
        if (roomId != null && rooms.containsKey(roomId)) {
            Room room = rooms.get(roomId);
            room.removeParticipant(session);
            if (room.getParticipants().isEmpty()) {
                rooms.remove(roomId);
            }
        }
        System.out.println("Closed: " + session.getId());
    }
}
