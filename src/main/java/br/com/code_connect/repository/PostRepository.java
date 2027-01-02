package br.com.code_connect.repository;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.code_connect.model.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

	/** Indexa as formas com e sem acento, porque o radical em português depende do acento. */
	@Modifying
	@Query(nativeQuery = true, value = """
			update posts p set search_vector =
			    setweight(to_tsvector('portuguese', p.title) || to_tsvector('portuguese', unaccent(p.title)), 'A')
			 || setweight(to_tsvector('portuguese', :tags) || to_tsvector('portuguese', unaccent(:tags)), 'B')
			 || setweight(to_tsvector('portuguese', p.description) || to_tsvector('portuguese', unaccent(p.description)), 'C')
			 || setweight(to_tsvector('portuguese', coalesce(p.code, '')), 'D')
			where p.id = :id
			""")
	void updateSearchVector(@Param("id") Long id, @Param("tags") String tags);

	// O plainto_tsquery não gera operadores nem parênteses, então acrescentar ':*' ao final é seguro
	@Query(nativeQuery = true, value = """
			with termo as (
			  select cast(nullif(cast(plainto_tsquery('portuguese', :q) as text), '') || ':*' as tsquery) as original,
			         cast(nullif(cast(plainto_tsquery('portuguese', unaccent(:q)) as text), '') || ':*' as tsquery) as sem_acento
			)
			select p.id from posts p cross join termo t
			where (:q = '' or p.search_vector @@ t.original or p.search_vector @@ t.sem_acento)
			  and (:tagCount = 0 or (select count(*) from posts_tags pt join tags g on g.id = pt.tag_id
			                         where pt.post_id = p.id and g.slug in (:tags)) = :tagCount)
			order by case when :sort = 'RELEVANT' then ts_rank(p.search_vector, coalesce(t.original, t.sem_acento)) end desc nulls last,
			         case when :sort = 'POPULAR' then (select count(*) from curtidas c where c.post_id = p.id) end desc nulls last,
			         p.created_at desc, p.id desc
			limit :limit offset :offset
			""")
	List<Long> searchIds(@Param("q") String q, @Param("tags") Collection<String> tags,
			@Param("tagCount") int tagCount, @Param("sort") String sort,
			@Param("limit") int limit, @Param("offset") long offset);

	@Query("select distinct p from Post p join fetch p.author left join fetch p.tags where p.id in :ids")
	List<Post> findAllWithAuthorAndTags(@Param("ids") Collection<Long> ids);

	@Modifying
	@Query("update Post p set p.shareCount = p.shareCount + 1 where p.id = :id")
	int incrementShareCount(@Param("id") Long id);

}
