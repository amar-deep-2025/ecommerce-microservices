package com.ecom.order_service.dto;

import java.time.LocalDateTime;

public class ApiResponseDto {

    private String path;
    private String message;
    private int statueCode;
    private LocalDateTime timestamp;

    public ApiResponseDto(String path, String message, int statueCode,LocalDateTime timestamp) {
        this.path = path;
        this.message = message;
        this.statueCode = statueCode;
        this.timestamp = timestamp;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatueCode() {
        return statueCode;
    }

    public void setStatueCode(int statueCode) {
        this.statueCode = statueCode;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

}
