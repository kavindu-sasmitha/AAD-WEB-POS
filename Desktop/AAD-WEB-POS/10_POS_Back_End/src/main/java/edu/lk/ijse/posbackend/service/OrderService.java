package edu.lk.ijse.posbackend.service;

import edu.lk.ijse.posbackend.Dto.OrderDTO;
import org.springframework.stereotype.Service;

@Service
public interface OrderService {
    void placeOrder(OrderDTO orderDTO);
}