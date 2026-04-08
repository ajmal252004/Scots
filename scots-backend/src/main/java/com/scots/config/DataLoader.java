package com.scots.config;

import com.scots.entity.*;
import com.scots.enums.*;
import com.scots.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
public class DataLoader implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataLoader.class);

    private final UserRepository userRepository;
    private final CompanyRepository companyRepository;
    private final RoundRepository roundRepository;
    private final ApplicationRepository applicationRepository;
    private final ApplicationRoundRepository applicationRoundRepository;
    private final PasswordEncoder passwordEncoder;

    public DataLoader(UserRepository userRepository,
                      CompanyRepository companyRepository,
                      RoundRepository roundRepository,
                      ApplicationRepository applicationRepository,
                      ApplicationRoundRepository applicationRoundRepository,
                      PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.companyRepository = companyRepository;
        this.roundRepository = roundRepository;
        this.applicationRepository = applicationRepository;
        this.applicationRoundRepository = applicationRoundRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("Database already seeded, skipping...");
            return;
        }

        log.info("Seeding database with sample data...");
        String encodedPassword = passwordEncoder.encode("ajmal123");

        // === PRINCIPAL ===
        User principal = userRepository.save(User.builder()
                .username("principal").email("principal@scots.com")
                .password(encodedPassword).fullName("Ajmal Principal")
                .role(Role.PRINCIPAL).build());

        // === PLACEMENT OFFICER ===
        User placementOfficer = userRepository.save(User.builder()
                .username("placement_officer").email("placement@scots.com")
                .password(encodedPassword).fullName("Ajmal Placement Officer")
                .role(Role.PLACEMENT_OFFICER).build());

        // === HODs ===
        User hodCSE = userRepository.save(User.builder()
                .username("hod_cse").email("hod.cse@scots.com")
                .password(encodedPassword).fullName("Ajmal HOD CSE")
                .role(Role.HOD).department("CSE").createdBy(principal).build());

        User hodEC = userRepository.save(User.builder()
                .username("hod_ec").email("hod.ec@scots.com")
                .password(encodedPassword).fullName("Ajmal HOD EC")
                .role(Role.HOD).department("EC").createdBy(principal).build());

        // === FACULTY ===
        User facultyCSE = userRepository.save(User.builder()
                .username("faculty_cse").email("faculty.cse@scots.com")
                .password(encodedPassword).fullName("Ajmal Faculty CSE A")
                .role(Role.FACULTY).department("CSE").className("CSE-A").createdBy(hodCSE).build());

        User facultyEC = userRepository.save(User.builder()
                .username("faculty_ec").email("faculty.ec@scots.com")
                .password(encodedPassword).fullName("Ajmal Faculty EC A")
                .role(Role.FACULTY).department("EC").className("EC-A").createdBy(hodEC).build());

        // === STUDENTS ===
        User student1 = userRepository.save(User.builder()
                .username("student1").email("student1@scots.com")
                .password(encodedPassword).fullName("Ajmal Student 1")
                .role(Role.STUDENT).department("CSE").className("CSE-A").createdBy(facultyCSE).build());

        User student2 = userRepository.save(User.builder()
                .username("student2").email("student2@scots.com")
                .password(encodedPassword).fullName("Ajmal Student 2")
                .role(Role.STUDENT).department("CSE").className("CSE-A").createdBy(facultyCSE).build());

        User student3 = userRepository.save(User.builder()
                .username("student3").email("student3@scots.com")
                .password(encodedPassword).fullName("Ajmal Student 3")
                .role(Role.STUDENT).department("CSE").className("CSE-B").createdBy(hodCSE).build());

        User student4 = userRepository.save(User.builder()
                .username("student4").email("student4@scots.com")
                .password(encodedPassword).fullName("Ajmal Student 4")
                .role(Role.STUDENT).department("EC").className("EC-A").createdBy(facultyEC).build());

        User student5 = userRepository.save(User.builder()
                .username("student5").email("student5@scots.com")
                .password(encodedPassword).fullName("Ajmal Student 5")
                .role(Role.STUDENT).department("EC").className("EC-A").createdBy(facultyEC).build());

        // === COMPANIES (created by Placement Officer) ===
        Company google = companyRepository.save(Company.builder()
                .name("Google").roleOffered("Software Engineer")
                .packageLpa(45.0).eligibilityCriteria("CGPA >= 8.0, No backlogs")
                .visitDate(LocalDate.now().plusDays(15)).status(CompanyStatus.UPCOMING)
                .createdBy(placementOfficer).build());

        Company microsoft = companyRepository.save(Company.builder()
                .name("Microsoft").roleOffered("SDE Intern")
                .packageLpa(38.0).eligibilityCriteria("CGPA >= 7.5, CSE/EC students")
                .visitDate(LocalDate.now().minusDays(5)).status(CompanyStatus.ONGOING)
                .createdBy(placementOfficer).build());

        Company infosys = companyRepository.save(Company.builder()
                .name("Infosys").roleOffered("Systems Engineer")
                .packageLpa(6.5).eligibilityCriteria("CGPA >= 6.0")
                .visitDate(LocalDate.now().minusDays(30)).status(CompanyStatus.COMPLETED)
                .createdBy(placementOfficer).build());

        Company amazon = companyRepository.save(Company.builder()
                .name("Amazon").roleOffered("SDE-1")
                .packageLpa(32.0).eligibilityCriteria("CGPA >= 7.0, CSE/EC/ME students")
                .visitDate(LocalDate.now().plusDays(30)).status(CompanyStatus.UPCOMING)
                .createdBy(placementOfficer).build());

        // === ROUNDS ===
        Round googleR1 = roundRepository.save(Round.builder()
                .company(google).roundName("Online Assessment").roundOrder(1)
                .description("Aptitude + Coding (2 questions)").build());
        Round googleR2 = roundRepository.save(Round.builder()
                .company(google).roundName("Technical Interview 1").roundOrder(2)
                .description("DSA and problem solving").build());
        Round googleR3 = roundRepository.save(Round.builder()
                .company(google).roundName("Technical Interview 2").roundOrder(3)
                .description("System design basics").build());
        Round googleR4 = roundRepository.save(Round.builder()
                .company(google).roundName("HR Interview").roundOrder(4)
                .description("Behavioral and cultural fit").build());

        Round msR1 = roundRepository.save(Round.builder()
                .company(microsoft).roundName("Aptitude Test").roundOrder(1)
                .description("Quantitative + Logical Reasoning").build());
        Round msR2 = roundRepository.save(Round.builder()
                .company(microsoft).roundName("Technical Round").roundOrder(2)
                .description("Coding + CS fundamentals").build());
        Round msR3 = roundRepository.save(Round.builder()
                .company(microsoft).roundName("HR Round").roundOrder(3)
                .description("Final interview").build());

        Round infR1 = roundRepository.save(Round.builder()
                .company(infosys).roundName("Online Test").roundOrder(1)
                .description("Aptitude + English + Coding").build());
        Round infR2 = roundRepository.save(Round.builder()
                .company(infosys).roundName("Interview").roundOrder(2)
                .description("Technical + HR combined").build());

        // === APPLICATIONS ===
        // Microsoft - ongoing
        Application app1 = applicationRepository.save(Application.builder()
                .student(student1).company(microsoft).status(ApplicationStatus.IN_PROGRESS)
                .currentRound(msR2).appliedAt(LocalDateTime.now().minusDays(5)).build());
        applicationRoundRepository.save(ApplicationRound.builder()
                .application(app1).round(msR1).result(RoundResult.PASSED)
                .remarks("Scored 85/100").evaluatedAt(LocalDateTime.now().minusDays(3)).build());

        Application app2 = applicationRepository.save(Application.builder()
                .student(student2).company(microsoft).status(ApplicationStatus.IN_PROGRESS)
                .currentRound(msR2).appliedAt(LocalDateTime.now().minusDays(5)).build());
        applicationRoundRepository.save(ApplicationRound.builder()
                .application(app2).round(msR1).result(RoundResult.PASSED)
                .remarks("Scored 78/100").evaluatedAt(LocalDateTime.now().minusDays(3)).build());

        Application app3 = applicationRepository.save(Application.builder()
                .student(student4).company(microsoft).status(ApplicationStatus.REJECTED)
                .appliedAt(LocalDateTime.now().minusDays(5)).build());
        applicationRoundRepository.save(ApplicationRound.builder()
                .application(app3).round(msR1).result(RoundResult.FAILED)
                .remarks("Below cutoff").evaluatedAt(LocalDateTime.now().minusDays(3)).build());

        // Infosys - completed
        Application app4 = applicationRepository.save(Application.builder()
                .student(student1).company(infosys).status(ApplicationStatus.SELECTED)
                .appliedAt(LocalDateTime.now().minusDays(30)).build());
        applicationRoundRepository.save(ApplicationRound.builder()
                .application(app4).round(infR1).result(RoundResult.PASSED)
                .evaluatedAt(LocalDateTime.now().minusDays(28)).build());
        applicationRoundRepository.save(ApplicationRound.builder()
                .application(app4).round(infR2).result(RoundResult.PASSED)
                .remarks("Excellent communication").evaluatedAt(LocalDateTime.now().minusDays(25)).build());

        Application app5 = applicationRepository.save(Application.builder()
                .student(student3).company(infosys).status(ApplicationStatus.SELECTED)
                .appliedAt(LocalDateTime.now().minusDays(30)).build());

        Application app6 = applicationRepository.save(Application.builder()
                .student(student5).company(infosys).status(ApplicationStatus.SELECTED)
                .appliedAt(LocalDateTime.now().minusDays(30)).build());

        Application app7 = applicationRepository.save(Application.builder()
                .student(student4).company(infosys).status(ApplicationStatus.REJECTED)
                .appliedAt(LocalDateTime.now().minusDays(30)).build());

        // Amazon - upcoming applications
        applicationRepository.save(Application.builder()
                .student(student2).company(amazon).status(ApplicationStatus.APPLIED)
                .appliedAt(LocalDateTime.now().minusDays(1)).build());

        applicationRepository.save(Application.builder()
                .student(student3).company(amazon).status(ApplicationStatus.APPLIED)
                .appliedAt(LocalDateTime.now()).build());

        log.info("Database seeded successfully!");
        log.info("Login credentials for all users — password: ajmal123");
        log.info("Usernames: principal, placement_officer, hod_cse, hod_ec, faculty_cse, faculty_ec, student1-student5");
    }
}
