package com.tientien.core.base;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

public abstract class BaseService<T extends BaseEntity, R extends BaseRepository<T>> {
    
    protected final R repository;
    
    public BaseService(R repository) {
        this.repository = repository;
    }
    
    @Transactional
    public T save(T entity) {
        return repository.save(entity);
    }
    
    @Transactional
    public T saveWithAudit(T entity, String username) {
        if (entity.getId() == null) {
            entity.setCreatedBy(username);
        }
        entity.setUpdatedBy(username);
        return repository.save(entity);
    }
    
    @Transactional
    public List<T> saveAll(List<T> entities) {
        return repository.saveAll(entities);
    }
    
    public Optional<T> findById(Long id) {
        return repository.findByIdAndIsDeletedFalse(id);
    }
    
    public List<T> findAll() {
        return repository.findByIsDeletedFalse();
    }
    
    public Page<T> findAll(Pageable pageable) {
        return repository.findByIsDeletedFalse(pageable);
    }
    
    public List<T> findByCreatedBy(String createdBy) {
        return repository.findByCreatedBy(createdBy);
    }
    
    public Page<T> findByCreatedBy(String createdBy, Pageable pageable) {
        return repository.findByCreatedByAndIsDeletedFalse(createdBy, pageable);
    }
    
    public long count() {
        return repository.countByIsDeletedFalse();
    }
    
    public long countByCreatedBy(String createdBy) {
        return repository.countByCreatedByAndIsDeletedFalse(createdBy);
    }
    
    @Transactional
    public void softDelete(Long id) {
        repository.findById(id).ifPresent(entity -> {
            entity.setIsDeleted(true);
            repository.save(entity);
        });
    }
    
    @Transactional
    public void softDelete(Long id, String username) {
        repository.findById(id).ifPresent(entity -> {
            entity.setIsDeleted(true);
            entity.setUpdatedBy(username);
            repository.save(entity);
        });
    }
    
    @Transactional
    public void deleteById(Long id) {
        repository.deleteById(id);
    }
    
    public boolean existsById(Long id) {
        return repository.existsById(id);
    }
    
    public boolean existsByIdAndNotDeleted(Long id) {
        return findById(id).isPresent();
    }
}
