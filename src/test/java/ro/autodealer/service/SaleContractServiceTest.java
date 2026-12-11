package ro.autodealer.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ro.autodealer.dto.request.SaleContractRequest;
import ro.autodealer.dto.response.RevenueAnalyticsResponse;
import ro.autodealer.dto.response.SaleContractResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.model.CarFeature;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.Customer;
import ro.autodealer.model.SaleContract;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.ContractStatus;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.PaymentMethod;
import ro.autodealer.model.enums.TransmissionType;
import ro.autodealer.pricing.StandardPricingStrategy;
import ro.autodealer.repository.CarListingRepository;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SaleContractRepository;
import ro.autodealer.repository.SalesAdvisorRepository;
import ro.autodealer.repository.TestDriveRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SaleContractServiceTest {

    @Mock
    private SaleContractRepository saleContractRepository;

    @Mock
    private CarListingRepository carListingRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private SalesAdvisorRepository salesAdvisorRepository;

    @Mock
    private TestDriveRepository testDriveRepository;

    private SaleContractService saleContractService;

    @BeforeEach
    void setUp() {
        saleContractService = new SaleContractService(
                saleContractRepository,
                carListingRepository,
                customerRepository,
                salesAdvisorRepository,
                testDriveRepository,
                new StandardPricingStrategy()
        );
    }

    @Test
    void createSaleContract_shouldCalculatePricesMarkCarSoldAndCancelTestDrives() {
        CarListing car = sampleCar(CarStatus.AVAILABLE);
        car.addFeature(new CarFeature("PANORAMIC_ROOF", "Panoramic Roof",
                FeatureCategory.COMFORT, new BigDecimal("2000.00")));
        Customer customer = sampleCustomer();
        SalesAdvisor advisor = sampleAdvisor(true);

        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(advisor));
        when(saleContractRepository.existsByCarListingId(1L)).thenReturn(false);
        when(saleContractRepository.save(any(SaleContract.class))).thenAnswer(inv -> {
            SaleContract c = inv.getArgument(0);
            c.setId(100L);
            return c;
        });

        SaleContractRequest request = new SaleContractRequest(1L, 1L, 1L,
                new BigDecimal("2000.00"), PaymentMethod.LEASING);

        SaleContractResponse response = saleContractService.createSaleContract(request);

        // base 48000 + features 2000 - discount 2000 = 48000; 3.5% commission = 1680.00
        assertThat(response.id()).isEqualTo(100L);
        assertThat(response.finalPrice()).isEqualByComparingTo("48000.00");
        assertThat(response.advisorCommission()).isEqualByComparingTo("1680.00");
        assertThat(response.status()).isEqualTo(ContractStatus.SIGNED);
        assertThat(car.getStatus()).isEqualTo(CarStatus.SOLD);
        verify(carListingRepository).save(car);
        verify(testDriveRepository).cancelAllScheduledForCar(1L);
    }

    @Test
    void createSaleContract_shouldRejectAlreadySoldVehicle() {
        CarListing soldCar = sampleCar(CarStatus.SOLD);
        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(soldCar));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer()));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(sampleAdvisor(true)));

        assertThatThrownBy(() -> saleContractService.createSaleContract(
                new SaleContractRequest(1L, 1L, 1L, BigDecimal.ZERO, PaymentMethod.CASH)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("already been sold");
    }

    @Test
    void createSaleContract_shouldRejectExcessiveDiscount() {
        CarListing car = sampleCar(CarStatus.AVAILABLE);
        when(carListingRepository.findByIdWithFeatures(1L)).thenReturn(Optional.of(car));
        when(customerRepository.findById(1L)).thenReturn(Optional.of(sampleCustomer()));
        when(salesAdvisorRepository.findById(1L)).thenReturn(Optional.of(sampleAdvisor(true)));
        when(saleContractRepository.existsByCarListingId(1L)).thenReturn(false);

        assertThatThrownBy(() -> saleContractService.createSaleContract(
                new SaleContractRequest(1L, 1L, 1L, new BigDecimal("20000.00"), PaymentMethod.CASH)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("25%");
    }

    @Test
    void markContractAsPaid_shouldUpdateStatus() {
        SaleContract contract = new SaleContract("AD-2026-ABCDEF12",
                new BigDecimal("48000.00"), BigDecimal.ZERO, BigDecimal.ZERO,
                new BigDecimal("48000.00"), new BigDecimal("1680.00"),
                PaymentMethod.BANK_TRANSFER, sampleCar(CarStatus.SOLD),
                sampleCustomer(), sampleAdvisor(true));
        contract.setId(1L);

        when(saleContractRepository.findById(1L)).thenReturn(Optional.of(contract));
        when(saleContractRepository.save(contract)).thenReturn(contract);

        SaleContractResponse response = saleContractService.markContractAsPaid(1L);

        assertThat(response.status()).isEqualTo(ContractStatus.PAID);
    }

    @Test
    void getRevenueAnalytics_shouldReturnNativeSqlAggregates() {
        when(saleContractRepository.countPaidContractsNative()).thenReturn(3L);
        when(saleContractRepository.calculateTotalPaidRevenueNative()).thenReturn(new BigDecimal("150000.00"));
        when(saleContractRepository.calculateTotalPaidCommissionsNative()).thenReturn(new BigDecimal("5250.00"));

        RevenueAnalyticsResponse analytics = saleContractService.getRevenueAnalytics();

        assertThat(analytics.paidContractsCount()).isEqualTo(3L);
        assertThat(analytics.totalPaidRevenue()).isEqualByComparingTo("150000.00");
        assertThat(analytics.totalPaidCommissions()).isEqualByComparingTo("5250.00");
    }

    private CarListing sampleCar(CarStatus status) {
        CarListing car = new CarListing("WBA3A5C55DF358219", "BMW", "330e xDrive", 2024, 12000,
                FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("48000.00"));
        car.setId(1L);
        car.setStatus(status);
        return car;
    }

    private Customer sampleCustomer() {
        Customer c = new Customer("Andrei", "Popescu", "andrei@example.ro", "+40722111222", "RO-1234567");
        c.setId(1L);
        return c;
    }

    private SalesAdvisor sampleAdvisor(boolean active) {
        SalesAdvisor a = new SalesAdvisor("Mihai Ionescu", "ADV-001", "mihai@autodealer360.ro",
                AdvisorDepartment.LUXURY, new BigDecimal("3.50"));
        a.setId(1L);
        a.setActive(active);
        return a;
    }
}
