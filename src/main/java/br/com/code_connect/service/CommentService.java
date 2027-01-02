package br.com.code_connect.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.code_connect.dto.CommentResponse;
import br.com.code_connect.dto.CreateCommentRequest;
import br.com.code_connect.exception.ResourceNotFoundException;
import br.com.code_connect.model.Comment;
import br.com.code_connect.model.Post;
import br.com.code_connect.model.User;
import br.com.code_connect.repository.CommentRepository;
import br.com.code_connect.repository.PostRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CommentService {

	private static final String POST_NOT_FOUND = "Post não encontrado.";

	private final CommentRepository commentRepository;

	private final PostRepository postRepository;

	private final UserService userService;

	@Transactional(readOnly = true)
	public List<CommentResponse> findByPost(Long postId) {
		if (!postRepository.existsById(postId)) {
			throw new ResourceNotFoundException(POST_NOT_FOUND);
		}
		List<Comment> comments = commentRepository.findByPostWithAuthor(postId);
		Map<Long, CommentResponse> roots = new LinkedHashMap<>();
		List<Comment> replies = new ArrayList<>();
		for (Comment comment : comments) {
			if (comment.getParent() == null) {
				roots.put(comment.getId(), CommentResponse.from(comment));
			} else {
				replies.add(comment);
			}
		}
		for (Comment reply : replies) {
			roots.get(reply.getParent().getId()).replies().add(CommentResponse.from(reply));
		}
		return List.copyOf(roots.values());
	}

	@Transactional
	public CommentResponse create(Long postId, Long userId, CreateCommentRequest request) {
		User author = userService.getById(userId);
		Post post = postRepository.findById(postId)
				.orElseThrow(() -> new ResourceNotFoundException(POST_NOT_FOUND));
		Comment parent = null;
		if (request.parentId() != null) {
			parent = commentRepository.findById(request.parentId())
					.filter((Comment found) -> found.getPost().getId().equals(postId))
					.orElseThrow(() -> new ResourceNotFoundException("Comentário não encontrado."));
			// Só há um nível de respostas
			if (parent.getParent() != null) {
				parent = parent.getParent();
			}
		}
		Comment comment = commentRepository.save(new Comment(post, author, parent, request.content()));
		return CommentResponse.from(comment);
	}

}
