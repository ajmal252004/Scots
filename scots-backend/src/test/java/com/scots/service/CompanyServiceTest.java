package com.scots.service;

import com.scots.dto.request.CompanyRequest;
import com.scots.dto.request.RoundRequest;
import com.scots.dto.response.CompanyResponse;
import com.scots.dto.response.RoundResponse;
import com.scots.entity.Company;
import com.scots.entity.Round;
import com.scots.entity.User;
import com.scots.enums.CompanyStatus;
import com.scots.enums.Role;
import com.scots.exception.ResourceNotFoundException;
import com.scots.repository.ApplicationRepository;
import com.scots.repository.CompanyRepository;
import com.scots.repository.RoundRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CompanyServiceTest {

    @Mock private CompanyRepository companyRepository;
    @Mock private RoundRepository roundRepository;
    @Mock private ApplicationRepository applicationRepository;
    @Mock private NotificationService notificationService;

    @InjectMocks
    private CompanyService companyService;

    private User placementOfficer;

    @BeforeEach
    void setUp() {
        placementOfficer = User.builder().id(1L).role(Role.PLACEMENT_OFFICER)
                .username("po1").fullName("Test PO").build();
    }

    @Nested
    @DisplayName("Create Company Tests")
    class CreateCompanyTests {

        @Test
        @DisplayName("Creating a company triggers student notifications")
        void createCompanyNotifiesStudents() {
            CompanyRequest request = new CompanyRequest(
                    "TestCorp", "SDE", 25.0,
                    "CGPA >= 7.0", LocalDate.now().plusDays(10), CompanyStatus.UPCOMING);

            Company saved = Company.builder()
                    .id(1L).name("TestCorp").roleOffered("SDE")
                    .packageLpa(25.0).status(CompanyStatus.UPCOMING)
                    .rounds(List.of()).build();

            when(companyRepository.save(any(Company.class))).thenReturn(saved);
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            companyService.createCompany(request, placementOfficer);

            verify(notificationService).notifyStudentsAboutNewCompany("TestCorp", "SDE", 25.0);
        }

        @Test
        @DisplayName("Creating a company saves correct data")
        void createCompanySavesCorrectData() {
            CompanyRequest request = new CompanyRequest(
                    "Google", "SWE", 45.0,
                    "CGPA >= 8.0", LocalDate.of(2026, 5, 15), CompanyStatus.UPCOMING);

            Company saved = Company.builder()
                    .id(1L).name("Google").roleOffered("SWE")
                    .packageLpa(45.0).status(CompanyStatus.UPCOMING)
                    .eligibilityCriteria("CGPA >= 8.0")
                    .visitDate(LocalDate.of(2026, 5, 15))
                    .rounds(List.of()).build();

            when(companyRepository.save(any(Company.class))).thenReturn(saved);
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            CompanyResponse response = companyService.createCompany(request, placementOfficer);

            assertThat(response.name()).isEqualTo("Google");
            assertThat(response.packageLpa()).isEqualTo(45.0);
            assertThat(response.status()).isEqualTo(CompanyStatus.UPCOMING);

            ArgumentCaptor<Company> captor = ArgumentCaptor.forClass(Company.class);
            verify(companyRepository).save(captor.capture());
            assertThat(captor.getValue().getCreatedBy()).isEqualTo(placementOfficer);
        }

        @Test
        @DisplayName("Company with null status defaults to UPCOMING")
        void nullStatusDefaultsToUpcoming() {
            CompanyRequest request = new CompanyRequest(
                    "Amazon", "DevOps", 30.0, null, null, null);

            Company saved = Company.builder()
                    .id(2L).name("Amazon").roleOffered("DevOps")
                    .packageLpa(30.0).status(CompanyStatus.UPCOMING)
                    .rounds(List.of()).build();

            when(companyRepository.save(any(Company.class))).thenReturn(saved);
            when(applicationRepository.findByCompanyId(2L)).thenReturn(List.of());

            CompanyResponse response = companyService.createCompany(request, placementOfficer);

            assertThat(response.status()).isEqualTo(CompanyStatus.UPCOMING);
        }
    }

    @Nested
    @DisplayName("Query Company Tests")
    class QueryCompanyTests {

        @Test
        @DisplayName("Get all companies returns paged results")
        void getAllCompanies() {
            Pageable pageable = PageRequest.of(0, 10);
            Company company = Company.builder()
                    .id(1L).name("Google").roleOffered("SDE")
                    .packageLpa(45.0).status(CompanyStatus.UPCOMING)
                    .rounds(List.of()).build();

            when(companyRepository.findAll(pageable))
                    .thenReturn(new PageImpl<>(List.of(company)));
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            Page<CompanyResponse> result = companyService.getAllCompanies(pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).name()).isEqualTo("Google");
        }

        @Test
        @DisplayName("Get companies by status filters correctly")
        void getCompaniesByStatus() {
            Pageable pageable = PageRequest.of(0, 10);
            Company company = Company.builder()
                    .id(1L).name("Google").status(CompanyStatus.ONGOING)
                    .rounds(List.of()).build();

            when(companyRepository.findByStatus(CompanyStatus.ONGOING, pageable))
                    .thenReturn(new PageImpl<>(List.of(company)));
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            Page<CompanyResponse> result = companyService.getCompaniesByStatus(CompanyStatus.ONGOING, pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).status()).isEqualTo(CompanyStatus.ONGOING);
        }

        @Test
        @DisplayName("Get company by ID returns correct company")
        void getCompanyById() {
            Company company = Company.builder()
                    .id(1L).name("Google").roleOffered("SDE")
                    .packageLpa(45.0).status(CompanyStatus.UPCOMING)
                    .rounds(List.of()).build();

            when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            CompanyResponse response = companyService.getCompanyById(1L);

            assertThat(response.name()).isEqualTo("Google");
            assertThat(response.id()).isEqualTo(1L);
        }

        @Test
        @DisplayName("Get non-existent company throws ResourceNotFoundException")
        void getNonExistentCompanyThrows() {
            when(companyRepository.findById(999L)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> companyService.getCompanyById(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Company not found");
        }

        @Test
        @DisplayName("Search companies by name")
        void searchCompanies() {
            Pageable pageable = PageRequest.of(0, 10);
            Company company = Company.builder()
                    .id(1L).name("Google").status(CompanyStatus.UPCOMING)
                    .rounds(List.of()).build();

            when(companyRepository.searchByName("Goo", pageable))
                    .thenReturn(new PageImpl<>(List.of(company)));
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            Page<CompanyResponse> result = companyService.searchCompanies("Goo", pageable);

            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).name()).isEqualTo("Google");
        }
    }

    @Nested
    @DisplayName("Update and Delete Company Tests")
    class UpdateDeleteTests {

        @Test
        @DisplayName("Update company updates all fields")
        void updateCompany() {
            Company existing = Company.builder()
                    .id(1L).name("Google").roleOffered("SDE")
                    .packageLpa(45.0).status(CompanyStatus.UPCOMING)
                    .rounds(List.of()).build();

            when(companyRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(companyRepository.save(any(Company.class))).thenAnswer(inv -> inv.getArgument(0));
            when(applicationRepository.findByCompanyId(1L)).thenReturn(List.of());

            CompanyRequest updateRequest = new CompanyRequest(
                    "Google LLC", "Senior SWE", 50.0, "CGPA >= 9.0",
                    LocalDate.of(2026, 6, 1), CompanyStatus.COMPLETED);

            CompanyResponse response = companyService.updateCompany(1L, updateRequest);

            assertThat(response.name()).isEqualTo("Google LLC");
            assertThat(response.packageLpa()).isEqualTo(50.0);
            assertThat(response.status()).isEqualTo(CompanyStatus.COMPLETED);
        }

        @Test
        @DisplayName("Delete company succeeds for existing company")
        void deleteCompany() {
            when(companyRepository.existsById(1L)).thenReturn(true);

            companyService.deleteCompany(1L);

            verify(companyRepository).deleteById(1L);
        }

        @Test
        @DisplayName("Delete non-existent company throws ResourceNotFoundException")
        void deleteNonExistentCompanyThrows() {
            when(companyRepository.existsById(999L)).thenReturn(false);

            assertThatThrownBy(() -> companyService.deleteCompany(999L))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Company not found");
        }
    }

    @Nested
    @DisplayName("Round Management Tests")
    class RoundTests {

        @Test
        @DisplayName("Get rounds for a company")
        void getRounds() {
            Round round1 = Round.builder()
                    .id(1L).roundName("Aptitude").roundOrder(1)
                    .description("Aptitude Test").build();
            Round round2 = Round.builder()
                    .id(2L).roundName("Technical").roundOrder(2)
                    .description("Technical Interview").build();

            when(roundRepository.findByCompanyIdOrderByRoundOrderAsc(1L))
                    .thenReturn(List.of(round1, round2));

            List<RoundResponse> rounds = companyService.getRounds(1L);

            assertThat(rounds).hasSize(2);
            assertThat(rounds.get(0).roundName()).isEqualTo("Aptitude");
            assertThat(rounds.get(1).roundName()).isEqualTo("Technical");
        }

        @Test
        @DisplayName("Add round to company")
        void addRound() {
            Company company = Company.builder()
                    .id(1L).name("Google").rounds(List.of()).build();

            Round savedRound = Round.builder()
                    .id(1L).company(company).roundName("HR Interview")
                    .roundOrder(3).description("Final interview").build();

            when(companyRepository.findById(1L)).thenReturn(Optional.of(company));
            when(roundRepository.save(any(Round.class))).thenReturn(savedRound);

            RoundRequest request = new RoundRequest("HR Interview", 3, "Final interview", null);
            RoundResponse response = companyService.addRound(1L, request);

            assertThat(response.roundName()).isEqualTo("HR Interview");
            assertThat(response.roundOrder()).isEqualTo(3);
        }

        @Test
        @DisplayName("Add round to non-existent company throws exception")
        void addRoundToNonExistentCompanyThrows() {
            when(companyRepository.findById(999L)).thenReturn(Optional.empty());

            RoundRequest request = new RoundRequest("Test Round", 1, "desc", null);

            assertThatThrownBy(() -> companyService.addRound(999L, request))
                    .isInstanceOf(ResourceNotFoundException.class);
        }
    }
}
