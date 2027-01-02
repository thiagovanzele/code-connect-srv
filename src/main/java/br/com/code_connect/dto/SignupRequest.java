package br.com.code_connect.dto;

import java.nio.charset.StandardCharsets;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SignupRequest(

		@NotBlank(message = "Informe o nome.")
		@Size(max = 255, message = "O nome deve ter no máximo 255 caracteres.")
		String name,

		@NotBlank(message = "Informe o email.")
		@Email(message = "Informe um email válido.")
		@Size(max = 255, message = "O email deve ter no máximo 255 caracteres.")
		String email,

		@NotBlank(message = "Informe a senha.")
		@Size(min = SignupRequest.MIN_PASSWORD_LENGTH, message = "A senha deve ter no mínimo 8 caracteres.")
		String password) {

	public static final int MIN_PASSWORD_LENGTH = 8;

	/** Limite do BCrypt, contado em bytes e não em caracteres. */
	public static final int MAX_PASSWORD_BYTES = 72;

	@AssertTrue(message = "A senha é longa demais.")
	public boolean isPasswordWithinLimit() {
		return password == null || password.getBytes(StandardCharsets.UTF_8).length <= MAX_PASSWORD_BYTES;
	}

}
