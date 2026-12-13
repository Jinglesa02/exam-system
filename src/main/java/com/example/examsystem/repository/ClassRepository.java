package com.example.examsystem.repository;

import com.example.examsystem.model.Class;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClassRepository extends JpaRepository<Class, Long> {

    List<Class> findByProgramId(Long programId);
}