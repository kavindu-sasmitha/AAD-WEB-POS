package lk.ijse.spring_boot_practice_pos.controller;

import lk.ijse.spring_boot_practice_pos.Dto.ItemDto;
import lk.ijse.spring_boot_practice_pos.service.ItemService;
import lk.ijse.spring_boot_practice_pos.util.APIResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/item")
public class ItemController {
    @Autowired
    ItemService itemService;

    @PostMapping
    public ResponseEntity<APIResponse<String>> saveItem(@RequestBody ItemDto itemDto){
        itemService.saveItem(itemDto);
        return new ResponseEntity<>(new APIResponse<>(201, "item saved", null), HttpStatus.CREATED);
    }

    @PutMapping
    public ResponseEntity<APIResponse<String>> updateItem(@RequestBody ItemDto itemDto){
        itemService.updateItem(itemDto);
        return new ResponseEntity<>(new APIResponse<>(200, "item updated", null), HttpStatus.OK);
    }
    @DeleteMapping("/id")
    public ResponseEntity<APIResponse<String>> deleteItem(@PathVariable String id){
        itemService.deleteItem(id);
        return new ResponseEntity<>(new APIResponse<>(200, "item deleted", null), HttpStatus.OK);
    }
    @GetMapping("/all")
    public List<ItemDto> getAllItem(){
        return itemService.getAllItems();
    }
}