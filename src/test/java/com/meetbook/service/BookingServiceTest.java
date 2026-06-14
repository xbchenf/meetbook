package com.meetbook.service;

import com.meetbook.dto.BookingRequest;
import com.meetbook.model.MeetingRoom;
import com.meetbook.model.User;
import com.meetbook.repository.BookingRepository;
import com.meetbook.repository.MeetingRoomRepository;
import com.meetbook.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookingServiceTest {

    @Autowired private BookingService bookingService;
    @Autowired private BookingRepository bookingRepository;
    @Autowired private MeetingRoomRepository roomRepository;
    @Autowired private UserRepository userRepository;

    private User u1, u2;
    private MeetingRoom room;

    @BeforeEach
    void setUp() {
        u1 = userRepository.save(new User("alice", "pass", "Alice", "Tech"));
        u2 = userRepository.save(new User("bob", "pass", "Bob", "Market"));
        room = roomRepository.save(new MeetingRoom("R1", "1F", 10, "test"));
    }

    private BookingRequest req(int sH, int sM, int eH, int eM, String title) {
        BookingRequest r = new BookingRequest();
        r.setRoomId(room.getId());
        r.setStartTime(LocalDateTime.of(2026, 6, 15, sH, sM));
        r.setEndTime(LocalDateTime.of(2026, 6, 15, eH, eM));
        r.setTitle(title);
        return r;
    }

    @Test void shouldCreateBookingSuccessfully() {
        var r = bookingService.create(req(9,0,10,0,"Test"), u1);
        assertNotNull(r.getId());
        assertEquals("Test", r.getTitle());
    }

    @Test void shouldRejectOverlappingBooking() {
        bookingService.create(req(9,0,10,0,"First"), u1);
        assertThrows(RuntimeException.class, () ->
            bookingService.create(req(9,30,10,30,"Second"), u2));
    }

    @Test void shouldAllowAdjacentBooking() {
        bookingService.create(req(9,0,10,0,"First"), u1);
        var r = bookingService.create(req(10,0,11,0,"Second"), u2);
        assertNotNull(r.getId());
    }

    @Test void shouldCancelOwnBooking() {
        var r = bookingService.create(req(9,0,10,0,"Test"), u1);
        bookingService.cancel(r.getId(), u1.getId());
        assertTrue(bookingRepository.findById(r.getId()).isEmpty());
    }

    @Test void shouldNotCancelOthersBooking() {
        var r = bookingService.create(req(9,0,10,0,"Test"), u1);
        assertThrows(RuntimeException.class, () ->
            bookingService.cancel(r.getId(), u2.getId()));
    }
}
