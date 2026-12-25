package sk.ukf.pizzeria.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.TagAdminDto;
import sk.ukf.pizzeria.dto.TagFormDto;
import sk.ukf.pizzeria.entity.Tag;
import sk.ukf.pizzeria.exception.DuplicateNameException;
import sk.ukf.pizzeria.exception.ResourceInUseException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.PizzaRepository;
import sk.ukf.pizzeria.repository.TagRepository;
import sk.ukf.pizzeria.util.SlugUtil;
import sk.ukf.pizzeria.util.TextUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@PreAuthorize("hasRole('COOK')")
public class TagService {

	private final TagRepository tagRepository;
	private final PizzaRepository pizzaRepository;

	public TagService(TagRepository tagRepository, PizzaRepository pizzaRepository) {
		this.tagRepository = tagRepository;
		this.pizzaRepository = pizzaRepository;
	}

	@Transactional(readOnly = true)
	public List<TagAdminDto> findAll() {
		Map<Long, Long> usage = new HashMap<>();
		for (Object[] row : pizzaRepository.countPizzasPerTag()) {
			usage.put((Long) row[0], ((Number) row[1]).longValue());
		}
		return tagRepository.findAllByOrderByNameAsc().stream()
				.map(t -> toAdmin(t, usage.getOrDefault(t.getId(), 0L)))
				.toList();
	}

	@Transactional(readOnly = true)
	public TagFormDto getForm(Long id) {
		TagFormDto form = new TagFormDto();
		form.setName(load(id).getName());
		return form;
	}

	@Transactional
	public void create(TagFormDto form) {
		String name = form.getName().trim();
		if (tagRepository.existsByNameIgnoreCase(name)) {
			throw new DuplicateNameException(name);
		}
		Tag tag = new Tag();
		tag.setName(name);
		tag.setSlug(uniqueSlug(name));
		try {
			tagRepository.saveAndFlush(tag);
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateNameException(name);
		}
	}

	@Transactional
	public void update(Long id, TagFormDto form) {
		Tag tag = load(id);
		String name = form.getName().trim();
		if (tagRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new DuplicateNameException(name);
		}
		tag.setName(name);
		try {
			tagRepository.flush();
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateNameException(name);
		}
	}

	@Transactional
	public void delete(Long id) {
		Tag tag = load(id);
		long used = pizzaRepository.countByTags_Id(id);
		if (used > 0) {
			throw new ResourceInUseException("Štítok „" + tag.getName()
					+ "“ nemožno zmazať, používa sa v pizzách (počet: " + used + "). Najprv ho odoberte z týchto pízz.");
		}
		tagRepository.delete(tag);
	}

	private Tag load(Long id) {
		return tagRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Štítok neexistuje: " + id));
	}

	private String uniqueSlug(String name) {
		String base = SlugUtil.slugify(name, "stitok");
		String candidate = base;
		int counter = 2;
		while (tagRepository.existsBySlug(candidate)) {
			candidate = base + "-" + counter++;
		}
		return candidate;
	}

	private TagAdminDto toAdmin(Tag tag, long pizzaCount) {
		TagAdminDto dto = new TagAdminDto();
		dto.setId(tag.getId());
		dto.setName(tag.getName());
		dto.setSlug(tag.getSlug());
		dto.setPizzaCount(pizzaCount);
		dto.setUsageLabel(TextUtil.usage(pizzaCount));
		return dto;
	}

}
