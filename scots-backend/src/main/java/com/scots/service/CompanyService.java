package com.scots.service;

import com.scots.dto.request.CompanyRequest;
import com.scots.dto.request.RoundRequest;
import com.scots.dto.response.CompanyResponse;
import com.scots.dto.response.RoundResponse;
import com.scots.entity.Company;
import com.scots.entity.Round;
import com.scots.entity.User;
import com.scots.enums.CompanyStatus;
import com.scots.exception.ResourceNotFoundException;
import com.scots.repository.ApplicationRepository;
import com.scots.repository.CompanyRepository;
import com.scots.repository.RoundRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CompanyService {

    private final CompanyRepository companyRepository;
    private final RoundRepository roundRepository;
    private final ApplicationRepository applicationRepository;
    private final NotificationService notificationService;

    public CompanyService(CompanyRepository companyRepository,
                          RoundRepository roundRepository,
                          ApplicationRepository applicationRepository,
                          NotificationService notificationService) {
        this.companyRepository = companyRepository;
        this.roundRepository = roundRepository;
        this.applicationRepository = applicationRepository;
        this.notificationService = notificationService;
    }

    public Page<CompanyResponse> getAllCompanies(Pageable pageable) {
        return companyRepository.findAll(pageable).map(this::toResponse);
    }

    public Page<CompanyResponse> getCompaniesByStatus(CompanyStatus status, Pageable pageable) {
        return companyRepository.findByStatus(status, pageable).map(this::toResponse);
    }

    public Page<CompanyResponse> searchCompanies(String search, Pageable pageable) {
        return companyRepository.searchByName(search, pageable).map(this::toResponse);
    }

    public CompanyResponse getCompanyById(Long id) {
        return toResponse(findById(id));
    }

    @Transactional
    public CompanyResponse createCompany(CompanyRequest request, User creator) {
        Company company = Company.builder()
                .name(request.name())
                .roleOffered(request.roleOffered())
                .packageLpa(request.packageLpa())
                .eligibilityCriteria(request.eligibilityCriteria())
                .visitDate(request.visitDate())
                .status(request.status() != null ? request.status() : CompanyStatus.UPCOMING)
                .createdBy(creator)
                .build();

        Company saved = companyRepository.save(company);

        // Notify all students about the new company
        notificationService.notifyStudentsAboutNewCompany(
                saved.getName(), saved.getRoleOffered(), saved.getPackageLpa());

        return toResponse(saved);
    }

    @Transactional
    public CompanyResponse updateCompany(Long id, CompanyRequest request) {
        Company company = findById(id);
        company.setName(request.name());
        company.setRoleOffered(request.roleOffered());
        company.setPackageLpa(request.packageLpa());
        company.setEligibilityCriteria(request.eligibilityCriteria());
        company.setVisitDate(request.visitDate());
        if (request.status() != null) {
            company.setStatus(request.status());
        }
        return toResponse(companyRepository.save(company));
    }

    @Transactional
    public void deleteCompany(Long id) {
        if (!companyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Company not found with id: " + id);
        }
        companyRepository.deleteById(id);
    }

    public List<RoundResponse> getRounds(Long companyId) {
        return roundRepository.findByCompanyIdOrderByRoundOrderAsc(companyId)
                .stream().map(this::toRoundResponse).toList();
    }

    @Transactional
    public RoundResponse addRound(Long companyId, RoundRequest request) {
        Company company = findById(companyId);
        Round round = Round.builder()
                .company(company)
                .roundName(request.roundName())
                .roundOrder(request.roundOrder())
                .description(request.description())
                .scheduledAt(request.scheduledAt())
                .build();
        return toRoundResponse(roundRepository.save(round));
    }

    private Company findById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Company not found with id: " + id));
    }

    private CompanyResponse toResponse(Company company) {
        List<RoundResponse> rounds = company.getRounds() != null
                ? company.getRounds().stream().map(this::toRoundResponse).toList()
                : List.of();
        int totalApplications = applicationRepository.findByCompanyId(company.getId()).size();
        return new CompanyResponse(
                company.getId(), company.getName(), company.getRoleOffered(),
                company.getPackageLpa(), company.getEligibilityCriteria(),
                company.getVisitDate(), company.getStatus(), rounds,
                totalApplications, company.getCreatedAt()
        );
    }

    private RoundResponse toRoundResponse(Round round) {
        return new RoundResponse(
                round.getId(), round.getRoundName(), round.getRoundOrder(),
                round.getDescription(), round.getScheduledAt()
        );
    }
}
