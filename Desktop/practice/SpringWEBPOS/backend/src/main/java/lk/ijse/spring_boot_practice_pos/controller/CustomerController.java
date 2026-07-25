package lk.ijse.spring_boot_practice_pos.controller;

import lk.ijse.spring_boot_practice_pos.Dto.CustomerDto;
import lk.ijse.spring_boot_practice_pos.service.CustomerService;
import lk.ijse.spring_boot_practice_pos.util.APIResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/customer")
public class CustomerController {
    @Autowired
    private CustomerService customerService;

    @PostMapping
    public ResponseEntity<APIResponse<String>> saveCustomer(@RequestBody CustomerDto customerDto){
        customerService.saveCustomer(customerDto);
        return  new ResponseEntity<>(new APIResponse<>(201,"Save customer",null), HttpStatus.OK);
    }
    @PutMapping
    public ResponseEntity<APIResponse<String>> updateCustomer(@RequestBody CustomerDto customerDto){
        customerService.updateCustomer(customerDto);
        return new ResponseEntity<>(new APIResponse<>(201,"Update customer",null), HttpStatus.OK);
    }
    @DeleteMapping("/id")
    public ResponseEntity<APIResponse<String>> deleteCustomer(@PathVariable String id){
        customerService.deleteCustomer((id));
        return new ResponseEntity<>(new APIResponse<>(201,"Delete customer",null), HttpStatus.OK);
    }
    @GetMapping
    public List<CustomerDto>getAllCustomer(){
        return customerService.getAllCustomers();
    }
}
