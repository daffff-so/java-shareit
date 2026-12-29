package ru.practicum.shareit.item;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;
import ru.practicum.shareit.booking.Booking;
import ru.practicum.shareit.booking.BookingRepository;
import ru.practicum.shareit.booking.BookingStatus;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class ItemServiceImpl implements ItemService {
    private final ItemRepository items;
    private final UserRepository users;
    private final BookingRepository bookings;
    private final CommentRepository comments;

    public ItemServiceImpl(ItemRepository items, UserRepository users, BookingRepository bookings,
                           CommentRepository comments) {
        this.items = items;
        this.users = users;
        this.bookings = bookings;
        this.comments = comments;
    }

    @Override
    public ItemDto create(long userId, ItemDto dto) {
        User owner = requireUser(userId);
        Item item = ItemMapper.toModel(dto);
        item.setOwner(owner);
        return ItemMapper.toDto(items.save(item));
    }

    @Override
    public ItemDto update(long userId, long itemId, ItemDto dto) {
        Item item = requireItem(itemId);
        if (!item.getOwner().getId().equals(userId)) {
            throw new NotFoundException("Вещь не найдена");
        }
        if (dto.getName() != null) {
            item.setName(dto.getName());
        }
        if (dto.getDescription() != null) {
            item.setDescription(dto.getDescription());
        }
        if (dto.getAvailable() != null) {
            item.setAvailable(dto.getAvailable());
        }
        return ItemMapper.toDto(items.save(item));
    }

    @Override
    public ItemDto get(long userId, long itemId) {
        requireUser(userId);
        return detailed(requireItem(itemId), userId);
    }

    @Override
    public CommentDto addComment(long userId, long itemId, CommentRequest request) {
        User author = requireUser(userId);
        Item item = requireItem(itemId);
        if (!bookings.existsByItemIdAndBookerIdAndStatusAndEndBefore(
                itemId, userId, BookingStatus.APPROVED, LocalDateTime.now())) {
            throw new IllegalArgumentException("Отзыв можно оставить после аренды");
        }
        Comment comment = new Comment();
        comment.setItem(item);
        comment.setAuthor(author);
        comment.setText(request.text());
        comment.setCreated(LocalDateTime.now());
        return commentDto(comments.save(comment));
    }

    @Override
    public List<ItemDto> getOwned(long userId) {
        requireUser(userId);
        List<Item> owned = items.findByOwnerId(userId);
        if (owned.isEmpty()) {
            return List.of();
        }
        List<Long> ids = owned.stream().map(Item::getId).toList();
        LocalDateTime now = LocalDateTime.now();
        Map<Long, List<CommentDto>> commentsByItem = comments.findForItems(ids).stream()
                .collect(Collectors.groupingBy(comment -> comment.getItem().getId(),
                        Collectors.mapping(this::commentDto, Collectors.toList())));
        Map<Long, Booking> lastByItem = bookings.findLastForItems(ids, BookingStatus.APPROVED, now).stream()
                .collect(Collectors.toMap(booking -> booking.getItem().getId(), Function.identity(), (a, b) -> a));
        Map<Long, Booking> nextByItem = bookings.findNextForItems(ids, BookingStatus.APPROVED, now).stream()
                .collect(Collectors.toMap(booking -> booking.getItem().getId(), Function.identity(), (a, b) -> a));
        return owned.stream()
                .map(item -> {
                    ItemDto dto = ItemMapper.toDto(item);
                    dto.setComments(commentsByItem.getOrDefault(item.getId(), List.of()));
                    Booking last = lastByItem.get(item.getId());
                    Booking next = nextByItem.get(item.getId());
                    if (last != null) {
                        dto.setLastBooking(summary(last));
                    }
                    if (next != null) {
                        dto.setNextBooking(summary(next));
                    }
                    return dto;
                })
                .toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        if (text == null || text.isBlank()) {
            return List.of();
        }
        return items.searchAvailable(text).stream()
                .map(ItemMapper::toDto)
                .toList();
    }

    private Item requireItem(long id) {
        return items.findById(id)
                .orElseThrow(() -> new NotFoundException("Вещь не найдена"));
    }

    private ItemDto detailed(Item item, long userId) {
        ItemDto dto = ItemMapper.toDto(item);
        dto.setComments(comments.findByItemIdOrderByCreatedAsc(item.getId()).stream()
                .map(this::commentDto).toList());
        if (item.getOwner().getId().equals(userId)) {
            LocalDateTime now = LocalDateTime.now();
            List<Booking> all = bookings.findByItemIdAndStatusOrderByStartDesc(item.getId(), BookingStatus.APPROVED);
            all.stream().filter(booking -> !booking.getStart().isAfter(now)).findFirst()
                    .ifPresent(booking -> dto.setLastBooking(summary(booking)));
            all.stream().filter(booking -> booking.getStart().isAfter(now))
                    .min(java.util.Comparator.comparing(Booking::getStart))
                    .ifPresent(booking -> dto.setNextBooking(summary(booking)));
        }
        return dto;
    }

    private BookingSummary summary(Booking booking) {
        return new BookingSummary(booking.getId(), booking.getBooker().getId());
    }

    private CommentDto commentDto(Comment comment) {
        return new CommentDto(comment.getId(), comment.getText(),
                comment.getAuthor().getName(), comment.getCreated());
    }

    private User requireUser(long id) {
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }
}

