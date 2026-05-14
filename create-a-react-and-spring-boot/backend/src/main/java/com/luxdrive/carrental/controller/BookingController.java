package com.luxdrive.carrental.controller;

import com.luxdrive.carrental.dto.BookingRequest;
import com.luxdrive.carrental.dto.BookingResponse;
import com.luxdrive.carrental.service.AuthService;
import com.luxdrive.carrental.service.BookingService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor
public class BookingController {
    private final AuthService authService;
    private final BookingService bookingService;

    @PostMapping
    public BookingResponse create(
            @RequestHeader(value = "Authorization", required = false) String authorization,
            @Valid @RequestBody BookingRequest request) {
        return bookingService.book(authService.requireUser(authorization), request);
    }

    @GetMapping("/me")
    public List<BookingResponse> mine(@RequestHeader(value = "Authorization", required = false) String authorization) {
        return bookingService.history(authService.requireUser(authorization));
    }
}
