package br.com.code_connect.dto;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import br.com.code_connect.model.Comment;

public record CommentResponse(Long id, AuthorResponse author, String content, Instant createdAt,
		List<CommentResponse> replies) {

	/** A lista de respostas nasce vazia e mutável, para o service montar a árvore. */
	public static CommentResponse from(Comment comment) {
		return new CommentResponse(comment.getId(), AuthorResponse.from(comment.getAuthor()), comment.getContent(),
				comment.getCreatedAt(), new ArrayList<>());
	}

}
