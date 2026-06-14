package com.meetbook.controller;

import com.meetbook.dto.ApiResponse;
import com.meetbook.dto.UserResponse;
import com.meetbook.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<UserResponse>> currentUser(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(userService.getCurrentUser(userId)));
    }
}
