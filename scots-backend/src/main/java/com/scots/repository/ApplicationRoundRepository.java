package com.scots.repository;

import com.scots.entity.ApplicationRound;
import com.scots.enums.RoundResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ApplicationRoundRepository extends JpaRepository<ApplicationRound, Long> {

    List<ApplicationRound> findByApplicationId(Long applicationId);

    Optional<ApplicationRound> findByApplicationIdAndRoundId(Long applicationId, Long roundId);

    long countByApplicationIdAndResult(Long applicationId, RoundResult result);
}
