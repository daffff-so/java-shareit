package ru.practicum.shareit.booking;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public record BookingRequest(@NotNull Long itemId, @NotNull LocalDateTime start, @NotNull LocalDateTime end) {
}

