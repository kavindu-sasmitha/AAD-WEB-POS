package edu.lk.ijse.posbackend.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Setter
@Getter
public class ItemDto {
    @NotNull
    private String item_code;
    @NotBlank()
    @Pattern(regexp = "^[A-Za-z\\s\\-']+$",message = "Incorrect customer name ")
    private String item_name;
    @NotBlank()
    @Pattern(regexp = "^\\d+(\\.\\d{1,2})?$",message = "invalid price")
    private String item_price;
    @Pattern(regexp = "^[1-9]\\d*$",message = "invalid qty")
    private String qty;
}

