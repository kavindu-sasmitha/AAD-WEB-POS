package lk.ijse.spring_boot_practice_pos.repository;

import lk.ijse.spring_boot_practice_pos.entity.OrderEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<OrderEntity,String> {
}
