package ro.autodealer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.autodealer.dto.request.CustomerRequest;
import ro.autodealer.dto.response.CustomerResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.model.Customer;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SaleContractRepository;
import ro.autodealer.repository.TestDriveRepository;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SaleContractRepository saleContractRepository;

    @Mock
    private TestDriveRepository testDriveRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void createCustomer_shouldNormalizeAndSave() {
        CustomerRequest request = new CustomerRequest("Andrei", "Popescu",
                "ANDREI@EXAMPLE.RO", "+40722111222", "ro-1234567");
        when(customerRepository.existsByEmailIgnoreCase("andrei@example.ro")).thenReturn(false);
        when(customerRepository.existsByDriverLicenseNumberIgnoreCase("RO-1234567")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(inv -> {
            Customer c = inv.getArgument(0);
            c.setId(1L);
            return c;
        });

        CustomerResponse response = customerService.createCustomer(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.email()).isEqualTo("andrei@example.ro");
        assertThat(response.driverLicenseNumber()).isEqualTo("RO-1234567");
    }

    @Test
    void createCustomer_shouldRejectDuplicateEmail() {
        CustomerRequest request = new CustomerRequest("Andrei", "Popescu",
                "andrei@example.ro", "+40722111222", "RO-1234567");
        when(customerRepository.existsByEmailIgnoreCase("andrei@example.ro")).thenReturn(true);

        assertThatThrownBy(() -> customerService.createCustomer(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("email");
    }

    @Test
    void getCustomers_shouldSearchWhenKeywordProvided() {
        Customer customer = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        customer.setId(1L);
        when(customerRepository.searchByKeyword("%andrei%")).thenReturn(List.of(customer));

        List<CustomerResponse> results = customerService.getCustomers("Andrei");

        assertThat(results).hasSize(1);
        assertThat(results.get(0).firstName()).isEqualTo("Andrei");
    }

    @Test
    void getCustomerById_shouldThrowWhenNotFound() {
        when(customerRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.getCustomerById(42L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateCustomer_shouldUpdateFields() {
        Customer existing = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        existing.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(customerRepository.save(existing)).thenReturn(existing);

        CustomerRequest updateReq = new CustomerRequest("Andrei", "Ionescu",
                "andrei@example.ro", "+40799888777", "RO-1234567");

        CustomerResponse updated = customerService.updateCustomer(1L, updateReq);

        assertThat(updated.lastName()).isEqualTo("Ionescu");
        assertThat(updated.phone()).isEqualTo("+40799888777");
    }

    @Test
    void deleteCustomer_shouldRejectWhenCustomerHasSaleContracts() {
        Customer existing = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        existing.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(saleContractRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.deleteCustomer(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("sale contracts");
    }

    @Test
    void deleteCustomer_shouldRejectWhenCustomerHasTestDrives() {
        Customer existing = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        existing.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(saleContractRepository.existsByCustomerId(1L)).thenReturn(false);
        when(testDriveRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.deleteCustomer(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("test drive");
    }

    @Test
    void deleteCustomer_shouldDeleteWhenNoContractsOrTestDrives() {
        Customer existing = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        existing.setId(1L);
        when(customerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(saleContractRepository.existsByCustomerId(1L)).thenReturn(false);
        when(testDriveRepository.existsByCustomerId(1L)).thenReturn(false);

        customerService.deleteCustomer(1L);

        verify(customerRepository).delete(existing);
    }
}
