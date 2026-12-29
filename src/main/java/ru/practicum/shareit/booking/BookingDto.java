package ru.practicum.shareit.booking;

import ru.practicum.shareit.item.ItemDto;
import ru.practicum.shareit.user.UserDto;
import java.time.LocalDateTime;

public record BookingDto(Long id, LocalDateTime start, LocalDateTime end,
                         ItemDto item, UserDto booker, BookingStatus status) {
}

