package br.com.code_connect.dto;

import java.time.Instant;
import java.util.List;

import br.com.code_connect.model.Post;

public record PostDetailsResponse(Long id, String title, String description, String thumbnailUrl,
		List<String> tags, AuthorResponse author, long likeCount, int shareCount, long commentCount,
		boolean likedByMe, Instant createdAt, String code) {

	public static PostDetailsResponse from(Post post, long likeCount, long commentCount, boolean likedByMe) {
		return new PostDetailsResponse(post.getId(), post.getTitle(), post.getDescription(),
				post.getThumbnailUrl(), PostResponse.tagNames(post), AuthorResponse.from(post.getAuthor()),
				likeCount, post.getShareCount(), commentCount, likedByMe, post.getCreatedAt(), post.getCode());
	}

}
