package sk.ukf.pizzeria.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import sk.ukf.pizzeria.service.PizzaService;

@Controller
@RequestMapping("/ponuka")
public class MenuController {

	private static final int MAX_QUERY_LENGTH = 50;

	private final PizzaService pizzaService;

	public MenuController(PizzaService pizzaService) {
		this.pizzaService = pizzaService;
	}

	@GetMapping
	public String offer(@RequestParam(name = "q", required = false) String q,
						@RequestParam(name = "tag", required = false) String tag,
						Model model) {
		String query = q == null ? "" : q.trim();
		if (query.length() > MAX_QUERY_LENGTH) {
			query = query.substring(0, MAX_QUERY_LENGTH);
		}
		String tagSlug = tag == null ? "" : tag.trim();

		model.addAttribute("pizzas", pizzaService.findOffer(query, tagSlug));
		model.addAttribute("tags", pizzaService.findAllTags());
		model.addAttribute("q", query);
		model.addAttribute("selectedTag", tagSlug);
		return "menu/offer";
	}

	@GetMapping("/{slug}")
	public String detail(@PathVariable("slug") String slug, Model model) {
		model.addAttribute("pizza", pizzaService.getBySlug(slug));
		return "menu/detail";
	}

}
