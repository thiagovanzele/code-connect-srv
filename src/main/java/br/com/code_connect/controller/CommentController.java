package br.com.code_connect.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.code_connect.dto.CommentResponse;
import br.com.code_connect.dto.CreateCommentRequest;
import br.com.code_connect.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/posts/{postId}/comments")
@RequiredArgsConstructor
public class CommentController {

	private final CommentService commentService;

	@GetMapping
	public List<CommentResponse> findByPost(@PathVariable Long postId) {
		return commentService.findByPost(postId);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CommentResponse create(@PathVariable Long postId, @Valid @RequestBody CreateCommentRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		return commentService.create(postId, Long.valueOf(jwt.getSubject()), request);
	}

}
