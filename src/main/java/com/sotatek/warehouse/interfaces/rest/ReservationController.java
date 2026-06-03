package com.sotatek.warehouse.interfaces.rest;

import com.sotatek.warehouse.application.service.ReservationService;
import com.sotatek.warehouse.domain.model.ReservationItem;
import com.sotatek.warehouse.interfaces.rest.dto.ApiResponse;
import com.sotatek.warehouse.interfaces.rest.dto.CreateReservationRequest;
import com.sotatek.warehouse.interfaces.rest.dto.ReservationResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    private final ReservationService service;

    public ReservationController(ReservationService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ReservationResponse>> create(
            @Valid @RequestBody CreateReservationRequest req) {
        var items = req.items().stream()
            .map(l -> new ReservationItem(l.sku(), l.quantity()))
            .toList();
        var reservation = service.reserve(req.orderId(), items);
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.ok(ReservationResponse.from(reservation)));
    }

    @PostMapping("/{id}/confirm")
    public ApiResponse<ReservationResponse> confirm(@PathVariable UUID id) {
        return ApiResponse.ok(ReservationResponse.from(service.confirm(id)));
    }

    @PostMapping("/{id}/cancel")
    public ApiResponse<ReservationResponse> cancel(@PathVariable UUID id) {
        return ApiResponse.ok(ReservationResponse.from(service.cancel(id)));
    }

    @GetMapping("/{id}")
    public ApiResponse<ReservationResponse> get(@PathVariable UUID id) {
        return ApiResponse.ok(ReservationResponse.from(service.get(id)));
    }
}
