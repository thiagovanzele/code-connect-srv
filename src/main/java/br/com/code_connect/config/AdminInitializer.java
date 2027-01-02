package br.com.code_connect.config;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import br.com.code_connect.dto.SignupRequest;
import br.com.code_connect.model.Role;
import br.com.code_connect.model.User;
import br.com.code_connect.service.UserService;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Component
@Order(2)
public class AdminInitializer implements ApplicationRunner {

	private final UserService userService;

	private final String name;

	private final String email;

	private final String password;

	public AdminInitializer(UserService userService,
			@Value("${app.admin.name}") String name,
			@Value("${app.admin.email}") String email,
			@Value("${app.admin.password}") String password) {
		this.userService = userService;
		this.name = name;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments args) {
		if (email.isBlank() || password.isBlank()) {
			return;
		}
		if (password.length() < SignupRequest.MIN_PASSWORD_LENGTH
				|| password.getBytes(StandardCharsets.UTF_8).length > SignupRequest.MAX_PASSWORD_BYTES) {
			throw new IllegalStateException("ADMIN_SENHA deve ter no mínimo 8 caracteres e no máximo 72 bytes.");
		}
		Optional<User> existing = userService.findByEmail(email);
		if (existing.isEmpty()) {
			userService.create(name, email, password, Role.ADMIN);
			log.info("Usuário admin criado.");
		} else if (existing.get().getRole() != Role.ADMIN) {
			log.warn("O email de ADMIN_EMAIL já está cadastrado sem a role ADMIN; nada foi alterado.");
		}
	}

}
