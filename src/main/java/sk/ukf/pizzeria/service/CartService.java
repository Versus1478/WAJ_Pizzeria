package sk.ukf.pizzeria.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.CartDto;
import sk.ukf.pizzeria.dto.CartItemDto;
import sk.ukf.pizzeria.dto.ReorderResultDto;
import sk.ukf.pizzeria.entity.Cart;
import sk.ukf.pizzeria.entity.CartItem;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.entity.Pizza;
import sk.ukf.pizzeria.entity.PizzaOrder;
import sk.ukf.pizzeria.entity.PizzaSize;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.exception.CartException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.CartItemRepository;
import sk.ukf.pizzeria.repository.CartRepository;
import sk.ukf.pizzeria.repository.PizzaOrderRepository;
import sk.ukf.pizzeria.repository.PizzaSizeRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@PreAuthorize("hasRole('CUSTOMER')")
public class CartService {

	public static final int MAX_QUANTITY = 20;

	private final CartRepository cartRepository;
	private final CartItemRepository cartItemRepository;
	private final PizzaSizeRepository pizzaSizeRepository;
	private final UserRepository userRepository;
	private final PizzaOrderRepository pizzaOrderRepository;

	public CartService(CartRepository cartRepository,
					   CartItemRepository cartItemRepository,
					   PizzaSizeRepository pizzaSizeRepository,
					   UserRepository userRepository,
					   PizzaOrderRepository pizzaOrderRepository) {
		this.cartRepository = cartRepository;
		this.cartItemRepository = cartItemRepository;
		this.pizzaSizeRepository = pizzaSizeRepository;
		this.userRepository = userRepository;
		this.pizzaOrderRepository = pizzaOrderRepository;
	}

	@Transactional(readOnly = true)
	public CartDto getCart(Long userId) {
		CartDto dto = new CartDto();
		cartRepository.findByUserId(userId).ifPresent(cart -> {
			List<CartItemDto> items = cart.getItems().stream()
					.sorted(Comparator.comparing(CartItem::getId))
					.map(this::toDto)
					.toList();
			dto.setItems(items);
			dto.setTotal(items.stream()
					.filter(CartItemDto::isAvailable)
					.map(CartItemDto::getLineTotal)
					.reduce(BigDecimal.ZERO, BigDecimal::add));
			dto.setTotalQuantity(items.stream().mapToInt(CartItemDto::getQuantity).sum());
			dto.setHasUnavailable(items.stream().anyMatch(i -> !i.isAvailable()));
		});
		return dto;
	}

	@Transactional(readOnly = true)
	public long countItems(Long userId) {
		return cartItemRepository.sumQuantityByUserId(userId);
	}

	@Transactional
	public CartItemDto addItem(Long userId, Long pizzaSizeId, int quantity) {
		checkQuantity(quantity);

		Cart cart = getOrCreateCart(userId);
		PizzaSize size = pizzaSizeRepository.findById(pizzaSizeId)
				.orElseThrow(() -> new ResourceNotFoundException("Veľkosť pizze neexistuje: " + pizzaSizeId));
		if (!size.getPizza().isActive()) {
			throw new CartException("Táto pizza už nie je v ponuke.");
		}

		CartItem existing = cartItemRepository.findByCartIdAndPizzaSizeId(cart.getId(), pizzaSizeId).orElse(null);
		if (existing == null) {
			CartItem item = new CartItem();
			item.setPizzaSize(size);
			item.setQuantity(quantity);
			cart.addItem(item);
			cartItemRepository.save(item);
			return toDto(item);
		}

		int total = existing.getQuantity() + quantity;
		if (total > MAX_QUANTITY) {
			throw new CartException("Jedna položka môže mať v košíku najviac " + MAX_QUANTITY + " ks.");
		}
		existing.setQuantity(total);
		return toDto(existing);
	}

	@Transactional
	public ReorderResultDto reorder(Long userId, Long orderId) {
		Cart cart = getOrCreateCart(userId);
		PizzaOrder order = pizzaOrderRepository.findByIdAndCustomerId(orderId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Objednávka neexistuje: " + orderId));

		ReorderResultDto result = new ReorderResultDto();
		for (OrderItem orderItem : order.getItems()) {
			PizzaSize size = orderItem.getPizzaSize();
			if (size == null || !size.getPizza().isActive()) {
				if (!result.getUnavailable().contains(orderItem.getPizzaName())) {
					result.getUnavailable().add(orderItem.getPizzaName());
				}
				continue;
			}

			CartItem cartItem = cart.getItems().stream()
					.filter(i -> i.getPizzaSize().getId().equals(size.getId()))
					.findFirst()
					.orElse(null);
			int current = cartItem == null ? 0 : cartItem.getQuantity();
			int quantity = Math.min(orderItem.getQuantity(), MAX_QUANTITY - current);
			if (quantity < orderItem.getQuantity()) {
				result.setLimited(true);
			}
			if (quantity <= 0) {
				continue;
			}

			if (cartItem == null) {
				cartItem = new CartItem();
				cartItem.setPizzaSize(size);
				cartItem.setQuantity(quantity);
				cart.addItem(cartItem);
				cartItemRepository.save(cartItem);
			} else {
				cartItem.setQuantity(current + quantity);
			}
			result.setAddedQuantity(result.getAddedQuantity() + quantity);
		}
		return result;
	}

	@Transactional
	public void updateQuantity(Long userId, Long itemId, int quantity) {
		checkQuantity(quantity);
		cartRepository.findByUserIdForUpdate(userId);
		CartItem item = loadOwnItem(userId, itemId);
		if (!item.getPizzaSize().getPizza().isActive()) {
			throw new CartException("Táto pizza už nie je v ponuke, môžete ju iba odstrániť.");
		}
		item.setQuantity(quantity);
	}

	@Transactional
	public CartItemDto removeItem(Long userId, Long itemId) {
		cartRepository.findByUserIdForUpdate(userId);
		CartItem item = cartItemRepository.findByIdAndCartUserId(itemId, userId).orElse(null);
		if (item == null) {
			return null;
		}
		CartItemDto removed = toDto(item);
		item.getCart().getItems().remove(item);
		return removed;
	}

	private CartItem loadOwnItem(Long userId, Long itemId) {
		return cartItemRepository.findByIdAndCartUserId(itemId, userId)
				.orElseThrow(() -> new ResourceNotFoundException("Položka košíka neexistuje: " + itemId));
	}

	private Cart getOrCreateCart(Long userId) {
		return cartRepository.findByUserIdForUpdate(userId).orElseGet(() -> {
			User user = userRepository.findById(userId)
					.orElseThrow(() -> new ResourceNotFoundException("Používateľ neexistuje: " + userId));
			Cart cart = new Cart();
			cart.setUser(user);
			return cartRepository.saveAndFlush(cart);
		});
	}

	private void checkQuantity(int quantity) {
		if (quantity < 1 || quantity > MAX_QUANTITY) {
			throw new CartException("Množstvo musí byť od 1 do " + MAX_QUANTITY + ".");
		}
	}

	private CartItemDto toDto(CartItem item) {
		PizzaSize size = item.getPizzaSize();
		Pizza pizza = size.getPizza();
		CartItemDto dto = new CartItemDto();
		dto.setId(item.getId());
		dto.setPizzaName(pizza.getName());
		dto.setPizzaSlug(pizza.getSlug());
		dto.setImageUrl(pizza.getImageUrl());
		dto.setSizeLabel(size.getSize().getLabel());
		dto.setDiameterCm(size.getDiameterCm());
		dto.setUnitPrice(size.getPrice());
		dto.setQuantity(item.getQuantity());
		dto.setLineTotal(size.getPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
		dto.setAvailable(pizza.isActive());
		return dto;
	}

}
