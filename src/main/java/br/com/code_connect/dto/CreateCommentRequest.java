package br.com.code_connect.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateCommentRequest(

		@NotBlank(message = "Escreva o comentário.")
		@Size(max = 1000, message = "O comentário deve ter no máximo 1000 caracteres.")
		String content,

		Long parentId) {
}
