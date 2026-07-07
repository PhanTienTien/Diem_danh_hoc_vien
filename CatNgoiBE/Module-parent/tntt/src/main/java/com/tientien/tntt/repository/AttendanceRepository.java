package com.tientien.tntt.repository;

import com.tientien.tntt.entity.Attendance;
import com.tientien.tntt.entity.Attendance.AttendanceStatus;
import com.tientien.core.base.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends BaseRepository<Attendance> {
    
    Optional<Attendance> findByStudentIdAndAttendanceDate(Long studentId, LocalDate attendanceDate);
    
    List<Attendance> findByStudentId(Long studentId);
    
    @Query("SELECT a FROM Attendance a JOIN FETCH a.student WHERE a.attendanceDate = :date")
    List<Attendance> findByAttendanceDate(@Param("date") LocalDate date);
    
    List<Attendance> findByStudentIdAndAttendanceDateBetween(Long studentId, LocalDate startDate, LocalDate endDate);
    
    List<Attendance> findByAttendanceDateBetween(LocalDate startDate, LocalDate endDate);
    
    @Query(value = "SELECT a FROM Attendance a JOIN FETCH a.student WHERE " +
                  "(:studentId IS NULL OR a.student.id = :studentId) AND " +
                  "(:startDate IS NULL OR a.attendanceDate >= :startDate) AND " +
                  "(:endDate IS NULL OR a.attendanceDate <= :endDate) AND " +
                  "(:status IS NULL OR a.status = :status)",
           countQuery = "SELECT COUNT(a) FROM Attendance a WHERE " +
                        "(:studentId IS NULL OR a.student.id = :studentId) AND " +
                        "(:startDate IS NULL OR a.attendanceDate >= :startDate) AND " +
                        "(:endDate IS NULL OR a.attendanceDate <= :endDate) AND " +
                        "(:status IS NULL OR a.status = :status)")
    Page<Attendance> searchAttendance(@Param("studentId") Long studentId,
                                     @Param("startDate") LocalDate startDate,
                                     @Param("endDate") LocalDate endDate,
                                     @Param("status") AttendanceStatus status,
                                     Pageable pageable);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.status = :status AND a.attendanceDate BETWEEN :startDate AND :endDate")
    long countAttendanceByStatus(@Param("studentId") Long studentId,
                                @Param("status") AttendanceStatus status,
                                @Param("startDate") LocalDate startDate,
                                @Param("endDate") LocalDate endDate);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.attendanceDate = :date AND a.status = :status")
    long countByDateAndStatus(@Param("date") LocalDate date, @Param("status") AttendanceStatus status);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.attendanceDate BETWEEN :startDate AND :endDate")
    long countTotalSessions(@Param("studentId") Long studentId, 
                           @Param("startDate") LocalDate startDate, 
                           @Param("endDate") LocalDate endDate);
    
    // PRESENT + LATE only — matches the canonical rate formula (see CLAUDE.md /
    // attendance_logic.md and ReportServiceImpl.calculateWeeklyAttendance /
    // buildRankingData). EXCUSED must not count as attended here, otherwise this
    // endpoint's "Đi học/Tổng" disagrees with the ranking tables for the same student.
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.student.id = :studentId AND a.status IN ('PRESENT', 'LATE') AND a.attendanceDate BETWEEN :startDate AND :endDate")
    long countAttendedSessions(@Param("studentId") Long studentId,
                               @Param("startDate") LocalDate startDate,
                               @Param("endDate") LocalDate endDate);
    
}
