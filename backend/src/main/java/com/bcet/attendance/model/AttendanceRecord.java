package com.bcet.attendance.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "attendance_records", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"student_id", "subject", "attendanceDate"})
})
public class AttendanceRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(nullable = false)
    private String subject;

    @Column(nullable = false)
    private LocalDate attendanceDate;

    @Column(nullable = false)
    private boolean present;

    public AttendanceRecord() {}

    public AttendanceRecord(Student student, String subject, LocalDate attendanceDate, boolean present) {
        this.student = student;
        this.subject = subject;
        this.attendanceDate = attendanceDate;
        this.present = present;
    }

    public Long getId() { return id; }
    public Student getStudent() { return student; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public LocalDate getAttendanceDate() { return attendanceDate; }
    public boolean isPresent() { return present; }
    public void setPresent(boolean present) { this.present = present; }
}