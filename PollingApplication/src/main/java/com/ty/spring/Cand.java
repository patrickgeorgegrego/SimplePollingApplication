package com.ty.spring;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

/**
 * Candidate entity - represents an option in the poll.
 */
@Entity
public class Cand {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String candidateName;

    private int voteCount;

    public Cand() {}

    public Cand(String candidateName) {
        this.candidateName = candidateName;
        this.voteCount = 0;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCandidateName() {
        return candidateName;
    }

    public void setCandidateName(String candidateName) {
        this.candidateName = candidateName;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(int voteCount) {
        this.voteCount = voteCount;
    }

    @Override
    public String toString() {
        return "Cand{" +
                "id=" + id +
                ", candidateName='" + candidateName + '\'' +
                ", voteCount=" + voteCount +
                '}';
    }
}
