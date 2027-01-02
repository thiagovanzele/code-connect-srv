package br.com.code_connect.config;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import br.com.code_connect.service.UserService;
import lombok.RequiredArgsConstructor;

@Component
@Order(1)
@RequiredArgsConstructor
public class UsernameInitializer implements ApplicationRunner {

	private final UserService userService;

	@Override
	public void run(ApplicationArguments args) {
		userService.assignMissingHandles();
	}

}
