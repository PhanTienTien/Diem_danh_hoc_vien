package com.tientien.tntt.repository;

import com.tientien.core.base.BaseRepository;
import com.tientien.tntt.entity.GLV;
import com.tientien.common.enums.TeacherPosition;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface GLVRepository extends BaseRepository<GLV> {
    
    Optional<GLV> findByPhoneNumber(String phoneNumber);
    
    List<GLV> findByPosition(TeacherPosition position);
    
    List<GLV> findByResponsibleClass(String responsibleClass);
    
    List<GLV> findByResponsibleSubject(String responsibleSubject);
    
    @Query("SELECT g FROM GLV g WHERE g.responsibleClass = :className AND g.isLeader = true")
    Optional<GLV> findLeaderByClass(@Param("className") String className);
    
    @Query("SELECT g FROM GLV g WHERE g.responsibleClass = :className")
    List<GLV> findByClass(@Param("className") String className);
    
    @Query("SELECT g FROM GLV g WHERE g.isLeader = true")
    List<GLV> findAllLeaders();
    
    @Query("SELECT g FROM GLV g WHERE g.fullName LIKE %:keyword% OR g.christianName LIKE %:keyword%")
    List<GLV> searchGLV(@Param("keyword") String keyword);
    
    Page<GLV> findAll(Pageable pageable);
}
