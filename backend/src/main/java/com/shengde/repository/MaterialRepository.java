package com.shengde.repository;

import com.shengde.entity.Material;
import com.shengde.entity.MaterialStatus;
import com.shengde.entity.MaterialType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MaterialRepository extends JpaRepository<Material, Long> {

    @Query("SELECT m FROM Material m WHERE m.caseId = :caseId " +
           "AND (:type IS NULL OR m.type = :type) " +
           "AND (:status IS NULL OR m.status = :status)")
    Page<Material> findByCaseIdWithFilters(
            @Param("caseId") Long caseId,
            @Param("type") MaterialType type,
            @Param("status") MaterialStatus status,
            Pageable pageable);

    List<Material> findByCaseId(Long caseId);

    long countByCaseId(Long caseId);
}
