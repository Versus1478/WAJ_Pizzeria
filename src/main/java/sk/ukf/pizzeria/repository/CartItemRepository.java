package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.pizzeria.entity.CartItem;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

	Optional<CartItem> findByCartIdAndPizzaSizeId(Long cartId, Long pizzaSizeId);

	Optional<CartItem> findByIdAndCartUserId(Long id, Long userId);

	@Query("select coalesce(sum(ci.quantity), 0) from CartItem ci where ci.cart.user.id = :userId")
	long sumQuantityByUserId(@Param("userId") Long userId);

}
