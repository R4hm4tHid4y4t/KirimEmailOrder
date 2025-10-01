package com.rahmat.data_sender.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail() {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("rh6479458@gmail.com"); // harus sama dengan spring.mail.username
        message.setTo("ervan@pnp.ac");
        message.setSubject("Coba Kirim Email Spring Boot");
        message.setText("Halo, pesanan anda siap dikirim dengan produk Laptop seharga Rp.15.000.000.");

        mailSender.send(message);
        System.out.println("✅ Email berhasil dikirim!");
    }
}
