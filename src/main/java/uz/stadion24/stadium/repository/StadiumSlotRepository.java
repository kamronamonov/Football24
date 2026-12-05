package uz.stadion24.stadium.repository;

import com.stadion24.booking.entity.StadiumSlot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface StadiumSlotRepository extends JpaRepository<StadiumSlot, Long> {
    List<StadiumSlot> findAllByStadiumIdAndStartTimeBetween(
            Long stadiumId,
            LocalDateTime start,
            LocalDateTime end
    );
}