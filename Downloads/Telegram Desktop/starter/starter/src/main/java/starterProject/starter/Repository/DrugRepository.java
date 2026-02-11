package starterProject.starter.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import starterProject.starter.Entity.Drug.DrugEntity;

public interface DrugRepository extends JpaRepository<DrugEntity, Long> {

    // Case-insensitive OR search
    Page<DrugEntity> findByDrugNameContainingIgnoreCaseOrSubcategoriesContainingIgnoreCaseOrCategoriesContainingIgnoreCase(
            String drugName, String subcategories, String categories, Pageable pageable);

    // Case-insensitive AND search
    Page<DrugEntity> findByDrugNameContainingIgnoreCaseAndCategoriesContainingIgnoreCase(
            String drugName, String categories, Pageable pageable);

    // Case-insensitive AND search with 3 fields
    Page<DrugEntity> findByDrugNameContainingIgnoreCaseAndCategoriesContainingIgnoreCaseAndSubcategoriesContainingIgnoreCase(
            String drugName, String categories, String subcategories, Pageable pageable);
}
