package com.meetbook.controller;

import com.meetbook.dto.ApiResponse;
import com.meetbook.dto.BookingRequest;
import com.meetbook.dto.BookingResponse;
import com.meetbook.service.BookingService;
import com.meetbook.service.UserService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;
    private final UserService userService;

    public BookingController(BookingService bookingService, UserService userService) {
        this.bookingService = bookingService;
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<BookingResponse>>> list(
            @RequestParam(required = false) Long roomId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<BookingResponse> bookings;
        if (roomId != null && date != null) {
            bookings = bookingService.getByRoomAndDate(roomId, date);
        } else if (date != null) {
            bookings = bookingService.getByDate(date);
        } else {
            bookings = bookingService.getByDate(LocalDate.now());
        }
        return ResponseEntity.ok(ApiResponse.success(bookings));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<BookingResponse>>> myBookings(Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        return ResponseEntity.ok(ApiResponse.success(bookingService.getByUser(userId)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BookingResponse>> get(@PathVariable Long id, Authentication auth) {
        Long userId = (Long) auth.getPrincipal();
        BookingResponse booking = bookingService.getById(id);
        if (!booking.getUserId().equals(userId)) {
            return ResponseEntity.status(403).body(ApiResponse.error(403, "无权查看此预定"));
        }
        return ResponseEntity.ok(ApiResponse.success(booking));
    }

    @PostMapping
    public ResponseEntity<ApiResponse<BookingResponse>> create(
            @Valid @RequestBody BookingRequest request, Authentication auth) {
        try {
            Long userId = (Long) auth.getPrincipal();
            BookingResponse booking = bookingService.create(request, userService.getUserEntity(userId));
            return ResponseEntity.ok(ApiResponse.success("预定成功", booking));
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            if (msg.contains("已被预定")) {
                return ResponseEntity.status(409).body(ApiResponse.error(409, msg));
            }
            return ResponseEntity.badRequest().body(ApiResponse.error(400, msg));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> cancel(@PathVariable Long id, Authentication auth) {
        try {
            Long userId = (Long) auth.getPrincipal();
            bookingService.cancel(id, userId);
            return ResponseEntity.ok(ApiResponse.success("取消成功", null));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(400, e.getMessage()));
        }
    }
}
