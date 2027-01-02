package br.com.code_connect.exception;

/** Token válido de um usuário que não existe mais. */
public class InvalidSessionException extends RuntimeException {

	public InvalidSessionException() {
		super("Sessão inválida. Entre novamente.");
	}

}
