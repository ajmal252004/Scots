package com.scots.service;

import com.scots.dto.request.ApplicationRequest;
import com.scots.dto.request.ApplicationUpdateRequest;
import com.scots.dto.response.ApplicationResponse;
import com.scots.dto.response.ApplicationRoundResponse;
import com.scots.entity.*;
import com.scots.enums.ApplicationStatus;
import com.scots.enums.RoundResult;
import com.scots.exception.BadRequestException;
import com.scots.exception.ResourceNotFoundException;
import com.scots.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ApplicationRoundRepository applicationRoundRepository;
    private final CompanyRepository companyRepository;
    private final RoundRepository roundRepository;
    private final UserRepository userRepository;

    public ApplicationService(ApplicationRepository applicationRepository,
                              ApplicationRoundRepository applicationRoundRepository,
                              CompanyRepository companyRepository,
                              RoundRepository roundRepository,
                              UserRepository userRepository) {
        this.applicationRepository = applicationRepository;
        this.applicationRoundRepository = applicationRoundRepository;
        this.companyRepository = companyRepository;
        this.roundRepository = roundRepository;
        this.userRepository = userRepository;
    }

    public Page<ApplicationResponse> getAllApplications(Pageable pageable) {
        return applicationRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getApplicationsByStudent(Long studentId, Pageable pageable) {
        return applicationRepository.findByStudentId(studentId, pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getApplicationsByCompany(Long companyId, Pageable pageable) {
        return applicationRepository.findByCompanyId(companyId, pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getApplicationsByStatus(ApplicationStatus status, Pageable pageable) {
        return applicationRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getApplicationsByDepartment(String department, Pageable pageable) {
        return applicationRepository.findByStudentDepartment(department, pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getApplicationsByClassName(String className, Pageable pageable) {
        return applicationRepository.findByStudentClassName(className, pageable).map(this::toResponse);
    }

    public Page<ApplicationResponse> getApplicationsByStudentAndStatus(Long studentId, ApplicationStatus status, Pageable pageable) {
        return applicationRepository.findByStudentIdAndStatus(studentId, status, pageable).map(this::toResponse);
    }

    public ApplicationResponse getApplicationById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public ApplicationResponse createApplication(ApplicationRequest request, User student) {
        if (applicationRepository.existsByStudentIdAndCompanyId(student.getId(), request.companyId())) {
            throw new BadRequestException("You have already applied to this company");
        }

        Company company = companyRepository.findById(request.companyId())
                .orElseThrow(() -> new ResourceNotFoundException("Company not found"));

        Application application = Application.builder()
                .student(student)
                .company(company)
                .status(ApplicationStatus.APPLIED)
                .appliedAt(LocalDateTime.now())
                .build();

        return toResponse(applicationRepository.save(application));
    }

    @Transactional
    public ApplicationResponse updateApplication(Long id, ApplicationUpdateRequest request) {
        Application application = findById(id);

        if (request.status() != null) {
            application.setStatus(request.status());
        }

        if (request.currentRoundId() != null) {
            Round round = roundRepository.findById(request.currentRoundId())
                    .orElseThrow(() -> new ResourceNotFoundException("Round not found"));
            application.setCurrentRound(round);
            if (application.getStatus() == ApplicationStatus.APPLIED) {
                application.setStatus(ApplicationStatus.IN_PROGRESS);
            }
        }

        if (request.roundId() != null && request.roundResult() != null) {
            Round round = roundRepository.findById(request.roundId())
                    .orElseThrow(() -> new ResourceNotFoundException("Round not found"));

            ApplicationRound appRound = applicationRoundRepository
                    .findByApplicationIdAndRoundId(id, request.roundId())
                    .orElseGet(() -> ApplicationRound.builder()
                            .application(application)
                            .round(round)
                            .build());

            appRound.setResult(request.roundResult());
            appRound.setRemarks(request.remarks());
            appRound.setEvaluatedAt(LocalDateTime.now());
            applicationRoundRepository.save(appRound);

            if (request.roundResult() == RoundResult.FAILED) {
                application.setStatus(ApplicationStatus.REJECTED);
            }
        }

        return toResponse(applicationRepository.save(application));
    }

    private Application findById(Long id) {
        return applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found with id: " + id));
    }

    private ApplicationResponse toResponse(Application app) {
        List<ApplicationRoundResponse> rounds = applicationRoundRepository
                .findByApplicationId(app.getId()).stream()
                .map(ar -> new ApplicationRoundResponse(
                        ar.getId(), ar.getRound().getId(), ar.getRound().getRoundName(),
                        ar.getRound().getRoundOrder(), ar.getResult(),
                        ar.getRemarks(), ar.getEvaluatedAt()
                )).toList();

        return new ApplicationResponse(
                app.getId(),
                app.getStudent().getId(),
                app.getStudent().getFullName(),
                app.getStudent().getDepartment(),
                app.getStudent().getClassName(),
                app.getCompany().getId(),
                app.getCompany().getName(),
                app.getStatus(),
                app.getCurrentRound() != null ? app.getCurrentRound().getRoundName() : null,
                rounds,
                app.getAppliedAt()
        );
    }
}
