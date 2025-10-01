package com.rahmat.data_sender.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.rahmat.data_sender.config.RabbitMQConfig;
import com.rahmat.data_sender.dto.OrderEmailMessage;
import com.rahmat.data_sender.enums.EmailStatus;
import com.rahmat.data_sender.model.EmailJob;
import com.rahmat.data_sender.model.User;
import com.rahmat.data_sender.repository.EmailJobRepository;

@Service
public class OrderEmailJobService {
    
    @Autowired
    private EmailJobRepository emailJobRepository;
    
    @Autowired
    private RabbitTemplate rabbitTemplate;
    
    @Autowired
    private JavaMailSender mailSender;
    
    // Buat job email konfirmasi order
    public String createOrderConfirmationEmailJob(Long orderId, String toEmail) {
        String jobId = UUID.randomUUID().toString();
        
        // Simpan job ke database
        EmailJob job = new EmailJob(jobId, orderId, toEmail, "ORDER_CONFIRMATION");
        emailJobRepository.save(job);
        
        // Kirim message ke RabbitMQ
        OrderEmailMessage message = new OrderEmailMessage(jobId, orderId, toEmail, "ORDER_CONFIRMATION");
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.ORDER_EMAIL_EXCHANGE,
            RabbitMQConfig.ORDER_EMAIL_ROUTING_KEY,
            message
        );
        
        System.out.println("Order confirmation email job created: " + jobId + " - Status: PENDING");
        return jobId;
    }
    
    // Buat job email update status order
    public String createOrderStatusEmailJob(Long orderId, String toEmail) {
        String jobId = UUID.randomUUID().toString();
        
        EmailJob job = new EmailJob(jobId, orderId, toEmail, "ORDER_STATUS");
        emailJobRepository.save(job);
        
        OrderEmailMessage message = new OrderEmailMessage(jobId, orderId, toEmail, "ORDER_STATUS");
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.ORDER_EMAIL_EXCHANGE,
            RabbitMQConfig.ORDER_EMAIL_ROUTING_KEY,
            message
        );
        
        System.out.println("Order status email job created: " + jobId + " - Status: PENDING");
        return jobId;
    }
    
    // Buat job email laporan orders
    public String createOrderReportEmailJob(String toEmail) {
        String jobId = UUID.randomUUID().toString();
        
        EmailJob job = new EmailJob(jobId, toEmail, "ORDER_REPORT");
        emailJobRepository.save(job);
        
        OrderEmailMessage message = new OrderEmailMessage(jobId, toEmail, "ORDER_REPORT");
        rabbitTemplate.convertAndSend(
            RabbitMQConfig.ORDER_EMAIL_EXCHANGE,
            RabbitMQConfig.ORDER_EMAIL_ROUTING_KEY,
            message
        );
        
        System.out.println("Order report email job created: " + jobId + " - Status: PENDING");
        return jobId;
    }
    
    // Update status methods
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
    
    // Get job status
    public Optional<EmailJob> getJobStatus(String jobId) {
        return emailJobRepository.findByJobId(jobId);
    }
    
    public List<EmailJob> getJobsByEmail(String email) {
        return emailJobRepository.findByToEmailOrderByCreatedAtDesc(email);
    }
    
    public List<EmailJob> getJobsByOrderId(Long orderId) {
        return emailJobRepository.findByOrderId(orderId);
    }

    // ===== EMAIL SENDING METHODS =====
    
    /**
     * Mengirim email untuk single user data
     * @param toEmail Email tujuan
     * @param user Data user yang akan dikirim
     */
    public void sendUserDataEmail(String toEmail, User user) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("User Data - " + user.getName());
            message.setText(buildUserEmailContent(user));
            
            mailSender.send(message);
            System.out.println("Single user email sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("Failed to send user data email: " + e.getMessage());
            throw new RuntimeException("Failed to send user data email", e);
        }
    }
    
    /**
     * Mengirim email untuk all users report
     * @param toEmail Email tujuan
     * @param users List of users yang akan dikirim
     */
    public void sendAllUsersDataEmail(String toEmail, List<User> users) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("All Users Data Report - Total: " + users.size());
            message.setText(buildAllUsersEmailContent(users));
            
            mailSender.send(message);
            System.out.println("All users report sent successfully to: " + toEmail);
        } catch (Exception e) {
            System.err.println("Failed to send all users report: " + e.getMessage());
            throw new RuntimeException("Failed to send all users report", e);
        }
    }
    
    /**
     * Build email content untuk single user
     */
    private String buildUserEmailContent(User user) {
        return "User Data Report\n" +
               "===================\n" +
               "ID: " + user.getId() + "\n" +
               "Name: " + user.getName() + "\n" +
               "Email: " + user.getEmail() + "\n" +
               "===================\n" +
               "\nThis is an automated email from Data Sender Application.";
    }
    
    /**
     * Build email content untuk all users
     */
    private String buildAllUsersEmailContent(List<User> users) {
        StringBuilder content = new StringBuilder();
        content.append("All Users Data Report\n");
        content.append("===================\n");
        content.append("Total Users: ").append(users.size()).append("\n\n");
        
        int counter = 1;
        for (User user : users) {
            content.append(counter++).append(". ");
            content.append("ID: ").append(user.getId()).append(" | ");
            content.append("Name: ").append(user.getName()).append(" | ");
            content.append("Email: ").append(user.getEmail());
            content.append("\n");
        }
        
        content.append("\n===================\n");
        content.append("This is an automated email from Data Sender Application.");
        
        return content.toString();
    }
}