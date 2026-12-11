package ro.autodealer.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ro.autodealer.model.CarFeature;
import ro.autodealer.model.enums.FeatureCategory;

import java.util.List;

@Repository
public interface CarFeatureRepository extends JpaRepository<CarFeature, Long> {

    boolean existsByCodeIgnoreCase(String code);

    List<CarFeature> findByCategory(FeatureCategory category);
}
