package uz.stadion24.auth.repository;

import com.stadion24.auth.entity.Role;
import com.stadion24.auth.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    Optional<User> findByPhoneNumber(String phoneNumber);
    boolean existsByPhoneNumber(String phoneNumber);
    List<User> findAllByRole(Role role);
    Optional<User> findByTelegramId(Long telegramId);
}
