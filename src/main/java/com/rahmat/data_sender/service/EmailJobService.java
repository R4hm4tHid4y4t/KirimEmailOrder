package com.rahmat.data_sender.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rahmat.data_sender.config.RabbitMQConfig;
import com.rahmat.data_sender.dto.EmailMessage;
import com.rahmat.data_sender.enums.EmailStatus;
import com.rahmat.data_sender.model.EmailJob;
import com.rahmat.data_sender.repository.EmailJobRepository;

@Service
public class EmailJobService {
    
    @Autowired
    private EmailJobRepository emailJobRepository;
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    // Buat job untuk mengirim email single user
    public String createSingleUserEmailJob(Long userId, String toEmail) {
        String jobId = UUID.randomUUID().toString();
        
        // Simpan job ke database
        EmailJob job = new EmailJob(jobId, userId, toEmail, "SINGLE_USER");
        emailJobRepository.save(job);
        
        // Kirim message ke RabbitMQ
        EmailMessage message = new EmailMessage(jobId, userId, toEmail, "SINGLE_USER");
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EMAIL_EXCHANGE, 
            RabbitMQConfig.EMAIL_ROUTING_KEY, 
            message
        );
        
        System.out.println("Email job created: " + jobId + " - Status: PENDING");
        return jobId;
    }
    
    // Buat job untuk mengirim laporan semua users
    public String createAllUsersReportJob(String toEmail) {
        String jobId = UUID.randomUUID().toString();
        
        // Simpan job ke database
        EmailJob job = new EmailJob(jobId, toEmail, "ALL_USERS");
        emailJobRepository.save(job);
        
        // Kirim message ke RabbitMQ
        EmailMessage message = new EmailMessage(jobId, toEmail, "ALL_USERS");
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.EMAIL_EXCHANGE, 
            RabbitMQConfig.EMAIL_ROUTING_KEY, 
            message
        );
        
        System.out.println("Email report job created: " + jobId + " - Status: PENDING");
        return jobId;
    }
    
    // Update status job menjadi PROCESSING
    public void updateJobToProcessing(String jobId) {
        Optional<EmailJob> jobOpt = emailJobRepository.findByJobId(jobId);
        if (jobOpt.isPresent()) {
            EmailJob job = jobOpt.get();
            job.setStatus(EmailStatus.PROCESSING);
            job.setProcessedAt(LocalDateTime.now());
            emailJobRepository.save(job);
            System.out.println("Job " + jobId + " - Status: PROCESSING");
        }
    }
    
    // Update status job menjadi COMPLETED
    public void updateJobToCompleted(String jobId) {
        Optional<EmailJob> jobOpt = emailJobRepository.findByJobId(jobId);
        if (jobOpt.isPresent()) {
            EmailJob job = jobOpt.get();
            job.setStatus(EmailStatus.COMPLETED);
            job.setCompletedAt(LocalDateTime.now());
            emailJobRepository.save(job);
            System.out.println("Job " + jobId + " - Status: COMPLETED");
        }
    }
    
    // Update status job menjadi FAILED
    public void updateJobToFailed(String jobId, String errorMessage) {
        Optional<EmailJob> jobOpt = emailJobRepository.findByJobId(jobId);
        if (jobOpt.isPresent()) {
            EmailJob job = jobOpt.get();
            job.setStatus(EmailStatus.FAILED);
            job.setErrorMessage(errorMessage);
            job.setCompletedAt(LocalDateTime.now());
            emailJobRepository.save(job);
            System.out.println("Job " + jobId + " - Status: FAILED - " + errorMessage);
        }
    }
    
    // Cek status job
    public Optional<EmailJob> getJobStatus(String jobId) {
        return emailJobRepository.findByJobId(jobId);
    }
    
    // Get semua jobs berdasarkan email
    public List<EmailJob> getJobsByEmail(String email) {
        return emailJobRepository.findByToEmailOrderByCreatedAtDesc(email);
    }
    
    // Get jobs berdasarkan status
    public List<EmailJob> getJobsByStatus(EmailStatus status) {
        return emailJobRepository.findByStatus(status);
    }
}