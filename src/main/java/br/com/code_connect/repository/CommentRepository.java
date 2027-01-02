package br.com.code_connect.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.code_connect.model.Comment;

public interface CommentRepository extends JpaRepository<Comment, Long> {

	@Query("select c from Comment c join fetch c.author where c.post.id = :postId order by c.createdAt, c.id")
	List<Comment> findByPostWithAuthor(@Param("postId") Long postId);

	@Query("""
			select new br.com.code_connect.repository.PostCount(c.post.id, count(c))
			from Comment c where c.post.id in :postIds group by c.post.id
			""")
	List<PostCount> countByPosts(@Param("postIds") Collection<Long> postIds);

}
