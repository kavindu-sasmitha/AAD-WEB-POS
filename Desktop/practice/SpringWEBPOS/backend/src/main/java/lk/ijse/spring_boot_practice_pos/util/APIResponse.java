package lk.ijse.spring_boot_practice_pos.util;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class APIResponse <T>{
    private int status;
    private String message;
    private T data;
}
