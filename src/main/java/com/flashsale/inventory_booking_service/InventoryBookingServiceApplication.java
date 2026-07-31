package com.flashsale.inventory_booking_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class InventoryBookingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventoryBookingServiceApplication.class, args);
	}

}
