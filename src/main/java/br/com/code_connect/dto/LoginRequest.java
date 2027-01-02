package br.com.code_connect.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(

		@JsonAlias("identifier")
		@NotBlank(message = "Informe o email.")
		String email,

		@NotBlank(message = "Informe a senha.")
		String password,

		Boolean rememberMe) {

	public LoginRequest {
		rememberMe = Boolean.TRUE.equals(rememberMe);
	}

}
