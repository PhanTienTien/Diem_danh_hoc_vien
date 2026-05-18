package com.tientien.tntt.repository;

import com.tientien.tntt.entity.Class;
import com.tientien.core.base.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRepository extends BaseRepository<Class> {
    
    Optional<Class> findByClassNameAndAcademicYear(String className, String academicYear);

    List<Class> findByClassName(String className);
    
    List<Class> findByAcademicYear(String academicYear);
    
    List<Class> findByGradeLevelAndAcademicYear(Integer gradeLevel, String academicYear);

    List<Class> findByTeacherId(Long teacherId);
    
    @Query("SELECT c FROM Class c WHERE " +
           "(:academicYear IS NULL OR c.academicYear = :academicYear) AND " +
           "(:gradeLevel IS NULL OR c.gradeLevel = :gradeLevel) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(c.className) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Class> searchClasses(@Param("academicYear") String academicYear,
                              @Param("gradeLevel") Integer gradeLevel,
                              @Param("keyword") String keyword,
                              Pageable pageable);

    @Query("SELECT c FROM Class c WHERE c.teacherId = :teacherId AND " +
           "(:academicYear IS NULL OR c.academicYear = :academicYear) AND " +
           "(:gradeLevel IS NULL OR c.gradeLevel = :gradeLevel) AND " +
           "(:keyword IS NULL OR :keyword = '' OR " +
           "LOWER(c.className) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Class> searchClassesByTeacherId(@Param("teacherId") Long teacherId,
                                         @Param("academicYear") String academicYear,
                                         @Param("gradeLevel") Integer gradeLevel,
                                         @Param("keyword") String keyword,
                                         Pageable pageable);
    
    List<Class> findByLeaderGlvId(Long leaderGlvId);
}
