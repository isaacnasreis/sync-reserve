package com.syncreserve.domain.service;

import com.syncreserve.application.dto.ReservationRequest;
import com.syncreserve.application.mapper.ReservationMapper;
import com.syncreserve.domain.model.*;
import com.syncreserve.domain.repository.ReservationRepository;
import com.syncreserve.domain.repository.ResourceRepository;
import com.syncreserve.domain.repository.UserRepository;
import com.syncreserve.infrastructure.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReservationServiceTest {

    @Mock
    private ReservationRepository reservationRepository;
    @Mock
    private ResourceRepository resourceRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private ReservationMapper reservationMapper;

    private ReservationService reservationService;

    @BeforeEach
    void setUp() {
        reservationService = new ReservationService(
                reservationRepository, resourceRepository, userRepository, reservationMapper);
    }

    @Test
    @DisplayName("Should throw when resource is in the past")
    void shouldThrowWhenPastTime() {
        User user = User.builder().id(1L).email("user@test.com").build();
        Resource resource = Resource.builder().id(1L).name("Room A").active(true).build();

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));

        ReservationRequest request = new ReservationRequest(1L,
                LocalDateTime.now().minusHours(2),
                LocalDateTime.now().minusHours(1),
                "Past meeting");

        assertThatThrownBy(() -> reservationService.create("user@test.com", request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("past");
    }

    @Test
    @DisplayName("Should throw when start is after end")
    void shouldThrowWhenStartAfterEnd() {
        User user = User.builder().id(1L).email("user@test.com").build();
        Resource resource = Resource.builder().id(1L).name("Room A").active(true).build();

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));

        ReservationRequest request = new ReservationRequest(1L,
                LocalDateTime.now().plusHours(3),
                LocalDateTime.now().plusHours(2),
                "Invalid time range");

        assertThatThrownBy(() -> reservationService.create("user@test.com", request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("before");
    }

    @Test
    @DisplayName("Should throw when resource has conflict")
    void shouldThrowOnConflict() {
        LocalDateTime start = LocalDateTime.now().plusHours(1);
        LocalDateTime end = LocalDateTime.now().plusHours(2);

        User user = User.builder().id(1L).email("user@test.com").build();
        Resource resource = Resource.builder().id(1L).name("Room A").active(true).build();

        when(userRepository.findByEmail("user@test.com")).thenReturn(Optional.of(user));
        when(resourceRepository.findById(1L)).thenReturn(Optional.of(resource));
        when(reservationRepository.findConflictingReservations(1L, start, end))
                .thenReturn(Collections.singletonList(new Reservation()));

        ReservationRequest request = new ReservationRequest(1L, start, end, "Conflict meeting");

        assertThatThrownBy(() -> reservationService.create("user@test.com", request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("already reserved");
    }
}