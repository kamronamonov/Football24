package uz.stadion24.booking.service;

import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.repository.BookingRepository;
import com.stadion24.stadium.repository.StadiumSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingCleanupService {

    private final BookingRepository bookingRepository;
    private final StadiumSlotRepository slotRepository;

    public BookingCleanupService(BookingRepository bookingRepository, StadiumSlotRepository slotRepository) {
        this.bookingRepository = bookingRepository;
        this.slotRepository = slotRepository;
    }

    @Transactional
    public void releaseExpiredBookings() {
        // 10 daqiqa avvalgi vaqt
        LocalDateTime tenMinutesAgo = LocalDateTime.now().minusMinutes(10);

        // 10 daqiqa davomida PENDING holatida qolib ketgan bronlarni topish
        List<Booking> expiredBookings = bookingRepository.findAllByStatusAndCreatedAtBefore("PENDING", tenMinutesAgo);

        for (Booking booking : expiredBookings) {
            booking.setStatus("EXPIRED");
            bookingRepository.save(booking);

            if (booking.getSlotId() != null) {
                slotRepository.findById(booking.getSlotId()).ifPresent(slot -> {
                    // Agar slot muzlatilgan (HELD) bo'lsa, uni yana FREE holatiga qaytaramiz
                    if ("HELD".equalsIgnoreCase(slot.getStatus())) {
                        slot.setStatus("FREE");
                        slotRepository.save(slot);
                    }
                });
            }
        }
    }
}