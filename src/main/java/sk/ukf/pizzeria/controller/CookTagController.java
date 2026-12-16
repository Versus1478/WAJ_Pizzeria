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
import sk.ukf.pizzeria.dto.TagFormDto;
import sk.ukf.pizzeria.exception.DuplicateNameException;
import sk.ukf.pizzeria.exception.ResourceInUseException;
import sk.ukf.pizzeria.service.TagService;

@Controller
public class CookTagController {

	private static final String BASE_URL = "/kuchar/stitky";
	private static final String FORM_VIEW = "cook/tag-form";

	private final TagService tagService;

	public CookTagController(TagService tagService) {
		this.tagService = tagService;
	}

	@GetMapping(BASE_URL)
	public String list(Model model) {
		model.addAttribute("tags", tagService.findAll());
		return "cook/tag-list";
	}

	@GetMapping(BASE_URL + "/novy")
	public String newForm(Model model) {
		model.addAttribute("form", new TagFormDto());
		prepareForm(model, BASE_URL + "/novy", false);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/novy")
	public String create(@Valid @ModelAttribute("form") TagFormDto form,
						 BindingResult bindingResult,
						 Model model,
						 RedirectAttributes redirectAttributes) {
		if (!bindingResult.hasErrors()) {
			try {
				tagService.create(form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Štítok bol vytvorený.");
				return "redirect:" + BASE_URL;
			} catch (DuplicateNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Štítok s týmto názvom už existuje.");
			}
		}
		prepareForm(model, BASE_URL + "/novy", false);
		return FORM_VIEW;
	}

	@GetMapping(BASE_URL + "/{id}/upravit")
	public String editForm(@PathVariable("id") Long id, Model model) {
		model.addAttribute("form", tagService.getForm(id));
		prepareForm(model, BASE_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/{id}/upravit")
	public String update(@PathVariable("id") Long id,
						 @Valid @ModelAttribute("form") TagFormDto form,
						 BindingResult bindingResult,
						 Model model,
						 RedirectAttributes redirectAttributes) {
		if (!bindingResult.hasErrors()) {
			try {
				tagService.update(id, form);
				redirectAttributes.addFlashAttribute("flashSuccess", "Zmeny boli uložené.");
				return "redirect:" + BASE_URL;
			} catch (DuplicateNameException e) {
				bindingResult.rejectValue("name", "duplicate", "Štítok s týmto názvom už existuje.");
			}
		}
		prepareForm(model, BASE_URL + "/" + id + "/upravit", true);
		return FORM_VIEW;
	}

	@PostMapping(BASE_URL + "/{id}/zmazat")
	public String delete(@PathVariable("id") Long id, RedirectAttributes redirectAttributes) {
		try {
			tagService.delete(id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Štítok bol zmazaný.");
		} catch (ResourceInUseException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return "redirect:" + BASE_URL;
	}

	private void prepareForm(Model model, String action, boolean editing) {
		model.addAttribute("formAction", action);
		model.addAttribute("editing", editing);
	}

}
