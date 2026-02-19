package edu.lk.ijse.posbackend.controller;

import edu.lk.ijse.posbackend.Dto.CustomerDto;
import edu.lk.ijse.posbackend.Dto.ItemDto;
import edu.lk.ijse.posbackend.service.ItemService;
import edu.lk.ijse.posbackend.util.APIResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin("*")
@RestController
@RequestMapping("api/v1/item")
public class ItemController {
@Autowired
ItemService itemService;
@PostMapping
    public ResponseEntity<APIResponse<String>> saveItem(@RequestBody @Valid ItemDto itemDto) {

    itemService.saveItem(itemDto);
   return new ResponseEntity<>(new APIResponse<>(
           201,"item saved",null
   ),
           HttpStatus.CREATED);

}
@PutMapping
    public ResponseEntity<APIResponse<String>> updateItem(@RequestBody ItemDto itemDto) {
    itemService.updateItem(itemDto);
    return new ResponseEntity<>(new APIResponse<>(
            200,"update Item",null
    ),
            HttpStatus.OK);
}
@CrossOrigin(origins = "*")
@DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<String>> deleteItem(@PathVariable String item_code) {
    itemService.deleteItem(item_code);
    return new ResponseEntity<>(new APIResponse<>(
          200,"delete Item",null
    ),
            HttpStatus.OK);
}
@GetMapping("/all")
    public List<ItemDto> getAllItems() {
    return itemService.getAllItems();
}

}
