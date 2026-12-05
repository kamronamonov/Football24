package uz.stadion24.booking.repository;

import com.stadion24.booking.entity.GameFeedback;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface GameFeedbackRepository extends JpaRepository<GameFeedback, Long> {
    List<GameFeedback> findAllByOrderByCreatedAtDesc();
    Optional<GameFeedback> findByBookingId(Long bookingId);
    List<GameFeedback> findAllByUserId(Long userId);
}
