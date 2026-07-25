package lk.ijse.spring_boot_practice_pos.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class OrderDetailsPK implements Serializable {
    private String orderId;
    private String itemId;
}
