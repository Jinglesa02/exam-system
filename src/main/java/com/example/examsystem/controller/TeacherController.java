package com.example.examsystem.controller;

import com.example.examsystem.model.Exam;

import com.example.examsystem.model.ExamAttempt;

import com.example.examsystem.model.Question;

import com.example.examsystem.model.User;

import com.example.examsystem.model.Class;

import com.example.examsystem.model.Subject;

import com.example.examsystem.repository.ClassRepository;

import com.example.examsystem.repository.SubjectRepository;

import com.example.examsystem.service.ExamAttemptService;

import com.example.examsystem.service.ExamService;

import com.example.examsystem.service.UserService;

import org.springframework.stereotype.Controller;

import org.springframework.ui.Model;

import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/teacher")
public class TeacherController {

    private final ExamService examService;
    private final ExamAttemptService attemptService;
    private final UserService userService;
    private final ClassRepository classRepository;
    private final SubjectRepository subjectRepository;

    public TeacherController(
            ExamService examService,
            ExamAttemptService attemptService,
            UserService userService,
            ClassRepository classRepository,
            SubjectRepository subjectRepository) {

        this.examService = examService;
        this.attemptService = attemptService;
        this.userService = userService;
        this.classRepository = classRepository;
        this.subjectRepository = subjectRepository;
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    // =========================
    // TEACHER DASHBOARD
    // =========================

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {

        User teacher = currentUser(principal);

        model.addAttribute(
                "exams",
                examService.getExamsCreatedBy(teacher)
        );

        return "teacher-dashboard";
    }

    // =========================
    // CREATE EXAM FORM
    // =========================

    @GetMapping("/exams/new")
    public String newExamForm(Model model) {

        List<Class> classes = classRepository.findAll();
        List<Subject> subjects = subjectRepository.findAll();

        model.addAttribute("classes", classes);
        model.addAttribute("subjects", subjects);

        return "exam-create";
    }

    // =========================
    // CREATE EXAM
    // =========================

    @PostMapping("/exams/new")
    public String createExam(
            @RequestParam String title,
            @RequestParam String description,
            @RequestParam int durationMinutes,
            @RequestParam Long classId,
            @RequestParam Long subjectId,
            Principal principal) {

        User teacher = currentUser(principal);

        Class examClass = classRepository
                .findById(classId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Class not found"));

        Subject subject = subjectRepository
                .findById(subjectId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Subject not found"));

        Exam exam = examService.createExam(
                title,
                description,
                durationMinutes,
                teacher,
                examClass,
                subject
        );

        return "redirect:/teacher/exams/" + exam.getId();
    }

    // =========================
    // EXAM DETAILS
    // =========================

    @GetMapping("/exams/{id}")
    public String examDetail(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "exam",
                examService.getExam(id)
        );

        return "exam-detail";
    }

    // =========================
    // ADD MCQ QUESTION
    // =========================

    @PostMapping("/exams/{id}/questions/mcq")
    public String addMcq(
            @PathVariable Long id,
            @RequestParam String text,
            @RequestParam String optionA,
            @RequestParam String optionB,
            @RequestParam String optionC,
            @RequestParam String optionD,
            @RequestParam String correctOption,
            @RequestParam int marks) {

        examService.addMcqQuestion(
                id,
                text,
                optionA,
                optionB,
                optionC,
                optionD,
                correctOption,
                marks
        );

        return "redirect:/teacher/exams/" + id;
    }

    // =========================
    // ADD SUBJECTIVE QUESTION
    // =========================

    @PostMapping("/exams/{id}/questions/subjective")
    public String addSubjective(
            @PathVariable Long id,
            @RequestParam String text,
            @RequestParam int marks) {

        examService.addSubjectiveQuestion(
                id,
                text,
                marks
        );

        return "redirect:/teacher/exams/" + id;
    }

    // =========================
    // PUBLISH EXAM
    // =========================

    @PostMapping("/exams/{id}/publish")
    public String publish(
            @PathVariable Long id,
            Model model) {

        try {

            examService.publish(id);

        } catch (IllegalStateException e) {

            model.addAttribute(
                    "error",
                    e.getMessage()
            );

            model.addAttribute(
                    "exam",
                    examService.getExam(id)
            );

            return "exam-detail";
        }

        return "redirect:/teacher/exams/" + id;
    }

    // =========================
    // EXAM RESULTS
    // =========================

    @GetMapping("/exams/{id}/results")
    public String results(
            @PathVariable Long id,
            Model model) {

        Exam exam = examService.getExam(id);

        List<ExamAttempt> attempts =
                attemptService.getAttemptsForExam(exam);

        model.addAttribute("exam", exam);
        model.addAttribute("attempts", attempts);

        return "exam-results";
    }

    // =========================
    // GRADE ATTEMPT
    // =========================

    @GetMapping("/attempts/{id}/grade")
    public String gradeAttemptForm(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "attempt",
                attemptService.getAttempt(id)
        );

        return "grade-attempt";
    }

    // =========================
    // GRADE SUBJECTIVE ANSWER
    // =========================

    @PostMapping("/answers/{answerId}/grade")
    public String gradeAnswer(
            @PathVariable Long answerId,
            @RequestParam int marks,
            @RequestParam Long attemptId) {

        attemptService.gradeSubjectiveAnswer(
                answerId,
                marks
        );

        return "redirect:/teacher/attempts/"
                + attemptId
                + "/grade";
    }
}