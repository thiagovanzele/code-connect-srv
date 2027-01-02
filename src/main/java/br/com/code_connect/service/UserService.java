package br.com.code_connect.service;

import java.text.Normalizer;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import br.com.code_connect.exception.EmailAlreadyRegisteredException;
import br.com.code_connect.exception.InvalidSessionException;
import br.com.code_connect.model.Role;
import br.com.code_connect.model.User;
import br.com.code_connect.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserService implements UserDetailsService {

	private static final int MAX_HANDLE_BASE_LENGTH = 50;

	private static final int MAX_CREATE_ATTEMPTS = 3;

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
		String encodedPassword = passwordEncoder.encode(rawPassword);
		for (int attempt = 1;; attempt++) {
			User user = new User(name, normalizedEmail, encodedPassword, role, generateHandle(name));
			try {
				return userRepository.saveAndFlush(user);
			} catch (DataIntegrityViolationException exception) {
				// Outro cadastro gravou o mesmo email ou o mesmo handle depois das consultas acima
				if (userRepository.existsByEmail(normalizedEmail)) {
					throw new EmailAlreadyRegisteredException();
				}
				if (attempt == MAX_CREATE_ATTEMPTS) {
					throw exception;
				}
			}
		}
	}

	public User getById(Long id) {
		return userRepository.findById(id)
				.orElseThrow(InvalidSessionException::new);
	}

	public void assignMissingHandles() {
		for (User user : userRepository.findByHandleIsNull()) {
			user.assignHandle(generateHandle(user.getName()));
			userRepository.saveAndFlush(user);
		}
	}

	/** Primeiro e último nome, sem acentos, com um número se já existir. */
	private String generateHandle(String name) {
		String plainName = Normalizer.normalize(name, Normalizer.Form.NFD)
				.replaceAll("\\p{M}+", "")
				.toLowerCase(Locale.ROOT);
		List<String> parts = Arrays.stream(plainName.split("[^\\p{L}\\p{N}]+"))
				.filter((String part) -> !part.isEmpty())
				.toList();
		String base = "usuario";
		if (parts.size() == 1) {
			base = parts.getFirst();
		} else if (parts.size() > 1) {
			base = parts.getFirst() + "." + parts.getLast();
		}
		if (base.length() > MAX_HANDLE_BASE_LENGTH) {
			base = base.substring(0, MAX_HANDLE_BASE_LENGTH);
		}
		String handle = base;
		for (int number = 2; userRepository.existsByHandle(handle); number++) {
			handle = base + number;
		}
		return handle;
	}

	private String normalize(String email) {
		return email.trim().toLowerCase(Locale.ROOT);
	}

}
