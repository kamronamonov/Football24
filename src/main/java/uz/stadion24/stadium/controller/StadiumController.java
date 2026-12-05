package uz.stadion24.stadium.controller;

import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.entity.StadiumSlot;
import com.stadion24.booking.service.BookingService;
import com.stadion24.stadium.dto.StadiumCardResponse;
import com.stadion24.stadium.entity.Stadium;
import com.stadion24.stadium.repository.StadiumRepository;
import com.stadion24.stadium.repository.StadiumSlotRepository;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
public class StadiumController {

    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;
    private final BookingService bookingService;
    private final com.stadion24.auth.repository.UserRepository userRepository;

    public StadiumController(StadiumRepository stadiumRepository,
                             StadiumSlotRepository slotRepository,
                             BookingService bookingService,
                             com.stadion24.auth.repository.UserRepository userRepository) {
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
        this.bookingService = bookingService;
        this.userRepository = userRepository;
    }

    // 1. Faol stadionlar ro'yxati (Barcha faollar)
    @GetMapping("/stadiums")
    public ResponseEntity<List<Stadium>> getAllStadiums() {
        return ResponseEntity.ok(stadiumRepository.findAllByIsActiveTrue());
    }

    // 2. Masofa bo'yicha saralangan yaqin stadionlar (Haversine native query)
    @GetMapping("/stadiums/nearby")
    public ResponseEntity<List<StadiumCardResponse>> getNearbyStadiums(
            @RequestParam(defaultValue = "41.2995") double lat,
            @RequestParam(defaultValue = "69.2401") double lon) {
        List<Object[]> rows = stadiumRepository.findNearbyStadiums(lat, lon);
        List<StadiumCardResponse> results = new ArrayList<>();
        for (Object[] row : rows) {
            Long id = ((Number) row[0]).longValue();
            String name = (String) row[1];
            String address = (String) row[2];
            String imageUrl = (String) row[3];
            BigDecimal hourlyPrice = row[4] instanceof BigDecimal bd ? bd : BigDecimal.valueOf(((Number) row[4]).doubleValue());
            Integer depositPercent = row[5] != null ? ((Number) row[5]).intValue() : 30;
            Double distanceKm = row[6] != null ? Math.round(((Number) row[6]).doubleValue() * 10.0) / 10.0 : null;

            results.add(new StadiumCardResponse(id, name, address, imageUrl, hourlyPrice, depositPercent, distanceKm));
        }
        return ResponseEntity.ok(results);
    }

    // 3. Stadion slotlari (Berilgan sana uchun)
    @GetMapping("/stadiums/{id}/slots")
    public ResponseEntity<List<StadiumSlot>> getStadiumSlots(
            @PathVariable Long id,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        List<StadiumSlot> slots = slotRepository.findAllByStadiumIdAndStartTimeBetween(id, startOfDay, endOfDay);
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

    // 4. Slotni 10 daqiqaga muzlatib bron qilish
    @PostMapping("/bookings/reserve")
    public ResponseEntity<?> reserveSlot(
            @RequestParam(required = false) Long userId,
            @RequestParam Long slotId,
            org.springframework.security.core.Authentication authentication) {
        Long targetUserId = userId;
        if (targetUserId == null && authentication != null) {
            String uname = authentication.getName();
            var uOpt = userRepository.findByPhoneNumber(uname);
            if (uOpt.isEmpty()) {
                uOpt = userRepository.findByUsername(uname);
            }
            if (uOpt.isPresent()) {
                targetUserId = uOpt.get().getId();
            }
        }

        if (targetUserId == null) {
            return ResponseEntity.badRequest().body(Map.of("message", "Foydalanuvchi aniqlanmadi. Iltimos, qayta kiring."));
        }

        try {
            Booking booking = bookingService.reserveSlot(targetUserId, slotId);
            return ResponseEntity.ok(booking);
        } catch (IllegalArgumentException | IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("message", "Serverda xatolik: " + e.getMessage()));
        }
    }

    // 5. Foydalanuvchining shaxsiy bronlari ro'yxati (Profil va O'yinlarim uchun batafsil)
    @GetMapping("/bookings/my")
    public ResponseEntity<List<Map<String, Object>>> getMyBookings(
            @RequestParam(required = false) Long userId,
            org.springframework.security.core.Authentication authentication) {
        Long targetUserId = userId;
        if (targetUserId == null && authentication != null) {
            String uname = authentication.getName();
            var uOpt = userRepository.findByPhoneNumber(uname);
            if (uOpt.isEmpty()) {
                uOpt = userRepository.findByUsername(uname);
            }
            if (uOpt.isPresent()) {
                targetUserId = uOpt.get().getId();
            }
        }

        if (targetUserId == null) {
            return ResponseEntity.ok(new ArrayList<>());
        }

        List<Booking> bookings = bookingService.getUserBookings(targetUserId);
        List<Map<String, Object>> result = new ArrayList<>();
        for (Booking b : bookings) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", b.getId());
            map.put("userId", b.getUserId());
            map.put("slotId", b.getSlotId());
            map.put("stadiumId", b.getStadiumId());
            map.put("status", b.getStatus());
            map.put("depositAmount", b.getDepositAmount());
            map.put("createdAt", b.getCreatedAt());
            map.put("feedbackSubmitted", b.getFeedbackSubmitted());

            stadiumRepository.findById(b.getStadiumId()).ifPresent(s -> {
                map.put("stadiumName", s.getName());
                map.put("stadiumAddress", s.getAddress());
                map.put("stadiumImage", s.getImageUrl());
            });

            slotRepository.findById(b.getSlotId()).ifPresent(sl -> {
                map.put("startTime", sl.getStartTime());
                map.put("endTime", sl.getEndTime());
            });

            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    // Bronni bekor qilish
    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<Booking> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.cancelBooking(id));
    }
}
