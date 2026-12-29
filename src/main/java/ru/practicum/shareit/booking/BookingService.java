package ru.practicum.shareit.booking;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.Item;
import ru.practicum.shareit.item.ItemMapper;
import ru.practicum.shareit.item.ItemRepository;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserMapper;
import ru.practicum.shareit.user.UserRepository;
import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class BookingService {
    private final BookingRepository bookings;
    private final UserRepository users;
    private final ItemRepository items;

    public BookingService(BookingRepository bookings, UserRepository users, ItemRepository items) {
        this.bookings = bookings;
        this.users = users;
        this.items = items;
    }

    @Transactional
    public BookingDto create(long userId, BookingRequest request) {
        User user = user(userId);
        Item item = items.findById(request.itemId())
                .orElseThrow(() -> new NotFoundException("Вещь не найдена"));
        if (item.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Вещь не найдена");
        }
        if (!Boolean.TRUE.equals(item.getAvailable()) || request.start() == null || request.end() == null
                || !request.start().isAfter(LocalDateTime.now()) || !request.end().isAfter(request.start())) {
            throw new IllegalArgumentException("Некорректное бронирование");
        }
        Booking booking = new Booking();
        booking.setItem(item);
        booking.setBooker(user);
        booking.setStart(request.start());
        booking.setEnd(request.end());
        booking.setStatus(BookingStatus.WAITING);
        return toDto(bookings.save(booking));
    }

    @Transactional
    public BookingDto approve(long userId, long bookingId, boolean approved) {
        Booking booking = booking(bookingId);
        if (!booking.getItem().getOwner().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Нет доступа к бронированию");
        }
        if (booking.getStatus() != BookingStatus.WAITING) {
            throw new IllegalArgumentException("Бронирование уже рассмотрено");
        }
        booking.setStatus(approved ? BookingStatus.APPROVED : BookingStatus.REJECTED);
        return toDto(bookings.save(booking));
    }

    public BookingDto get(long userId, long bookingId) {
        Booking booking = booking(bookingId);
        if (!booking.getBooker().getId().equals(userId) && !booking.getItem().getOwner().getId().equals(userId)) {
            throw new NotFoundException("Бронирование не найдено");
        }
        return toDto(booking);
    }

    public List<BookingDto> list(long userId, String state, boolean owner) {
        user(userId);
        List<Booking> list = owner ? bookings.findByItemOwnerIdOrderByStartDesc(userId)
                : bookings.findByBookerIdOrderByStartDesc(userId);
        LocalDateTime now = LocalDateTime.now();
        if (!List.of("ALL", "CURRENT", "PAST", "FUTURE", "WAITING", "REJECTED").contains(state)) {
            throw new IllegalArgumentException("Неизвестное состояние");
        }
        return list.stream().filter(booking -> matches(booking, state, now)).map(this::toDto).toList();
    }

    private boolean matches(Booking booking, String state, LocalDateTime now) {
        return switch (state) {
            case "ALL" -> true;
            case "CURRENT" -> !booking.getStart().isAfter(now) && !booking.getEnd().isBefore(now);
            case "PAST" -> booking.getEnd().isBefore(now);
            case "FUTURE" -> booking.getStart().isAfter(now);
            case "WAITING" -> booking.getStatus() == BookingStatus.WAITING;
            case "REJECTED" -> booking.getStatus() == BookingStatus.REJECTED;
            default -> false;
        };
    }

    private BookingDto toDto(Booking booking) {
        return new BookingDto(booking.getId(), booking.getStart(), booking.getEnd(),
                ItemMapper.toDto(booking.getItem()), UserMapper.toDto(booking.getBooker()), booking.getStatus());
    }

    private User user(long id) {
        return users.findById(id).orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }

    private Booking booking(long id) {
        return bookings.findById(id).orElseThrow(() -> new NotFoundException("Бронирование не найдено"));
    }
}

