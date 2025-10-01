package com.rahmat.data_sender.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class EmailMessage {
    @JsonProperty("jobId")
    private String jobId;
    
    @JsonProperty("userId")
    private Long userId;
    
    @JsonProperty("toEmail")
    private String toEmail;
    
    @JsonProperty("emailType")
    private String emailType;
    
    // Constructors
    public EmailMessage() {}
    
    public EmailMessage(String jobId, String toEmail, String emailType) {
        this.jobId = jobId;
        this.toEmail = toEmail;
        this.emailType = emailType;
    }
    
    public EmailMessage(String jobId, Long userId, String toEmail, String emailType) {
        this.jobId = jobId;
        this.userId = userId;
        this.toEmail = toEmail;
        this.emailType = emailType;
    }
    
    // Getters and Setters
    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getToEmail() { return toEmail; }
    public void setToEmail(String toEmail) { this.toEmail = toEmail; }
    
    public String getEmailType() { return emailType; }
    public void setEmailType(String emailType) { this.emailType = emailType; }
}