package com.pm.authservice.service;

import java.util.Optional;

import org.springframework.stereotype.Service;

import com.pm.authservice.dto.LoginRequestDTO;
import com.pm.authservice.model.User;
import com.pm.authservice.repository.UserRepository;

@Service
public class UserService {

  private final UserRepository userRepository;

  public UserService(UserRepository userRepository) {
    this.userRepository = userRepository;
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
}
