package com.bcet.attendance.repository;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bcet.attendance.model.AttendanceRecord;

public interface AttendanceRepository extends JpaRepository<AttendanceRecord, Long> {
    List<AttendanceRecord> findByStudentIdAndSubjectOrderByDateAsc(Long studentId, String subject);
    List<AttendanceRecord> findByStudentSectionAndSubjectAndDate(String section, String subject, LocalDate date);
    void deleteByStudentSectionAndSubjectAndDate(String section, String subject, LocalDate date);
}