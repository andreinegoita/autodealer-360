package ro.autodealer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.autodealer.dto.request.CompleteTestDriveRequest;
import ro.autodealer.dto.request.TestDriveRequest;
import ro.autodealer.dto.response.TestDriveResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.mapper.DtoMapper;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.Customer;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.TestDrive;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.TestDriveStatus;
import ro.autodealer.repository.CarListingRepository;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SalesAdvisorRepository;
import ro.autodealer.repository.TestDriveRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TestDriveService {

    private static final int MAX_TEST_DRIVE_DURATION_MINUTES = 120;

    private final TestDriveRepository testDriveRepository;
    private final CustomerRepository customerRepository;
    private final CarListingRepository carListingRepository;
    private final SalesAdvisorRepository salesAdvisorRepository;

    public TestDriveService(TestDriveRepository testDriveRepository,
                            CustomerRepository customerRepository,
                            CarListingRepository carListingRepository,
                            SalesAdvisorRepository salesAdvisorRepository) {
        this.testDriveRepository = testDriveRepository;
        this.customerRepository = customerRepository;
        this.carListingRepository = carListingRepository;
        this.salesAdvisorRepository = salesAdvisorRepository;
    }

    @Transactional
    public TestDriveResponse scheduleTestDrive(TestDriveRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));

        CarListing car = carListingRepository.findById(request.carListingId())
                .orElseThrow(() -> new ResourceNotFoundException("CarListing", request.carListingId()));

        SalesAdvisor advisor = salesAdvisorRepository.findById(request.salesAdvisorId())
                .orElseThrow(() -> new ResourceNotFoundException("SalesAdvisor", request.salesAdvisorId()));

        if (car.getStatus() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException("Vehicle is not available for test drive (current status: " + car.getStatus() + ")");
        }
        if (!advisor.isActive()) {
            throw new BusinessRuleException("Sales advisor '" + advisor.getFullName() + "' is currently inactive");
        }

        LocalDateTime start = request.scheduledAt();
        LocalDateTime end = start.plusMinutes(request.durationMinutes());
        LocalDateTime searchStart = start.minusMinutes(MAX_TEST_DRIVE_DURATION_MINUTES);

        boolean carHasConflict = testDriveRepository
                .findCarConflictsInWindow(car.getId(), searchStart, end)
                .stream()
                .anyMatch(existing -> intervalsOverlap(existing, start, end));
        if (carHasConflict) {
            throw new BusinessRuleException("The selected vehicle already has a conflicting test drive in this time slot");
        }

        boolean advisorHasConflict = testDriveRepository
                .findAdvisorConflictsInWindow(advisor.getId(), searchStart, end)
                .stream()
                .anyMatch(existing -> intervalsOverlap(existing, start, end));
        if (advisorHasConflict) {
            throw new BusinessRuleException("The selected sales advisor already has a conflicting test drive in this time slot");
        }

        TestDrive testDrive = new TestDrive(start, request.durationMinutes(), customer, car, advisor);
        return DtoMapper.toTestDriveResponse(testDriveRepository.save(testDrive));
    }

    @Transactional(readOnly = true)
    public List<TestDriveResponse> getTestDrives(TestDriveStatus status, Long customerId, Long carId) {
        List<TestDrive> results;
        if (status != null) {
            results = testDriveRepository.findByStatus(status);
        } else if (customerId != null) {
            results = testDriveRepository.findByCustomerId(customerId);
        } else if (carId != null) {
            results = testDriveRepository.findByCarListingId(carId);
        } else {
            results = testDriveRepository.findAll();
        }
        return results.stream()
                .map(DtoMapper::toTestDriveResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public TestDriveResponse getTestDriveById(Long id) {
        return DtoMapper.toTestDriveResponse(findTestDriveOrThrow(id));
    }

    @Transactional
    public TestDriveResponse completeTestDrive(Long id, CompleteTestDriveRequest request) {
        TestDrive testDrive = findTestDriveOrThrow(id);
        if (testDrive.getStatus() != TestDriveStatus.SCHEDULED) {
            throw new BusinessRuleException("Only SCHEDULED test drives can be completed (current status: "
                    + testDrive.getStatus() + ")");
        }
        testDrive.setStatus(TestDriveStatus.COMPLETED);
        testDrive.setFeedbackNotes(request.feedbackNotes().trim());
        return DtoMapper.toTestDriveResponse(testDriveRepository.save(testDrive));
    }

    @Transactional
    public TestDriveResponse cancelTestDrive(Long id) {
        TestDrive existing = findTestDriveOrThrow(id);
        if (existing.getStatus() != TestDriveStatus.SCHEDULED) {
            throw new BusinessRuleException("Only SCHEDULED test drives can be cancelled (current status: "
                    + existing.getStatus() + ")");
        }
        testDriveRepository.cancelScheduledTestDrive(id);
        return DtoMapper.toTestDriveResponse(findTestDriveOrThrow(id));
    }

    private boolean intervalsOverlap(TestDrive existing, LocalDateTime newStart, LocalDateTime newEnd) {
        LocalDateTime existingStart = existing.getScheduledAt();
        LocalDateTime existingEnd = existingStart.plusMinutes(existing.getDurationMinutes());
        return existingStart.isBefore(newEnd) && newStart.isBefore(existingEnd);
    }

    private TestDrive findTestDriveOrThrow(Long id) {
        return testDriveRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("TestDrive", id));
    }
}
