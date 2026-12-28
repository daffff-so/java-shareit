package ru.practicum.shareit.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ErrorHandlerTest {
    @Test
    void unexpectedErrorsReturnGenericServerError() {
        ResponseEntity<Map<String, String>> response =
                new ErrorHandler().unexpected(new IllegalStateException("sensitive detail"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertEquals(Map.of("error", "Внутренняя ошибка сервера"), response.getBody());
    }
}
