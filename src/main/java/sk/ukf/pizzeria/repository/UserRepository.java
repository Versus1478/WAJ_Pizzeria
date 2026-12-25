package sk.ukf.pizzeria.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.pizzeria.entity.User;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

	Optional<User> findByEmail(String email);

	boolean existsByEmail(String email);

}
