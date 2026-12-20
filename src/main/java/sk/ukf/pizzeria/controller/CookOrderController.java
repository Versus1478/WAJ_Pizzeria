package sk.ukf.pizzeria.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import sk.ukf.pizzeria.exception.OrderException;
import sk.ukf.pizzeria.security.AppUserDetails;
import sk.ukf.pizzeria.service.CookOrderService;

@Controller
@RequestMapping("/kuchar/objednavky")
public class CookOrderController {

	private static final String BOARD_REDIRECT = "redirect:/kuchar/objednavky#objednavka-";

	private final CookOrderService cookOrderService;

	public CookOrderController(CookOrderService cookOrderService) {
		this.cookOrderService = cookOrderService;
	}

	@GetMapping
	public String board(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("board", cookOrderService.getBoard(user.getId()));
		return "cook/order-board";
	}

	@GetMapping("/obsah")
	public String boardContent(@AuthenticationPrincipal AppUserDetails user, Model model) {
		model.addAttribute("board", cookOrderService.getBoard(user.getId()));
		return "cook/order-board-parts :: board";
	}

	@PostMapping("/{id}/prevziat")
	public String take(@AuthenticationPrincipal AppUserDetails user,
					   @PathVariable("id") Long id,
					   RedirectAttributes redirectAttributes) {
		try {
			cookOrderService.take(user.getId(), id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Objednávka č. " + id + " je v príprave.");
		} catch (OrderException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return BOARD_REDIRECT + id;
	}

	@PostMapping("/{id}/pripravena")
	public String markReady(@AuthenticationPrincipal AppUserDetails user,
							@PathVariable("id") Long id,
							RedirectAttributes redirectAttributes) {
		try {
			cookOrderService.markReady(user.getId(), id);
			redirectAttributes.addFlashAttribute("flashSuccess", "Objednávka č. " + id + " je pripravená na odvoz.");
		} catch (OrderException e) {
			redirectAttributes.addFlashAttribute("flashError", e.getMessage());
		}
		return BOARD_REDIRECT + id;
	}

}
