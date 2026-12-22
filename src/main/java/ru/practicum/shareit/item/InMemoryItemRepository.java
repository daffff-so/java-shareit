package ru.practicum.shareit.item;

import org.springframework.stereotype.Repository;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class InMemoryItemRepository implements ItemRepository {
    private final Map<Long, Item> items = new LinkedHashMap<>();
    private final AtomicLong ids = new AtomicLong();
    public Item save(Item item) { if (item.getId() == null) item.setId(ids.incrementAndGet()); items.put(item.getId(), item); return item; }
    public Optional<Item> findById(long id) { return Optional.ofNullable(items.get(id)); }
    public List<Item> findByOwnerId(long ownerId) { return items.values().stream().filter(i -> i.getOwner().getId() == ownerId).toList(); }
    public List<Item> searchAvailable(String text) {
        if (text == null || text.isBlank()) return List.of();
        String query = text.toLowerCase(Locale.ROOT);
        return items.values().stream().filter(i -> Boolean.TRUE.equals(i.getAvailable()))
                .filter(i -> i.getName().toLowerCase(Locale.ROOT).contains(query) || i.getDescription().toLowerCase(Locale.ROOT).contains(query)).toList();
    }
}
