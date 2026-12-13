package com.example.examsystem.repository;

import com.example.examsystem.model.TeacherAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TeacherAssignmentRepository
        extends JpaRepository<TeacherAssignment, Long> {

    List<TeacherAssignment> findByTeacherId(Long teacherId);

    List<TeacherAssignment> findByTeacherIdAndTeacherClassId(
            Long teacherId,
            Long classId
    );

    boolean existsByTeacherIdAndTeacherClassIdAndSubjectId(
            Long teacherId,
            Long classId,
            Long subjectId
    );
}