package br.com.code_connect.dto;

import br.com.code_connect.model.Role;
import br.com.code_connect.model.User;

public record UserResponse(Long id, String name, String email, Role role, String username) {

	public static UserResponse from(User user) {
		return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole(),
				user.getHandle());
	}

}
