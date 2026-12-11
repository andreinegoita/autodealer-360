package ro.autodealer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import ro.autodealer.model.enums.ContractStatus;
import ro.autodealer.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "sale_contracts")
public class SaleContract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "contract_number", nullable = false, unique = true, length = 40)
    private String contractNumber;

    @Column(name = "base_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal basePrice;

    @Column(name = "features_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal featuresPrice;

    @Column(name = "discount_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal discountAmount;

    @Column(name = "final_price", nullable = false, precision = 12, scale = 2)
    private BigDecimal finalPrice;

    @Column(name = "advisor_commission", nullable = false, precision = 12, scale = 2)
    private BigDecimal advisorCommission;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 25)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ContractStatus status = ContractStatus.SIGNED;

    @Column(name = "signed_at", nullable = false, updatable = false)
    private LocalDateTime signedAt;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_listing_id", nullable = false, unique = true)
    private CarListing carListing;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_advisor_id", nullable = false)
    private SalesAdvisor salesAdvisor;

    public SaleContract() {
    }

    public SaleContract(String contractNumber, BigDecimal basePrice, BigDecimal featuresPrice,
                        BigDecimal discountAmount, BigDecimal finalPrice, BigDecimal advisorCommission,
                        PaymentMethod paymentMethod, CarListing carListing,
                        Customer customer, SalesAdvisor salesAdvisor) {
        this.contractNumber = contractNumber;
        this.basePrice = basePrice;
        this.featuresPrice = featuresPrice;
        this.discountAmount = discountAmount;
        this.finalPrice = finalPrice;
        this.advisorCommission = advisorCommission;
        this.paymentMethod = paymentMethod;
        this.carListing = carListing;
        this.customer = customer;
        this.salesAdvisor = salesAdvisor;
        this.status = ContractStatus.SIGNED;
    }

    @PrePersist
    protected void onCreate() {
        if (this.signedAt == null) {
            this.signedAt = LocalDateTime.now();
        }
        if (this.status == null) {
            this.status = ContractStatus.SIGNED;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public void setContractNumber(String contractNumber) {
        this.contractNumber = contractNumber;
    }

    public BigDecimal getBasePrice() {
        return basePrice;
    }

    public void setBasePrice(BigDecimal basePrice) {
        this.basePrice = basePrice;
    }

    public BigDecimal getFeaturesPrice() {
        return featuresPrice;
    }

    public void setFeaturesPrice(BigDecimal featuresPrice) {
        this.featuresPrice = featuresPrice;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getFinalPrice() {
        return finalPrice;
    }

    public void setFinalPrice(BigDecimal finalPrice) {
        this.finalPrice = finalPrice;
    }

    public BigDecimal getAdvisorCommission() {
        return advisorCommission;
    }

    public void setAdvisorCommission(BigDecimal advisorCommission) {
        this.advisorCommission = advisorCommission;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public void setStatus(ContractStatus status) {
        this.status = status;
    }

    public LocalDateTime getSignedAt() {
        return signedAt;
    }

    public void setSignedAt(LocalDateTime signedAt) {
        this.signedAt = signedAt;
    }

    public CarListing getCarListing() {
        return carListing;
    }

    public void setCarListing(CarListing carListing) {
        this.carListing = carListing;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public SalesAdvisor getSalesAdvisor() {
        return salesAdvisor;
    }

    public void setSalesAdvisor(SalesAdvisor salesAdvisor) {
        this.salesAdvisor = salesAdvisor;
    }
}
