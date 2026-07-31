package com.flashsale.inventory_booking_service.services;

import com.flashsale.inventory_booking_service.advice.exception.ResourceNotFound;
import com.flashsale.inventory_booking_service.dtos.request.UpdateUserRequest;
import com.flashsale.inventory_booking_service.dtos.response.UserResponse;
import com.flashsale.inventory_booking_service.entity.UserEntity;
import com.flashsale.inventory_booking_service.enums.Role;
import com.flashsale.inventory_booking_service.repository.UserRepository;
import com.flashsale.inventory_booking_service.specification.UserSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.util.UUID;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public UserResponse getUserById(UUID id){
        UserEntity user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFound("user not found with id " + id));
        return mapToResponse(user);
    }

    @org.springframework.transaction.annotation.Transactional(readOnly = true)
    public Page<UserResponse> getAllUser(int page, int size, String sortBy, String direction, String search, Role role){
        Sort sort = direction.equalsIgnoreCase("ASC") ? Sort.by(sortBy).ascending() : Sort.by(sortBy).descending();
        Pageable pageable = PageRequest.of(page, size, sort);

        Specification<UserEntity> spec = UserSpecification.filterUsers(search, role);

        return userRepository.findAll(spec, pageable).map(this::mapToResponse);


    }

    @org.springframework.transaction.annotation.Transactional

    public UserResponse updateUser(UUID id, UpdateUserRequest request) {
        UserEntity user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFound("User not found with ID: " + id));

        if (!user.getUserName().equals(request.userName()) && userRepository.existsByUserName(request.userName())) {
            throw new IllegalArgumentException("Username already taken: " + request.userName());
        }

        user.setUserName(request.userName());
        UserEntity updatedUser = userRepository.save(user);

        return mapToResponse(updatedUser);
    }

    @org.springframework.transaction.annotation.Transactional
    public void deleteUser(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFound("User not found with ID: " + id);
        }
        userRepository.deleteById(id);
    }

    private UserResponse mapToResponse(UserEntity user) {
        return new UserResponse(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt()
        );
    }
}
