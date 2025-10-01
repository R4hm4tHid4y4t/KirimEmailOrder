package com.rahmat.data_sender.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.rahmat.data_sender.model.EmailJob;
import com.rahmat.data_sender.model.User;
import com.rahmat.data_sender.service.EmailJobService;
import com.rahmat.data_sender.service.UserService;

@RestController
@RequestMapping("/api/email")
@CrossOrigin(origins = "*")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private EmailJobService emailJobService;
    
    @Autowired
    private JavaMailSender mailSender;
    
    // GET - Mendapatkan semua user
    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
    
    // GET - Mendapatkan user berdasarkan ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return userService.getUserById(id)
            .map(user -> ResponseEntity.ok().body(user))
            .orElse(ResponseEntity.notFound().build());
    }
    
    // POST - Membuat user baru
    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }
    
    // PUT - Update user
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User userDetails) {
        try {
            User updatedUser = userService.updateUser(id, userDetails);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    
    // DELETE - Hapus user
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    // Endpoint untuk mengirim data user via email dengan status tracking
    @PostMapping("/{id}/send-email-async")
    public ResponseEntity<?> sendUserDataByEmailAsync(@PathVariable Long id, @RequestParam String toEmail) {
        try {
            userService.getUserById(id)
                .orElseThrow(() -> new RuntimeException("User tidak ditemukan dengan ID: " + id));
            
            String jobId = emailJobService.createSingleUserEmailJob(id, toEmail);
            
            return ResponseEntity.ok().body(Map.of(
                "message", "Email job berhasil dibuat",
                "jobId", jobId,
                "status", "PENDING",
                "checkStatusUrl", "/api/users/email-status/" + jobId
            ));
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Gagal membuat email job: " + e.getMessage());
        }
    }

    // Endpoint untuk mengirim laporan semua users dengan status tracking
    @PostMapping("/send-report-async")
    public ResponseEntity<?> sendUsersReportAsync(@RequestParam String toEmail) {
        try {
            String jobId = emailJobService.createAllUsersReportJob(toEmail);
            
            return ResponseEntity.ok().body(Map.of(
                "message", "Email report job berhasil dibuat",
                "jobId", jobId,
                "status", "PENDING",
                "checkStatusUrl", "/api/users/email-status/" + jobId
            ));
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Gagal membuat email report job: " + e.getMessage());
        }
    }

    // Endpoint untuk cek status email job
    @GetMapping("/email-status/{jobId}")
    public ResponseEntity<?> checkEmailJobStatus(@PathVariable String jobId) {
        try {
            Optional<EmailJob> jobOpt = emailJobService.getJobStatus(jobId);
            
            if (jobOpt.isPresent()) {
                EmailJob job = jobOpt.get();
                return ResponseEntity.ok().body(Map.of(
                    "jobId", job.getJobId(),
                    "status", job.getStatus(),
                    "statusDescription", job.getStatus().getDescription(),
                    "toEmail", job.getToEmail(),
                    "emailType", job.getEmailType(),
                    "createdAt", job.getCreatedAt(),
                    "processedAt", job.getProcessedAt() != null ? job.getProcessedAt() : "",
                    "completedAt", job.getCompletedAt() != null ? job.getCompletedAt() : "",
                    "errorMessage", job.getErrorMessage() != null ? job.getErrorMessage() : ""
                ));
            } else {
                return ResponseEntity.notFound().build();
            }
            
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error checking job status: " + e.getMessage());
        }
    }

    // Endpoint untuk melihat history email jobs berdasarkan email
    @GetMapping("/email-history")
    public ResponseEntity<?> getEmailHistory(@RequestParam String email) {
        try {
            List<EmailJob> jobs = emailJobService.getJobsByEmail(email);
            return ResponseEntity.ok().body(jobs);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body("Error getting email history: " + e.getMessage());
        }
    }
    
    // TEST ENDPOINT - Untuk testing konfigurasi email
    @PostMapping("/test-email")
    public ResponseEntity<?> testEmail(@RequestParam String toEmail) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(toEmail);
            message.setSubject("Status Pesanan Anda");
            message.setText("Halo! Anda melakukan pemesanan laptop dengan harga Rp.10.000.000 .\n\nJika Anda menerima email ini, konfigurasi email sudah benar.");
            
            mailSender.send(message);
            
            return ResponseEntity.ok().body(Map.of(
                "success", true,
                "message", "Test email berhasil dikirim ke " + toEmail
            ));
        } catch (MailException e) {
            return ResponseEntity.badRequest().body(Map.of(
                "success", false,
                "message", "Gagal mengirim email: " + e.getMessage(),
                "errorType", e.getClass().getSimpleName()
            ));
        }
    }
}