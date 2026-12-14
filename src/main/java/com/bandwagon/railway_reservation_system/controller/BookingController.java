package com.bandwagon.railway_reservation_system.controller;

import com.bandwagon.railway_reservation_system.dto.BookingRequest;
import com.bandwagon.railway_reservation_system.dto.BookingResponse;
import com.bandwagon.railway_reservation_system.entity.User;
import com.bandwagon.railway_reservation_system.service.BookingService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {
    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse createBooking(@Valid @RequestBody BookingRequest request,
                                         @AuthenticationPrincipal User user){

        return bookingService.createBooking(request, user.getId());

    }

    @GetMapping("/{pnr}")
    public BookingResponse getBookingByPnr(@PathVariable String pnr,
                                           @AuthenticationPrincipal User user){
        return bookingService.getBookingByPnr(pnr, user.getId());
    }

    @PatchMapping("/{pnr}/cancel")
    public BookingResponse cancelBooking(@PathVariable String pnr,
                                         @AuthenticationPrincipal User user){
        return bookingService.cancelBooking(pnr,user.getId());
    }

    @GetMapping("/my")
    public List<BookingResponse> getMyBookings(@AuthenticationPrincipal User user) {
        return bookingService.getMyBookings(user.getId());
    }

}
