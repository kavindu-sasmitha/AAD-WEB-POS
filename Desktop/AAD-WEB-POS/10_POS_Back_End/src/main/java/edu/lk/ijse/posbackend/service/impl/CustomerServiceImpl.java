package edu.lk.ijse.posbackend.service.impl;

import edu.lk.ijse.posbackend.Dto.CustomerDto;
import edu.lk.ijse.posbackend.entity.CustomerEntity;
import edu.lk.ijse.posbackend.exception.CustomException;
import edu.lk.ijse.posbackend.repository.CustomerRepository;
import edu.lk.ijse.posbackend.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


@Service
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    CustomerRepository customerRepository;
    @Autowired
    private ModelMapper modelMapper;

    public void saveCustomer(CustomerDto customerDto) {
        if(customerDto==null){
            throw new NullPointerException("customer is null");
        }
        customerRepository.save(modelMapper.map(customerDto, CustomerEntity.class));


    }

    @Override
    public void updateCustomer(CustomerDto customerDto) {
        if(customerDto==null){
            throw new NullPointerException("customer is null");
        }
        customerRepository.save(modelMapper.map(customerDto, CustomerEntity.class));
    }

    @Override
    public void deleteCustomer(String customerId) {
        customerRepository.deleteById(customerId);
    }

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream().map(customer -> modelMapper.map(customer, CustomerDto.class)).collect(Collectors.toList());
    }

}
