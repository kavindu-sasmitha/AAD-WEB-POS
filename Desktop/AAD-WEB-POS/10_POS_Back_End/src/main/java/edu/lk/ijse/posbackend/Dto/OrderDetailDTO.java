package edu.lk.ijse.posbackend.Dto;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data

public class OrderDetailDTO {
    @NotNull
    private String itemId;
    @NotNull
    private int  itemQty;
    @NotNull
    private double unitPrice;

}