package com.example.examsystem.controller;

import com.example.examsystem.model.Exam;
import com.example.examsystem.model.ExamAttempt;
import com.example.examsystem.model.User;
import com.example.examsystem.service.ExamAttemptService;
import com.example.examsystem.service.ExamService;
import com.example.examsystem.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/student")
public class StudentController {

    private final ExamService examService;
    private final ExamAttemptService attemptService;
    private final UserService userService;

    public StudentController(ExamService examService,
                             ExamAttemptService attemptService,
                             UserService userService) {
        this.examService = examService;
        this.attemptService = attemptService;
        this.userService = userService;
    }

    private User currentUser(Principal principal) {
        return userService.getByEmail(principal.getName());
    }

    @GetMapping("/dashboard")
    public String dashboard(Principal principal, Model model) {
        model.addAttribute("exams", examService.getPublishedExams());
        model.addAttribute(
                "myAttempts",
                attemptService.getAttemptsForStudent(currentUser(principal))
        );

        return "student-dashboard";
    }

    /**
     * Starts the exam (or resumes it) and shows the question paper
     * with a countdown timer.
     */
    @GetMapping("/exams/{id}/take")
    public String takeExam(@PathVariable Long id,
                           Principal principal,
                           Model model) {

        Exam exam = examService.getExam(id);

        ExamAttempt attempt =
                attemptService.startAttempt(
                        exam,
                        currentUser(principal)
                );

        if (attempt.getStatus()
                != com.example.examsystem.model.AttemptStatus.IN_PROGRESS) {

            return "redirect:/student/attempts/"
                    + attempt.getId()
                    + "/result";
        }

        model.addAttribute("exam", exam);
        model.addAttribute("attempt", attempt);
        model.addAttribute("startedAtEpochMillis",
                attempt.getStartedAt().toInstant(ZoneOffset.UTC).toEpochMilli());

        return "exam-take";
    }

    /**
     * Auto-saves the student's answers while the exam is in progress.
     *
     * This endpoint is called by JavaScript from exam-take.html.
     */
    @PostMapping("/attempts/{id}/save")
    @ResponseBody
    public String saveAnswers(@PathVariable Long id,
                              HttpServletRequest request) {

        Exam exam = attemptService.getAttempt(id).getExam();

        Map<Long, String> responses = new HashMap<>();

        for (var question : exam.getQuestions()) {

            String value =
                    request.getParameter(
                            "q_" + question.getId()
                    );

            if (value != null) {
                responses.put(
                        question.getId(),
                        value
                );
            }
        }

        attemptService.saveAnswers(id, responses);

        return "saved";
    }

    /**
     * Handles both manual submission and the timer's auto-submit.
     */
    @PostMapping("/attempts/{id}/submit")
    public String submitExam(@PathVariable Long id,
                             HttpServletRequest request) {

        Exam exam =
                attemptService.getAttempt(id).getExam();

        Map<Long, String> responses = new HashMap<>();

        for (var question : exam.getQuestions()) {

            String value =
                    request.getParameter(
                            "q_" + question.getId()
                    );

            if (value != null) {
                responses.put(
                        question.getId(),
                        value
                );
            }
        }

        attemptService.submitAttempt(
                id,
                responses
        );

        return "redirect:/student/attempts/"
                + id
                + "/result";
    }

    @GetMapping("/attempts/{id}/result")
    public String result(@PathVariable Long id,
                         Model model) {

        model.addAttribute(
                "attempt",
                attemptService.getAttempt(id)
        );

        return "exam-result";
    }
}