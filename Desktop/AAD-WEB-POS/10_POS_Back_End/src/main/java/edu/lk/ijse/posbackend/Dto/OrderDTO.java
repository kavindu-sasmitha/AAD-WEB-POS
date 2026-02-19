package edu.lk.ijse.posbackend.Dto;


import jakarta.persistence.Id;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@AllArgsConstructor
@NoArgsConstructor
@Data

public class OrderDTO {
    @NotNull
    private String orderID;
    @NotBlank
    private String date;
    @NotNull
    private String customerID;
    private List<OrderDetailDTO> orderDetailDTOList;

}