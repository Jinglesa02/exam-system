package com.example.examsystem.repository;

import com.example.examsystem.model.StudentEnrollment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudentEnrollmentRepository
        extends JpaRepository<StudentEnrollment, Long> {

    Optional<StudentEnrollment> findByStudentId(Long studentId);
}