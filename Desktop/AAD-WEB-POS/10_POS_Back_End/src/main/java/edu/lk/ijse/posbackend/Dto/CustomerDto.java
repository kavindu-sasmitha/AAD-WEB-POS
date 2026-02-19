package edu.lk.ijse.posbackend.Dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto {
    @NotNull(message = "Customer Id is mandatory")
    private String id;
    @NotBlank

    private String name;

    private String address;

}