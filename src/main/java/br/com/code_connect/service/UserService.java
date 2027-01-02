package br.com.code_connect.service;

import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.code_connect.exception.EmailAlreadyRegisteredException;
import br.com.code_connect.model.Role;
import br.com.code_connect.model.User;
import br.com.code_connect.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

	private final UserRepository userRepository;

	private final PasswordEncoder passwordEncoder;

	@Override
	public UserDetails loadUserByUsername(String username) {
		return findByEmail(username)
				.orElseThrow(() -> new UsernameNotFoundException("Usuário não encontrado."));
	}

	public Optional<User> findByEmail(String email) {
		return userRepository.findByEmail(normalize(email));
	}

	public User create(String name, String email, String rawPassword, Role role) {
		String normalizedEmail = normalize(email);
		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new EmailAlreadyRegisteredException();
		}
		User user = new User(name, normalizedEmail, passwordEncoder.encode(rawPassword), role);
		try {
			return userRepository.saveAndFlush(user);
		} catch (DataIntegrityViolationException exception) {
			// Outro cadastro com o mesmo email foi gravado depois da consulta acima
			throw new EmailAlreadyRegisteredException();
		}
	}

	private String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

}
