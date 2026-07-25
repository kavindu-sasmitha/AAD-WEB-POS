package lk.ijse.spring_boot_practice_pos.entity;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@IdClass(OrderDetailsPK.class)
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderDetailsEntity {
    @Id
    private String orderId;
    @Id
    private String itemId;
    private String itemQty;
    private String unitPrice;
}
