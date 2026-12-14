package com.moviebooking.dto;
import jakarta.validation.constraints.*;
import java.util.List;
public record BookingRequest(@NotNull Long userId, @NotNull Long showId, @NotEmpty List<Long> seatIds) {}
