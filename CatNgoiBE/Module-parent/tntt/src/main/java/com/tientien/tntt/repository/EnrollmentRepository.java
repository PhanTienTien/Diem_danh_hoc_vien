package com.tientien.tntt.repository;

import com.tientien.tntt.entity.Enrollment;
import com.tientien.tntt.entity.Student;
import com.tientien.tntt.entity.Class;
import com.tientien.core.base.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends BaseRepository<Enrollment> {
    
    Optional<Enrollment> findByStudentIdAndAcademicYear(Long studentId, String academicYear);
    
    List<Enrollment> findByStudentId(Long studentId);
    
    List<Enrollment> findByClassEntityId(Long classId);
    
    List<Enrollment> findByAcademicYear(String academicYear);
    
    @Query("SELECT e FROM Enrollment e WHERE e.classEntity.id = :classId AND e.academicYear = :academicYear")
    List<Enrollment> findByClassEntityIdAndAcademicYear(@Param("classId") Long classId, 
                                                       @Param("academicYear") String academicYear);
    
    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.classEntity.id = :classId AND e.academicYear = :academicYear")
    long countStudentsInClass(@Param("classId") Long classId, @Param("academicYear") String academicYear);

    @Query("SELECT e.student FROM Enrollment e WHERE e.classEntity.id = :classId AND e.academicYear = :academicYear")
    List<com.tientien.tntt.entity.Student> findStudentsByClassAndAcademicYear(@Param("classId") Long classId,
                                                                              @Param("academicYear") String academicYear);

    @Query("SELECT COUNT(e) > 0 FROM Enrollment e WHERE e.student.id = :studentId AND e.classEntity.teacherId = :teacherId")
    boolean existsByStudentIdAndTeacherId(@Param("studentId") Long studentId, @Param("teacherId") Long teacherId);

    @Query("SELECT COUNT(e) > 0 FROM Enrollment e WHERE e.student.id = :studentId AND e.classEntity.id IN :classIds")
    boolean existsByStudentIdAndClassIds(@Param("studentId") Long studentId, @Param("classIds") Collection<Long> classIds);

    @Query("SELECT e FROM Enrollment e WHERE e.student.id IN :studentIds ORDER BY e.enrollDate DESC")
    List<Enrollment> findByStudentIdIn(@Param("studentIds") Collection<Long> studentIds);
}
