package br.com.code_connect.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import br.com.code_connect.model.Tag;

public interface TagRepository extends JpaRepository<Tag, Long> {

	@Modifying
	@Query(nativeQuery = true,
			value = "insert into tags (name, slug) values (:name, :slug) on conflict (slug) do nothing")
	void insertIfAbsent(@Param("name") String name, @Param("slug") String slug);

	Optional<Tag> findBySlug(String slug);

	@Query("select t.name from Post p join p.tags t group by t.id, t.name order by count(p) desc, t.name")
	List<String> findMostUsedNames(Limit limit);

}
