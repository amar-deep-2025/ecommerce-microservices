package com.ecom.product_service.dto;


import java.time.LocalDateTime;



public class ApiResponseDto {


    private String ipAddress;
    private String message;
    private int statusCode;
    private LocalDateTime createdAt;

    public ApiResponseDto(String ipAddress, String message, int statusCode, LocalDateTime createdAt) {
        this.ipAddress = ipAddress;
        this.message = message;
        this.statusCode = statusCode;
        this.createdAt = createdAt;
    }


    public String getIpAddress() {
        return ipAddress;
    }

    public void setIpAddress(String ipAddress) {
        this.ipAddress = ipAddress;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
