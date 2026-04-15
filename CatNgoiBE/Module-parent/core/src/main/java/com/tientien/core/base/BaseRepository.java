package com.tientien.core.base;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.NoRepositoryBean;

import java.util.List;
import java.util.Optional;

@NoRepositoryBean
public interface BaseRepository<T extends BaseEntity> extends JpaRepository<T, Long>, JpaSpecificationExecutor<T> {
    
    List<T> findByIsDeletedFalse();
    
    Page<T> findByIsDeletedFalse(Pageable pageable);
    
    Optional<T> findByIdAndIsDeletedFalse(Long id);
    
    List<T> findByCreatedBy(String createdBy);
    
    Page<T> findByCreatedByAndIsDeletedFalse(String createdBy, Pageable pageable);
    
    long countByIsDeletedFalse();
    
    long countByCreatedByAndIsDeletedFalse(String createdBy);
}
