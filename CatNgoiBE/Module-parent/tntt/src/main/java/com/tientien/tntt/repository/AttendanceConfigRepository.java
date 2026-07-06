package com.tientien.tntt.repository;

import com.tientien.tntt.entity.AttendanceConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceConfigRepository extends JpaRepository<AttendanceConfig, Long> {

    Optional<AttendanceConfig> findFirstByIsActiveTrueOrderByCreatedAtDesc();

    boolean existsByIsActiveTrue();

    List<AttendanceConfig> findByIsActiveTrue();
}
