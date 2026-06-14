package com.meetbook.service;

import com.meetbook.dto.BookingRequest;
import com.meetbook.dto.BookingResponse;
import com.meetbook.model.Booking;
import com.meetbook.model.MeetingRoom;
import com.meetbook.model.User;
import com.meetbook.repository.BookingRepository;
import com.meetbook.repository.MeetingRoomRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final MeetingRoomRepository roomRepository;

    public BookingService(BookingRepository bookingRepository, MeetingRoomRepository roomRepository) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
    }

    @Transactional
    public BookingResponse create(BookingRequest request, User user) {
        MeetingRoom room = roomRepository.findById(request.getRoomId())
                .orElseThrow(() -> new RuntimeException("会议室不存在"));
        if (!request.getStartTime().isBefore(request.getEndTime())) {
            throw new RuntimeException("结束时间必须晚于开始时间");
        }
        List<Booking> conflicts = bookingRepository.findConflicting(
                request.getRoomId(), request.getStartTime(), request.getEndTime());
        if (!conflicts.isEmpty()) {
            Booking c = conflicts.get(0);
            throw new RuntimeException(String.format("该时间段已被预定，预定人：%s（%s）",
                    c.getUser().getRealName(), c.getUser().getDepartment()));
        }
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoom(room);
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());
        booking.setTitle(request.getTitle());
        booking.setDescription(request.getDescription());
        return BookingResponse.from(bookingRepository.save(booking));
    }

    @Transactional
    public void cancel(Long bookingId, Long userId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("预定不存在"));
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("只能取消自己的预定");
        }
        bookingRepository.delete(booking);
    }

    public List<BookingResponse> getByRoomAndDate(Long roomId, LocalDate date) {
        LocalDateTime s = date.atStartOfDay();
        return bookingRepository.findByRoomAndDate(roomId, s, date.plusDays(1).atStartOfDay())
                .stream().map(BookingResponse::from).collect(Collectors.toList());
    }

    public List<BookingResponse> getByDate(LocalDate date) {
        LocalDateTime s = date.atStartOfDay();
        return bookingRepository.findByDateRange(s, date.plusDays(1).atStartOfDay())
                .stream().map(BookingResponse::from).collect(Collectors.toList());
    }

    public List<BookingResponse> getByUser(Long userId) {
        return bookingRepository.findByUserId(userId).stream()
                .map(BookingResponse::from).collect(Collectors.toList());
    }

    public BookingResponse getById(Long id) {
        return BookingResponse.from(bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("预定不存在")));
    }
}
