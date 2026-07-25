package lk.ijse.spring_boot_practice_pos.repository;

import lk.ijse.spring_boot_practice_pos.entity.ItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<ItemEntity,String> {
}
