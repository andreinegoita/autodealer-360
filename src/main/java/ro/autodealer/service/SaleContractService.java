package ro.autodealer.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ro.autodealer.dto.request.SaleContractRequest;
import ro.autodealer.dto.response.RevenueAnalyticsResponse;
import ro.autodealer.dto.response.SaleContractResponse;
import ro.autodealer.exception.BusinessRuleException;
import ro.autodealer.exception.ResourceNotFoundException;
import ro.autodealer.mapper.DtoMapper;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.Customer;
import ro.autodealer.model.SaleContract;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.ContractStatus;
import ro.autodealer.pricing.PricingStrategy;
import ro.autodealer.repository.CarListingRepository;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SaleContractRepository;
import ro.autodealer.repository.SalesAdvisorRepository;
import ro.autodealer.repository.TestDriveRepository;

import java.math.BigDecimal;
import java.time.Year;
import java.util.List;
import java.util.UUID;

@Service
public class SaleContractService {

    private final SaleContractRepository saleContractRepository;
    private final CarListingRepository carListingRepository;
    private final CustomerRepository customerRepository;
    private final SalesAdvisorRepository salesAdvisorRepository;
    private final TestDriveRepository testDriveRepository;
    private final PricingStrategy pricingStrategy;

    public SaleContractService(SaleContractRepository saleContractRepository,
                               CarListingRepository carListingRepository,
                               CustomerRepository customerRepository,
                               SalesAdvisorRepository salesAdvisorRepository,
                               TestDriveRepository testDriveRepository,
                               PricingStrategy pricingStrategy) {
        this.saleContractRepository = saleContractRepository;
        this.carListingRepository = carListingRepository;
        this.customerRepository = customerRepository;
        this.salesAdvisorRepository = salesAdvisorRepository;
        this.testDriveRepository = testDriveRepository;
        this.pricingStrategy = pricingStrategy;
    }

    @Transactional
    public SaleContractResponse createSaleContract(SaleContractRequest request) {
        CarListing car = carListingRepository.findByIdWithFeatures(request.carListingId())
                .orElseThrow(() -> new ResourceNotFoundException("CarListing", request.carListingId()));

        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));

        SalesAdvisor advisor = salesAdvisorRepository.findById(request.salesAdvisorId())
                .orElseThrow(() -> new ResourceNotFoundException("SalesAdvisor", request.salesAdvisorId()));

        if (car.getStatus() == CarStatus.SOLD || saleContractRepository.existsByCarListingId(car.getId())) {
            throw new BusinessRuleException("Vehicle with id " + car.getId() + " has already been sold");
        }
        if (!advisor.isActive()) {
            throw new BusinessRuleException("Inactive sales advisor '" + advisor.getFullName() + "' cannot sign contracts");
        }

        BigDecimal basePrice = car.getPrice();
        BigDecimal featuresPrice = car.calculateFeaturesTotal();
        BigDecimal discount = request.discountAmount() == null ? BigDecimal.ZERO : request.discountAmount();

        BigDecimal finalPrice = pricingStrategy.calculateFinalPrice(basePrice, featuresPrice, discount);
        BigDecimal commission = pricingStrategy.calculateAdvisorCommission(finalPrice, advisor.getCommissionRate());
        String contractNumber = generateContractNumber();

        SaleContract contract = new SaleContract(
                contractNumber,
                basePrice,
                featuresPrice,
                discount,
                finalPrice,
                commission,
                request.paymentMethod(),
                car,
                customer,
                advisor
        );

        // Atomic multi-write transaction: save contract, mark vehicle SOLD, cancel pending test drives
        SaleContract savedContract = saleContractRepository.save(contract);
        car.setStatus(CarStatus.SOLD);
        carListingRepository.save(car);
        testDriveRepository.cancelAllScheduledForCar(car.getId());

        return DtoMapper.toContractResponse(savedContract);
    }

    @Transactional(readOnly = true)
    public List<SaleContractResponse> getContracts(ContractStatus status, Long advisorId) {
        List<SaleContract> contracts;
        if (status != null && advisorId != null) {
            contracts = saleContractRepository.findByStatusAndSalesAdvisorId(status, advisorId);
        } else if (status != null) {
            contracts = saleContractRepository.findByStatus(status);
        } else if (advisorId != null) {
            contracts = saleContractRepository.findBySalesAdvisorId(advisorId);
        } else {
            contracts = saleContractRepository.findAll();
        }
        return contracts.stream()
                .map(DtoMapper::toContractResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public SaleContractResponse getContractById(Long id) {
        return DtoMapper.toContractResponse(findContractOrThrow(id));
    }

    @Transactional(readOnly = true)
    public SaleContractResponse getContractByCarId(Long carId) {
        SaleContract contract = saleContractRepository.findByCarListingId(carId)
                .orElseThrow(() -> new ResourceNotFoundException("SaleContract for car id " + carId + " was not found"));
        return DtoMapper.toContractResponse(contract);
    }

    @Transactional
    public SaleContractResponse markContractAsPaid(Long id) {
        SaleContract contract = findContractOrThrow(id);
        if (contract.getStatus() == ContractStatus.PAID) {
            throw new BusinessRuleException("Contract '" + contract.getContractNumber() + "' is already marked as PAID");
        }
        if (contract.getStatus() == ContractStatus.CANCELLED) {
            throw new BusinessRuleException("Cannot pay a cancelled contract");
        }
        contract.setStatus(ContractStatus.PAID);
        return DtoMapper.toContractResponse(saleContractRepository.save(contract));
    }

    @Transactional(readOnly = true)
    public RevenueAnalyticsResponse getRevenueAnalytics() {
        long paidCount = saleContractRepository.countPaidContractsNative();
        BigDecimal totalRevenue = saleContractRepository.calculateTotalPaidRevenueNative();
        BigDecimal totalCommissions = saleContractRepository.calculateTotalPaidCommissionsNative();
        return new RevenueAnalyticsResponse(
                paidCount,
                totalRevenue == null ? BigDecimal.ZERO : totalRevenue,
                totalCommissions == null ? BigDecimal.ZERO : totalCommissions
        );
    }

    private SaleContract findContractOrThrow(Long id) {
        return saleContractRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SaleContract", id));
    }

    private String generateContractNumber() {
        String suffix = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        return "AD-" + Year.now().getValue() + "-" + suffix;
    }
}
