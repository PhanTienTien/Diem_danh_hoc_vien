package com.tientien.tntt.repository;

import com.tientien.tntt.entity.Student;
import com.tientien.common.enums.StudentStatus;
import com.tientien.core.base.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Optional;

@Repository
public interface StudentRepository extends BaseRepository<Student> {
    
    Optional<Student> findByStudentCode(String studentCode);
    
    Optional<Student> findByQrCode(String qrCode);
    
    boolean existsByStudentCode(String studentCode);
    
    boolean existsByQrCode(String qrCode);
    
    Page<Student> findByStatus(StudentStatus status, Pageable pageable);
    
    @Query("SELECT s FROM Student s WHERE " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.parentPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Student> searchStudents(@Param("keyword") String keyword, 
                                @Param("status") StudentStatus status, 
                                Pageable pageable);

    @Query("SELECT DISTINCT s FROM Student s " +
           "JOIN Enrollment e ON e.student.id = s.id " +
           "JOIN e.classEntity c " +
           "WHERE c.teacherId = :teacherId AND (:status IS NULL OR s.status = :status)")
    Page<Student> findByTeacherIdAndStatus(@Param("teacherId") Long teacherId,
                                           @Param("status") StudentStatus status,
                                           Pageable pageable);

    @Query("SELECT DISTINCT s FROM Student s " +
           "JOIN Enrollment e ON e.student.id = s.id " +
           "JOIN e.classEntity c " +
           "WHERE c.teacherId = :teacherId AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.parentPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Student> searchStudentsByTeacherId(@Param("teacherId") Long teacherId,
                                            @Param("keyword") String keyword,
                                            @Param("status") StudentStatus status,
                                            Pageable pageable);

    @Query("SELECT DISTINCT s FROM Student s " +
           "JOIN Enrollment e ON e.student.id = s.id " +
           "WHERE e.classEntity.id IN :classIds AND (:status IS NULL OR s.status = :status)")
    Page<Student> findByClassIdsAndStatus(@Param("classIds") Collection<Long> classIds,
                                          @Param("status") StudentStatus status,
                                          Pageable pageable);

    @Query("SELECT DISTINCT s FROM Student s " +
           "JOIN Enrollment e ON e.student.id = s.id " +
           "WHERE e.classEntity.id IN :classIds AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(s.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.studentCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(s.parentPhone) LIKE LOWER(CONCAT('%', :keyword, '%'))) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Student> searchStudentsByClassIds(@Param("classIds") Collection<Long> classIds,
                                           @Param("keyword") String keyword,
                                           @Param("status") StudentStatus status,
                                           Pageable pageable);
    
    @Query("SELECT COUNT(s) FROM Student s WHERE s.status = :status")
    long countByStatus(@Param("status") StudentStatus status);
}
