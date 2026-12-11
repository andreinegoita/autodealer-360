package ro.autodealer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.autodealer.dto.request.SalesAdvisorRequest;
import ro.autodealer.dto.response.SalesAdvisorResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.repository.SalesAdvisorRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SalesAdvisorServiceTest {

    @Mock
    private SalesAdvisorRepository salesAdvisorRepository;

    @InjectMocks
    private SalesAdvisorService salesAdvisorService;

    @Test
    void createAdvisor_shouldSaveActiveAdvisor() {
        SalesAdvisorRequest request = new SalesAdvisorRequest("Mihai Ionescu", "adv-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        when(salesAdvisorRepository.existsByEmployeeCodeIgnoreCase("ADV-001")).thenReturn(false);
        when(salesAdvisorRepository.existsByEmailIgnoreCase("mihai@autodealer360.ro")).thenReturn(false);
        when(salesAdvisorRepository.save(any(SalesAdvisor.class))).thenAnswer(inv -> {
            SalesAdvisor a = inv.getArgument(0);
            a.setId(1L);
            return a;
        });

        SalesAdvisorResponse response = salesAdvisorService.createAdvisor(request);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.employeeCode()).isEqualTo("ADV-001");
        assertThat(response.active()).isTrue();
    }

    @Test
    void createAdvisor_shouldRejectDuplicateEmployeeCode() {
        SalesAdvisorRequest request = new SalesAdvisorRequest("Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        when(salesAdvisorRepository.existsByEmployeeCodeIgnoreCase("ADV-001")).thenReturn(true);

        assertThatThrownBy(() -> salesAdvisorService.createAdvisor(request))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Employee code");
    }

    @Test
    void getAdvisors_shouldFilterByDepartmentAndActive() {
        SalesAdvisor advisor = new SalesAdvisor("Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.ELECTRIC, new BigDecimal("4.00"));
        advisor.setId(1L);
        when(salesAdvisorRepository.findByDepartmentAndActive(AdvisorDepartment.ELECTRIC, true))
                .thenReturn(List.of(advisor));

        List<SalesAdvisorResponse> results = salesAdvisorService.getAdvisors(AdvisorDepartment.ELECTRIC, true);

        assertThat(results).hasSize(1);
        assertThat(results.get(0).department()).isEqualTo(AdvisorDepartment.ELECTRIC);
    }

    @Test
    void deactivateAdvisor_shouldCallModifyingQuery() {
        SalesAdvisor activeAdvisor = new SalesAdvisor("Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        activeAdvisor.setId(1L);

        SalesAdvisor deactivatedAdvisor = new SalesAdvisor("Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        deactivatedAdvisor.setId(1L);
        deactivatedAdvisor.setActive(false);

        when(salesAdvisorRepository.findById(1L))
                .thenReturn(Optional.of(activeAdvisor))
                .thenReturn(Optional.of(deactivatedAdvisor));
        when(salesAdvisorRepository.deactivateAdvisor(1L)).thenReturn(1);

        SalesAdvisorResponse response = salesAdvisorService.deactivateAdvisor(1L);

        verify(salesAdvisorRepository).deactivateAdvisor(1L);
        assertThat(response.active()).isFalse();
    }

    @Test
    void deactivateAdvisor_shouldThrowWhenAlreadyInactive() {
        SalesAdvisor inactive = new SalesAdvisor("Mihai Ionescu", "ADV-001",
                "mihai@autodealer360.ro", AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        inactive.setId(1L);
        inactive.setActive(false);
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> salesAdvisorService.deactivateAdvisor(1L))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already inactive");
    }

    @Test
    void getAdvisorById_shouldThrowNotFoundWhenMissing() {
        when(salesAdvisorRepository.findById(77L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> salesAdvisorService.getAdvisorById(77L))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
