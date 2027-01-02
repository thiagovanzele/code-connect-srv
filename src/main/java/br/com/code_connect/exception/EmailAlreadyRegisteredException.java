package br.com.code_connect.exception;

public class EmailAlreadyRegisteredException extends RuntimeException {

	public EmailAlreadyRegisteredException() {
		super("Email já cadastrado.");
	}

}
