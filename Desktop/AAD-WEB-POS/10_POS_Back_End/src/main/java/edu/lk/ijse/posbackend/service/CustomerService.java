package edu.lk.ijse.posbackend.service;

import edu.lk.ijse.posbackend.Dto.CustomerDto;

import java.util.List;

public interface CustomerService {
    public void saveCustomer(CustomerDto customerDto) ;

    void updateCustomer(CustomerDto customerDto);

    void deleteCustomer(String customerId);
    List<CustomerDto> getAllCustomers();
}
