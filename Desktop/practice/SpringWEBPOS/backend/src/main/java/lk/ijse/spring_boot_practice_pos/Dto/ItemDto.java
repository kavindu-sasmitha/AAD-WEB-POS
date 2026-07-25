package lk.ijse.spring_boot_practice_pos.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.antlr.v4.runtime.misc.NotNull;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ItemDto {
    @NotNull
    private String itemId;
    @NotNull
    private String itemName;
    @NotNull
    private String itemPrice;
    @NotNull
    private String itemQuantity;
}
