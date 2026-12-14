package com.moviebooking.dto;
import jakarta.validation.constraints.*;
public record AuthRequest(@NotBlank String name, @Email @NotBlank String email, @Size(min=6) String password) {}
