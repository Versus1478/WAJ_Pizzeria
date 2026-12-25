package sk.ukf.pizzeria.controller;

import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.dto.PizzaAdminDto;
import sk.ukf.pizzeria.dto.PizzaFormDto;
import sk.ukf.pizzeria.entity.PizzaSizeType;
import sk.ukf.pizzeria.exception.DuplicatePizzaNameException;
import sk.ukf.pizzeria.exception.InvalidPizzaException;
import sk.ukf.pizzeria.service.PizzaManagementService;

import java.util.List;

@Controller
public class CookPizzaController {

	private static final String BASE_URL = "/kuchar/pizzy";
	private static final String LIST_REDIRECT = "redirect:" + BASE_URL;
	private static final String FORM_VIEW = "cook/pizza-form";

	private final PizzaManagementService pizzaManagementService;

	public CookPizzaController(PizzaManagementService pizzaManagementService) {
		this.pizzaManagementService = pizzaManagementService;
	}

	@GetMapping("/kuchar")
	public String home() {
		return LIST_REDIRECT;
	}

	@GetMapping(BASE_URL)
	public String list(Model model) {
		List<PizzaAdminDto> pizzas = pizzaManagementService.findAll();
		model.addAttribute("activePizzas", pizzas.stream().filter(PizzaAdminDto::isActive).toList());
		model.addAttribute("retiredPizzas", pizzas.stream().filter(pizza -> !pizza.isActive()).toList());
		return "cook/pizza-list";
	}

	@GetMapping(BASE_URL + "/nova")
	public String newForm(Model model) {
		model.addAttribute("form", new PizzaFormDto());
		prepareForm(model, BASE_URL + "/nova", false);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/nova")
	public String create(@Valid @ModelAttribute("form") PizzaFormDto form,
						 BindingResult bindingResult,
						 Model model,
						 RedirectAttributes redirectAttributes) {
		if (!bindingResult.hasErrors()) {
			try {
				pizzaManagementService.create(form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Pizza bola vytvorená.");
				return LIST_REDIRECT;
			} catch (DuplicatePizzaNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Pizza s týmto názvom už existuje.");
			} catch (InvalidPizzaException e) {
				bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
			}
		}
		prepareForm(model, BASE_URL + "/nova", false);
		return FORM_VIEW;
	}

	@GetMapping(BASE_URL + "/{id}/upravit")
	public String editForm(@PathVariable("id") Long id, Model model) {
		model.addAttribute("form", pizzaManagementService.getForm(id));
		prepareForm(model, BASE_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/{id}/upravit")
	public String update(@PathVariable("id") Long id,
						 @Valid @ModelAttribute("form") PizzaFormDto form,
						 BindingResult bindingResult,
						 Model model,
						 RedirectAttributes redirectAttributes) {
		if (!bindingResult.hasErrors()) {
			try {
				pizzaManagementService.update(id, form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Zmeny boli uložené.");
				return LIST_REDIRECT;
			} catch (DuplicatePizzaNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Pizza s týmto názvom už existuje.");
			} catch (InvalidPizzaException e) {
				bindingResult.rejectValue(e.getField(), "invalid", e.getMessage());
			}
		}
		prepareForm(model, BASE_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/{id}/vyradit")
	public String retire(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		pizzaManagementService.retire(id);
		redirectAttributes.addFlashAttribute("flashSuccess", "Pizza bola vyradená z ponuky.");
		return LIST_REDIRECT;
	}

	@PostMapping(BASE_URL + "/{id}/obnovit")
	public String restore(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		pizzaManagementService.restore(id);
		redirectAttributes.addFlashAttribute("flashSuccess", "Pizza je znova v ponuke.");
		return LIST_REDIRECT;
	}

	private void prepareForm(Model model, String action, boolean editing) {
		model.addAttribute("formAction", action);
		model.addAttribute("editing", editing);
		model.addAttribute("sizeTypes", PizzaSizeType.values());
		model.addAttribute("ingredientOptions", pizzaManagementService.ingredientOptions());
		model.addAttribute("tagOptions", pizzaManagementService.tagOptions());
	}

}
