package com.example.examsystem.service;

import com.example.examsystem.model.*;
import com.example.examsystem.repository.AnswerRepository;
import com.example.examsystem.repository.ExamAttemptRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ExamAttemptService {

    private final ExamAttemptRepository attemptRepository;
    private final AnswerRepository answerRepository;

    public ExamAttemptService(ExamAttemptRepository attemptRepository, AnswerRepository answerRepository) {
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
    }

    /**
     * Starts (or resumes) an exam attempt for a student.
     * Prevents a student from starting the same exam twice.
     */
    public ExamAttempt startAttempt(Exam exam, User student) {
        return attemptRepository.findByStudentAndExam(student, exam)
                .orElseGet(() -> {
                    ExamAttempt attempt = new ExamAttempt();
                    attempt.setExam(exam);
                    attempt.setStudent(student);
                    attempt.setStartedAt(LocalDateTime.now());
                    attempt.setStatus(AttemptStatus.IN_PROGRESS);
                    return attemptRepository.save(attempt);
                });
    }

    public ExamAttempt getAttempt(Long id) {
        return attemptRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Attempt not found: " + id));
    }

    /**
     * Submits the exam: saves answers, auto-grades MCQs, leaves subjective
     * answers ungraded (marksObtained = null) for the teacher to review later.
     *
     * @param responses map of questionId -> student's raw response (option letter or free text)
     */
    public ExamAttempt submitAttempt(Long attemptId, Map<Long, String> responses) {
        ExamAttempt attempt = getAttempt(attemptId);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException("This attempt has already been submitted.");
        }

        int totalAutoGraded = 0;

        for (Question q : attempt.getExam().getQuestions()) {
            String response = responses.get(q.getId());

            Answer answer = new Answer();
            answer.setAttempt(attempt);
            answer.setQuestion(q);
            answer.setResponseText(response);

            if (q.getType() == QuestionType.MCQ) {
                boolean correct = response != null
                        && response.trim().equalsIgnoreCase(q.getCorrectOption());
                answer.setIsCorrect(correct);
                answer.setMarksObtained(correct ? q.getMarks() : 0);
                totalAutoGraded += answer.getMarksObtained();
            }
            // SUBJECTIVE answers are left ungraded until a teacher scores them.

            attempt.getAnswers().add(answer);
        }

        attempt.setSubmittedAt(LocalDateTime.now());
        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setTotalMarksObtained(totalAutoGraded);

        return attemptRepository.save(attempt);
    }

    /** Teacher grades a subjective answer manually. */
    public void gradeSubjectiveAnswer(Long answerId, int marksAwarded) {
        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() -> new IllegalArgumentException("Answer not found: " + answerId));
        answer.setMarksObtained(marksAwarded);
        answer.setIsCorrect(marksAwarded >= answer.getQuestion().getMarks());
        answerRepository.save(answer);

        // Recalculate the attempt's total once all subjective questions are graded
        ExamAttempt attempt = answer.getAttempt();
        boolean allGraded = attempt.getAnswers().stream()
                .allMatch(a -> a.getMarksObtained() != null);
        if (allGraded) {
            int total = attempt.getAnswers().stream()
                    .mapToInt(Answer::getMarksObtained)
                    .sum();
            attempt.setTotalMarksObtained(total);
            attempt.setStatus(AttemptStatus.EVALUATED);
            attemptRepository.save(attempt);
        }
    }

    public List<ExamAttempt> getAttemptsForStudent(User student) {
        return attemptRepository.findByStudent(student);
    }

    public List<ExamAttempt> getAttemptsForExam(Exam exam) {
        return attemptRepository.findByExam(exam);
    }
}
