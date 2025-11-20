package com.example.customer.service.business;

import com.example.common.dto.CustomerRequest;
import com.example.customer.service.exception.CustomerAlreadyExistsException;
import com.example.customer.service.exception.CustomerNameInUseException;
import com.example.customer.service.exception.CustomerValidationException;
import com.example.customer.service.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Objects;

@Slf4j
@Component
@RequiredArgsConstructor
public class CustomerValidator {

    private final CustomerRepository customerRepository;

    public void validateForCreate(CustomerRequest req) {
        validateFields(req);
        assertEmailUnique(req.getEmail());
        log.debug("Create validation OK for email={}", req.getEmail());
    }

    public void validateForUpdate(CustomerRequest req, String currentEmail) {
        validateFields(req);
        assertEmailAvailableOnUpdate(currentEmail, req.getEmail());
        log.debug("Update validation OK for email={}", req.getEmail());
    }

    private void validateFields(CustomerRequest req) {
        if (req == null) {
            throw new CustomerValidationException("CUS-1001");
        }

        if (req.getFirstName() == null || req.getFirstName().isBlank()) {
            throw new CustomerValidationException("CUS-1002");
        }

        if (req.getLastName() == null || req.getLastName().isBlank()) {
            throw new CustomerValidationException("CUS-1003");
        }

        if (req.getEmail() == null || req.getEmail().isBlank()) {
            throw new CustomerValidationException("CUS-1004");
        }
    }

    private void assertEmailUnique(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new CustomerAlreadyExistsException(email);
        }
    }

    private void assertEmailAvailableOnUpdate(String currentEmail, String newEmail) {
        if (!Objects.equals(currentEmail, newEmail) && customerRepository.existsByEmail(newEmail)) {
            throw new CustomerNameInUseException(newEmail);
        }
    }
}