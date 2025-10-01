package com.rahmat.data_sender.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class OrderEmailMessage {
    @JsonProperty("jobId")
    private String jobId;
    
    @JsonProperty("orderId")
    private Long orderId;
    
    @JsonProperty("toEmail")
    private String toEmail;
    
    @JsonProperty("emailType")
    private String emailType;
    
    // Constructors
    public OrderEmailMessage() {}
    
    public OrderEmailMessage(String jobId, String toEmail, String emailType) {
        this.jobId = jobId;
        this.toEmail = toEmail;
        this.emailType = emailType;
    }
    
    public OrderEmailMessage(String jobId, Long orderId, String toEmail, String emailType) {
        this.jobId = jobId;
        this.orderId = orderId;
        this.toEmail = toEmail;
        this.emailType = emailType;
    }
    
    // Getters and Setters
    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    
    public String getToEmail() { return toEmail; }
    public void setToEmail(String toEmail) { this.toEmail = toEmail; }
    
    public String getEmailType() { return emailType; }
    public void setEmailType(String emailType) { this.emailType = emailType; }
}