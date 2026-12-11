package ro.autodealer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ro.autodealer.model.SalesAdvisor;
import ro.autodealer.model.enums.AdvisorDepartment;

import java.util.List;

@Repository
public interface SalesAdvisorRepository extends JpaRepository<SalesAdvisor, Long> {

    boolean existsByEmployeeCodeIgnoreCase(String employeeCode);

    boolean existsByEmailIgnoreCase(String email);

    List<SalesAdvisor> findByDepartment(AdvisorDepartment department);

    List<SalesAdvisor> findByActive(boolean active);

    List<SalesAdvisor> findByDepartmentAndActive(AdvisorDepartment department, boolean active);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE SalesAdvisor a SET a.active = false WHERE a.id = :id AND a.active = true")
    int deactivateAdvisor(@Param("id") Long id);
}
