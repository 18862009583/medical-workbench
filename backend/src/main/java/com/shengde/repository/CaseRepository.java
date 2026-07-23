package com.shengde.repository;

import com.shengde.entity.Case;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CaseRepository extends JpaRepository<Case, Long> {

    Page<Case> findByProjectId(Long projectId, Pageable pageable);

    List<Case> findByProjectId(Long projectId);

    long countByProjectId(Long projectId);
}
