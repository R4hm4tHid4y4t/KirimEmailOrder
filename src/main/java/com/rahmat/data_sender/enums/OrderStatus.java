package com.rahmat.data_sender.enums;

public enum OrderStatus {
    PENDING("Menunggu diproses"),
    PROCESSING("Sedang diproses"), 
    COMPLETED("Selesai"),
    CANCELLED("Dibatalkan"),
    SHIPPED("Dikirim"),
    DELIVERED("Diterima");
    
    private final String description;
    
    OrderStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}