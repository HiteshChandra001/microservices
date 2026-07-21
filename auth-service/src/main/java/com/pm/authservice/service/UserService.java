package com.pm.authservice.service;

import java.util.Optional;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.pm.authservice.dto.LoginRequestDTO;
import com.pm.authservice.model.User;
import com.pm.authservice.repository.UserRepository;

@Service
public class UserService {

  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
    this.userRepository = userRepository;
    this.passwordEncoder = passwordEncoder;
  }
  
  public Optional<User> findByEmail(String email) {
    return userRepository.findByEmail(email);
  }

  public void register(LoginRequestDTO loginRequestDTO) {
    User user = new User();
    user.setEmail(loginRequestDTO.getEmail());
    user.setPassword(loginRequestDTO.getPassword());
    user.setRole("ADMIN");
    userRepository.save(user);
  }

  public User registerOAuthUser(String email) {
    User user = new User();
    user.setEmail(email);
    user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
    user.setRole("USER");
    return userRepository.save(user);
  }
}
