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
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import ro.autodealer.model.enums.TestDriveStatus;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_drives")
public class TestDrive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "scheduled_at", nullable = false)
    private LocalDateTime scheduledAt;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private TestDriveStatus status = TestDriveStatus.SCHEDULED;

    @Column(name = "feedback_notes", length = 500)
    private String feedbackNotes;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "car_listing_id", nullable = false)
    private CarListing carListing;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sales_advisor_id", nullable = false)
    private SalesAdvisor salesAdvisor;

    public TestDrive() {
    }

    public TestDrive(LocalDateTime scheduledAt, Integer durationMinutes,
                     Customer customer, CarListing carListing, SalesAdvisor salesAdvisor) {
        this.scheduledAt = scheduledAt;
        this.durationMinutes = durationMinutes;
        this.customer = customer;
        this.carListing = carListing;
        this.salesAdvisor = salesAdvisor;
        this.status = TestDriveStatus.SCHEDULED;
    }

    @PrePersist
    protected void onCreate() {
        if (this.status == null) {
            this.status = TestDriveStatus.SCHEDULED;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getScheduledAt() {
        return scheduledAt;
    }

    public void setScheduledAt(LocalDateTime scheduledAt) {
        this.scheduledAt = scheduledAt;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public TestDriveStatus getStatus() {
        return status;
    }

    public void setStatus(TestDriveStatus status) {
        this.status = status;
    }

    public String getFeedbackNotes() {
        return feedbackNotes;
    }

    public void setFeedbackNotes(String feedbackNotes) {
        this.feedbackNotes = feedbackNotes;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public CarListing getCarListing() {
        return carListing;
    }

    public void setCarListing(CarListing carListing) {
        this.carListing = carListing;
    }

    public SalesAdvisor getSalesAdvisor() {
        return salesAdvisor;
    }

    public void setSalesAdvisor(SalesAdvisor salesAdvisor) {
        this.salesAdvisor = salesAdvisor;
    }
}
