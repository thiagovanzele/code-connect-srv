package br.com.code_connect.dto;

import br.com.code_connect.model.User;

public record AuthorResponse(String username, String name) {

	public static AuthorResponse from(User user) {
		return new AuthorResponse(user.getHandle(), user.getName());
	}

}
