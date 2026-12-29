package ru.practicum.shareit.booking;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/bookings")
@Validated
public class BookingController {
    private static final String USER_HEADER = "X-Sharer-User-Id";
    private final BookingService service;

    public BookingController(BookingService service) {
        this.service = service;
    }

    @PostMapping
    public BookingDto create(@RequestHeader(USER_HEADER) @Positive long userId,
                             @Valid @RequestBody BookingRequest request) {
        return service.create(userId, request);
    }

    @PatchMapping("/{bookingId}")
    public BookingDto approve(@RequestHeader(USER_HEADER) @Positive long userId,
                              @PathVariable @Positive long bookingId, @RequestParam boolean approved) {
        return service.approve(userId, bookingId, approved);
    }

    @GetMapping("/{bookingId}")
    public BookingDto get(@RequestHeader(USER_HEADER) @Positive long userId,
                          @PathVariable @Positive long bookingId) {
        return service.get(userId, bookingId);
    }

    @GetMapping
    public List<BookingDto> list(@RequestHeader(USER_HEADER) @Positive long userId,
                                 @RequestParam(defaultValue = "ALL") String state) {
        return service.list(userId, state, false);
    }

    @GetMapping("/owner")
    public List<BookingDto> owner(@RequestHeader(USER_HEADER) @Positive long userId,
                                  @RequestParam(defaultValue = "ALL") String state) {
        return service.list(userId, state, true);
    }
}

