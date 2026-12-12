package ro.autodealer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.autodealer.dto.request.CustomerRequest;
import ro.autodealer.dto.response.CustomerResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.mapper.DtoMapper;
import ro.autodealer.model.Customer;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SaleContractRepository;
import ro.autodealer.repository.TestDriveRepository;

import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final SaleContractRepository saleContractRepository;
    private final TestDriveRepository testDriveRepository;

    public CustomerService(CustomerRepository customerRepository,
                           SaleContractRepository saleContractRepository,
                           TestDriveRepository testDriveRepository) {
        this.customerRepository = customerRepository;
        this.saleContractRepository = saleContractRepository;
        this.testDriveRepository = testDriveRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedLicense = request.driverLicenseNumber().trim().toUpperCase();

        if (customerRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("A customer with email '" + normalizedEmail + "' already exists");
        }
        if (customerRepository.existsByDriverLicenseNumberIgnoreCase(normalizedLicense)) {
            throw new BusinessRuleException("A customer with driver license '" + normalizedLicense + "' already exists");
        }

        Customer customer = new Customer(
                request.firstName().trim(),
                request.lastName().trim(),
                normalizedEmail,
                request.phone().trim(),
                normalizedLicense
        );
        return DtoMapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional(readOnly = true)
    public List<CustomerResponse> getCustomers(String keyword) {
        List<Customer> customers = (keyword == null || keyword.isBlank())
                ? customerRepository.findAll()
                : customerRepository.searchByKeyword("%" + keyword.trim().toLowerCase() + "%");

        return customers.stream()
                .map(DtoMapper::toCustomerResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CustomerResponse getCustomerById(Long id) {
        Customer customer = findCustomerOrThrow(id);
        return DtoMapper.toCustomerResponse(customer);
    }

    @Transactional
    public CustomerResponse updateCustomer(Long id, CustomerRequest request) {
        Customer customer = findCustomerOrThrow(id);

        String normalizedEmail = request.email().trim().toLowerCase();
        String normalizedLicense = request.driverLicenseNumber().trim().toUpperCase();

        if (!customer.getEmail().equalsIgnoreCase(normalizedEmail)
                && customerRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("Another customer already uses email '" + normalizedEmail + "'");
        }
        if (!customer.getDriverLicenseNumber().equalsIgnoreCase(normalizedLicense)
                && customerRepository.existsByDriverLicenseNumberIgnoreCase(normalizedLicense)) {
            throw new BusinessRuleException("Another customer already uses driver license '" + normalizedLicense + "'");
        }

        customer.setFirstName(request.firstName().trim());
        customer.setLastName(request.lastName().trim());
        customer.setEmail(normalizedEmail);
        customer.setPhone(request.phone().trim());
        customer.setDriverLicenseNumber(normalizedLicense);

        return DtoMapper.toCustomerResponse(customerRepository.save(customer));
    }

    @Transactional
    public void deleteCustomer(Long id) {
        Customer customer = findCustomerOrThrow(id);
        if (saleContractRepository.existsByCustomerId(id)) {
            throw new BusinessRuleException("Cannot delete customer because they have existing sale contracts");
        }
        if (testDriveRepository.existsByCustomerId(id)) {
            throw new BusinessRuleException("Cannot delete customer because they have existing test drive records");
        }
        customerRepository.delete(customer);
    }

    private Customer findCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }
}
