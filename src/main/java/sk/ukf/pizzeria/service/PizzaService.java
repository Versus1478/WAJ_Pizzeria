package sk.ukf.pizzeria.service;

import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.PizzaDetailDto;
import sk.ukf.pizzeria.dto.PizzaSizeDto;
import sk.ukf.pizzeria.dto.PizzaSummaryDto;
import sk.ukf.pizzeria.dto.TagDto;
import sk.ukf.pizzeria.entity.Ingredient;
import sk.ukf.pizzeria.entity.OrderStatus;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.entity.Tag;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.PizzaRepository;
import sk.ukf.pizzeria.repository.TagRepository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class PizzaService {

	public static final String RECOMMENDED_TAG = "odporucame";

	private final PizzaRepository pizzaRepository;
	private final TagRepository tagRepository;

	public PizzaService(PizzaRepository pizzaRepository, TagRepository tagRepository) {
		this.pizzaRepository = pizzaRepository;
		this.tagRepository = tagRepository;
	}

	public List<PizzaSummaryDto> findOffer(String query, String tagSlug) {
		String name = query == null ? "" : query.trim();
		String slug = tagSlug == null ? "" : tagSlug.trim();

		List<Pizza> pizzas;
		if (!name.isEmpty() && !slug.isEmpty()) {
			pizzas = pizzaRepository.findByDeletedAtIsNullAndNameContainingIgnoreCaseAndTags_SlugOrderByNameAsc(name, slug);
		} else if (!name.isEmpty()) {
			pizzas = pizzaRepository.findByDeletedAtIsNullAndNameContainingIgnoreCaseOrderByNameAsc(name);
		} else if (!slug.isEmpty()) {
			pizzas = pizzaRepository.findByDeletedAtIsNullAndTags_SlugOrderByNameAsc(slug);
		} else {
			pizzas = pizzaRepository.findByDeletedAtIsNullOrderByNameAsc();
		}

		return pizzas.stream().map(this::toSummary).toList();
	}

	public List<PizzaSummaryDto> findRecommended(int limit) {
		return pizzaRepository.findByDeletedAtIsNullAndTags_SlugOrderByNameAsc(RECOMMENDED_TAG).stream()
				.limit(limit)
				.map(this::toSummary)
				.toList();
	}

	public List<PizzaSummaryDto> findMostOrdered(int limit) {
		return pizzaRepository.findMostOrdered(OrderStatus.CANCELLED, Limit.of(limit)).stream()
				.map(this::toSummary)
				.toList();
	}

	public PizzaDetailDto getBySlug(String slug) {
		Pizza pizza = pizzaRepository.findBySlugAndDeletedAtIsNull(slug)
				.orElseThrow(() -> new ResourceNotFoundException("Pizza sa nenašla: " + slug));
		return toDetail(pizza);
	}

	public List<TagDto> findAllTags() {
		return tagRepository.findAllByOrderByNameAsc().stream().map(this::toTag).toList();
	}

	private PizzaSummaryDto toSummary(Pizza pizza) {
		PizzaSummaryDto dto = new PizzaSummaryDto();
		dto.setName(pizza.getName());
		dto.setSlug(pizza.getSlug());
		dto.setDescription(pizza.getDescription());
		dto.setImageUrl(pizza.getImageUrl());
		BigDecimal minPrice = pizza.getSizes().stream()
				.map(PizzaSize::getPrice)
				.min(Comparator.naturalOrder())
				.orElse(null);
		dto.setMinPrice(minPrice);
		dto.setTags(pizza.getTags().stream()
				.sorted(Comparator.comparing(Tag::getName))
				.map(this::toTag)
				.toList());
		dto.setSizes(toSizes(pizza));
		return dto;
	}

	private PizzaDetailDto toDetail(Pizza pizza) {
		PizzaDetailDto dto = new PizzaDetailDto();
		dto.setName(pizza.getName());
		dto.setDescription(pizza.getDescription());
		dto.setImageUrl(pizza.getImageUrl());

		List<Ingredient> ingredients = pizza.getIngredients().stream()
				.sorted(Comparator.comparing(Ingredient::isPizzaBase).reversed()
						.thenComparing(Ingredient::getName))
				.toList();
		dto.setIngredients(ingredients.stream().map(Ingredient::getName).toList());
		dto.setVegetarian(!ingredients.isEmpty() && ingredients.stream().allMatch(Ingredient::isVegetarian));
		dto.setVegan(!ingredients.isEmpty() && ingredients.stream().allMatch(Ingredient::isVegan));

		dto.setTags(pizza.getTags().stream()
				.sorted(Comparator.comparing(Tag::getName))
				.map(this::toTag)
				.toList());

		dto.setSizes(toSizes(pizza));
		return dto;
	}

	private List<PizzaSizeDto> toSizes(Pizza pizza) {
		return pizza.getSizes().stream()
				.sorted(Comparator.comparing(PizzaSize::getSize))
				.map(this::toSize)
				.toList();
	}

	private PizzaSizeDto toSize(PizzaSize size) {
		PizzaSizeDto dto = new PizzaSizeDto();
		dto.setId(size.getId());
		dto.setLabel(size.getSize().getLabel());
		dto.setDiameterCm(size.getDiameterCm());
		dto.setPrice(size.getPrice());
		return dto;
	}

	private TagDto toTag(Tag tag) {
		return new TagDto(tag.getName(), tag.getSlug());
	}

}
