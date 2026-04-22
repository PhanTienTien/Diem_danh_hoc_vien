package com.tientien.tntt.repository;

import com.tientien.tntt.entity.AttendanceWarning;
import com.tientien.common.enums.WarningLevel;
import com.tientien.core.base.BaseRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceWarningRepository extends BaseRepository<AttendanceWarning> {

    List<AttendanceWarning> findByStudentId(Long studentId);

    List<AttendanceWarning> findByStudentIdAndAcknowledged(Long studentId, Boolean acknowledged);

    List<AttendanceWarning> findByLevel(WarningLevel level);

    List<AttendanceWarning> findByAcknowledged(Boolean acknowledged);

    List<AttendanceWarning> findByWarningDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT aw FROM AttendanceWarning aw WHERE aw.student.id = :studentId AND aw.level = :level AND aw.warningDate >= :startDate")
    List<AttendanceWarning> findRecentWarningsByStudentAndLevel(@Param("studentId") Long studentId,
                                                               @Param("level") WarningLevel level,
                                                               @Param("startDate") LocalDate startDate);

    @Query("SELECT COUNT(aw) FROM AttendanceWarning aw WHERE aw.student.id = :studentId AND aw.level = :level AND aw.warningDate >= :startDate AND aw.warningDate <= :endDate")
    long countWarningsByStudentAndLevelInPeriod(@Param("studentId") Long studentId,
                                                 @Param("level") WarningLevel level,
                                                 @Param("startDate") LocalDate startDate,
                                                 @Param("endDate") LocalDate endDate);

    @Query("SELECT aw FROM AttendanceWarning aw WHERE aw.student.id = :studentId AND aw.level = :level AND aw.warningDate = :date")
    Optional<AttendanceWarning> findByStudentAndLevelAndDate(@Param("studentId") Long studentId,
                                                            @Param("level") WarningLevel level,
                                                            @Param("date") LocalDate date);

    @Query("SELECT aw FROM AttendanceWarning aw WHERE aw.acknowledged = false ORDER BY aw.createdAt DESC")
    List<AttendanceWarning> findAllUnacknowledged();

    @Query("SELECT COUNT(aw) FROM AttendanceWarning aw WHERE aw.acknowledged = false")
    long countUnacknowledged();
}
