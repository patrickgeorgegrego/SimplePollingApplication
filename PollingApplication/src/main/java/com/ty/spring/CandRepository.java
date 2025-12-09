package com.ty.spring;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import jakarta.transaction.Transactional;

public interface CandRepository extends JpaRepository<Cand, Integer> {

    // Atomic increment at DB level (avoids lost updates)
    @Modifying
    @Transactional
    @Query("UPDATE Cand c SET c.voteCount = c.voteCount + 1 WHERE c.id = :id")
    int incrementVoteCountById(int id);
 // Inside CandRepository.java

 // Clears all vote counts in the Cand table
 @Modifying
 @Transactional
 @Query("UPDATE Cand c SET c.voteCount = 0")
 int resetAllVoteCounts();
}
