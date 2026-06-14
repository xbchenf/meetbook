package com.meetbook.controller;

import com.meetbook.dto.ApiResponse;
import com.meetbook.model.MeetingRoom;
import com.meetbook.repository.MeetingRoomRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final MeetingRoomRepository roomRepository;

    public RoomController(MeetingRoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MeetingRoom>>> list() {
        return ResponseEntity.ok(ApiResponse.success(roomRepository.findAll()));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MeetingRoom>> get(@PathVariable Long id) {
        return roomRepository.findById(id)
                .map(r -> ResponseEntity.ok(ApiResponse.success(r)))
                .orElse(ResponseEntity.notFound().build());
    }
}
