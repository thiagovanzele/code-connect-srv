package br.com.code_connect.dto;

public record LoginResponse(String token, String type, long expiresIn, UserResponse user) {
}
