package ro.autodealer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.autodealer.dto.request.SalesAdvisorRequest;
import ro.autodealer.dto.response.SalesAdvisorResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.mapper.DtoMapper;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.repository.SalesAdvisorRepository;

import java.util.List;

@Service
public class SalesAdvisorService {

    private final SalesAdvisorRepository salesAdvisorRepository;

    public SalesAdvisorService(SalesAdvisorRepository salesAdvisorRepository) {
        this.salesAdvisorRepository = salesAdvisorRepository;
    }

    @Transactional
    public SalesAdvisorResponse createAdvisor(SalesAdvisorRequest request) {
        String normalizedCode = request.employeeCode().trim().toUpperCase();
        String normalizedEmail = request.email().trim().toLowerCase();

        if (salesAdvisorRepository.existsByEmployeeCodeIgnoreCase(normalizedCode)) {
            throw new BusinessRuleException("Employee code '" + normalizedCode + "' is already assigned");
        }
        if (salesAdvisorRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("Sales advisor email '" + normalizedEmail + "' is already in use");
        }

        SalesAdvisor advisor = new SalesAdvisor(
                request.fullName().trim(),
                normalizedCode,
                normalizedEmail,
                request.department(),
                request.commissionRate()
        );
        return DtoMapper.toAdvisorResponse(salesAdvisorRepository.save(advisor));
    }

    @Transactional(readOnly = true)
    public List<SalesAdvisorResponse> getAdvisors(AdvisorDepartment department, Boolean active) {
        List<SalesAdvisor> advisors;
        if (department != null && active != null) {
            advisors = salesAdvisorRepository.findByDepartmentAndActive(department, active);
        } else if (department != null) {
            advisors = salesAdvisorRepository.findByDepartment(department);
        } else if (active != null) {
            advisors = salesAdvisorRepository.findByActive(active);
        } else {
            advisors = salesAdvisorRepository.findAll();
        }
        return advisors.stream()
                .map(DtoMapper::toAdvisorResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SalesAdvisorResponse getAdvisorById(Long id) {
        return DtoMapper.toAdvisorResponse(findAdvisorOrThrow(id));
    }

    @Transactional
    public SalesAdvisorResponse updateAdvisor(Long id, SalesAdvisorRequest request) {
        SalesAdvisor advisor = findAdvisorOrThrow(id);
        String normalizedCode = request.employeeCode().trim().toUpperCase();
        String normalizedEmail = request.email().trim().toLowerCase();

        if (!advisor.getEmployeeCode().equalsIgnoreCase(normalizedCode)
                && salesAdvisorRepository.existsByEmployeeCodeIgnoreCase(normalizedCode)) {
            throw new BusinessRuleException("Employee code '" + normalizedCode + "' is already assigned");
        }
        if (!advisor.getEmail().equalsIgnoreCase(normalizedEmail)
                && salesAdvisorRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new BusinessRuleException("Sales advisor email '" + normalizedEmail + "' is already in use");
        }

        advisor.setFullName(request.fullName().trim());
        advisor.setEmployeeCode(normalizedCode);
        advisor.setEmail(normalizedEmail);
        advisor.setDepartment(request.department());
        advisor.setCommissionRate(request.commissionRate());

        return DtoMapper.toAdvisorResponse(salesAdvisorRepository.save(advisor));
    }

    @Transactional
    public SalesAdvisorResponse deactivateAdvisor(Long id) {
        SalesAdvisor advisor = findAdvisorOrThrow(id);
        if (!advisor.isActive()) {
            throw new BusinessRuleException("Sales advisor with id " + id + " is already inactive");
        }
        salesAdvisorRepository.deactivateAdvisor(id);
        SalesAdvisor updated = findAdvisorOrThrow(id);
        return DtoMapper.toAdvisorResponse(updated);
    }

    private SalesAdvisor findAdvisorOrThrow(Long id) {
        return salesAdvisorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SalesAdvisor", id));
    }
}
