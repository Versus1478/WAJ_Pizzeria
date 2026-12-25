package sk.ukf.pizzeria.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import sk.ukf.pizzeria.service.PizzaService;

@Controller
public class HomeController {

	private static final int RECOMMENDED_COUNT = 3;
	private static final int MOST_ORDERED_COUNT = 3;

	private final PizzaService pizzaService;

	public HomeController(PizzaService pizzaService) {
		this.pizzaService = pizzaService;
	}

	@GetMapping("/")
	public String home(Model model) {
		model.addAttribute("recommended", pizzaService.findRecommended(RECOMMENDED_COUNT));
		model.addAttribute("recommendedTag", PizzaService.RECOMMENDED_TAG);
		model.addAttribute("mostOrdered", pizzaService.findMostOrdered(MOST_ORDERED_COUNT));
		return "index";
	}

}
