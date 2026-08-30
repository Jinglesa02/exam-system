package com.example.examsystem.repository;

import com.example.examsystem.model.Exam;
import com.example.examsystem.model.ExamAttempt;
import com.example.examsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    Optional<ExamAttempt> findByStudentAndExam(User student, Exam exam);
    List<ExamAttempt> findByStudent(User student);
    List<ExamAttempt> findByExam(Exam exam);
}
