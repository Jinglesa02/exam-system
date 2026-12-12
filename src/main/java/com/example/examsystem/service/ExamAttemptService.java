package com.example.examsystem.service;

import com.example.examsystem.model.*;
import com.example.examsystem.repository.AnswerRepository;
import com.example.examsystem.repository.ExamAttemptRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class ExamAttemptService {

    private final ExamAttemptRepository attemptRepository;
    private final AnswerRepository answerRepository;

    public ExamAttemptService(ExamAttemptRepository attemptRepository,
                              AnswerRepository answerRepository) {
        this.attemptRepository = attemptRepository;
        this.answerRepository = answerRepository;
    }

    /**
     * Starts or resumes an exam attempt.
     *
     * If an IN_PROGRESS attempt already exists, it is resumed only if
     * the exam time has not expired.
     */
    @Transactional
    public ExamAttempt startAttempt(Exam exam, User student) {

        return attemptRepository.findByStudentAndExam(student, exam)
                .map(existingAttempt -> {

                    // If already submitted/evaluated, return the old attempt.
                    if (existingAttempt.getStatus() != AttemptStatus.IN_PROGRESS) {
                        return existingAttempt;
                    }

                    // Check whether the existing attempt has expired.
                    LocalDateTime endTime = existingAttempt.getStartedAt()
                            .plusMinutes(exam.getDurationMinutes());

                    if (LocalDateTime.now(Clock.systemUTC()).isAfter(endTime)) {

                        existingAttempt.setSubmittedAt(endTime);
                        existingAttempt.setStatus(AttemptStatus.SUBMITTED);
                        existingAttempt.setTotalMarksObtained(0);

                        return attemptRepository.save(existingAttempt);
                    }

                    // Time is still remaining, so resume the attempt.
                    return existingAttempt;
                })
                .orElseGet(() -> {

                    ExamAttempt attempt = new ExamAttempt();

                    attempt.setExam(exam);
                    attempt.setStudent(student);
                    attempt.setStartedAt(LocalDateTime.now(Clock.systemUTC()));
                    attempt.setStatus(AttemptStatus.IN_PROGRESS);
                    attempt.setTotalMarksObtained(0);

                    return attemptRepository.save(attempt);
                });
    }

    public ExamAttempt getAttempt(Long id) {
        return attemptRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Attempt not found: " + id));
    }

    /**
     * Saves a student's answers while the exam is in progress.
     *
     * This is used for auto-save so that answers are not lost
     * if the student refreshes the page.
     */
    @Transactional
    public void saveAnswers(Long attemptId, Map<Long, String> responses) {

        ExamAttempt attempt = getAttempt(attemptId);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "This attempt is no longer in progress.");
        }

        Exam exam = attempt.getExam();

        for (Question q : exam.getQuestions()) {

            String response = responses.get(q.getId());

            Answer answer = attempt.getAnswers()
                    .stream()
                    .filter(a -> a.getQuestion().getId().equals(q.getId()))
                    .findFirst()
                    .orElseGet(() -> {

                        Answer newAnswer = new Answer();

                        newAnswer.setAttempt(attempt);
                        newAnswer.setQuestion(q);

                        attempt.getAnswers().add(newAnswer);

                        return newAnswer;
                    });

            answer.setResponseText(response);
        }

        attemptRepository.save(attempt);
    }

    /**
     * Submits the exam.
     *
     * Answers are saved and MCQs are automatically graded.
     * Subjective questions remain for teacher evaluation.
     */
    @Transactional
    public ExamAttempt submitAttempt(Long attemptId, Map<Long, String> responses) {

        ExamAttempt attempt = getAttempt(attemptId);

        if (attempt.getStatus() != AttemptStatus.IN_PROGRESS) {
            throw new IllegalStateException(
                    "This attempt has already been submitted.");
        }

        Exam exam = attempt.getExam();

        // Check whether the exam time has expired.
        LocalDateTime endTime = attempt.getStartedAt()
                .plusMinutes(exam.getDurationMinutes());

        boolean timeExpired =
                LocalDateTime.now(Clock.systemUTC()).isAfter(endTime);

        int totalAutoGraded = 0;

        // Prevent duplicate answers if submission happens again.
        attempt.getAnswers().clear();

        for (Question q : exam.getQuestions()) {

            String response = responses.get(q.getId());

            Answer answer = new Answer();

            answer.setAttempt(attempt);
            answer.setQuestion(q);
            answer.setResponseText(response);

            if (q.getType() == QuestionType.MCQ) {

                boolean correct = response != null
                        && response.trim()
                        .equalsIgnoreCase(q.getCorrectOption());

                answer.setIsCorrect(correct);

                int marks = correct ? q.getMarks() : 0;

                answer.setMarksObtained(marks);

                totalAutoGraded += marks;
            }

            attempt.getAnswers().add(answer);
        }

        attempt.setSubmittedAt(
                timeExpired ? endTime : LocalDateTime.now(Clock.systemUTC())
        );

        attempt.setStatus(AttemptStatus.SUBMITTED);
        attempt.setTotalMarksObtained(totalAutoGraded);

        return attemptRepository.save(attempt);
    }

    /**
     * Teacher grades a subjective answer manually.
     */
    @Transactional
    public void gradeSubjectiveAnswer(Long answerId, int marksAwarded) {

        Answer answer = answerRepository.findById(answerId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Answer not found: " + answerId));

        answer.setMarksObtained(marksAwarded);

        answer.setIsCorrect(
                marksAwarded >= answer.getQuestion().getMarks()
        );

        answerRepository.save(answer);

        ExamAttempt attempt = answer.getAttempt();

        boolean allGraded = attempt.getAnswers()
                .stream()
                .allMatch(a -> a.getMarksObtained() != null);

        if (allGraded) {

            int total = attempt.getAnswers()
                    .stream()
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