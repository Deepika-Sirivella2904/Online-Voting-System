package com.example.onlinevotingsystem.models;

public class Candidate {
    private String candidateId;
    private String name;
    private String party;
    private String imageUrl;
    private int voteCount;

    // Public no-argument constructor is mandatory
    public Candidate() {
        // Default constructor
    }

    // Constructor with all fields
    public Candidate(String candidateId, String name, String party, String imageUrl, int voteCount) {
        this.candidateId = candidateId;
        this.name = name;
        this.party = party;
        this.imageUrl = imageUrl;
        this.voteCount = voteCount;
    }

    // Getters and Setters - Ensure these are public and have the correct names
    public String getCandidateId() {
        return candidateId;
    }

    public void setCandidateId(String candidateId) {
        this.candidateId = candidateId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public int getVoteCount() {
        return voteCount;
    }

    public void setVoteCount(int voteCount) {
        this.voteCount = voteCount;
    }
}