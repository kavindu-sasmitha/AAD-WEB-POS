package lk.ijse.spring_boot_practice_pos.repository;

import lk.ijse.spring_boot_practice_pos.entity.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<CustomerEntity,String> {
}
