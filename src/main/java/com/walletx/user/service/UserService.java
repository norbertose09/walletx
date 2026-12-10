package com.walletx.user.service;

import com.walletx.common.exception.EmailAlreadyExistsException;
import com.walletx.user.dto.request.RegisterUserRequest;
import com.walletx.user.dto.response.UserResponse;
import com.walletx.user.repository.UserRepository;
import com.walletx.user.entity.User;

import com.walletx.wallet.service.WalletService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.crypto.password.PasswordEncoder;
import java.nio.charset.StandardCharsets;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WalletService walletService;
    private final PasswordEncoder passwordEncoder;

    //constructor injection
    public UserService(UserRepository userRepository, WalletService walletService, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.walletService = walletService;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserResponse register(RegisterUserRequest request){

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException(email);
        }

        int passwordBytes = request.password()
                .getBytes(StandardCharsets.UTF_8).length;

        if (passwordBytes > 72) {
            throw new IllegalArgumentException(
                    "Password exceeds the maximum supported length"
            );
        }

        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(email);

        String hashedPassword = passwordEncoder.encode(request.password());
        user.setPasswordHash(hashedPassword);

        User savedUser = userRepository.save(user);

        walletService.createDefaultWallet(savedUser);

        return new UserResponse(
                savedUser.getId(),
                savedUser.getFullName(),
                savedUser.getEmail(),
                savedUser.getCreatedAt()
                );
    }
}
