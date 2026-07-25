package lk.ijse.spring_boot_practice_pos.service.impl;

import lk.ijse.spring_boot_practice_pos.Dto.CustomerDto;
import lk.ijse.spring_boot_practice_pos.entity.CustomerEntity;
import lk.ijse.spring_boot_practice_pos.repository.CustomerRepository;
import lk.ijse.spring_boot_practice_pos.service.CustomerService;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomerServiceImpl implements CustomerService {
    @Autowired
    private CustomerRepository customerRepository;
    @Autowired
    private ModelMapper modelMapper;
    @Override
    public void saveCustomer(CustomerDto customerDto) {
        if (customerDto==null){
            throw new NullPointerException("Customer is null");
        }
        customerRepository.save(modelMapper.map(customerDto, CustomerEntity.class));


    }

    @Override
    public List<CustomerDto> getAllCustomers() {
        return customerRepository.findAll().stream().map(customer -> modelMapper.map(customer, CustomerDto.class)).collect(Collectors.toList());
    }

    @Override
    public void deleteCustomer(String CustomerId) {
        customerRepository.deleteById(CustomerId);

    }

    @Override
    public void updateCustomer(CustomerDto customerDto) {
        if(customerDto==null){
            throw new NullPointerException("Customer is null");
        }
        customerRepository.save(modelMapper.map(customerDto, CustomerEntity.class));

    }
}
