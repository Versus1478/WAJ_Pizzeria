package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.OrderStatus;
import sk.ukf.pizzeria.entity.PizzaOrder;
import java.util.List;

public interface PizzaOrderRepository extends JpaRepository<PizzaOrder, Long> {

	List<PizzaOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);
	List<PizzaOrder> findByStatusOrderByCreatedAtAsc(OrderStatus status);
}
