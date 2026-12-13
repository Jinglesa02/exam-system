package com.example.examsystem.repository;

import com.example.examsystem.model.Exam;
import com.example.examsystem.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExamRepository extends JpaRepository<Exam, Long> {

    List<Exam> findByCreatedBy(User createdBy);

    List<Exam> findByPublishedTrue();

    List<Exam> findByExamClassId(Long classId);

    List<Exam> findByCreatedById(Long teacherId);

    List<Exam> findByExamClassIdAndPublishedTrue(Long classId);
}