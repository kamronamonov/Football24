package uz.stadion24.stadium.controller;

import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.entity.StadiumSlot;
import com.stadion24.booking.repository.BookingRepository;
import com.stadion24.booking.service.BookingService;
import com.stadion24.stadium.entity.OwnerWallet;
import com.stadion24.stadium.entity.PayoutRequest;
import com.stadion24.stadium.entity.Stadium;
import com.stadion24.stadium.repository.OwnerWalletRepository;
import com.stadion24.stadium.repository.PayoutRequestRepository;
import com.stadion24.stadium.repository.StadiumRepository;
import com.stadion24.stadium.repository.StadiumSlotRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/owner")
@PreAuthorize("hasRole('STADIUM_OWNER')")
public class OwnerController {

    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;
    private final BookingService bookingService;
    private final BookingRepository bookingRepository;
    private final OwnerWalletRepository ownerWalletRepository;
    private final PayoutRequestRepository payoutRequestRepository;

    public OwnerController(StadiumRepository stadiumRepository,
                           StadiumSlotRepository slotRepository,
                           BookingService bookingService,
                           BookingRepository bookingRepository,
                           OwnerWalletRepository ownerWalletRepository,
                           PayoutRequestRepository payoutRequestRepository) {
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
        this.bookingService = bookingService;
        this.bookingRepository = bookingRepository;
        this.ownerWalletRepository = ownerWalletRepository;
        this.payoutRequestRepository = payoutRequestRepository;
    }

    // 1. Owner ga tegishli stadionlar ro'yxati
    @GetMapping("/stadiums")
    public ResponseEntity<List<Stadium>> getMyStadiums(@RequestParam Long ownerId) {
        return ResponseEntity.ok(stadiumRepository.findAllByOwnerId(ownerId));
    }

    // 2. Stadion slotlari jadvali
    @GetMapping("/stadiums/{id}/slots")
    public ResponseEntity<List<StadiumSlot>> getOwnerSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDateTime start = date.atStartOfDay();
        LocalDateTime end = date.atTime(LocalTime.MAX);
        List<StadiumSlot> slots = slotRepository.findAllByStadiumIdAndStartTimeBetween(id, start, end);
        LocalDateTime now = LocalDateTime.now();
        boolean modified = false;
        for (StadiumSlot slot : slots) {
            if (("FREE".equalsIgnoreCase(slot.getStatus()) || "HELD".equalsIgnoreCase(slot.getStatus()))
                    && slot.getStartTime() != null && slot.getStartTime().isBefore(now)) {
                slot.setStatus("CLOSED");
                modified = true;
            }
        }
        if (modified) {
            slotRepository.saveAll(slots);
        }
        return ResponseEntity.ok(slots);
    }

    // 3. O'yinni yakunlash va to'lovni split qilish
    @PostMapping("/bookings/{bookingId}/complete-game")
    public ResponseEntity<String> completeGame(@PathVariable Long bookingId) {
        bookingService.completeGame(bookingId);
        return ResponseEntity.ok("O'yin yakunlandi. Komissiya ajratilib, qoldiq mablag' balansingizga o'tkazildi.");
    }

    // 4. Owner hamyoni balansi
    @GetMapping("/wallet")
    public ResponseEntity<OwnerWallet> getWallet(@RequestParam Long ownerId) {
        OwnerWallet wallet = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(ownerId)));
        return ResponseEntity.ok(wallet);
    }

    // 5. Pulni yechish so'rovi (Payout request)
    @PostMapping("/payout-request")
    @Transactional
    public ResponseEntity<?> createPayoutRequest(@RequestBody Map<String, Object> body) {
        Long ownerId = Long.parseLong(body.get("ownerId").toString());
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        String cardNumber = body.get("cardNumber").toString();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body("Noto'g'ri summa kiritildi!");
        }

        OwnerWallet wallet = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hamyon topilmadi!"));

        if (Boolean.TRUE.equals(wallet.isFrozen())) {
            return ResponseEntity.badRequest().body("Hamyoningiz administrator tomonidan muzlatilgan! Pul yechish uchun ma'muriyat bilan bog'laning.");
        }

        if (wallet.getBalance().compareTo(amount) < 0) {
            return ResponseEntity.badRequest().body("Balansda yetarli mablag' mavjud emas!");
        }

        // Yechib olinadigan summani balansdan chegirish
        wallet.setBalance(wallet.getBalance().subtract(amount));
        ownerWalletRepository.save(wallet);

        PayoutRequest request = new PayoutRequest(ownerId, amount, cardNumber);
        payoutRequestRepository.save(request);

        return ResponseEntity.ok(request);
    }

    // 6. Owner payout so'rovlari tarixi
    @GetMapping("/payout-requests")
    public ResponseEntity<List<PayoutRequest>> getPayoutRequests(@RequestParam Long ownerId) {
        return ResponseEntity.ok(payoutRequestRepository.findAllByOwnerId(ownerId));
    }

    // 7. Yangi stadion qo'shish (Yandex xarita koordinatalari va rasm bilan)
    @PostMapping("/stadiums")
    public ResponseEntity<Stadium> createStadium(@RequestBody Stadium stadium) {
        stadium.setIsActive(true);
        return ResponseEntity.ok(stadiumRepository.save(stadium));
    }

    // 8. Stadion ma'lumotlarini (shu jumladan rasmini) tahrirlash
    @PutMapping("/stadiums/{id}")
    public ResponseEntity<?> updateStadium(
            @PathVariable Long id,
            @RequestBody Stadium updated,
            @RequestParam Long ownerId) {

        Stadium stadium = stadiumRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));

        if (!stadium.getOwnerId().equals(ownerId)) {
            return ResponseEntity.status(403).body("Ushbu stadion sizga tegishli emas!");
        }

        if (updated.getName() != null) stadium.setName(updated.getName());
        if (updated.getAddress() != null) stadium.setAddress(updated.getAddress());
        if (updated.getHourlyPrice() != null) stadium.setHourlyPrice(updated.getHourlyPrice());
        if (updated.getDepositPercent() != null) stadium.setDepositPercent(updated.getDepositPercent());
        if (updated.getImageUrl() != null) stadium.setImageUrl(updated.getImageUrl());
        if (updated.getLatitude() != null) stadium.setLatitude(updated.getLatitude());
        if (updated.getLongitude() != null) stadium.setLongitude(updated.getLongitude());

        return ResponseEntity.ok(stadiumRepository.save(stadium));
    }

    // 9. Aniq yagona slot qo'shish (masalan: 22:30 dan 23:59 gacha)
    @PostMapping("/stadiums/{stadiumId}/slot")
    public ResponseEntity<?> createSingleSlot(
            @PathVariable Long stadiumId,
            @RequestParam Long ownerId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam String startTime,
            @RequestParam String endTime) {

        Stadium stadium = stadiumRepository.findById(stadiumId)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));

        if (!stadium.getOwnerId().equals(ownerId)) {
            return ResponseEntity.status(403).body("Ushbu stadion sizga tegishli emas!");
        }

        LocalTime startT = LocalTime.parse(startTime.trim());
        LocalTime endT = LocalTime.parse(endTime.trim());

        LocalDateTime slotStart = date.atTime(startT);
        LocalDateTime slotEnd = date.atTime(endT);

        if (!slotEnd.isAfter(slotStart)) {
            return ResponseEntity.badRequest().body("Tugash vaqti boshlanish vaqtidan keyin bo'lishi kerak!");
        }

        boolean exists = !slotRepository.findAllByStadiumIdAndStartTimeBetween(
                stadiumId, slotStart, slotEnd.minusSeconds(1)).isEmpty();

        if (exists) {
            return ResponseEntity.badRequest().body("Ushbu vaqt oralig'ida allaqachon slot mavjud!");
        }

        StadiumSlot slot = new StadiumSlot();
        slot.setStadiumId(stadiumId);
        slot.setStartTime(slotStart);
        slot.setEndTime(slotEnd);
        slot.setStatus("FREE");
        StadiumSlot saved = slotRepository.save(slot);

        return ResponseEntity.ok(saved);
    }

    // 10. Owner o'z stadioni uchun oraliq bo'yicha slotlar ochishi (aniq daqiqalargacha, masalan 23:59)
    @PostMapping("/stadiums/{stadiumId}/generate-slots")
    public ResponseEntity<String> generateOwnerDailySlots(
            @PathVariable Long stadiumId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Integer startHour,
            @RequestParam(required = false) Integer endHour,
            @RequestParam(required = false, defaultValue = "60") Integer durationMinutes,
            @RequestParam Long ownerId) {

        Stadium stadium = stadiumRepository.findById(stadiumId)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));

        if (!stadium.getOwnerId().equals(ownerId)) {
            return ResponseEntity.status(403).body("Ushbu stadion sizga tegishli emas!");
        }

        LocalTime startT;
        if (startTime != null && !startTime.isBlank()) {
            startT = LocalTime.parse(startTime.trim());
        } else if (startHour != null) {
            startT = LocalTime.of(startHour, 0);
        } else {
            startT = LocalTime.of(9, 0);
        }

        LocalTime endT;
        if (endTime != null && !endTime.isBlank()) {
            endT = LocalTime.parse(endTime.trim());
        } else if (endHour != null) {
            endT = (endHour >= 24) ? LocalTime.of(23, 59) : LocalTime.of(endHour, 0);
        } else {
            endT = LocalTime.of(23, 59);
        }

        int duration = (durationMinutes != null && durationMinutes > 0) ? durationMinutes : 60;
        if (durationMinutes != null && durationMinutes <= 0) {
            duration = (int) java.time.Duration.between(startT, endT).toMinutes();
            if (duration <= 0) duration = 60;
        }

        LocalDateTime current = date.atTime(startT);
        LocalDateTime limit = date.atTime(endT);

        int createdCount = 0;
        while (current.isBefore(limit)) {
            LocalDateTime slotStart = current;
            LocalDateTime slotEnd = current.plusMinutes(duration);
            if (slotEnd.isAfter(limit)) {
                slotEnd = limit;
            }

            boolean exists = !slotRepository.findAllByStadiumIdAndStartTimeBetween(
                    stadiumId, slotStart, slotEnd.minusSeconds(1)).isEmpty();

            if (!exists) {
                StadiumSlot slot = new StadiumSlot();
                slot.setStadiumId(stadiumId);
                slot.setStartTime(slotStart);
                slot.setEndTime(slotEnd);
                slot.setStatus("FREE");
                slotRepository.save(slot);
                createdCount++;
            }

            current = current.plusMinutes(duration);
            if (current.isEqual(limit) || current.isAfter(limit)) {
                break;
            }
        }

        return ResponseEntity.ok("Muvaffaqiyatli " + createdCount + " ta yangi slot ochildi!");
    }

    // 11. Bo'sh slotni o'chirish
    @DeleteMapping("/slots/{slotId}")
    public ResponseEntity<?> deleteSlot(
            @PathVariable Long slotId,
            @RequestParam Long ownerId) {

        StadiumSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot topilmadi!"));

        Stadium stadium = stadiumRepository.findById(slot.getStadiumId())
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));

        if (!stadium.getOwnerId().equals(ownerId)) {
            return ResponseEntity.status(403).body("Ushbu stadion sizga tegishli emas!");
        }

        if ("BOOKED".equals(slot.getStatus()) || "HELD".equals(slot.getStatus())) {
            return ResponseEntity.badRequest().body("Band qilingan slotni o'chirib bo'lmaydi!");
        }

        slotRepository.delete(slot);
        return ResponseEntity.ok("Slot muvaffaqiyatli o'chirildi!");
    }

    // 10. Owner stadionlarining barcha bronlari ro'yxati
    @GetMapping("/bookings")
    public ResponseEntity<List<Booking>> getOwnerBookings(@RequestParam Long ownerId) {
        List<Stadium> stadiums = stadiumRepository.findAllByOwnerId(ownerId);
        List<Booking> allBookings = new ArrayList<>();
        for (Stadium s : stadiums) {
            allBookings.addAll(bookingRepository.findAllByStadiumId(s.getId()));
        }
        return ResponseEntity.ok(allBookings);
    }
}
