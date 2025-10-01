package com.rahmat.data_sender.service;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.rahmat.data_sender.model.User;
import com.rahmat.data_sender.repository.UserRepository;

@Service
public class UserService {
    
    @Autowired
    private UserRepository userRepository;
    
    // Mendapatkan semua user
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    // Mendapatkan user berdasarkan ID
    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }
    
    // Membuat user baru
    public User createUser(User user) {
        // Validasi email tidak boleh duplikat
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email sudah terdaftar: " + user.getEmail());
        }
        return userRepository.save(user);
    }
    
    // Update user
    public User updateUser(Long id, User userDetails) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User tidak ditemukan dengan ID: " + id));
        
        // Update fields
        user.setName(userDetails.getName());
        user.setEmail(userDetails.getEmail());
        user.setPhone(userDetails.getPhone());
        
        return userRepository.save(user);
    }
    
    // Hapus user
    public void deleteUser(Long id) {
        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User tidak ditemukan dengan ID: " + id);
        }
        userRepository.deleteById(id);
    }
    
    // Mencari user berdasarkan email
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email);
    }
}