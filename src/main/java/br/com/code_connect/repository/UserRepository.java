package br.com.code_connect.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import br.com.code_connect.model.User;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

}
