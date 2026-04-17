package com.tientien.tntt.repository;

import com.tientien.tntt.entity.ClassAttendanceSummary;
import com.tientien.core.base.BaseRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ClassAttendanceSummaryRepository extends BaseRepository<ClassAttendanceSummary> {

    Optional<ClassAttendanceSummary> findByClassEntityIdAndAttendanceDate(Long classId, java.time.LocalDate attendanceDate);
}
