package sk.ukf.pizzeria.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.OptionDto;
import sk.ukf.pizzeria.dto.PizzaAdminDto;
import sk.ukf.pizzeria.dto.PizzaFormDto;
import sk.ukf.pizzeria.dto.PizzaSizeFormDto;
import sk.ukf.pizzeria.entity.Ingredient;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.entity.PizzaSizeType;
import sk.ukf.pizzeria.entity.Tag;
import sk.ukf.pizzeria.exception.DuplicatePizzaNameException;
import sk.ukf.pizzeria.exception.InvalidPizzaException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.IngredientRepository;
import sk.ukf.pizzeria.repository.PizzaRepository;
import sk.ukf.pizzeria.repository.TagRepository;
import sk.ukf.pizzeria.util.SlugUtil;
import sk.ukf.pizzeria.util.TextUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@PreAuthorize("hasRole('COOK')")
public class PizzaManagementService {

	private static final PizzaSizeType[] SIZE_ORDER = PizzaSizeType.values();

	private final PizzaRepository pizzaRepository;
	private final IngredientRepository ingredientRepository;
	private final TagRepository tagRepository;

	public PizzaManagementService(PizzaRepository pizzaRepository,
								  IngredientRepository ingredientRepository,
								  TagRepository tagRepository) {
		this.pizzaRepository = pizzaRepository;
		this.ingredientRepository = ingredientRepository;
		this.tagRepository = tagRepository;
	}

	@Transactional(readOnly = true)
	public List<PizzaAdminDto> findAll() {
		return pizzaRepository.findAllByOrderByNameAsc().stream().map(this::toAdmin).toList();
	}

	@Transactional(readOnly = true)
	public PizzaFormDto getForm(Long id) {
		Pizza pizza = loadPizza(id);
		PizzaFormDto form = new PizzaFormDto();
		form.setName(pizza.getName());
		form.setDescription(pizza.getDescription());
		form.setImageUrl(pizza.getImageUrl());

		form.getSizes().clear();
		for (PizzaSizeType type : SIZE_ORDER) {
			PizzaSize size = findSize(pizza, type);
			form.getSizes().add(size == null
					? new PizzaSizeFormDto(null, null)
					: new PizzaSizeFormDto(size.getDiameterCm(), size.getPrice()));
		}

		form.setIngredientIds(pizza.getIngredients().stream().map(Ingredient::getId).collect(Collectors.toSet()));
		form.setTagIds(pizza.getTags().stream().map(Tag::getId).collect(Collectors.toSet()));
		return form;
	}

	@Transactional(readOnly = true)
	public List<OptionDto> ingredientOptions() {
		return ingredientRepository.findAllByOrderByNameAsc().stream()
				.map(i -> new OptionDto(i.getId(), i.getName()))
				.toList();
	}

	@Transactional(readOnly = true)
	public List<OptionDto> tagOptions() {
		return tagRepository.findAllByOrderByNameAsc().stream()
				.map(t -> new OptionDto(t.getId(), t.getName()))
				.toList();
	}

	@Transactional
	public void create(PizzaFormDto form) {
		checkSizes(form.getSizes());
		String name = form.getName().trim();
		if (pizzaRepository.existsByNameIgnoreCase(name)) {
			throw new DuplicatePizzaNameException(name);
		}

		Pizza pizza = new Pizza();
		pizza.setName(name);
		pizza.setSlug(uniqueSlug(name));
		apply(pizza, form);

		try {
			pizzaRepository.saveAndFlush(pizza);
		} catch (DataIntegrityViolationException e) {
			throw new DuplicatePizzaNameException(name);
		}
	}

	@Transactional
	public void update(Long id, PizzaFormDto form) {
		checkSizes(form.getSizes());
		Pizza pizza = loadPizza(id);
		String name = form.getName().trim();
		if (pizzaRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new DuplicatePizzaNameException(name);
		}

		pizza.setName(name);
		apply(pizza, form);

		try {
			pizzaRepository.flush();
		} catch (DataIntegrityViolationException e) {
			throw new DuplicatePizzaNameException(name);
		}
	}

	@Transactional
	public void retire(Long id) {
		loadPizza(id).softDelete();
	}

	@Transactional
	public void restore(Long id) {
		loadPizza(id).restore();
	}

	private void checkSizes(List<PizzaSizeFormDto> sizes) {
		if (sizes == null || sizes.size() != SIZE_ORDER.length) {
			throw new InvalidPizzaException(null, "Neplatné údaje o veľkostiach.");
		}
		for (int i = 1; i < sizes.size(); i++) {
			PizzaSizeFormDto smaller = sizes.get(i - 1);
			PizzaSizeFormDto bigger = sizes.get(i);
			if (bigger.getDiameterCm() <= smaller.getDiameterCm()) {
				throw new InvalidPizzaException("sizes[" + i + "].diameterCm", "Priemer musí byť väčší ako pri menšej veľkosti.");
			}
			if (bigger.getPrice().compareTo(smaller.getPrice()) <= 0) {
				throw new InvalidPizzaException("sizes[" + i + "].price", "Cena musí byť vyššia ako pri menšej veľkosti.");
			}
		}
	}

	private void apply(Pizza pizza, PizzaFormDto form) {
		List<Ingredient> ingredients = loadIngredients(form.getIngredientIds());
		List<Tag> tags = loadTags(form.getTagIds());

		pizza.setDescription(form.getDescription().trim());
		String imageUrl = form.getImageUrl() == null ? "" : form.getImageUrl().trim();
		pizza.setImageUrl(imageUrl.isEmpty() ? null : imageUrl);

		for (int i = 0; i < SIZE_ORDER.length; i++) {
			PizzaSizeType type = SIZE_ORDER[i];
			PizzaSizeFormDto row = form.getSizes().get(i);
			PizzaSize size = findSize(pizza, type);
			if (size == null) {
				size = new PizzaSize();
				size.setSize(type);
				pizza.addSize(size);
			}
			size.setDiameterCm(row.getDiameterCm());
			size.setPrice(row.getPrice().setScale(2, RoundingMode.HALF_UP));
		}

		pizza.getIngredients().clear();
		pizza.getIngredients().addAll(ingredients);
		pizza.getTags().clear();
		pizza.getTags().addAll(tags);
	}

	private List<Ingredient> loadIngredients(Set<Long> ingredientIds) {
		List<Ingredient> ingredients = ingredientRepository.findAllById(ingredientIds);
		if (ingredients.size() != ingredientIds.size()) {
			throw new ResourceNotFoundException("Niektorá ingrediencia neexistuje");
		}
		long bases = ingredients.stream().filter(Ingredient::isPizzaBase).count();
		if (bases != 1) {
			throw new InvalidPizzaException("ingredientIds",
					"Pizza musí mať práve jeden základ, napríklad paradajkový alebo smotanový.");
		}
		return ingredients;
	}

	private List<Tag> loadTags(Set<Long> tagIds) {
		Set<Long> ids = tagIds == null ? new HashSet<>() : tagIds;
		List<Tag> tags = tagRepository.findAllById(ids);
		if (tags.size() != ids.size()) {
			throw new ResourceNotFoundException("Niektorý štítok neexistuje");
		}
		return tags;
	}

	private PizzaSize findSize(Pizza pizza, PizzaSizeType type) {
		return pizza.getSizes().stream().filter(s -> s.getSize() == type).findFirst().orElse(null);
	}

	private Pizza loadPizza(Long id) {
		return pizzaRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Pizza neexistuje: " + id));
	}

	private String uniqueSlug(String name) {
		String base = SlugUtil.slugify(name);
		String candidate = base;
		int counter = 2;
		while (pizzaRepository.existsBySlug(candidate)) {
			candidate = base + "-" + counter++;
		}
		return candidate;
	}

	private PizzaAdminDto toAdmin(Pizza pizza) {
		PizzaAdminDto dto = new PizzaAdminDto();
		dto.setId(pizza.getId());
		dto.setName(pizza.getName());
		dto.setSlug(pizza.getSlug());
		dto.setImageUrl(pizza.getImageUrl());
		dto.setActive(pizza.isActive());
		BigDecimal min = pizza.getSizes().stream().map(PizzaSize::getPrice).min(Comparator.naturalOrder()).orElse(null);
		BigDecimal max = pizza.getSizes().stream().map(PizzaSize::getPrice).max(Comparator.naturalOrder()).orElse(null);
		dto.setMinPrice(min);
		dto.setMaxPrice(max);
		dto.setIngredientsLabel(TextUtil.count(pizza.getIngredients().size(), "ingrediencia", "ingrediencie", "ingrediencií"));
		return dto;
	}

}
