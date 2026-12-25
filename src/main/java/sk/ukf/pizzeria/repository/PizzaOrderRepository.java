package sk.ukf.pizzeria.repository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.pizzeria.entity.OrderStatus;
import sk.ukf.pizzeria.entity.PizzaOrder;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PizzaOrderRepository extends JpaRepository<PizzaOrder, Long> {

	List<PizzaOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

	List<PizzaOrder> findByStatusInOrderByCreatedAtAsc(Collection<OrderStatus> statuses);

	Optional<PizzaOrder> findByIdAndCustomerId(Long id, Long customerId);

	Optional<PizzaOrder> findByDiscountCodeAndCustomerId(String discountCode, Long customerId);

	boolean existsByDiscountCode(String discountCode);

	boolean existsByUsedDiscountCode(String usedDiscountCode);

	@Query("""
			select o.discountCode from PizzaOrder o
			where o.customer.id = :customerId and o.status = :status
			and not exists (select u.id from PizzaOrder u where u.usedDiscountCode = o.discountCode)
			order by o.createdAt desc
			""")
	List<String> findUnusedDiscountCodes(@Param("customerId") Long customerId, @Param("status") OrderStatus status);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select o from PizzaOrder o where o.id = :id and o.customer.id = :customerId")
	Optional<PizzaOrder> findByIdAndCustomerIdForUpdate(@Param("id") Long id, @Param("customerId") Long customerId);

	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("select o from PizzaOrder o where o.id = :id")
	Optional<PizzaOrder> findByIdForUpdate(@Param("id") Long id);

}
