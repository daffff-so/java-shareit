package ru.practicum.shareit.item;

import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.User;
import ru.practicum.shareit.user.UserRepository;

import java.util.List;

@Service
public class ItemServiceImpl implements ItemService {
    private final ItemRepository items;
    private final UserRepository users;

    public ItemServiceImpl(ItemRepository items, UserRepository users) {
        this.items = items;
        this.users = users;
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
    public ItemDto get(long itemId) {
        return ItemMapper.toDto(requireItem(itemId));
    }

    @Override
    public List<ItemDto> getOwned(long userId) {
        requireUser(userId);
        return items.findByOwnerId(userId).stream()
                .map(ItemMapper::toDto)
                .toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        return items.searchAvailable(text).stream()
                .map(ItemMapper::toDto)
                .toList();
    }

    private Item requireItem(long id) {
        return items.findById(id)
                .orElseThrow(() -> new NotFoundException("Вещь не найдена"));
    }

    private User requireUser(long id) {
        return users.findById(id)
                .orElseThrow(() -> new NotFoundException("Пользователь не найден"));
    }
}

