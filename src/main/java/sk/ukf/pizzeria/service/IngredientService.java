package sk.ukf.pizzeria.service;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.IngredientAdminDto;
import sk.ukf.pizzeria.dto.IngredientFormDto;
import sk.ukf.pizzeria.entity.Ingredient;
import sk.ukf.pizzeria.exception.DuplicateNameException;
import sk.ukf.pizzeria.exception.InvalidIngredientException;
import sk.ukf.pizzeria.exception.ResourceInUseException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.IngredientRepository;
import sk.ukf.pizzeria.repository.PizzaRepository;
import sk.ukf.pizzeria.util.TextUtil;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@PreAuthorize("hasRole('COOK')")
public class IngredientService {

	private final IngredientRepository ingredientRepository;
	private final PizzaRepository pizzaRepository;

	public IngredientService(IngredientRepository ingredientRepository, PizzaRepository pizzaRepository) {
		this.ingredientRepository = ingredientRepository;
		this.pizzaRepository = pizzaRepository;
	}

	@Transactional(readOnly = true)
	public List<IngredientAdminDto> findAll() {
		Map<Long, Long> usage = new HashMap<>();
		for (Object[] row : pizzaRepository.countPizzasPerIngredient()) {
			usage.put((Long) row[0], ((Number) row[1]).longValue());
		}
		return ingredientRepository.findAllByOrderByNameAsc().stream()
				.map(i -> toAdmin(i, usage.getOrDefault(i.getId(), 0L)))
				.toList();
	}

	@Transactional(readOnly = true)
	public IngredientFormDto getForm(Long id) {
		Ingredient ingredient = load(id);
		IngredientFormDto form = new IngredientFormDto();
		form.setName(ingredient.getName());
		form.setVegetarian(ingredient.isVegetarian());
		form.setVegan(ingredient.isVegan());
		form.setPizzaBase(ingredient.isPizzaBase());
		return form;
	}

	@Transactional
	public void create(IngredientFormDto form) {
		checkVegan(form);
		String name = form.getName().trim();
		if (ingredientRepository.existsByNameIgnoreCase(name)) {
			throw new DuplicateNameException(name);
		}
		Ingredient ingredient = new Ingredient();
		apply(ingredient, form, name);
		try {
			ingredientRepository.saveAndFlush(ingredient);
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateNameException(name);
		}
	}

	@Transactional
	public void update(Long id, IngredientFormDto form) {
		checkVegan(form);
		Ingredient ingredient = load(id);
		String name = form.getName().trim();
		if (ingredientRepository.existsByNameIgnoreCaseAndIdNot(name, id)) {
			throw new DuplicateNameException(name);
		}
		if (ingredient.isPizzaBase() != form.isPizzaBase()) {
			long used = pizzaRepository.countByIngredients_Id(id);
			if (used > 0) {
				throw new ResourceInUseException("Vlastnosť „Základ pizze“ nemožno zmeniť, ingrediencia sa používa v pizzách (počet: "
						+ used + "). Každá pizza musí mať práve jeden základ.");
			}
		}
		apply(ingredient, form, name);
		try {
			ingredientRepository.flush();
		} catch (DataIntegrityViolationException e) {
			throw new DuplicateNameException(name);
		}
	}

	@Transactional
	public void delete(Long id) {
		Ingredient ingredient = load(id);
		long used = pizzaRepository.countByIngredients_Id(id);
		if (used > 0) {
			throw new ResourceInUseException("Ingredienciu „" + ingredient.getName()
					+ "“ nemožno zmazať, používa sa v pizzách (počet: " + used + "). Najprv ju odoberte z týchto pízz.");
		}
		ingredientRepository.delete(ingredient);
	}

	private void checkVegan(IngredientFormDto form) {
		if (form.isVegan() && !form.isVegetarian()) {
			throw new InvalidIngredientException("Vegánska ingrediencia musí byť aj vegetariánska.");
		}
	}

	private void apply(Ingredient ingredient, IngredientFormDto form, String name) {
		ingredient.setName(name);
		ingredient.setVegetarian(form.isVegetarian());
		ingredient.setVegan(form.isVegan());
		ingredient.setPizzaBase(form.isPizzaBase());
	}

	private Ingredient load(Long id) {
		return ingredientRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Ingrediencia neexistuje: " + id));
	}

	private IngredientAdminDto toAdmin(Ingredient ingredient, long pizzaCount) {
		IngredientAdminDto dto = new IngredientAdminDto();
		dto.setId(ingredient.getId());
		dto.setName(ingredient.getName());
		dto.setVegetarian(ingredient.isVegetarian());
		dto.setVegan(ingredient.isVegan());
		dto.setPizzaBase(ingredient.isPizzaBase());
		dto.setPizzaCount(pizzaCount);
		dto.setUsageLabel(TextUtil.usage(pizzaCount));
		return dto;
	}

}
