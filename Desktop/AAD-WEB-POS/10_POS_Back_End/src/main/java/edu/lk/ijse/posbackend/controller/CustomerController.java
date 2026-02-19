package edu.lk.ijse.posbackend.controller;

import edu.lk.ijse.posbackend.Dto.CustomerDto;
import edu.lk.ijse.posbackend.service.CustomerService;
import edu.lk.ijse.posbackend.util.APIResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin
@RestController
@RequestMapping("api/v1/customer")
public class CustomerController  {
    @Autowired
    private CustomerService customerService;
    @GetMapping
    public String index() {
        return "Hello World";
    }
    @PostMapping
    public ResponseEntity<APIResponse<String>> saveCustomer(@RequestBody @Valid CustomerDto customerDto) {

            customerService.saveCustomer(customerDto);
            return new ResponseEntity<>(new APIResponse<>(
                    201,"customer saved",null
            ),
                    HttpStatus.CREATED);




    }
    @PutMapping
    public ResponseEntity<APIResponse<String>> updateCustomer(@RequestBody @Valid CustomerDto customerDto) {
        customerService.updateCustomer(customerDto);
        return new ResponseEntity<>(new APIResponse<>(
                200,"Update customer",null
        ),
                HttpStatus.OK);
    }
    @CrossOrigin(origins = "*")
    @DeleteMapping("/{id}")
    public ResponseEntity<APIResponse<String>> deleteCustomer(@PathVariable String id) {
        customerService.deleteCustomer(id);
        return new ResponseEntity<>(new APIResponse<>(
           200,"Delete customer",null
        ),
            HttpStatus.OK );

    }
    @GetMapping("/all")
    public List<CustomerDto> getAllCustomers() {
        return customerService.getAllCustomers();
    }

}
