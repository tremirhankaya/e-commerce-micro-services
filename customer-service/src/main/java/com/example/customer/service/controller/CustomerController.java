package com.example.customer.service.controller;

import com.example.common.dto.CustomerRequest;
import com.example.common.dto.CustomerResponse;
import com.example.customer.service.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/list")
    public List<CustomerResponse> getAllCustomers() {
        return customerService.getAllCustomers();
    }


    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    @GetMapping("/list/{id}")
    public CustomerResponse getCustomer(@PathVariable Long id) {
        return customerService.findCustomerById(id);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/create")
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerResponse create(@RequestBody @Valid CustomerRequest req) {
        return customerService.createCustomer(req);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/update/{id}")
    @ResponseStatus(HttpStatus.OK)
    public CustomerResponse update(@PathVariable Long id,
                                   @RequestBody @Valid CustomerRequest req) {
        return customerService.updateCustomer(id, req);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/delete/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteCustomer(@PathVariable Long id) {
        customerService.deleteCustomer(id);
    }
}
