package com.flashsale.inventory_booking_service.advice;

import lombok.Builder;
import lombok.Data;

import java.time.Instant;

@Data
@Builder
public class APIError {
    private String errorCode;
    private String message;
    private Instant timeStamp;

}
