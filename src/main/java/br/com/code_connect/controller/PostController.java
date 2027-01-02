package br.com.code_connect.controller;

import java.time.Instant;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.util.MultiValueMap;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.code_connect.dto.CreatePostRequest;
import br.com.code_connect.dto.LikeResponse;
import br.com.code_connect.dto.PostDetailsResponse;
import br.com.code_connect.dto.PostPageResponse;
import br.com.code_connect.dto.PostSort;
import br.com.code_connect.model.User;
import br.com.code_connect.service.PostService;
import br.com.code_connect.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/posts")
@RequiredArgsConstructor
public class PostController {

	private final PostService postService;

	private final UserService userService;

	@GetMapping
	public PostPageResponse search(
			@RequestParam(required = false) String q,
			// Como List<String>, uma tag com vírgula seria quebrada em duas
			@RequestParam MultiValueMap<String, String> params,
			@RequestParam(required = false) PostSort sort,
			@RequestParam(defaultValue = "0") @Min(value = 0, message = "A página começa em 0.") int page,
			@RequestParam(defaultValue = "12")
			@Min(value = 1, message = "O tamanho vai de 1 a 50.")
			@Max(value = 50, message = "O tamanho vai de 1 a 50.") int size,
			@AuthenticationPrincipal Jwt jwt) {
		return postService.search(q, params.get("tag"), sort, page, size, userId(jwt));
	}

	@GetMapping("/{id}")
	public PostDetailsResponse findById(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		return postService.findById(id, userId(jwt));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PostDetailsResponse create(@Valid @RequestBody CreatePostRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		User author = userService.getById(userId(jwt));
		return postService.create(author, request, Instant.now());
	}

	@PutMapping("/{id}/like")
	public LikeResponse like(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		return postService.like(id, userId(jwt));
	}

	@DeleteMapping("/{id}/like")
	public LikeResponse unlike(@PathVariable Long id, @AuthenticationPrincipal Jwt jwt) {
		return postService.unlike(id, userId(jwt));
	}

	@PostMapping("/{id}/shares")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void share(@PathVariable Long id) {
		postService.share(id);
	}

	/** Nulo para visitante. */
	private Long userId(Jwt jwt) {
		return jwt == null ? null : Long.valueOf(jwt.getSubject());
	}

}
