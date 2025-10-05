package com.patil.videochatapplication.videochatapplication.controller;


import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @PostMapping("/create")
    public Map<String, String> createRoom() {
        String roomId = UUID.randomUUID().toString().substring(0, 6);
        Map<String, String> response = new HashMap<>();
        response.put("roomId", roomId);
        response.put("link", "http://localhost:3000/room/" + roomId);
        return response;
    }
}

