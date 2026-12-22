package ru.practicum.shareit.item;

public final class ItemMapper {
    private ItemMapper() { }
    public static ItemDto toDto(Item i) { return new ItemDto(i.getId(), i.getName(), i.getDescription(), i.getAvailable()); }
    public static Item toModel(ItemDto d) { Item i = new Item(); i.setId(d.getId()); i.setName(d.getName()); i.setDescription(d.getDescription()); i.setAvailable(d.getAvailable()); return i; }
}
