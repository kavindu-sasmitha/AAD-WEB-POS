package edu.lk.ijse.posbackend.service;


import edu.lk.ijse.posbackend.Dto.ItemDto;

import java.util.List;

public interface ItemService {
    void saveItem(ItemDto itemDto);
     List<ItemDto> getAllItems();
     void updateItem(ItemDto itemDto);
    void deleteItem(String item_code);


}
