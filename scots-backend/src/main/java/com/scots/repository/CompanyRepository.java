package com.scots.repository;

import com.scots.entity.Company;
import com.scots.enums.CompanyStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Page<Company> findByStatus(CompanyStatus status, Pageable pageable);

    List<Company> findByStatus(CompanyStatus status);

    List<Company> findByVisitDateAfter(LocalDate date);

    List<Company> findByVisitDateBetween(LocalDate start, LocalDate end);

    @Query("SELECT c FROM Company c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<Company> searchByName(@Param("search") String search, Pageable pageable);

    @Query("SELECT COUNT(c) FROM Company c WHERE c.status = :status")
    long countByStatus(@Param("status") CompanyStatus status);

    @Query("SELECT c FROM Company c ORDER BY c.visitDate DESC")
    List<Company> findAllOrderByVisitDateDesc();
}
