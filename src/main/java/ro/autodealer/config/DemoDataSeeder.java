package ro.autodealer.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ro.autodealer.model.CarFeature;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.Customer;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.enums.AdvisorDepartment;
import ro.autodealer.model.enums.FeatureCategory;
import ro.autodealer.model.enums.FuelType;
import ro.autodealer.model.enums.TransmissionType;
import ro.autodealer.repository.CarFeatureRepository;
import ro.autodealer.repository.CarListingRepository;
import ro.autodealer.repository.CustomerRepository;
import ro.autodealer.repository.SalesAdvisorRepository;

import java.math.BigDecimal;

@Component
@Profile("h2")
public class DemoDataSeeder implements CommandLineRunner {

    private final CarListingRepository carListingRepository;
    private final CarFeatureRepository carFeatureRepository;
    private final CustomerRepository customerRepository;
    private final SalesAdvisorRepository salesAdvisorRepository;

    public DemoDataSeeder(CarListingRepository carListingRepository,
                          CarFeatureRepository carFeatureRepository,
                          CustomerRepository customerRepository,
                          SalesAdvisorRepository salesAdvisorRepository) {
        this.carListingRepository = carListingRepository;
        this.carFeatureRepository = carFeatureRepository;
        this.customerRepository = customerRepository;
        this.salesAdvisorRepository = salesAdvisorRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (carListingRepository.count() > 0) {
            return;
        }

        CarFeature panoramic = carFeatureRepository.save(
                new CarFeature("PANORAMIC_ROOF", "Panoramic Glass Sunroof", FeatureCategory.COMFORT, new BigDecimal("1850.00")));
        CarFeature acc = carFeatureRepository.save(
                new CarFeature("ADAPTIVE_CRUISE", "Adaptive Cruise Control & Lane Assist", FeatureCategory.SAFETY, new BigDecimal("1200.00")));
        CarFeature harman = carFeatureRepository.save(
                new CarFeature("PREMIUM_AUDIO", "Harman Kardon Surround Sound", FeatureCategory.TECHNOLOGY, new BigDecimal("950.00")));

        CarListing bmw = new CarListing("WBA3A5C55DF358219", "BMW", "330e xDrive", 2024, 11200,
                FuelType.PLUG_IN_HYBRID, TransmissionType.AUTOMATIC, 292, new BigDecimal("47900.00"));
        bmw.addFeature(panoramic);
        bmw.addFeature(acc);
        carListingRepository.save(bmw);

        CarListing audi = new CarListing("WAUZZZF49NA012345", "Audi", "A4 Avant 40 TFSI", 2023, 24500,
                FuelType.PETROL, TransmissionType.AUTOMATIC, 204, new BigDecimal("36500.00"));
        audi.addFeature(harman);
        carListingRepository.save(audi);

        CarListing porsche = new CarListing("WP0ZZZ99ZTS123456", "Porsche", "Taycan 4S", 2025, 3200,
                FuelType.ELECTRIC, TransmissionType.AUTOMATIC, 598, new BigDecimal("112000.00"));
        porsche.addFeature(panoramic);
        porsche.addFeature(acc);
        porsche.addFeature(harman);
        carListingRepository.save(porsche);

        customerRepository.save(new Customer("Andrei", "Popescu", "andrei.popescu@example.ro", "+40722111222", "RO-1234567"));
        customerRepository.save(new Customer("Elena", "Marinescu", "elena.marinescu@example.ro", "+40744333444", "B00987654"));

        salesAdvisorRepository.save(new SalesAdvisor("Mihai Ionescu", "ADV-001", "mihai.ionescu@autodealer360.ro",
                AdvisorDepartment.LUXURY, new BigDecimal("3.50")));
        salesAdvisorRepository.save(new SalesAdvisor("Cristina Dumitrescu", "ADV-002", "cristina.dumitrescu@autodealer360.ro",
                AdvisorDepartment.ELECTRIC, new BigDecimal("4.00")));
    }
}
