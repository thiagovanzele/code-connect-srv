package br.com.code_connect.dto;

import java.time.Instant;
import java.util.List;

import br.com.code_connect.model.Post;
import br.com.code_connect.model.Tag;

public record PostResponse(Long id, String title, String description, String thumbnailUrl, List<String> tags,
		AuthorResponse author, long likeCount, int shareCount, long commentCount, boolean likedByMe,
		Instant createdAt) {

	public static PostResponse from(Post post, long likeCount, long commentCount, boolean likedByMe) {
		return new PostResponse(post.getId(), post.getTitle(), post.getDescription(), post.getThumbnailUrl(),
				tagNames(post), AuthorResponse.from(post.getAuthor()), likeCount, post.getShareCount(),
				commentCount, likedByMe, post.getCreatedAt());
	}

	static List<String> tagNames(Post post) {
		return post.getTags().stream()
				.map(Tag::getName)
				.sorted(String.CASE_INSENSITIVE_ORDER)
				.toList();
	}

}
