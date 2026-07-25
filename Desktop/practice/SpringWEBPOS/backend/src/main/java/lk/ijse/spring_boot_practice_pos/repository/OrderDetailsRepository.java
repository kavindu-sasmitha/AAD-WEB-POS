package lk.ijse.spring_boot_practice_pos.repository;

import lk.ijse.spring_boot_practice_pos.entity.OrderDetailsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderDetailsRepository extends JpaRepository<OrderDetailsEntity,String> {
}
