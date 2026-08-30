package com.example.examsystem.controller;

import com.example.examsystem.model.*;
import com.example.examsystem.service.ExamAttemptService;
import com.example.examsystem.service.ExamService;
import com.example.examsystem.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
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

    public TeacherController(ExamService examService, ExamAttemptService attemptService, UserService userService) {
        this.examService = examService;
        this.attemptService = attemptService;
        this.userService = userService;
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        User teacher = currentUser(principal);
        model.addAttribute("exams", examService.getExamsCreatedBy(teacher));
        return "teacher-dashboard";
    }

    @GetMapping("/exams/new")
    public String newExamForm() {
        return "exam-create";
    }

    @PostMapping("/exams/new")
    public String createExam(@RequestParam String title,
                              @RequestParam String description,
                              @RequestParam int durationMinutes,
                              Principal principal) {
        Exam exam = examService.createExam(title, description, durationMinutes, currentUser(principal));
        return "redirect:/teacher/exams/" + exam.getId();
    }

    @GetMapping("/exams/{id}")
    public String examDetail(@PathVariable Long id, Model model) {
        model.addAttribute("exam", examService.getExam(id));
        return "exam-detail";
    }

    @PostMapping("/exams/{id}/questions/mcq")
    public String addMcq(@PathVariable Long id,
                          @RequestParam String text,
                          @RequestParam String optionA,
                          @RequestParam String optionB,
                          @RequestParam String optionC,
                          @RequestParam String optionD,
                          @RequestParam String correctOption,
                          @RequestParam int marks) {
        examService.addMcqQuestion(id, text, optionA, optionB, optionC, optionD, correctOption, marks);
        return "redirect:/teacher/exams/" + id;
    }

    @PostMapping("/exams/{id}/questions/subjective")
    public String addSubjective(@PathVariable Long id,
                                 @RequestParam String text,
                                 @RequestParam int marks) {
        examService.addSubjectiveQuestion(id, text, marks);
        return "redirect:/teacher/exams/" + id;
    }

    @PostMapping("/exams/{id}/publish")
    public String publish(@PathVariable Long id, Model model) {
        try {
            examService.publish(id);
        } catch (IllegalStateException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("exam", examService.getExam(id));
            return "exam-detail";
        }
        return "redirect:/teacher/exams/" + id;
    }

    @GetMapping("/exams/{id}/results")
    public String results(@PathVariable Long id, Model model) {
        Exam exam = examService.getExam(id);
        List<ExamAttempt> attempts = attemptService.getAttemptsForExam(exam);
        model.addAttribute("exam", exam);
        model.addAttribute("attempts", attempts);
        return "exam-results";
    }

    @GetMapping("/attempts/{id}/grade")
    public String gradeAttemptForm(@PathVariable Long id, Model model) {
        model.addAttribute("attempt", attemptService.getAttempt(id));
        return "grade-attempt";
    }

    @PostMapping("/answers/{answerId}/grade")
    public String gradeAnswer(@PathVariable Long answerId,
                               @RequestParam int marks,
                               @RequestParam Long attemptId) {
        attemptService.gradeSubjectiveAnswer(answerId, marks);
        return "redirect:/teacher/attempts/" + attemptId + "/grade";
    }
}
