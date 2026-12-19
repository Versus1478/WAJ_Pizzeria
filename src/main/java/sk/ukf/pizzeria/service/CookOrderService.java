package sk.ukf.pizzeria.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.pizzeria.dto.CookBoardDto;
import sk.ukf.pizzeria.dto.CookOrderDto;
import sk.ukf.pizzeria.dto.OrderItemDto;
import sk.ukf.pizzeria.entity.OrderItem;
import sk.ukf.pizzeria.entity.OrderStatus;
import sk.ukf.pizzeria.entity.PizzaOrder;
import sk.ukf.pizzeria.entity.User;
import sk.ukf.pizzeria.exception.OrderException;
import sk.ukf.pizzeria.exception.ResourceNotFoundException;
import sk.ukf.pizzeria.repository.PizzaOrderRepository;
import sk.ukf.pizzeria.repository.UserRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
public class CookOrderService {

	private static final List<OrderStatus> BOARD_STATUSES =
			List.of(OrderStatus.NEW, OrderStatus.IN_PREPARATION, OrderStatus.READY);

	private static final long WARN_MINUTES = 15;
	private static final long LATE_MINUTES = 30;

	private final PizzaOrderRepository orderRepository;
	private final UserRepository userRepository;

	public CookOrderService(PizzaOrderRepository orderRepository, UserRepository userRepository) {
		this.orderRepository = orderRepository;
		this.userRepository = userRepository;
	}

	@Transactional(readOnly = true)
	public CookBoardDto getBoard(Long cookId) {
		List<CookOrderDto> fresh = new ArrayList<>();
		List<CookOrderDto> mine = new ArrayList<>();
		List<CookOrderDto> others = new ArrayList<>();
		for (PizzaOrder order : orderRepository.findByStatusInOrderByCreatedAtAsc(BOARD_STATUSES)) {
			CookOrderDto dto = toDto(order, cookId);
			if (order.getStatus() == OrderStatus.NEW) {
				dto.setGroup("new");
				fresh.add(dto);
			} else if (dto.isCanFinish()) {
				dto.setGroup("mine");
				mine.add(dto);
			} else {
				dto.setGroup("other");
				others.add(dto);
			}
		}
		CookBoardDto board = new CookBoardDto();
		board.setNewCount(fresh.size());
		board.setMineCount(mine.size());
		board.setOtherCount(others.size());
		board.getOrders().addAll(fresh);
		board.getOrders().addAll(mine);
		board.getOrders().addAll(others);
		return board;
	}

	@Transactional
	public void take(Long cookId, Long orderId) {
		User cook = loadUser(cookId);
		PizzaOrder order = loadForUpdate(orderId);
		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new OrderException(null, "Zákazník medzitým objednávku zrušil.");
		}
		if (order.getStatus() != OrderStatus.NEW) {
			throw new OrderException(null, "Objednávku už prevzal iný kuchár.");
		}
		order.setCook(cook);
		order.changeStatus(OrderStatus.IN_PREPARATION, cook);
	}

	@Transactional
	public void markReady(Long cookId, Long orderId) {
		User cook = loadUser(cookId);
		PizzaOrder order = loadForUpdate(orderId);
		if (order.getStatus() != OrderStatus.IN_PREPARATION) {
			throw new OrderException(null, "Objednávka nie je v príprave.");
		}
		if (order.getCook() == null || !order.getCook().getId().equals(cookId)) {
			throw new AccessDeniedException("Objednávku pripravuje iný kuchár.");
		}
		order.changeStatus(OrderStatus.READY, cook);
	}

	private CookOrderDto toDto(PizzaOrder order, Long cookId) {
		CookOrderDto dto = new CookOrderDto();
		dto.setId(order.getId());
		dto.setCreatedAt(order.getCreatedAt());
		dto.setNote(order.getNote());
		int itemCount = order.getItems().stream().mapToInt(OrderItem::getQuantity).sum();
		dto.setItemCount(itemCount);
		dto.setItemsLabel(itemCount + " " + (itemCount == 1 ? "kus" : itemCount < 5 ? "kusy" : "kusov"));
		dto.setItems(order.getItems().stream().map(this::toItem).toList());

		User cook = order.getCook();
		boolean mine = cook != null && cook.getId().equals(cookId);
		if (cook != null) {
			dto.setCookLabel(mine ? "vy" : cook.getFirstName() + " " + cook.getLastName());
		}
		long minutes = Math.max(0, Duration.between(order.getCreatedAt(), LocalDateTime.now()).toMinutes());
		dto.setWaitLabel(formatWait(minutes));
		if (order.getStatus() == OrderStatus.READY) {
			dto.setUrgency("wait-done");
		} else {
			dto.setUrgency(minutes >= LATE_MINUTES ? "wait-late" : minutes >= WARN_MINUTES ? "wait-warn" : "wait-ok");
		}
		dto.setCustomerLabel(order.getCustomerFirstName() + " " + order.getCustomerLastName().charAt(0) + ".");
		if (order.getStatus() == OrderStatus.READY) {
			dto.setStatusLabel("Čaká na kuriéra");
		} else if (order.getStatus() == OrderStatus.IN_PREPARATION) {
			dto.setStatusLabel("V príprave");
		} else {
			dto.setStatusLabel("Nová");
		}
		dto.setStatusClass(switch (order.getStatus()) {
			case NEW -> "is-new";
			case READY -> "is-ready";
			default -> "is-progress";
		});
		dto.setCanTake(order.getStatus() == OrderStatus.NEW);
		dto.setCanFinish(order.getStatus() == OrderStatus.IN_PREPARATION && mine);
		return dto;
	}

	private OrderItemDto toItem(OrderItem item) {
		OrderItemDto dto = new OrderItemDto();
		dto.setPizzaName(item.getPizzaName());
		dto.setSizeLabel(item.getSize().getLabel());
		dto.setSizeCode(item.getSize().name().toLowerCase(Locale.ROOT));
		if (item.getPizzaSize() != null) {
			dto.setImageUrl(item.getPizzaSize().getPizza().getImageUrl());
		}
		dto.setDiameterCm(item.getDiameterCm());
		dto.setQuantity(item.getQuantity());
		return dto;
	}

	private String formatWait(long minutes) {
		if (minutes < 1) {
			return "menej ako 1 min";
		}
		if (minutes < 60) {
			return minutes + " min";
		}
		if (minutes < 24 * 60) {
			long rest = minutes % 60;
			return minutes / 60 + " h" + (rest == 0 ? "" : " " + rest + " min");
		}
		return minutes / (24 * 60) + " d";
	}

	private PizzaOrder loadForUpdate(Long orderId) {
		return orderRepository.findByIdForUpdate(orderId)
				.orElseThrow(() -> new ResourceNotFoundException("Objednávka neexistuje: " + orderId));
	}

	private User loadUser(Long userId) {
		return userRepository.findById(userId)
				.orElseThrow(() -> new ResourceNotFoundException("Používateľ neexistuje: " + userId));
	}

}
