package ro.autodealer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.autodealer.model.TestDrive;
import ro.autodealer.model.enums.TestDriveStatus;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TestDriveRepository extends JpaRepository<TestDrive, Long> {

    List<TestDrive> findByStatus(TestDriveStatus status);

    List<TestDrive> findByCustomerId(Long customerId);

    boolean existsByCustomerId(Long customerId);

    List<TestDrive> findByCarListingId(Long carListingId);

    @Query("""
            SELECT td FROM TestDrive td
            WHERE td.carListing.id = :carId
              AND td.status = ro.autodealer.model.enums.TestDriveStatus.SCHEDULED
              AND td.scheduledAt >= :windowStart
              AND td.scheduledAt <= :windowEnd
            """)
    List<TestDrive> findCarConflictsInWindow(
            @Param("carId") Long carId,
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd
    );

    @Query("""
            SELECT td FROM TestDrive td
            WHERE td.salesAdvisor.id = :advisorId
              AND td.status = ro.autodealer.model.enums.TestDriveStatus.SCHEDULED
              AND td.scheduledAt >= :windowStart
              AND td.scheduledAt <= :windowEnd
            """)
    List<TestDrive> findAdvisorConflictsInWindow(
            @Param("advisorId") Long advisorId,
            @Param("windowStart") LocalDateTime windowStart,
            @Param("windowEnd") LocalDateTime windowEnd
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE TestDrive td SET td.status = ro.autodealer.model.enums.TestDriveStatus.CANCELLED "
            + "WHERE td.id = :id AND td.status = ro.autodealer.model.enums.TestDriveStatus.SCHEDULED")
    int cancelScheduledTestDrive(@Param("id") Long id);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE TestDrive td SET td.status = ro.autodealer.model.enums.TestDriveStatus.CANCELLED "
            + "WHERE td.carListing.id = :carId AND td.status = ro.autodealer.model.enums.TestDriveStatus.SCHEDULED")
    int cancelAllScheduledForCar(@Param("carId") Long carId);
}
