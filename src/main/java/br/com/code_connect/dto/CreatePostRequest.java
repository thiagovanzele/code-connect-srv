package br.com.code_connect.dto;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreatePostRequest(

		@NotBlank(message = "Informe o título.")
		@Size(max = 120, message = "O título deve ter no máximo 120 caracteres.")
		String title,

		@NotBlank(message = "Informe a descrição.")
		@Size(max = 1000, message = "A descrição deve ter no máximo 1000 caracteres.")
		String description,

		@Size(max = 20000, message = "O código deve ter no máximo 20000 caracteres.")
		String code,

		@Pattern(regexp = "^https?://\\S+$", message = "Informe uma URL que comece com http:// ou https://.")
		@Size(max = 2048, message = "A URL deve ter no máximo 2048 caracteres.")
		String thumbnailUrl,

		@Size(max = 5, message = "Informe no máximo 5 tags.")
		List<@NotBlank(message = "As tags não podem ser vazias.")
				@Size(max = 30, message = "Cada tag deve ter no máximo 30 caracteres.") String> tags) {

	public CreatePostRequest {
		code = code == null || code.isBlank() ? null : code;
		thumbnailUrl = thumbnailUrl == null || thumbnailUrl.isBlank() ? null : thumbnailUrl;
		tags = tags == null ? List.of() : tags;
	}

}
