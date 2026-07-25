package lk.ijse.spring_boot_practice_pos.controller;

import lk.ijse.spring_boot_practice_pos.Dto.OrderDto;
import lk.ijse.spring_boot_practice_pos.service.OrderService;
import lk.ijse.spring_boot_practice_pos.util.APIResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("*")
@RestController
@RequestMapping("/api/v1/order")
public class OrderController {
    @Autowired
    private OrderService orderService;
    @PostMapping
    public ResponseEntity<APIResponse<String>> placeOrder(@RequestBody @Validated OrderDto orderDto){
        orderService.placeOrder(orderDto);
        return new ResponseEntity<>(new APIResponse<>(201,"Place order succesfull",null),
                HttpStatus.OK);

    }

}
