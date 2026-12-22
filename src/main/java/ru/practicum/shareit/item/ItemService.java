package ru.practicum.shareit.item;

import java.util.List;

public interface ItemService {
    ItemDto create(long userId, ItemDto dto);

    ItemDto update(long userId, long itemId, ItemDto dto);

    ItemDto get(long itemId);

    List<ItemDto> getOwned(long userId);

    List<ItemDto> search(String text);
}

