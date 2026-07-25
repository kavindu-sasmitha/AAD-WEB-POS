package lk.ijse.spring_boot_practice_pos.service;

import lk.ijse.spring_boot_practice_pos.Dto.ItemDto;

import java.util.List;

public interface ItemService {
    void saveItem(ItemDto itemDto);
    List<ItemDto>getAllItems();
    void deleteItem(String itemId);
    void updateItem(ItemDto itemDto);
}
