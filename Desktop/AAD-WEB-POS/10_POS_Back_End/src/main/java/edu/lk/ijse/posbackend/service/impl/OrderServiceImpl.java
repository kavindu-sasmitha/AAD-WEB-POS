package edu.lk.ijse.posbackend.service.impl;

import edu.lk.ijse.posbackend.Dto.OrderDTO;
import edu.lk.ijse.posbackend.Dto.OrderDetailDTO;
import edu.lk.ijse.posbackend.entity.ItemEntity;
import edu.lk.ijse.posbackend.entity.OrderDetail;
import edu.lk.ijse.posbackend.entity.Orders;
import edu.lk.ijse.posbackend.repository.ItemRepository;
import edu.lk.ijse.posbackend.repository.OrderDetailRepository;
import edu.lk.ijse.posbackend.repository.OrderRepository;
import edu.lk.ijse.posbackend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderDetailRepository orderDetailRepository;

    @Autowired
    private ItemRepository itemRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public void placeOrder(OrderDTO orderDTO) {
        if(orderDTO==null){
            throw new NullPointerException("orderDTO is null");
        }

        Orders order = new Orders(
                orderDTO.getOrderID(),
                orderDTO.getDate(),
                orderDTO.getCustomerID()
        );
        orderRepository.save(order);


        for (OrderDetailDTO detail : orderDTO.getOrderDetailDTOList()) {
            OrderDetail orderDetail = new OrderDetail(
                    orderDTO.getOrderID(),
                    detail.getItemId(),
                    detail.getItemQty(),
                    detail.getUnitPrice()
            );
            orderDetailRepository.save(orderDetail);


            ItemEntity item = itemRepository.findById(detail.getItemId())
                    .orElseThrow(() -> new RuntimeException("Item not found: " + detail.getItemId()));

            int currentQty = Integer.parseInt(item.getQty());
            int newQty = currentQty - detail.getItemQty();

            if (newQty < 0) throw new RuntimeException("Insufficient stock for item: " + detail.getItemId());

            item.setQty(String.valueOf(newQty));
            itemRepository.save(item);
        }
    }
}