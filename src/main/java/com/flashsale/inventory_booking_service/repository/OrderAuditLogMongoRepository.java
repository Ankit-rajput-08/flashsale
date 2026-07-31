package com.flashsale.inventory_booking_service.repository;

import com.flashsale.inventory_booking_service.document.OrderAuditLogDocument;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderAuditLogMongoRepository extends MongoRepository<OrderAuditLogDocument, String> {
    List<OrderAuditLogDocument> findByOrderId(Long orderId);
}