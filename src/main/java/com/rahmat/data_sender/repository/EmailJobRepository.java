package com.rahmat.data_sender.repository;

import com.rahmat.data_sender.model.EmailJob;
import com.rahmat.data_sender.enums.EmailStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmailJobRepository extends JpaRepository<EmailJob, Long> {
    Optional<EmailJob> findByJobId(String jobId);
    List<EmailJob> findByStatus(EmailStatus status);
    List<EmailJob> findByToEmailOrderByCreatedAtDesc(String toEmail);
    List<EmailJob> findByOrderId(Long orderId);
}