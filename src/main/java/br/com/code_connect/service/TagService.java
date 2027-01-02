package br.com.code_connect.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.code_connect.model.Tag;
import br.com.code_connect.repository.TagRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TagService {

	private static final int MOST_USED_LIMIT = 10;

	private final TagRepository tagRepository;

	@Transactional(readOnly = true)
	public List<String> findMostUsed() {
		return tagRepository.findMostUsedNames(Limit.of(MOST_USED_LIMIT));
	}

	@Transactional
	public Set<Tag> findOrCreate(List<String> names) {
		// Ordenadas pelo slug para que publicações simultâneas gravem na mesma ordem
		Map<String, String> namesBySlug = new TreeMap<>();
		for (String name : names) {
			namesBySlug.putIfAbsent(Tag.slugOf(name), name.trim());
		}
		Set<Tag> tags = new LinkedHashSet<>();
		for (Map.Entry<String, String> entry : namesBySlug.entrySet()) {
			tagRepository.insertIfAbsent(entry.getValue(), entry.getKey());
			tags.add(tagRepository.findBySlug(entry.getKey()).orElseThrow());
		}
		return tags;
	}

}
