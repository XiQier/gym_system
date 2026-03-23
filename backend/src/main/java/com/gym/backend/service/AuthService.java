package com.gym.backend.service;

import com.gym.backend.domain.User;
import com.gym.backend.domain.UserRole;
import com.gym.backend.dto.auth.AuthUser;
import com.gym.backend.dto.auth.LoginRequest;
import com.gym.backend.dto.auth.LoginResponse;
import com.gym.backend.dto.auth.RegisterRequest;
import com.gym.backend.repository.UserRepository;
import com.gym.backend.security.JwtTokenProvider;
import java.util.Optional;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtTokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenProvider = tokenProvider;
    }

    public LoginResponse login(LoginRequest request, long expirationSeconds) {
        Optional<User> userOptional = userRepository.findByPhone(request.getPhone());
        User user = userOptional.orElseThrow(() -> new IllegalArgumentException("账号或密码错误"));
        if (!passwordEncoder.matches(request.getPassword(), user.getPasswordHash())) {
            throw new IllegalArgumentException("账号或密码错误");
        }
        String token = tokenProvider.createToken(String.valueOf(user.getId()), user.getRole().name());
        AuthUser authUser = new AuthUser(user.getId(), user.getName(), user.getRole().name(), user.getPhone());
        return new LoginResponse(token, expirationSeconds, authUser);
    }

    public AuthUser register(RegisterRequest request) {
        if (userRepository.existsByPhone(request.getPhone())) {
            throw new IllegalArgumentException("手机号已注册");
        }
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("两次密码不一致");
        }
        if (request.getRole() != null && request.getRole() != UserRole.MEMBER) {
            throw new IllegalArgumentException("鍏紑娉ㄥ唽浠呮敮鎸佷細鍛樿处鍙?");
        }
        User user = new User();
        user.setName(request.getName());
        user.setPhone(request.getPhone());
        user.setRole(UserRole.MEMBER);
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        User saved = userRepository.save(user);
        return new AuthUser(saved.getId(), saved.getName(), saved.getRole().name(), saved.getPhone());
    }

    public int sendResetCode(String phone) {
        if (!userRepository.existsByPhone(phone)) {
            throw new IllegalArgumentException("手机号不存在");
        }
        return 60;
    }

    public boolean resetPassword(String phone, String newPassword, String confirmPassword) {
        if (!newPassword.equals(confirmPassword)) {
            throw new IllegalArgumentException("两次密码不一致");
        }
        User user = userRepository.findByPhone(phone).orElseThrow(() -> new IllegalArgumentException("手机号不存在"));
        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return true;
    }
}
