package com.syncreserve.api.controller;

import com.syncreserve.api.handler.ApiResponse;
import com.syncreserve.application.dto.ReservationRequest;
import com.syncreserve.application.dto.ReservationResponse;
import com.syncreserve.domain.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Endpoints for managing resource reservations")
@SecurityRequirement(name = "bearerAuth")
public class ReservationController {

    private final ReservationService reservationService;

    @PostMapping
    @Operation(summary = "Create a reservation", description = "Creates a new reservation for the authenticated user")
    public ResponseEntity<ApiResponse<ReservationResponse>> create(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody ReservationRequest request) {
        ReservationResponse response = reservationService.create(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.created(response));
    }

    @GetMapping("/my")
    @Operation(summary = "List my reservations", description = "Returns a paginated list of reservations for the authenticated user")
    public ResponseEntity<ApiResponse<Page<ReservationResponse>>> myReservations(
            @AuthenticationPrincipal UserDetails userDetails,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ReservationResponse> reservations = reservationService.findByUser(userDetails.getUsername(), pageable);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get reservation by ID", description = "Returns details of a specific reservation")
    public ResponseEntity<ApiResponse<ReservationResponse>> findById(@PathVariable Long id) {
        ReservationResponse response = reservationService.findById(id);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/resource/{resourceId}")
    @Operation(summary = "List reservations by resource", description = "Returns a paginated list of reservations for a specific resource")
    public ResponseEntity<ApiResponse<Page<ReservationResponse>>> findByResource(
            @PathVariable Long resourceId,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.DESC) Pageable pageable) {
        Page<ReservationResponse> reservations = reservationService.findByResource(resourceId, pageable);
        return ResponseEntity.ok(ApiResponse.success(reservations));
    }

    @PatchMapping("/{id}/cancel")
    @Operation(summary = "Cancel a reservation", description = "Cancels an existing reservation")
    public ResponseEntity<ApiResponse<Void>> cancel(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        reservationService.cancel(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Reservation cancelled successfully", null));
    }

    @GetMapping("/check-availability")
    @Operation(summary = "Check resource availability", description = "Checks if a resource is available during a given time period")
    public ResponseEntity<ApiResponse<Boolean>> checkAvailability(
            @RequestParam Long resourceId,
            @RequestParam LocalDateTime startTime,
            @RequestParam LocalDateTime endTime) {
        boolean available = reservationService.isResourceAvailable(resourceId, startTime, endTime);
        String message = available ? "Resource is available" : "Resource is not available";
        return ResponseEntity.ok(ApiResponse.success(message, available));
    }
}