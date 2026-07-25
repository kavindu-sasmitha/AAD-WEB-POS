package lk.ijse.spring_boot_practice_pos.service;

import lk.ijse.spring_boot_practice_pos.Dto.OrderDto;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    void placeOrder(OrderDto orderDto);
}
