package com.scots.repository;

import com.scots.entity.Application;
import com.scots.enums.ApplicationStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudentId(Long studentId);

    Page<Application> findByStudentId(Long studentId, Pageable pageable);

    Page<Application> findByStudentIdAndStatus(Long studentId, ApplicationStatus status, Pageable pageable);

    List<Application> findByCompanyId(Long companyId);

    Page<Application> findByCompanyId(Long companyId, Pageable pageable);

    List<Application> findByStatus(ApplicationStatus status);

    Page<Application> findByStatus(ApplicationStatus status, Pageable pageable);

    Optional<Application> findByStudentIdAndCompanyId(Long studentId, Long companyId);

    boolean existsByStudentIdAndCompanyId(Long studentId, Long companyId);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = :status")
    long countByStatus(@Param("status") ApplicationStatus status);

    @Query("SELECT COUNT(a) FROM Application a WHERE a.status = :status AND a.student.department = :department")
    long countByStatusAndDepartment(@Param("status") ApplicationStatus status, @Param("department") String department);

    @Query("SELECT COUNT(DISTINCT a.student.id) FROM Application a WHERE a.status = 'SELECTED'")
    long countDistinctStudentsSelected();

    @Query("SELECT COUNT(DISTINCT a.student.id) FROM Application a WHERE a.status = 'SELECTED' AND a.student.department = :department")
    long countDistinctStudentsSelectedByDepartment(@Param("department") String department);

    @Query("SELECT a FROM Application a WHERE a.student.department = :department")
    Page<Application> findByStudentDepartment(@Param("department") String department, Pageable pageable);

    @Query("SELECT a FROM Application a WHERE a.student.className = :className")
    Page<Application> findByStudentClassName(@Param("className") String className, Pageable pageable);

    @Query("SELECT a.company.name, COUNT(a) FROM Application a WHERE a.status = 'SELECTED' GROUP BY a.company.name ORDER BY COUNT(a) DESC")
    List<Object[]> findTopCompaniesBySelections();

    @Query("SELECT a.student.department, COUNT(DISTINCT a.student.id) FROM Application a WHERE a.status = 'SELECTED' GROUP BY a.student.department")
    List<Object[]> findDepartmentWisePlacements();

    @Query("SELECT MAX(a.company.packageLpa) FROM Application a WHERE a.status = 'SELECTED'")
    Double findHighestPackageOverall();

    @Query("SELECT MAX(a.company.packageLpa) FROM Application a WHERE a.status = 'SELECTED' AND a.student.department = :department")
    Double findHighestPackageByDepartment(@Param("department") String department);

    @Query("SELECT MAX(a.company.packageLpa) FROM Application a WHERE a.status = 'SELECTED' AND a.student.className = :className")
    Double findHighestPackageByClassName(@Param("className") String className);

    @Query("SELECT COUNT(DISTINCT a.student.id) FROM Application a WHERE a.status = 'SELECTED' AND a.student.className = :className")
    long countDistinctStudentsSelectedByClassName(@Param("className") String className);

    @Query("SELECT a.student.department, MAX(a.company.packageLpa) FROM Application a WHERE a.status = 'SELECTED' GROUP BY a.student.department")
    List<Object[]> findHighestPackagePerDepartment();
}
