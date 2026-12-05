package uz.stadion24.booking.scheduler;

import jakarta.persistence.EntityManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
public class BookingCleanupScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingCleanupScheduler.class);
    private final EntityManager em;

    public BookingCleanupScheduler(EntityManager em) {
        this.em = em;
    }

    // Har 60 soniyada (har daqiqada) bir marta ishga tushadi
    @Scheduled(fixedRate = 60000)
    @Transactional
    public void cleanupExpiredBookingsAndSlots() {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime tenMinutesAgo = now.minusMinutes(10);

        // 1. 10 daqiqadan oshgan va to'lanmagan PENDING buyurtmalarni EXPIRED holatiga o'tkazish
        int updatedBookings = em.createQuery("""
            UPDATE Booking b
            SET b.status = 'EXPIRED'
            WHERE b.status = 'PENDING' AND b.createdAt < :cutoffTime
            """)
                .setParameter("cutoffTime", tenMinutesAgo)
                .executeUpdate();

        // 2. Vaqti hali kelmagan HELD slotlarni yana FREE ga qaytarish
        int freedSlots = em.createQuery("""
            UPDATE StadiumSlot s
            SET s.status = 'FREE'
            WHERE s.status = 'HELD'
              AND s.startTime > :now
              AND s.id IN (
                  SELECT b.slotId FROM Booking b
                  WHERE b.status = 'EXPIRED'
              )
            """)
                .setParameter("now", now)
                .executeUpdate();

        // 3. Vaqti soati o'tib ketgan ochiq (FREE yoki HELD) slotlarni avtomatik CLOSED (Yopilgan) qilish
        int closedSlots = em.createQuery("""
            UPDATE StadiumSlot s
            SET s.status = 'CLOSED'
            WHERE s.status IN ('FREE', 'HELD')
              AND s.startTime <= :now
            """)
                .setParameter("now", now)
                .executeUpdate();

        if (updatedBookings > 0 || closedSlots > 0 || freedSlots > 0) {
            log.info("Slot cleanup bajarildi: {} ta bron bekor qilindi, {} ta slot bo'shatildi, {} ta vaqti o'tgan slot yopildi.",
                    updatedBookings, freedSlots, closedSlots);
        }
    }
}