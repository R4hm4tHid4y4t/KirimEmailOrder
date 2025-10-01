package com.rahmat.data_sender.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rahmat.data_sender.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Method untuk mencari user berdasarkan email
    User findByEmail(String email);
    
    // Method untuk mengecek apakah email sudah ada
    boolean existsByEmail(String email);
}