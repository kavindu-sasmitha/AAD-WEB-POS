package lk.ijse.spring_boot_practice_pos.service.impl;

import jakarta.transaction.Transactional;
import lk.ijse.spring_boot_practice_pos.Dto.OrderDetailsDTO;
import lk.ijse.spring_boot_practice_pos.Dto.OrderDto;
import lk.ijse.spring_boot_practice_pos.entity.ItemEntity;
import lk.ijse.spring_boot_practice_pos.entity.OrderDetailsEntity;
import lk.ijse.spring_boot_practice_pos.entity.OrderEntity;
import lk.ijse.spring_boot_practice_pos.repository.ItemRepository;
import lk.ijse.spring_boot_practice_pos.repository.OrderDetailsRepository;
import lk.ijse.spring_boot_practice_pos.repository.OrderRepository;
import lk.ijse.spring_boot_practice_pos.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderDetailsRepository orderDetailsRepository;
    @Autowired
    private ItemRepository itemRepository;
    @Autowired
    private OrderRepository orderRepository;

    @Override
    public void placeOrder(OrderDto orderDto) {
        if (orderDto == null) {
            throw new NullPointerException("Order is null");
        }

        OrderEntity order = new OrderEntity(
                orderDto.getOrderId(),
                orderDto.getDate(),
                orderDto.getCustomerId()
        );
        orderRepository.save(order);

        for (OrderDetailsDTO details : orderDto.getOrderDetailsDTOOList()) {

            OrderDetailsEntity orderDetailsEntity = new OrderDetailsEntity(
                    orderDto.getOrderId(),
                    details.getItemId(),
                    details.getItemQty(),
                    details.getUnitePrice()
            );
            orderDetailsRepository.save(orderDetailsEntity);

            ItemEntity item = itemRepository.findById(details.getItemId())
                    .orElseThrow(() -> new RuntimeException("Item is not found: " + details.getItemId()));

            int currentQty = Integer.parseInt(item.getItemQty());
            int orderedQty = Integer.parseInt(details.getItemQty());
            int newQty = currentQty - orderedQty;

            if (newQty < 0) {
                throw new RuntimeException("Insufficient quantity for item: " + details.getItemId());
            }

            item.setItemQty(String.valueOf(newQty));
            itemRepository.save(item);
        }
    }
}