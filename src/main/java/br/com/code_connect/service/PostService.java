package br.com.code_connect.service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.code_connect.dto.CreatePostRequest;
import br.com.code_connect.dto.LikeResponse;
import br.com.code_connect.dto.PostDetailsResponse;
import br.com.code_connect.dto.PostPageResponse;
import br.com.code_connect.dto.PostResponse;
import br.com.code_connect.dto.PostSort;
import br.com.code_connect.exception.ResourceNotFoundException;
import br.com.code_connect.model.Post;
import br.com.code_connect.model.Tag;
import br.com.code_connect.model.User;
import br.com.code_connect.repository.CommentRepository;
import br.com.code_connect.repository.PostCount;
import br.com.code_connect.repository.PostLikeRepository;
import br.com.code_connect.repository.PostRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PostService {

	private static final String NOT_FOUND = "Post não encontrado.";

	private final PostRepository postRepository;

	private final PostLikeRepository postLikeRepository;

	private final CommentRepository commentRepository;

	private final TagService tagService;

	private final UserService userService;

	@Transactional(readOnly = true)
	public PostPageResponse search(String q, List<String> tags, PostSort sort, int page, int size, Long userId) {
		// O PostgreSQL não aceita o caractere nulo em textos
		String term = q == null ? "" : q.replace("\u0000", "").trim();
		List<String> slugs = tags == null ? List.of() : tags.stream()
				.map((String tag) -> Tag.slugOf(tag.replace("\u0000", "")))
				.filter((String slug) -> !slug.isEmpty())
				.distinct()
				.toList();
		PostSort order = Objects.requireNonNullElse(sort, term.isEmpty() ? PostSort.RECENT : PostSort.RELEVANT);

		// Um ID a mais indica se há próxima página, sem contar o total
		List<Long> ids = postRepository.searchIds(term, slugs.isEmpty() ? List.of("") : slugs, slugs.size(),
				order.name(), size + 1, (long) page * size);
		boolean hasNext = ids.size() > size;
		List<Long> pageIds = hasNext ? ids.subList(0, size) : ids;
		if (pageIds.isEmpty()) {
			return new PostPageResponse(List.of(), page, size, false);
		}

		Map<Long, Post> posts = postRepository.findAllWithAuthorAndTags(pageIds).stream()
				.collect(Collectors.toMap(Post::getId, Function.identity()));
		Map<Long, Long> likes = toMap(postLikeRepository.countByPosts(pageIds));
		Map<Long, Long> comments = toMap(commentRepository.countByPosts(pageIds));
		Set<Long> liked = userId == null ? Set.of() : postLikeRepository.findLikedPostIds(userId, pageIds);
		List<PostResponse> items = pageIds.stream()
				.map((Long id) -> PostResponse.from(posts.get(id), likes.getOrDefault(id, 0L),
						comments.getOrDefault(id, 0L), liked.contains(id)))
				.toList();
		return new PostPageResponse(items, page, size, hasNext);
	}

	public boolean hasPosts() {
		return postRepository.count() > 0;
	}

	@Transactional(readOnly = true)
	public PostDetailsResponse findById(Long id, Long userId) {
		Post post = postRepository.findAllWithAuthorAndTags(List.of(id)).stream()
				.findFirst()
				.orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND));
		long likeCount = postLikeRepository.countByPostId(id);
		long commentCount = toMap(commentRepository.countByPosts(List.of(id))).getOrDefault(id, 0L);
		boolean likedByMe = userId != null && !postLikeRepository.findLikedPostIds(userId, List.of(id)).isEmpty();
		return PostDetailsResponse.from(post, likeCount, commentCount, likedByMe);
	}

	@Transactional
	public PostDetailsResponse create(User author, CreatePostRequest request, Instant createdAt) {
		Set<Tag> tags = tagService.findOrCreate(request.tags());
		Post post = postRepository.saveAndFlush(new Post(author, request.title(), request.description(),
				request.code(), request.thumbnailUrl(), tags, createdAt));
		String tagText = tags.stream().map(Tag::getName).collect(Collectors.joining(" "));
		postRepository.updateSearchVector(post.getId(), tagText);
		return PostDetailsResponse.from(post, 0, 0, false);
	}

	@Transactional
	public LikeResponse like(Long postId, Long userId) {
		requireUserAndPost(postId, userId);
		postLikeRepository.insertIfAbsent(postId, userId, Instant.now());
		return new LikeResponse(postLikeRepository.countByPostId(postId), true);
	}

	@Transactional
	public LikeResponse unlike(Long postId, Long userId) {
		requireUserAndPost(postId, userId);
		postLikeRepository.deleteByPostAndUser(postId, userId);
		return new LikeResponse(postLikeRepository.countByPostId(postId), false);
	}

	@Transactional
	public void share(Long postId) {
		if (postRepository.incrementShareCount(postId) == 0) {
			throw new ResourceNotFoundException(NOT_FOUND);
		}
	}

	private void requireUserAndPost(Long postId, Long userId) {
		userService.getById(userId);
		if (!postRepository.existsById(postId)) {
			throw new ResourceNotFoundException(NOT_FOUND);
		}
	}

	private Map<Long, Long> toMap(List<PostCount> counts) {
		return counts.stream().collect(Collectors.toMap(PostCount::postId, PostCount::total));
	}

}
