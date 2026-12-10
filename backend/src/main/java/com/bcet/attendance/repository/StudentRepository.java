package com.bcet.attendance.repository;

import com.bcet.attendance.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findBySectionOrderBySerialNoAsc(String section);
}