package com.example.examsystem.model;

import jakarta.persistence.*;

@Entity
@Table(name = "teacher_assignments")
public class TeacherAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "teacher_id", nullable = false)
    private User teacher;

    @ManyToOne
    @JoinColumn(name = "class_id", nullable = false)
    private Class teacherClass;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    public TeacherAssignment() {
    }

    public TeacherAssignment(User teacher, Class teacherClass, Subject subject) {
        this.teacher = teacher;
        this.teacherClass = teacherClass;
        this.subject = subject;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getTeacher() {
        return teacher;
    }

    public void setTeacher(User teacher) {
        this.teacher = teacher;
    }

    public Class getTeacherClass() {
        return teacherClass;
    }

    public void setTeacherClass(Class teacherClass) {
        this.teacherClass = teacherClass;
    }

    public Subject getSubject() {
        return subject;
    }

    public void setSubject(Subject subject) {
        this.subject = subject;
    }
}