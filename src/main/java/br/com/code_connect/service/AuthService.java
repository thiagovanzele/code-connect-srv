package br.com.code_connect.service;

import java.time.Duration;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import br.com.code_connect.config.JwtProperties;
import br.com.code_connect.dto.LoginRequest;
import br.com.code_connect.dto.LoginResponse;
import br.com.code_connect.dto.SignupRequest;
import br.com.code_connect.dto.UserResponse;
import br.com.code_connect.model.Role;
import br.com.code_connect.model.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserService userService;

	private final TokenService tokenService;

	private final AuthenticationManager authenticationManager;

	private final JwtProperties jwtProperties;

	public UserResponse signup(SignupRequest request) {
		User user = userService.create(request.name(), request.email(), request.password(), Role.USUARIO);
		return UserResponse.from(user);
	}

	public LoginResponse login(LoginRequest request) {
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.email(), request.password()));
		User user = (User) authentication.getPrincipal();
		Duration expiration = request.rememberMe()
				? jwtProperties.rememberMeExpiration()
				: jwtProperties.expiration();
		String token = tokenService.generate(user, expiration);
		return new LoginResponse(token, "Bearer", expiration.toSeconds(), UserResponse.from(user));
	}

}
