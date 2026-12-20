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
import sk.ukf.pizzeria.dto.IngredientFormDto;
import sk.ukf.pizzeria.exception.DuplicateNameException;
import sk.ukf.pizzeria.exception.ResourceInUseException;
import sk.ukf.pizzeria.service.IngredientService;

@Controller
public class CookIngredientController {

	private static final String BASE_URL = "/kuchar/ingrediencie";
	private static final String FORM_VIEW = "cook/ingredient-form";

	private final IngredientService ingredientService;

	public CookIngredientController(IngredientService ingredientService) {
		this.ingredientService = ingredientService;
	}

	@GetMapping(BASE_URL)
	public String list(Model model) {
		model.addAttribute("ingredients", ingredientService.findAll());
		return "cook/ingredient-list";
	}

	@GetMapping(BASE_URL + "/nova")
	public String newForm(Model model) {
		model.addAttribute("form", new IngredientFormDto());
		prepareForm(model, BASE_URL + "/nova", false);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/nova")
	public String create(@Valid @ModelAttribute("form") IngredientFormDto form,
						 BindingResult bindingResult,
						 Model model,
						 RedirectAttributes redirectAttributes) {
		checkVegan(form, bindingResult);
		if (!bindingResult.hasErrors()) {
			try {
				ingredientService.create(form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Ingrediencia bola vytvorená.");
				return "redirect:" + BASE_URL;
			} catch (DuplicateNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Ingrediencia s týmto názvom už existuje.");
			}
		}
		prepareForm(model, BASE_URL + "/nova", false);
		return FORM_VIEW;
	}

	@GetMapping(BASE_URL + "/{id}/upravit")
	public String editForm(@PathVariable("id") Long id, Model model) {
		model.addAttribute("form", ingredientService.getForm(id));
		prepareForm(model, BASE_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/{id}/upravit")
	public String update(@PathVariable("id") Long id,
						 @Valid @ModelAttribute("form") IngredientFormDto form,
						 BindingResult bindingResult,
						 Model model,
						 RedirectAttributes redirectAttributes) {
		checkVegan(form, bindingResult);
		if (!bindingResult.hasErrors()) {
			try {
				ingredientService.update(id, form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Zmeny boli uložené.");
				return "redirect:" + BASE_URL;
			} catch (DuplicateNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Ingrediencia s týmto názvom už existuje.");
			} catch (ResourceInUseException e) {
				bindingResult.rejectValue("pizzaBase", "inUse", e.getMessage());
			}
		}
		prepareForm(model, BASE_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/{id}/zmazat")
	public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			ingredientService.delete(id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Ingrediencia bola zmazaná.");
		} catch (ResourceInUseException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return "redirect:" + BASE_URL;
	}

	private void checkVegan(IngredientFormDto form, BindingResult bindingResult) {
		if (form.isVegan() && !form.isVegetarian()) {
			bindingResult.rejectValue("vegan", "vegan.vegetarian", "Vegánska ingrediencia musí byť aj vegetariánska.");
		}
	}

	private void prepareForm(Model model, String action, boolean editing) {
		model.addAttribute("formAction", action);
		model.addAttribute("editing", editing);
	}

}
