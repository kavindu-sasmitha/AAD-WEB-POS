package lk.ijse.spring_boot_practice_pos.service.impl;

import lk.ijse.spring_boot_practice_pos.Dto.ItemDto;
import lk.ijse.spring_boot_practice_pos.entity.ItemEntity;
import lk.ijse.spring_boot_practice_pos.repository.ItemRepository;
import lk.ijse.spring_boot_practice_pos.service.ItemService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ItemServiceImpl implements ItemService {
    @Autowired
    ItemRepository itemRepository;
    @Autowired
   private ModelMapper modelMapper;


    @Override
    public void saveItem(ItemDto itemDto) {
        if(itemDto==null){
            throw new NullPointerException("Item is null");
        }
        itemRepository.save(modelMapper.map(itemDto, ItemEntity.class));

    }

    @Override
    public List<ItemDto> getAllItems() {
        return itemRepository.findAll().stream().map(itemEntity -> modelMapper.map(itemEntity, ItemDto.class)).collect(Collectors.toList());
    }

    @Override
    public void deleteItem(String itemId) {
        itemRepository.deleteById(itemId);

    }

    @Override
    public void updateItem(ItemDto itemDto) {
        if(itemDto==null){
            throw new NullPointerException("Item is null");
        }
        itemRepository.save(modelMapper.map(itemDto, ItemEntity.class));

    }
}
