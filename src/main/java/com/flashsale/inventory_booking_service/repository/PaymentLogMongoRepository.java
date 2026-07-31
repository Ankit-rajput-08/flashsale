package com.flashsale.inventory_booking_service.repository;

import com.flashsale.inventory_booking_service.entity.PaymentLogDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaymentLogMongoRepository extends MongoRepository<PaymentLogDocument, String> {
}
