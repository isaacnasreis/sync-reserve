package com.syncreserve.domain.repository;

import com.syncreserve.domain.model.Reservation;
import com.syncreserve.domain.model.ReservationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    Page<Reservation> findByUserIdOrderByStartTimeDesc(Long userId, Pageable pageable);

    Page<Reservation> findByResourceIdOrderByStartTimeDesc(Long resourceId, Pageable pageable);

    @Query("SELECT r FROM Reservation r WHERE r.resource.id = :resourceId " +
           "AND r.status = 'ACTIVE' " +
           "AND r.startTime < :endTime " +
           "AND r.endTime > :startTime")
    List<Reservation> findConflictingReservations(
            @Param("resourceId") Long resourceId,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    long countByResourceIdAndStatus(Long resourceId, ReservationStatus status);

    List<Reservation> findByEndTimeBeforeAndStatus(LocalDateTime dateTime, ReservationStatus status);

    List<Reservation> findByUserIdAndStatusOrderByStartTimeDesc(Long userId, ReservationStatus status);
}