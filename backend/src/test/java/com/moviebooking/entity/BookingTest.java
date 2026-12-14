package com.moviebooking.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class BookingTest {
    @Test
    void cancellationRecordsFullRefundAndTimestamp() {
        Booking booking = new Booking();
        booking.setTotalAmount(540.0);

        booking.cancel();

        assertEquals("CANCELLED", booking.getStatus());
        assertEquals("REFUNDED", booking.getPaymentStatus());
        assertEquals(540.0, booking.getRefundAmount());
        assertNotNull(booking.getRefundedAt());
    }
}
