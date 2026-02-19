package edu.lk.ijse.posbackend.repository;


import edu.lk.ijse.posbackend.entity.OrderDetail;
import edu.lk.ijse.posbackend.entity.OrderDetailPK;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderDetailRepository extends JpaRepository<OrderDetail, OrderDetailPK> {
}