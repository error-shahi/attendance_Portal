package com.bcet.attendance.repository;

import com.bcet.attendance.model.AttendanceRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findByStudentIdAndSubjectOrderByAttendanceDateAsc(Long studentId, String subject);
    Optional<AttendanceRecord> findByStudentIdAndSubjectAndAttendanceDate(Long studentId, String subject, LocalDate date);
}