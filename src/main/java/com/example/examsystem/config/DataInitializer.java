package com.example.examsystem.config;

import com.example.examsystem.model.Class;
import com.example.examsystem.model.Program;
import com.example.examsystem.model.Role;
import com.example.examsystem.model.Subject;
import com.example.examsystem.repository.ClassRepository;
import com.example.examsystem.repository.ProgramRepository;
import com.example.examsystem.repository.SubjectRepository;
import com.example.examsystem.repository.UserRepository;
import com.example.examsystem.service.UserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Initializes the basic institution data when the application starts.
 *
 * Creates:
 * - Default admin account
 * - B.Tech and MBA programs
 * - B.Tech classes for Years 1-4 and CSE/ECE/EEE
 * - MBA classes for Years 1-2
 * - Basic subject catalog
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final UserService userService;
    private final ProgramRepository programRepository;
    private final ClassRepository classRepository;
    private final SubjectRepository subjectRepository;

    public DataInitializer(
            UserRepository userRepository,
            UserService userService,
            ProgramRepository programRepository,
            ClassRepository classRepository,
            SubjectRepository subjectRepository) {

        this.userRepository = userRepository;
        this.userService = userService;
        this.programRepository = programRepository;
        this.classRepository = classRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public void run(String... args) {

        // ==========================================
        // DEFAULT ADMIN
        // ==========================================

        if (!userRepository.existsByEmail("admin@examsystem.com")) {

            userService.register(
                    "System Admin",
                    "admin@examsystem.com",
                    "admin123",
                    Role.ADMIN
            );

            System.out.println(
                    ">>> Default admin created: admin@examsystem.com / admin123"
            );
        }


        // ==========================================
        // PROGRAMS
        // ==========================================

        Program btech = createProgramIfNotExists("B.Tech");
        Program mba = createProgramIfNotExists("MBA");


        // ==========================================
        // B.TECH CLASSES
        // ==========================================

        for (int year = 1; year <= 4; year++) {

            createClassIfNotExists(btech, year, "CSE");
            createClassIfNotExists(btech, year, "ECE");
            createClassIfNotExists(btech, year, "EEE");
        }


        // ==========================================
        // MBA CLASSES
        // ==========================================

        createClassIfNotExists(mba, 1, "MBA");
        createClassIfNotExists(mba, 2, "MBA");


        // ==========================================
        // SUBJECTS
        // ==========================================

        createSubjectIfNotExists("Programming");
        createSubjectIfNotExists("Data Structures");
        createSubjectIfNotExists("Database Management Systems");
        createSubjectIfNotExists("Operating Systems");
        createSubjectIfNotExists("Computer Networks");
        createSubjectIfNotExists("Software Engineering");
        createSubjectIfNotExists("Computer Organization");
        createSubjectIfNotExists("Web Technologies");
        createSubjectIfNotExists("Artificial Intelligence");
        createSubjectIfNotExists("Machine Learning");
        createSubjectIfNotExists("Mathematics");
        createSubjectIfNotExists("Digital Logic");
        createSubjectIfNotExists("Electronics");
        createSubjectIfNotExists("Communication Systems");
        createSubjectIfNotExists("Business Management");
        createSubjectIfNotExists("Marketing Management");
        createSubjectIfNotExists("Financial Management");
        createSubjectIfNotExists("Human Resource Management");
        createSubjectIfNotExists("Business Analytics");

        System.out.println(
                ">>> Institution programs, classes and subjects initialized."
        );
    }


    // ==========================================
    // CREATE PROGRAM
    // ==========================================

    private Program createProgramIfNotExists(String name) {

        return programRepository
                .findByName(name)
                .orElseGet(() -> {

                    Program program = new Program(name);

                    return programRepository.save(program);
                });
    }


    // ==========================================
    // CREATE CLASS
    // ==========================================

    private void createClassIfNotExists(
            Program program,
            int year,
            String branch) {

        boolean exists = classRepository
                .findByProgramId(program.getId())
                .stream()
                .anyMatch(existingClass ->
                        existingClass.getYear() == year
                                && existingClass.getBranch().equalsIgnoreCase(branch)
                );

        if (!exists) {

            Class newClass = new Class(
                    program,
                    year,
                    branch
            );

            classRepository.save(newClass);
        }
    }


    // ==========================================
    // CREATE SUBJECT
    // ==========================================

    private Subject createSubjectIfNotExists(String name) {

        return subjectRepository
                .findByName(name)
                .orElseGet(() -> {

                    Subject subject = new Subject(name);

                    return subjectRepository.save(subject);
                });
    }
}