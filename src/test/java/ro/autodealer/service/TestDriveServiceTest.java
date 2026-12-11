package ro.autodealer.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.autodealer.dto.request.CompleteTestDriveRequest;
import ro.autodealer.dto.request.TestDriveRequest;
import ro.autodealer.dto.response.TestDriveResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.Customer;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.TestDrive;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.TestDriveStatus;
import ro.autodealer.model.enums.TransmissionType;
import ro.autodealer.repository.CarListingRepository;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SalesAdvisorRepository;
import ro.autodealer.repository.TestDriveRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TestDriveServiceTest {

    @Mock
    private TestDriveRepository testDriveRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CarListingRepository carListingRepository;

    @Mock
    private SalesAdvisorRepository salesAdvisorRepository;

    @InjectMocks
    private TestDriveService testDriveService;

    @Test
    void scheduleTestDrive_shouldSaveWhenNoConflict() {
        Customer customer = sampleCustomer();
        CarListing car = sampleCar(CarStatus.AVAILABLE);
        SalesAdvisor advisor = sampleAdvisor(true);
        LocalDateTime slot = LocalDateTime.now().plusDays(2);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(carListingRepository.findById(1L)).thenReturn(Optional.of(car));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(advisor));
        when(testDriveRepository.findCarConflictsInWindow(eq(1L), any(), any())).thenReturn(List.of());
        when(testDriveRepository.findAdvisorConflictsInWindow(eq(1L), any(), any())).thenReturn(List.of());
        when(testDriveRepository.save(any(TestDrive.class))).thenAnswer(inv -> {
            TestDrive td = inv.getArgument(0);
            td.setId(10L);
            return td;
        });

        TestDriveResponse response = testDriveService.scheduleTestDrive(
                new TestDriveRequest(1L, 1L, 1L, slot, 45));

        assertThat(response.id()).isEqualTo(10L);
        assertThat(response.status()).isEqualTo(TestDriveStatus.SCHEDULED);
        assertThat(response.customerName()).isEqualTo("Andrei Popescu");
    }

    @Test
    void scheduleTestDrive_shouldRejectWhenCarNotAvailable() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer()));
        when(carListingRepository.findById(1L)).thenReturn(Optional.of(sampleCar(CarStatus.SOLD)));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(sampleAdvisor(true)));

        assertThatThrownBy(() -> testDriveService.scheduleTestDrive(
                new TestDriveRequest(1L, 1L, 1L, LocalDateTime.now().plusDays(1), 30)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void scheduleTestDrive_shouldRejectWhenAdvisorInactive() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer()));
        when(carListingRepository.findById(1L)).thenReturn(Optional.of(sampleCar(CarStatus.AVAILABLE)));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(sampleAdvisor(false)));

        assertThatThrownBy(() -> testDriveService.scheduleTestDrive(
                new TestDriveRequest(1L, 1L, 1L, LocalDateTime.now().plusDays(1), 30)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void scheduleTestDrive_shouldRejectOverlappingCarSlot() {
        Customer customer = sampleCustomer();
        CarListing car = sampleCar(CarStatus.AVAILABLE);
        SalesAdvisor advisor = sampleAdvisor(true);
        LocalDateTime existingSlot = LocalDateTime.now().plusDays(2).withHour(14).withMinute(0);
        TestDrive existing = new TestDrive(existingSlot, 60, customer, car, advisor);

        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(carListingRepository.findById(1L)).thenReturn(Optional.of(car));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(advisor));
        when(testDriveRepository.findCarConflictsInWindow(eq(1L), any(), any())).thenReturn(List.of(existing));

        assertThatThrownBy(() -> testDriveService.scheduleTestDrive(
                new TestDriveRequest(1L, 1L, 1L, existingSlot.plusMinutes(30), 45)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("conflicting test drive");
    }

    @Test
    void completeTestDrive_shouldMarkCompletedAndStoreFeedback() {
        TestDrive scheduled = new TestDrive(LocalDateTime.now().plusDays(1), 45,
                sampleCustomer(), sampleCar(CarStatus.AVAILABLE), sampleAdvisor(true));
        scheduled.setId(5L);
        when(testDriveRepository.findById(5L)).thenReturn(Optional.of(scheduled));
        when(testDriveRepository.save(scheduled)).thenReturn(scheduled);

        TestDriveResponse response = testDriveService.completeTestDrive(
                5L, new CompleteTestDriveRequest("Great handling and quiet cabin."));

        assertThat(response.status()).isEqualTo(TestDriveStatus.COMPLETED);
        assertThat(response.feedbackNotes()).isEqualTo("Great handling and quiet cabin.");
    }

    @Test
    void cancelTestDrive_shouldInvokeModifyingCancel() {
        TestDrive scheduled = new TestDrive(LocalDateTime.now().plusDays(1), 45,
                sampleCustomer(), sampleCar(CarStatus.AVAILABLE), sampleAdvisor(true));
        scheduled.setId(5L);

        TestDrive cancelled = new TestDrive(LocalDateTime.now().plusDays(1), 45,
                sampleCustomer(), sampleCar(CarStatus.AVAILABLE), sampleAdvisor(true));
        cancelled.setId(5L);
        cancelled.setStatus(TestDriveStatus.CANCELLED);

        when(testDriveRepository.findById(5L))
                .thenReturn(Optional.of(scheduled))
                .thenReturn(Optional.of(cancelled));

        TestDriveResponse response = testDriveService.cancelTestDrive(5L);

        verify(testDriveRepository).cancelScheduledTestDrive(5L);
        assertThat(response.status()).isEqualTo(TestDriveStatus.CANCELLED);
    }

    private Customer sampleCustomer() {
        Customer c = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        c.setId(1L);
        return c;
    }

    private CarListing sampleCar(CarStatus status) {
        CarListing car = new CarListing("WBA3A5C55DF358219", "BMW", "330e xDrive", 2024, 12000,
                FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("48000.00"));
        car.setId(1L);
        car.setStatus(status);
        return car;
    }

    private SalesAdvisor sampleAdvisor(boolean active) {
        SalesAdvisor a = new SalesAdvisor("Mihai Ionescu", "ADV-001", "mihai@autodealer360.ro",
                AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        a.setId(1L);
        a.setActive(active);
        return a;
    }
}
