package com.syncreserve.domain.service;

import com.syncreserve.application.dto.ReservationRequest;
import com.syncreserve.application.dto.ReservationResponse;
import com.syncreserve.application.mapper.ReservationMapper;
import com.syncreserve.domain.model.Reservation;
import com.syncreserve.domain.model.ReservationStatus;
import com.syncreserve.domain.model.Resource;
import com.syncreserve.domain.model.User;
import com.syncreserve.domain.repository.ReservationRepository;
import com.syncreserve.domain.repository.ResourceRepository;
import com.syncreserve.domain.repository.UserRepository;
import com.syncreserve.infrastructure.exception.BusinessException;
import com.syncreserve.infrastructure.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReservationService {

    private static final Logger log = LoggerFactory.getLogger(ReservationService.class);

    private final ReservationRepository reservationRepository;
    private final ResourceRepository resourceRepository;
    private final UserRepository userRepository;
    private final ReservationMapper reservationMapper;

    @Transactional
    public ReservationResponse create(String userEmail, ReservationRequest request) {
        log.info("Creating reservation for user: {} resource: {}", userEmail, request.resourceId());

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", userEmail));

        Resource resource = resourceRepository.findById(request.resourceId())
                .orElseThrow(() -> new ResourceNotFoundException("Resource", request.resourceId()));

        if (!resource.getActive()) {
            throw new BusinessException("Resource is not available: " + resource.getName());
        }

        if (!request.startTime().isBefore(request.endTime())) {
            throw new BusinessException("Start time must be before end time");
        }

        if (request.startTime().isBefore(LocalDateTime.now())) {
            throw new BusinessException("Cannot create reservation in the past");
        }

        List<Reservation> conflicts = reservationRepository.findConflictingReservations(
                resource.getId(), request.startTime(), request.endTime());

        if (!conflicts.isEmpty()) {
            log.warn("Conflict detected for resource {} between {} and {}",
                    resource.getId(), request.startTime(), request.endTime());
            throw new BusinessException("Resource is already reserved during the requested time period");
        }

        Reservation reservation = Reservation.builder()
                .user(user)
                .resource(resource)
                .startTime(request.startTime())
                .endTime(request.endTime())
                .description(request.description())
                .status(ReservationStatus.ACTIVE)
                .build();

        reservation = reservationRepository.save(reservation);
        log.info("Reservation created with id: {}", reservation.getId());
        return reservationMapper.toResponse(reservation);
    }

    @Transactional
    public void cancel(Long id, String userEmail) {
        log.info("Cancelling reservation: {} by user: {}", id, userEmail);

        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));

        if (reservation.getStatus() == ReservationStatus.CANCELLED) {
            throw new BusinessException("Reservation is already cancelled");
        }

        if (reservation.getStatus() == ReservationStatus.COMPLETED) {
            throw new BusinessException("Cannot cancel a completed reservation");
        }

        reservation.setStatus(ReservationStatus.CANCELLED);
        reservationRepository.save(reservation);
        log.info("Reservation cancelled: {}", id);
    }

    public Page<ReservationResponse> findByUser(String userEmail, Pageable pageable) {
        log.debug("Finding reservations for user: {}", userEmail);
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User", userEmail));

        return reservationRepository.findByUserIdOrderByStartTimeDesc(user.getId(), pageable)
                .map(reservationMapper::toResponse);
    }

    public Page<ReservationResponse> findByResource(Long resourceId, Pageable pageable) {
        log.debug("Finding reservations for resource: {}", resourceId);
        return reservationRepository.findByResourceIdOrderByStartTimeDesc(resourceId, pageable)
                .map(reservationMapper::toResponse);
    }

    public ReservationResponse findById(Long id) {
        Reservation reservation = reservationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reservation", id));
        return reservationMapper.toResponse(reservation);
    }

    public boolean isResourceAvailable(Long resourceId, LocalDateTime startTime, LocalDateTime endTime) {
        List<Reservation> conflicts = reservationRepository
                .findConflictingReservations(resourceId, startTime, endTime);
        return conflicts.isEmpty();
    }
}