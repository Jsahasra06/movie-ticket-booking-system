package com.moviebooking.controller;

import com.moviebooking.dto.BookingRequest;
import com.moviebooking.entity.*;
import com.moviebooking.repository.*;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import java.util.*;


//Logic for Bookings
@RestController @RequestMapping("/api/bookings")
public class BookingController {
    private final BookingRepository bookings; private final UserRepository users;
    private final ShowRepository shows; private final SeatRepository seats;
    public BookingController(BookingRepository b,UserRepository u,ShowRepository s,SeatRepository se){bookings=b;users=u;shows=s;seats=se;}

    @PostMapping @Transactional
    public ResponseEntity<?> book(@Valid @RequestBody BookingRequest req) {
        User user=users.findById(req.userId()).orElseThrow();
        MovieShow show=shows.findById(req.showId()).orElseThrow();
        List<Seat> selected=seats.findAllById(req.seatIds());
        if(selected.size()!=req.seatIds().stream().distinct().count())
            return ResponseEntity.badRequest().body(Map.of("message","One or more seats do not exist"));
        if(selected.stream().anyMatch(s->!s.getShow().getId().equals(show.getId()) || s.isBooked()))
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","A selected seat is unavailable"));
        selected.forEach(s->s.setBooked(true));
        Booking b=new Booking(); b.setUser(user); b.setShow(show); b.setSeats(selected);
        b.setTotalAmount(show.getTicketPrice()*selected.size());
        bookings.save(b);
        return ResponseEntity.ok(Map.of("message","Booking confirmed","bookingId",b.getId(),
            "totalAmount",b.getTotalAmount(),"status",b.getStatus(),"paymentStatus",b.getPaymentStatus()));
    }

    @GetMapping("/user/{userId}")
    public List<Booking> myBookings(@PathVariable Long userId){return bookings.findByUserIdOrderByBookedAtDesc(userId);}

    @PostMapping("/{bookingId}/cancel")
    @Transactional
    public ResponseEntity<?> cancel(@PathVariable Long bookingId) {
        Booking booking=bookings.findById(bookingId).orElse(null);
        if(booking==null)
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("message","Booking not found"));
        if(!"CONFIRMED".equals(booking.getStatus()))
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("message","Booking is already cancelled"));
        booking.getSeats().forEach(seat->seat.setBooked(false));
        booking.cancel();
        return ResponseEntity.ok(Map.of("message","Booking cancelled","bookingId",booking.getId(),
            "status",booking.getStatus(),"paymentStatus",booking.getPaymentStatus(),
            "refundAmount",booking.getRefundAmount(),"refundedAt",booking.getRefundedAt()));
    }
}
