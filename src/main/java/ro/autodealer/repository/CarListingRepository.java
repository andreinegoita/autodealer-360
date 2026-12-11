package ro.autodealer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.autodealer.model.CarListing;
import ro.autodealer.model.enums.CarStatus;
import ro.autodealer.model.enums.FuelType;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface CarListingRepository extends JpaRepository<CarListing, Long> {

    boolean existsByVinIgnoreCase(String vin);

    Optional<CarListing> findByVinIgnoreCase(String vin);

    List<CarListing> findByStatus(CarStatus status);

    @Query("""
            SELECT DISTINCT c FROM CarListing c
            LEFT JOIN FETCH c.features
            WHERE (:brand IS NULL OR LOWER(c.brand) = :brand)
              AND (:fuelType IS NULL OR c.fuelType = :fuelType)
              AND (:status IS NULL OR c.status = :status)
              AND (:minPrice IS NULL OR c.price >= :minPrice)
              AND (:maxPrice IS NULL OR c.price <= :maxPrice)
              AND (:keywordPattern IS NULL
                   OR LOWER(c.brand) LIKE :keywordPattern
                   OR LOWER(c.model) LIKE :keywordPattern
                   OR LOWER(c.vin) LIKE :keywordPattern)
            ORDER BY c.id ASC
            """)
    List<CarListing> searchInventory(
            @Param("brand") String brand,
            @Param("fuelType") FuelType fuelType,
            @Param("status") CarStatus status,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("keywordPattern") String keywordPattern
    );

    @Query("SELECT c FROM CarListing c LEFT JOIN FETCH c.features WHERE c.id = :id")
    Optional<CarListing> findByIdWithFeatures(@Param("id") Long id);

    @Query(value = "SELECT status, COUNT(*) FROM car_listings GROUP BY status", nativeQuery = true)
    List<Object[]> countCarsByStatusNative();
}
