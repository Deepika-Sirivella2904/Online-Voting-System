package com.example.onlinevotingsystem.models; // Adjust this package name if needed

public class Vote {
    private String candidateId;
    private long timestamp;

    // A no-argument constructor is required for Firebase to work
    public Vote() {
    }

    public Vote(String candidateId, long timestamp) {
        this.candidateId = candidateId;
        this.timestamp = timestamp;
    }

    public String getCandidateId() {
        return candidateId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}