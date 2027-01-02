package br.com.code_connect.repository;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Set;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.code_connect.model.PostLike;

public interface PostLikeRepository extends JpaRepository<PostLike, Long> {

	@Modifying
	@Query(nativeQuery = true, value = """
			insert into curtidas (post_id, user_id, created_at) values (:postId, :userId, :createdAt)
			on conflict (post_id, user_id) do nothing
			""")
	void insertIfAbsent(@Param("postId") Long postId, @Param("userId") Long userId,
			@Param("createdAt") Instant createdAt);

	@Modifying
	@Query("delete from PostLike l where l.post.id = :postId and l.user.id = :userId")
	void deleteByPostAndUser(@Param("postId") Long postId, @Param("userId") Long userId);

	long countByPostId(Long postId);

	@Query("""
			select new br.com.code_connect.repository.PostCount(l.post.id, count(l))
			from PostLike l where l.post.id in :postIds group by l.post.id
			""")
	List<PostCount> countByPosts(@Param("postIds") Collection<Long> postIds);

	@Query("select l.post.id from PostLike l where l.user.id = :userId and l.post.id in :postIds")
	Set<Long> findLikedPostIds(@Param("userId") Long userId, @Param("postIds") Collection<Long> postIds);

}
