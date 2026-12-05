package uz.stadion24.booking.repository;

import com.stadion24.booking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Foydalanuvchining barcha bronlari
    List<Booking> findAllByUserId(Long userId);

    // Stadion bo'yicha barcha bronlar
    List<Booking> findAllByStadiumId(Long stadiumId);

    // Aniq bir slot bo'yicha bronni tekshirish
    Optional<Booking> findBySlotId(Long slotId);

    // Ma'lum statusdagi bronlar (masalan: PENDING yoki CONFIRMED)
    List<Booking> findAllByStatus(String status);

    List<Booking> findAllByStatusAndCreatedAtBefore(String status, LocalDateTime time);
}