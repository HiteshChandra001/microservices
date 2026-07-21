package com.pm.authservice.config;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import com.pm.authservice.model.User;
import com.pm.authservice.service.UserService;
import com.pm.authservice.util.JwtUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

  private final UserService userService;
  private final JwtUtil jwtUtil;

  @Value("${app.frontend-url}")
  private String frontendUrl;

  public OAuth2LoginSuccessHandler(UserService userService, JwtUtil jwtUtil) {
    this.userService = userService;
    this.jwtUtil = jwtUtil;
  }

  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException {

    OAuth2AuthenticationToken oauthToken = (OAuth2AuthenticationToken) authentication;
    OAuth2User oauthUser = oauthToken.getPrincipal();
    String registrationId = oauthToken.getAuthorizedClientRegistrationId();

    String email = oauthUser.getAttribute("email");

    if (email == null && "github".equals(registrationId)) {
      email = oauthUser.getAttribute("login");
    }

    if (email == null) {
      throw new IllegalStateException("Email not provided by OAuth2 provider: " + registrationId);
    }

    User user = userService.findByEmail(email).orElse(null);
    if (user == null) {
      user = userService.registerOAuthUser(email);
    }

    String token = jwtUtil.generateToken(user.getEmail(), user.getRole());

    response.sendRedirect(frontendUrl + "/oauth/callback?token=" + token);
  }
}