package br.com.code_connect.model;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** A coluna search_vector é criada pelo schema.sql e não é mapeada aqui. */
@Entity
@Table(name = "posts", indexes = @Index(name = "idx_posts_created_at", columnList = "created_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Post {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "author_id", nullable = false)
	private User author;

	@Column(nullable = false, length = 120)
	private String title;

	@Column(nullable = false, length = 1000)
	private String description;

	@Column(columnDefinition = "text")
	private String code;

	@Column(name = "thumbnail_url", length = 2048)
	private String thumbnailUrl;

	@Column(name = "share_count", nullable = false)
	private int shareCount;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@ManyToMany
	@JoinTable(name = "posts_tags",
			joinColumns = @JoinColumn(name = "post_id"),
			inverseJoinColumns = @JoinColumn(name = "tag_id"),
			indexes = @Index(name = "idx_posts_tags_tag_id", columnList = "tag_id"))
	private Set<Tag> tags = new LinkedHashSet<>();

	public Post(User author, String title, String description, String code, String thumbnailUrl,
			Set<Tag> tags, Instant createdAt) {
		this.author = author;
		this.title = title;
		this.description = description;
		this.code = code;
		this.thumbnailUrl = thumbnailUrl;
		this.tags.addAll(tags);
		this.createdAt = createdAt;
	}

}
