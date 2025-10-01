package com.rahmat.data_sender.model;

import com.rahmat.data_sender.enums.EmailStatus;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "email_jobs")
public class EmailJob {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "job_id", unique = true, nullable = false)
    private String jobId;
    
    @Column(name = "order_id")
    private Long orderId;
    
    @Column(name = "to_email", nullable = false)
    private String toEmail;
    
    @Column(name = "email_type", nullable = false)
    private String emailType; // "ORDER_CONFIRMATION", "ORDER_STATUS", "ORDER_REPORT"
    
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private EmailStatus status;
    
    @Column(name = "error_message")
    private String errorMessage;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "processed_at")
    private LocalDateTime processedAt;
    
    @Column(name = "completed_at")
    private LocalDateTime completedAt;
    
    // Constructors
    public EmailJob() {
        this.createdAt = LocalDateTime.now();
        this.status = EmailStatus.PENDING;
    }
    
    public EmailJob(String jobId, String toEmail, String emailType) {
        this();
        this.jobId = jobId;
        this.toEmail = toEmail;
        this.emailType = emailType;
    }
    
    public EmailJob(String jobId, Long orderId, String toEmail, String emailType) {
        this(jobId, toEmail, emailType);
        this.orderId = orderId;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    
    public Long getOrderId() { return orderId; }
    public void setOrderId(Long orderId) { this.orderId = orderId; }
    
    public String getToEmail() { return toEmail; }
    public void setToEmail(String toEmail) { this.toEmail = toEmail; }
    
    public String getEmailType() { return emailType; }
    public void setEmailType(String emailType) { this.emailType = emailType; }
    
    public EmailStatus getStatus() { return status; }
    public void setStatus(EmailStatus status) { this.status = status; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getProcessedAt() { return processedAt; }
    public void setProcessedAt(LocalDateTime processedAt) { this.processedAt = processedAt; }
    
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
}