package com.meetbook.repository;

import com.meetbook.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.room.id = :roomId " +
           "AND b.startTime < :endTime AND b.endTime > :startTime")
    long countConflicts(@Param("roomId") Long roomId,
                        @Param("startTime") LocalDateTime startTime,
                        @Param("endTime") LocalDateTime endTime);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user WHERE b.room.id = :roomId " +
           "AND b.startTime < :endTime AND b.endTime > :startTime")
    List<Booking> findConflicting(@Param("roomId") Long roomId,
                                  @Param("startTime") LocalDateTime startTime,
                                  @Param("endTime") LocalDateTime endTime);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.room " +
           "WHERE b.room.id = :roomId AND b.startTime >= :dayStart AND b.startTime < :dayEnd " +
           "ORDER BY b.startTime")
    List<Booking> findByRoomAndDate(@Param("roomId") Long roomId,
                                    @Param("dayStart") LocalDateTime dayStart,
                                    @Param("dayEnd") LocalDateTime dayEnd);

    @Query("SELECT b FROM Booking b JOIN FETCH b.user JOIN FETCH b.room " +
           "WHERE b.startTime >= :dayStart AND b.startTime < :dayEnd " +
           "ORDER BY b.startTime")
    List<Booking> findByDateRange(@Param("dayStart") LocalDateTime dayStart,
                                  @Param("dayEnd") LocalDateTime dayEnd);

    @Query("SELECT b FROM Booking b JOIN FETCH b.room " +
           "WHERE b.user.id = :userId ORDER BY b.startTime DESC")
    List<Booking> findByUserId(@Param("userId") Long userId);
}
