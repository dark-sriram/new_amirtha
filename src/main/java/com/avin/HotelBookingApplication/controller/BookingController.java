package com.avin.HotelBookingApplication.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.avin.HotelBookingApplication.exception.InvalidBookingRequestException;
import com.avin.HotelBookingApplication.exception.ResourceNotFoundException;
import com.avin.HotelBookingApplication.model.BookedRoom;
import com.avin.HotelBookingApplication.model.BookingStatus;
import com.avin.HotelBookingApplication.model.Room;
import com.avin.HotelBookingApplication.response.BookingResponse;
import com.avin.HotelBookingApplication.response.RoomResponse;
import com.avin.HotelBookingApplication.service.BookingService;
import com.avin.HotelBookingApplication.service.IRoomService;

import java.util.ArrayList;
import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/bookings")
public class BookingController {
    private final BookingService bookingService;
    private final IRoomService roomService;

    /** ADMIN: View all bookings */
    @GetMapping("/all-bookings")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<List<BookingResponse>> getAllBookings() {
        List<BookedRoom> bookings = bookingService.getAllBookings();
        List<BookingResponse> bookingResponses = new ArrayList<>();
        for (BookedRoom booking : bookings) {
            bookingResponses.add(getBookingResponse(booking));
        }
        return ResponseEntity.ok(bookingResponses);
    }

    /** CUSTOMER: Request a booking */
    @PostMapping("/room/{roomId}/booking")
    public ResponseEntity<?> saveBooking(@PathVariable Long roomId,
            @RequestBody BookedRoom bookingRequest) {
        try {
            String confirmationCode = bookingService.saveBooking(roomId, bookingRequest);
            return ResponseEntity.ok(
                    "Room booked successfully. Your booking confirmation code is: " + confirmationCode);
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    /** PUBLIC: Find booking by confirmation code */
    @GetMapping("/confirmation/{confirmationCode}")
    public ResponseEntity<?> getBookingByConfirmationCode(@PathVariable String confirmationCode) {
        try {
            BookedRoom booking = bookingService.findByBookingConfirmationCode(confirmationCode);
            return ResponseEntity.ok(getBookingResponse(booking));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
        }
    }

    /** CUSTOMER: View own bookings */
    @GetMapping("/user/{email}/bookings")
    public ResponseEntity<List<BookingResponse>> getBookingsByUserEmail(@PathVariable String email) {
        List<BookedRoom> bookings = bookingService.getBookingsByUserEmail(email);
        List<BookingResponse> bookingResponses = new ArrayList<>();
        for (BookedRoom booking : bookings) {
            bookingResponses.add(getBookingResponse(booking));
        }
        return ResponseEntity.ok(bookingResponses);
    }

    /**
     * CUSTOMER: Request cancellation of a booking.
     * Changes status to CANCEL_REQUESTED. Admin must approve.
     */
    @PatchMapping("/booking/{bookingId}/request-cancel")
    public ResponseEntity<?> requestCancellation(@PathVariable Long bookingId) {
        try {
            BookedRoom booking = bookingService.requestCancellation(bookingId);
            return ResponseEntity.ok(getBookingResponse(booking));
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * ADMIN: Approve a cancellation request (CANCEL_REQUESTED → CANCELLED).
     */
    @PatchMapping("/booking/{bookingId}/approve-cancel")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> approveCancellation(@PathVariable Long bookingId) {
        try {
            BookedRoom booking = bookingService.approveCancellation(bookingId);
            return ResponseEntity.ok(getBookingResponse(booking));
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /**
     * ADMIN: Force cancel any booking (for admin use directly).
     */
    @DeleteMapping("/booking/{bookingId}/delete")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> cancelBooking(@PathVariable Long bookingId) {
        try {
            bookingService.cancelBooking(bookingId);
            return ResponseEntity.ok("Booking cancelled successfully.");
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /** ADMIN: Confirm a REQUESTED booking */
    @PatchMapping("/booking/{bookingId}/confirm")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> confirmBooking(@PathVariable Long bookingId) {
        try {
            BookedRoom confirmed = bookingService.confirmBooking(bookingId);
            return ResponseEntity.ok(getBookingResponse(confirmed));
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /** ADMIN: Mark a CONFIRMED booking as CHECKED_IN */
    @PatchMapping("/booking/{bookingId}/check-in")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> checkIn(@PathVariable Long bookingId) {
        try {
            BookedRoom updated = bookingService.checkIn(bookingId);
            return ResponseEntity.ok(getBookingResponse(updated));
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    /** ADMIN: Mark a CHECKED_IN booking as CHECKED_OUT */
    @PatchMapping("/booking/{bookingId}/check-out")
    @PreAuthorize("hasRole('ROLE_ADMIN')")
    public ResponseEntity<?> checkOut(@PathVariable Long bookingId) {
        try {
            BookedRoom updated = bookingService.checkOut(bookingId);
            return ResponseEntity.ok(getBookingResponse(updated));
        } catch (InvalidBookingRequestException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    private BookingResponse getBookingResponse(BookedRoom booking) {
        Room theRoom = roomService.getRoomById(booking.getRoom().getId()).get();
        RoomResponse room = new RoomResponse(
                theRoom.getId(),
                theRoom.getRoomType(),
                theRoom.getRoomPrice());
        BookingResponse response = new BookingResponse(
                booking.getBookingId(), booking.getCheckInDate(),
                booking.getCheckOutDate(), booking.getGuestFullName(),
                booking.getGuestEmail(), booking.getNumOfAdults(),
                booking.getNumOfChildren(), booking.getTotalNumOfGuest(),
                booking.getBookingConfirmationCode(), room,
                booking.getStatus(), booking.getTotalAmount());
        return response;
    }
}