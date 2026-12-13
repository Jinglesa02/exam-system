package com.example.examsystem.service;

import com.example.examsystem.model.Exam;
import com.example.examsystem.model.Question;
import com.example.examsystem.model.QuestionType;
import com.example.examsystem.model.User;
import com.example.examsystem.model.Class;
import com.example.examsystem.model.Subject;
import com.example.examsystem.repository.ExamRepository;
import com.example.examsystem.repository.QuestionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExamService {

    private final ExamRepository examRepository;
    private final QuestionRepository questionRepository;

    public ExamService(ExamRepository examRepository, QuestionRepository questionRepository) {
        this.examRepository = examRepository;
        this.questionRepository = questionRepository;
    }

    public Exam createExam(String title, String description, int durationMinutes, User creator) {
    Exam exam = new Exam();
    exam.setTitle(title);
    exam.setDescription(description);
    exam.setDurationMinutes(durationMinutes);
    exam.setCreatedBy(creator);
    return examRepository.save(exam);
}

public Exam createExam(String title,
                       String description,
                       int durationMinutes,
                       User creator,
                       Class examClass,
                       Subject subject) {

    Exam exam = new Exam();

    exam.setTitle(title);
    exam.setDescription(description);
    exam.setDurationMinutes(durationMinutes);
    exam.setCreatedBy(creator);
    exam.setExamClass(examClass);
    exam.setSubject(subject);

    return examRepository.save(exam);
}

    public Exam getExam(Long id) {
        return examRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Exam not found: " + id));
    }

    public List<Exam> getExamsCreatedBy(User teacher) {
        return examRepository.findByCreatedBy(teacher);
    }

    public List<Exam> getPublishedExams() {
        return examRepository.findByPublishedTrue();
    }

    public void publish(Long examId) {
        Exam exam = getExam(examId);
        if (exam.getQuestions().isEmpty()) {
            throw new IllegalStateException("Cannot publish an exam with no questions.");
        }
        exam.setPublished(true);
        examRepository.save(exam);
    }

    public Question addMcqQuestion(Long examId, String text, String a, String b, String c, String d,
                                    String correctOption, int marks) {
        Exam exam = getExam(examId);
        Question q = new Question();
        q.setExam(exam);
        q.setQuestionText(text);
        q.setType(QuestionType.MCQ);
        q.setOptionA(a);
        q.setOptionB(b);
        q.setOptionC(c);
        q.setOptionD(d);
        q.setCorrectOption(correctOption.trim().toUpperCase());
        q.setMarks(marks);
        return questionRepository.save(q);
    }

    public Question addSubjectiveQuestion(Long examId, String text, int marks) {
        Exam exam = getExam(examId);
        Question q = new Question();
        q.setExam(exam);
        q.setQuestionText(text);
        q.setType(QuestionType.SUBJECTIVE);
        q.setMarks(marks);
        return questionRepository.save(q);
    }
}
