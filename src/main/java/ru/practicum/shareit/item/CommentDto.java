package ru.practicum.shareit.item;

import java.time.LocalDateTime;

public record CommentDto(Long id, String text, String authorName, LocalDateTime created) {
}

