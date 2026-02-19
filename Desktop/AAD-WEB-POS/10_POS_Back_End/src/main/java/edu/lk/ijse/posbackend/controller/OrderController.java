package edu.lk.ijse.posbackend.controller;



import edu.lk.ijse.posbackend.Dto.OrderDTO;
import edu.lk.ijse.posbackend.service.OrderService;
import edu.lk.ijse.posbackend.util.APIResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@CrossOrigin("*")
@RestController
@RequestMapping("api/v1/order")
public class OrderController {
    @Autowired
    private OrderService orderService;

    @PostMapping
    public ResponseEntity<APIResponse<String>> placeOrder(@RequestBody @Valid OrderDTO orderDTO) {
        orderService.placeOrder(orderDTO);
        return new ResponseEntity<>(new APIResponse<>(
                201,"Place order succesfully",null
        ),
                HttpStatus.OK);
    }
}