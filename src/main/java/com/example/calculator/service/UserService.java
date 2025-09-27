package com.example.calculator.service;

import java.time.LocalDateTime;
import java.util.Optional;
import com.example.calculator.model.UserEntity;
import com.example.calculator.repository.UserRepository;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements UserDetailsService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private static final int MAX_FAILED_ATTEMPTS = 3;
    private static final long LOCK_DURATION = 5 * 60;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void register(String username, String password) {
        if (userRepository.findByUsername(username).isPresent()) {
            throw new IllegalArgumentException("Пользователь уже существует");
        }
        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole("ROLE_USER");
        userRepository.save(user);
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity user = userRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (user.getLockTime() != null) {
            if (user.getLockTime().isAfter(LocalDateTime.now())) {
                throw new LockedException("Аккаунт заблокирован до " + user.getLockTime());
            } else {
                user.setFailedAttempts(0);
                user.setLockTime(null);
                userRepository.save(user);
            }
        }

        return org.springframework.security.core.userdetails.User.builder()
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRole().replace("ROLE_", ""))
            .build();
    }

    public void increaseFailedAttempts(UserEntity user) {
        int newFail = user.getFailedAttempts() + 1;
        user.setFailedAttempts(newFail);
        if (newFail >= MAX_FAILED_ATTEMPTS) {
            user.setLockTime(LocalDateTime.now().plusSeconds(LOCK_DURATION));
        }
        userRepository.save(user);
    }

    public int getRemainingAttempts(String username) {
        Optional<UserEntity> optionalUserEntity = userRepository.findByUsername(username);
        if (optionalUserEntity.isPresent()) {
            return MAX_FAILED_ATTEMPTS - optionalUserEntity.get().getFailedAttempts();
        } else {
            return MAX_FAILED_ATTEMPTS;
        }
    }
    public int getTimeoutMinutes(String username) {
        Optional<UserEntity> optionalUserEntity = userRepository.findByUsername(username);
        if (optionalUserEntity.isPresent()) {
            return (int) (LOCK_DURATION / 60);
        } else {
            return 0;
        }
    }
}

