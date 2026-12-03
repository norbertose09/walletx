package com.walletx.user.service;

import com.walletx.common.exception.EmailAlreadyExistsException;
import com.walletx.user.dto.request.RegisterUserRequest;
import com.walletx.user.dto.response.UserResponse;
import com.walletx.user.repository.UserRepository;
import com.walletx.user.entity.User;

import com.walletx.wallet.service.WalletService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final WalletService walletService;

    //constructor injection
    public UserService(UserRepository userRepository, WalletService walletService) {
        this.userRepository = userRepository;
        this.walletService = walletService;
    }

    @Transactional
    public UserResponse register(RegisterUserRequest request){

        String email = request.email()
                .trim()
                .toLowerCase(Locale.ROOT);

        if(userRepository.existsByEmail(email)){
            throw new EmailAlreadyExistsException(email);
        }

        User user = new User();

        user.setFullName(request.fullName().trim());
        user.setEmail(email);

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
