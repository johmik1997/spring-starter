package com.edis.edis.Repository;

import com.edis.edis.Entity.Drug.DrugEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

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
