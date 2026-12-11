package ro.autodealer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import ro.autodealer.model.SaleContract;
import ro.autodealer.model.enums.ContractStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface SaleContractRepository extends JpaRepository<SaleContract, Long> {

    boolean existsByCarListingId(Long carListingId);

    boolean existsByCustomerId(Long customerId);

    Optional<SaleContract> findByCarListingId(Long carListingId);

    List<SaleContract> findByStatus(ContractStatus status);

    List<SaleContract> findBySalesAdvisorId(Long advisorId);

    List<SaleContract> findByStatusAndSalesAdvisorId(ContractStatus status, Long advisorId);

    @Query(value = "SELECT COALESCE(SUM(final_price), 0) FROM sale_contracts WHERE status = 'PAID'", nativeQuery = true)
    BigDecimal calculateTotalPaidRevenueNative();

    @Query(value = "SELECT COALESCE(SUM(advisor_commission), 0) FROM sale_contracts WHERE status = 'PAID'", nativeQuery = true)
    BigDecimal calculateTotalPaidCommissionsNative();

    @Query(value = "SELECT COUNT(*) FROM sale_contracts WHERE status = 'PAID'", nativeQuery = true)
    long countPaidContractsNative();
}
