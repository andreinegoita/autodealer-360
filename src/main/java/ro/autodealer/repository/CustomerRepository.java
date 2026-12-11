package ro.autodealer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.autodealer.model.Customer;

import java.util.List;
import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    Optional<Customer> findByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByDriverLicenseNumberIgnoreCase(String driverLicenseNumber);

    @Query("""
            SELECT c FROM Customer c
            WHERE LOWER(c.firstName) LIKE :pattern
               OR LOWER(c.lastName) LIKE :pattern
               OR LOWER(c.email) LIKE :pattern
            ORDER BY c.id ASC
            """)
    List<Customer> searchByKeyword(@Param("pattern") String pattern);
}
