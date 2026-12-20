package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import sk.ukf.pizzeria.dto.PizzaFormDto;
import sk.ukf.pizzeria.dto.PizzaSizeFormDto;
import sk.ukf.pizzeria.entity.PizzaSizeType;
import sk.ukf.pizzeria.exception.DuplicatePizzaNameException;
import sk.ukf.pizzeria.exception.InvalidPizzaException;
import sk.ukf.pizzeria.service.PizzaManagementService;

@Controller
public class CookPizzaController {

	private static final String LIST_URL = "/kuchar/pizzy";
	private static final String FORM_VIEW = "cook/pizza-form";

	private final PizzaManagementService pizzaService;

	public CookPizzaController(PizzaManagementService pizzaService) {
		this.pizzaService = pizzaService;
	}

	@GetMapping("/kuchar")
	public String home() {
		return "redirect:" + LIST_URL;
	}

	@GetMapping(LIST_URL)
	public String list(Model model) {
		model.addAttribute("pizzas", pizzaService.findAll());
		return "cook/pizza-list";
	}

	@GetMapping(LIST_URL + "/nova")
	public String newForm(Model model) {
		model.addAttribute("form", new PizzaFormDto());
		prepareForm(model, LIST_URL + "/nova", false);
		return FORM_VIEW;
	}

	@PostMapping(LIST_URL + "/nova")
	public String create(@Valid @ModelAttribute("form") PizzaFormDto form,
						 BindingResult bindingResult,
						 Model model) {
		checkSizes(form, bindingResult);
		if (!bindingResult.hasErrors()) {
			try {
				pizzaService.create(form);
				return "redirect:" + LIST_URL + "?vytvorena";
			} catch (DuplicatePizzaNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Pizza s týmto názvom už existuje.");
			} catch (InvalidPizzaException e) {
				bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
			}
		}
		prepareForm(model, LIST_URL + "/nova", false);
		return FORM_VIEW;
	}

	@GetMapping(LIST_URL + "/{id}/upravit")
	public String editForm(@PathVariable("id") Long id, Model model) {
		model.addAttribute("form", pizzaService.getForm(id));
		prepareForm(model, LIST_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(LIST_URL + "/{id}/upravit")
	public String update(@PathVariable("id") Long id,
						 @Valid @ModelAttribute("form") PizzaFormDto form,
						 BindingResult bindingResult,
						 Model model) {
		checkSizes(form, bindingResult);
		if (!bindingResult.hasErrors()) {
			try {
				pizzaService.update(id, form);
				return "redirect:" + LIST_URL + "?upravena";
			} catch (DuplicatePizzaNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Pizza s týmto názvom už existuje.");
			} catch (InvalidPizzaException e) {
				bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
			}
		}
		prepareForm(model, LIST_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(LIST_URL + "/{id}/vyradit")
	public String retire(@PathVariable("id") Long id) {
		pizzaService.retire(id);
		return "redirect:" + LIST_URL + "?vyradena";
	}

	@PostMapping(LIST_URL + "/{id}/obnovit")
	public String restore(@PathVariable("id") Long id) {
		pizzaService.restore(id);
		return "redirect:" + LIST_URL + "?obnovena";
	}

	private void checkSizes(PizzaFormDto form, BindingResult bindingResult) {
		if (form.getSizes() == null || form.getSizes().size() != PizzaSizeType.values().length) {
			bindingResult.reject("sizes.invalid", "Neplatné údaje o veľkostiach.");
			return;
		}
		for (int i = 1; i < form.getSizes().size(); i++) {
			PizzaSizeFormDto smaller = form.getSizes().get(i - 1);
			PizzaSizeFormDto bigger = form.getSizes().get(i);
			String path = "sizes[" + i + "]";
			if (smaller.getDiameterCm() != null && bigger.getDiameterCm() != null
					&& bigger.getDiameterCm() <= smaller.getDiameterCm()
					&& !bindingResult.hasFieldErrors(path + ".diameterCm")) {
				bindingResult.rejectValue(path + ".diameterCm", "order", "Priemer musí byť väčší ako pri menšej veľkosti.");
			}
			if (smaller.getPrice() != null && bigger.getPrice() != null
					&& bigger.getPrice().compareTo(smaller.getPrice()) <= 0
					&& !bindingResult.hasFieldErrors(path + ".price")) {
				bindingResult.rejectValue(path + ".price", "order", "Cena musí byť vyššia ako pri menšej veľkosti.");
			}
		}
	}

	private void prepareForm(Model model, String action, boolean editing) {
		model.addAttribute("formAction", action);
		model.addAttribute("editing", editing);
		model.addAttribute("sizeTypes", PizzaSizeType.values());
		model.addAttribute("ingredientOptions", pizzaService.ingredientOptions());
		model.addAttribute("tagOptions", pizzaService.tagOptions());
	}

}
