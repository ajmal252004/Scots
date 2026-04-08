package com.scots.repository;

import com.scots.entity.Round;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RoundRepository extends JpaRepository<Round, Long> {

    List<Round> findByCompanyIdOrderByRoundOrderAsc(Long companyId);

    int countByCompanyId(Long companyId);
}
