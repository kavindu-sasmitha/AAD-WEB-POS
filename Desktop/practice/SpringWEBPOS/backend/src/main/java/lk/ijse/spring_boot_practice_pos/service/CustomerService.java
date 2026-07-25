package lk.ijse.spring_boot_practice_pos.service;

import lk.ijse.spring_boot_practice_pos.Dto.CustomerDto;

import java.util.List;

public interface CustomerService {
    void saveCustomer(CustomerDto customerDto);
    List<CustomerDto>getAllCustomers();
    void deleteCustomer(String CustomerId);
    void updateCustomer(CustomerDto customerDto);

}
