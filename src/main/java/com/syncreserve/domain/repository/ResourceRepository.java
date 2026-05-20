package com.syncreserve.domain.repository;

import com.syncreserve.domain.model.Resource;
import com.syncreserve.domain.model.ResourceCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResourceRepository extends JpaRepository<Resource, Long> {
    Page<Resource> findByActiveTrue(Pageable pageable);
    List<Resource> findByCategoryAndActiveTrue(ResourceCategory category);
    List<Resource> findByLocationContainingIgnoreCaseAndActiveTrue(String location);
}