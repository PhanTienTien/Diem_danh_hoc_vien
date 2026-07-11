ALTER TABLE class_attendance_summary
    ADD COLUMN excused_count INT NOT NULL DEFAULT 0 AFTER absent_count;
