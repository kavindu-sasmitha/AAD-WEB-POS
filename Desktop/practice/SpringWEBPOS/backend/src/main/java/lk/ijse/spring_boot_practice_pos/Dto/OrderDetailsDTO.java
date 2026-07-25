package lk.ijse.spring_boot_practice_pos.Dto;
import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class OrderDetailsDTO {
    private String itemId;
    private String itemQty;
    private String unitePrice;
}
