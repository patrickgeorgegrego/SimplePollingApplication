package com.ty.spring;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CandService {

    private final CandRepository candRepository;

    public CandService(CandRepository candRepository) {
        this.candRepository = candRepository;
    }

    public List<Cand> findAll() {
        return candRepository.findAll();
    }

    public Cand findById(int id) {
        return candRepository.findById(id)
                .orElseThrow(() -> new java.util.NoSuchElementException("Candidate not found: " + id));
    }

    public Cand save(Cand cand) {
        return candRepository.save(cand);
    }

    /**
     * Atomic vote increment method (recommended).
     * The repository method performs an UPDATE ... = ... + 1 directly in the DB.
     */
    @Transactional
    public void voteForCandidateAtomic(int id) {
        int updated = candRepository.incrementVoteCountById(id);
        if (updated == 0) {
            throw new java.util.NoSuchElementException("Candidate not found: " + id);
        }
    }
 // Inside CandService.java

    /**
     * Resets all candidate vote counts to zero.
     */
    @Transactional
    public void clearAllVotes() {
        candRepository.resetAllVoteCounts();
    }

    public void deleteById(int id) {
        candRepository.deleteById(id);
    }
 // Inside CandService.java

 // ... existing methods (findAll, voteForCandidateAtomic, clearAllVotes) ...

 @Transactional
 public void deleteCandidate(int id) {
     // JpaRepository's deleteById is used here
     candRepository.deleteById(id);
 }
}
