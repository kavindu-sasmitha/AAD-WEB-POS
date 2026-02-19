package edu.lk.ijse.posbackend.service.impl;

import edu.lk.ijse.posbackend.Dto.ItemDto;
import edu.lk.ijse.posbackend.entity.ItemEntity;
import edu.lk.ijse.posbackend.exception.CustomException;
import edu.lk.ijse.posbackend.repository.ItemRepository;
import edu.lk.ijse.posbackend.service.ItemService;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;
@Service
public class ItemServiceImpl implements ItemService {
    @Autowired
    ItemRepository itemRepository;
    @Autowired
    ModelMapper modelMapper;
    @Override
    public void saveItem(ItemDto itemDto) {
        if(itemDto==null){
            throw new NullPointerException("itemDto is null");
        }
        itemRepository.save(modelMapper.map(itemDto, ItemEntity.class));


    }

    @Override
    public List<ItemDto> getAllItems() {
        return itemRepository.findAll().stream().map(itemEntity -> modelMapper.map(itemEntity, ItemDto.class)).collect(Collectors.toList());

    }

    @Override
    public void updateItem(ItemDto itemDto) {
        if(itemDto==null){
            throw new NullPointerException("itemDto is null");
        }
        itemRepository.save(modelMapper.map(itemDto, ItemEntity.class));

    }

    @Override
    public void deleteItem(String item_code) {
        itemRepository.deleteById(item_code);

    }

}
