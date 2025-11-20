package com.example.customer.service.service;

import com.example.common.dto.CustomerRequest;
import com.example.common.dto.CustomerResponse;
import com.example.common.logging.dto.LogMessage;
import com.example.common.logging.publisher.LogPublisher;
import com.example.customer.service.business.CustomerValidator;
import com.example.customer.service.entity.Customer;
import com.example.customer.service.exception.CustomerNotFoundException;
import com.example.customer.service.repository.CustomerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
@Slf4j
@Service
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerValidator customerValidator;
    private final LogPublisher logPublisher;
    private final String serviceName;

    @Autowired
    public CustomerServiceImpl(CustomerRepository customerRepository,
                               CustomerValidator customerValidator,
                               LogPublisher logPublisher,
                               @Value("${spring.application.name}") String serviceName) {
        this.customerRepository = customerRepository;
        this.customerValidator = customerValidator;
        this.logPublisher = logPublisher;
        this.serviceName = serviceName;
    }


    @Override
    public List<CustomerResponse> getAllCustomers() {
        return customerRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();

    }


    @Override
    public CustomerResponse findCustomerById(Long id) {
        Customer customer = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
        return mapToResponse(customer);
    }

    @Override
    public CustomerResponse createCustomer(CustomerRequest req) {
        customerValidator.validateForCreate(req);

        Customer customer = mapToEntity(new Customer(), req);
        Customer savedCustomer = customerRepository.save(customer);

        String logText = "Customer created successfully. ID: " + savedCustomer.getId() + ", Email: " + savedCustomer.getEmail();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));

        return mapToResponse(savedCustomer);
    }

    @Override
    public CustomerResponse updateCustomer(Long id, CustomerRequest req) {
        Customer existing = customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));

        customerValidator.validateForUpdate(req, existing.getEmail());

        Customer updatedCustomer = mapToEntity(existing, req);
        Customer saved = customerRepository.save(updatedCustomer);

        String logText = "Customer updated successfully. ID: " + saved.getId();
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));

        return mapToResponse(saved);
    }

    @Override
    public void deleteCustomer(Long id) {
        if (!customerRepository.existsById(id)) {
            throw new CustomerNotFoundException(id);
        }
        customerRepository.deleteById(id);

        String logText = "Customer deleted successfully. ID: " + id;
        logPublisher.publishLog(LogMessage.create(serviceName, "INFO", log.getName(), logText, null));
    }

    private Customer mapToEntity(Customer customer, CustomerRequest req) {
        customer.setFirstName(req.getFirstName());
        customer.setLastName(req.getLastName());
        customer.setEmail(req.getEmail());
        customer.setPhone(req.getPhone());
        customer.setStreet(req.getStreet());
        customer.setCity(req.getCity());
        customer.setState(req.getState());
        customer.setPostalCode(req.getPostalCode());
        customer.setCountry(req.getCountry());
        return customer;
    }

    private CustomerResponse mapToResponse(Customer c) {
        return new CustomerResponse(
                c.getId(),
                c.getFirstName(),
                c.getLastName(),
                c.getEmail(),
                c.getPhone(),
                c.getStreet(),
                c.getCity(),
                c.getState(),
                c.getPostalCode(),
                c.getCountry()
        );
    }

}