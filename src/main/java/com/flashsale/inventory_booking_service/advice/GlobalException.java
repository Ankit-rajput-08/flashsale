package com.flashsale.inventory_booking_service.advice;

import com.flashsale.inventory_booking_service.enums.ErrorCode;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;

@RestControllerAdvice
public class GlobalException {

    private ResponseEntity<APIError> error(HttpStatus status,
                                           ErrorCode errorCode,
                                           String message){
        return ResponseEntity.status(status)
                .body(APIError.builder()
                        .errorCode(errorCode.toString())
                        .message(message)
                        .timeStamp(Instant.now())
                        .build());
    }
}
