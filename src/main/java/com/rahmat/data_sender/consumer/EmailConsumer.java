package com.rahmat.data_sender.consumer;

import java.util.List;
import java.util.Optional;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.rahmat.data_sender.dto.EmailMessage;
import com.rahmat.data_sender.model.User;
import com.rahmat.data_sender.service.EmailJobService;
import com.rahmat.data_sender.service.OrderEmailJobService;
import com.rahmat.data_sender.service.UserService;

@Component
public class EmailConsumer {
    
    @Autowired
    private EmailJobService emailJobService;
    
    @Autowired
    private OrderEmailJobService orderEmailService;
    
    @Autowired
    private UserService userService;
    
    @RabbitListener(queues = "email.queue")
    public void processEmailMessage(EmailMessage message) {
        System.out.println("Processing email message: " + message.getJobId());
        
        try {
            // Update status ke PROCESSING
            emailJobService.updateJobToProcessing(message.getJobId());
            
            // Simulasi delay processing (optional)
            Thread.sleep(2000); // 2 seconds
            
            // Process berdasarkan tipe email
            switch (message.getEmailType()) {
                case "SINGLE_USER":
                    processSingleUserEmail(message);
                    break;
                case "ALL_USERS":
                    processAllUsersEmail(message);
                    break;
                default:
                    throw new RuntimeException("Unknown email type: " + message.getEmailType());
            }
            
            // Update status ke COMPLETED
            emailJobService.updateJobToCompleted(message.getJobId());
            
        } catch (Exception e) {
            System.err.println("Error processing email job: " + e.getMessage());
            emailJobService.updateJobToFailed(message.getJobId(), e.getMessage());
        }
    }
    
    private void processSingleUserEmail(EmailMessage message) throws Exception {
        System.out.println("Sending single user email...");
        
        Optional<User> userOpt = userService.getUserById(message.getUserId());
        if (userOpt.isPresent()) {
            User user = userOpt.get();
            orderEmailService.sendUserDataEmail(message.getToEmail(), user);
            System.out.println("Single user email sent successfully to: " + message.getToEmail());
        } else {
            throw new RuntimeException("User not found with ID: " + message.getUserId());
        }
    }
    
    private void processAllUsersEmail(EmailMessage message) throws Exception {
        System.out.println("Sending all users report email...");
        
        List<User> users = userService.getAllUsers();
        orderEmailService.sendAllUsersDataEmail(message.getToEmail(), users);
        System.out.println("All users report email sent successfully to: " + message.getToEmail());
    }
}