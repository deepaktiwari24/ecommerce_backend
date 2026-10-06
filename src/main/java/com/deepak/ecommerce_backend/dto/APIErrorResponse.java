package com.deepak.ecommerce_backend.dto;

import java.time.Instant;
import java.util.Map;

public record APIErrorResponse (
        String status,
        String message,
        int errorCode,
        Instant timestamp,
        Map<String, String> validations
) {

    public APIErrorResponse(String status, String message, int errorCode, Instant timestamp){
       this(status, message, errorCode, timestamp, null);
    }

}
