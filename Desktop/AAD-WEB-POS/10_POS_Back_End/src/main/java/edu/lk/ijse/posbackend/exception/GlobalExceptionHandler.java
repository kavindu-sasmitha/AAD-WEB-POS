package edu.lk.ijse.posbackend.exception;

import edu.lk.ijse.posbackend.util.APIResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(Exception.class)
    public ResponseEntity<APIResponse<String>> handleGenericException(Exception e) {
        return new ResponseEntity<>(new APIResponse<>(HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "internal server error",e.getMessage()),
                HttpStatus.INTERNAL_SERVER_ERROR);

    }
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<APIResponse<String>> handleNullPointException(NullPointerException e) {
//        return new ResponseEntity<>(new APIResponse<>(
//                HttpStatus.INTERNAL_SERVER_ERROR.value(),
//                "null Values",e.getMessage()
//        ),HttpStatus.INTERNAL_SERVER_ERROR);
//    }
@ExceptionHandler(MethodArgumentNotValidException.class)
public ResponseEntity<APIResponse<Map<String, String>>> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException e) {

    Map<String, String> errors = new HashMap<>();


    e.getBindingResult().getFieldErrors().forEach(error -> {
        errors.put(error.getField(), error.getDefaultMessage());
    });

    APIResponse<Map<String, String>> response = new APIResponse<>(
            HttpStatus.BAD_REQUEST.value(),
            "Validation Failed",
            errors
    );

    return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
}

}


