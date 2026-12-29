package ru.practicum.shareit.item;

import jakarta.validation.constraints.NotBlank;

public record CommentRequest(@NotBlank String text) {
}

