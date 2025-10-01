package com.rahmat.data_sender.enums;

public enum EmailStatus {
    PENDING("Menunggu diproses"),
    PROCESSING("Sedang diproses"),
    COMPLETED("Berhasil dikirim"),
    FAILED("Gagal dikirim");
    
    private final String description;
    
    EmailStatus(String description) {
        this.description = description;
    }
    
    public String getDescription() {
        return description;
    }
}