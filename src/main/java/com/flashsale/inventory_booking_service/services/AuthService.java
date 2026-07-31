package com.flashsale.inventory_booking_service.services;


//import com.flashsale.inventory_booking_service.dtos.request.LoginRequest;
//import com.flashsale.inventory_booking_service.dtos.request.RegisterRequest;
//import com.flashsale.inventory_booking_service.dtos.response.AuthResponse;
//import com.flashsale.inventory_booking_service.dtos.response.UserResponse;
import com.flashsale.inventory_booking_service.dtos.request.LoginRequest;
import com.flashsale.inventory_booking_service.dtos.request.RegisterRequest;
import com.flashsale.inventory_booking_service.dtos.response.AuthResponse;
import com.flashsale.inventory_booking_service.dtos.response.UserResponse;
import com.flashsale.inventory_booking_service.entity.UserEntity;
import com.flashsale.inventory_booking_service.enums.Role;
import com.flashsale.inventory_booking_service.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final MailService mailService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtService jwtService,MailService mailService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.mailService = mailService;
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email is already registered!");
        }
        if (userRepository.existsByUserName(request.userName())) {
            throw new IllegalArgumentException("Username is already taken!");
        }

        UserEntity user = UserEntity.builder()
                .userName(request.userName())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(Role.USER)
                .build();

        UserEntity savedUser = userRepository.save(user);

        String token = jwtService.generateToken(savedUser.getEmail());
        UserResponse userResponse = new UserResponse(
                savedUser.getId(),
                savedUser.getUserName(),
                savedUser.getEmail(),
                savedUser.getRole().name(),
                savedUser.getCreatedAt()
        );
        mailService.signUpMail(savedUser.getEmail(), savedUser.getUserName());

        return new AuthResponse(token, userResponse);
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        UserEntity user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new IllegalArgumentException("Invalid email or password"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid email or password");
        }

        String token = jwtService.generateToken(user.getEmail());
        UserResponse userResponse = new UserResponse(
                user.getId(),
                user.getUserName(),
                user.getEmail(),
                user.getRole().name(),
                user.getCreatedAt()
        );
        mailService.loginAlertMail(user.getEmail(),user.getUserName());

        return new AuthResponse(token, userResponse);
    }
}