package com.flashsale.inventory_booking_service.specification;

import com.flashsale.inventory_booking_service.entity.UserEntity;
import com.flashsale.inventory_booking_service.enums.Role;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;

public class UserSpecification {

    public static Specification<UserEntity> filterUsers(String search, Role role) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (StringUtils.hasText(search)) {
                String searchTerm = "%" + search.toLowerCase() + "%";
                Predicate nameMatch = cb.like(cb.lower(root.get("userName")), searchTerm);
                Predicate emailMatch = cb.like(cb.lower(root.get("email")), searchTerm);
                predicates.add(cb.or(nameMatch, emailMatch));
            }

            if (role != null) {
                predicates.add(cb.equal(root.get("role"), role));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}