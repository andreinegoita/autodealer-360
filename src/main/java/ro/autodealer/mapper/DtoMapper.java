package ro.autodealer.mapper;

import ro.autodealer.dto.response.CarFeatureResponse;
import ro.autodealer.dto.response.CarListingResponse;
import ro.autodealer.dto.response.CustomerResponse;
import ro.autodealer.dto.response.SaleContractResponse;
import ro.autodealer.dto.response.SalesAdvisorResponse;
import ro.autodealer.dto.response.TestDriveResponse;
import ro.autodealer.model.CarFeature;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.Customer;
import ro.autodealer.model.SaleContract;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.TestDrive;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

public final class DtoMapper {

    private DtoMapper() {
    }

    public static CarFeatureResponse toFeatureResponse(CarFeature feature) {
        return new CarFeatureResponse(
                feature.getId(),
                feature.getCode(),
                feature.getName(),
                feature.getCategory(),
                feature.getExtraPrice()
        );
    }

    public static CarListingResponse toCarResponse(CarListing car) {
        List<CarFeatureResponse> features = car.getFeatures().stream()
                .sorted(Comparator.comparing(CarFeature::getCode))
                .map(DtoMapper::toFeatureResponse)
                .toList();
        BigDecimal featuresTotal = car.calculateFeaturesTotal();
        return new CarListingResponse(
                car.getId(),
                car.getVin(),
                car.getBrand(),
                car.getModel(),
                car.getManufactureYear(),
                car.getMileageKm(),
                car.getFuelType(),
                car.getTransmission(),
                car.getHorsePower(),
                car.getPrice(),
                featuresTotal,
                car.getPrice().add(featuresTotal),
                car.getStatus(),
                car.getCreatedAt(),
                features
        );
    }

    public static CustomerResponse toCustomerResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getFirstName(),
                customer.getLastName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getDriverLicenseNumber(),
                customer.getCreatedAt()
        );
    }

    public static SalesAdvisorResponse toAdvisorResponse(SalesAdvisor advisor) {
        return new SalesAdvisorResponse(
                advisor.getId(),
                advisor.getFullName(),
                advisor.getEmployeeCode(),
                advisor.getEmail(),
                advisor.getDepartment(),
                advisor.getCommissionRate(),
                advisor.isActive()
        );
    }

    public static TestDriveResponse toTestDriveResponse(TestDrive td) {
        Customer customer = td.getCustomer();
        CarListing car = td.getCarListing();
        SalesAdvisor advisor = td.getSalesAdvisor();
        return new TestDriveResponse(
                td.getId(),
                customer.getId(),
                customer.getFirstName() + " " + customer.getLastName(),
                car.getId(),
                car.getBrand() + " " + car.getModel() + " (" + car.getManufactureYear() + ")",
                advisor.getId(),
                advisor.getFullName(),
                td.getScheduledAt(),
                td.getDurationMinutes(),
                td.getStatus(),
                td.getFeedbackNotes()
        );
    }

    public static SaleContractResponse toContractResponse(SaleContract contract) {
        CarListing car = contract.getCarListing();
        Customer customer = contract.getCustomer();
        SalesAdvisor advisor = contract.getSalesAdvisor();
        return new SaleContractResponse(
                contract.getId(),
                contract.getContractNumber(),
                car.getId(),
                car.getBrand() + " " + car.getModel() + " (" + car.getManufactureYear() + ")",
                car.getVin(),
                customer.getId(),
                customer.getFirstName() + " " + customer.getLastName(),
                advisor.getId(),
                advisor.getFullName(),
                contract.getBasePrice(),
                contract.getFeaturesPrice(),
                contract.getDiscountAmount(),
                contract.getFinalPrice(),
                contract.getAdvisorCommission(),
                contract.getPaymentMethod(),
                contract.getStatus(),
                contract.getSignedAt()
        );
    }
}
