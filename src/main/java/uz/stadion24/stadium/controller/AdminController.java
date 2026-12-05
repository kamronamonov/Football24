package uz.stadion24.stadium.controller;

import com.stadion24.auth.entity.Role;
import com.stadion24.auth.entity.User;
import com.stadion24.auth.repository.UserRepository;
import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.entity.GameFeedback;
import com.stadion24.booking.entity.StadiumSlot;
import com.stadion24.booking.repository.BookingRepository;
import com.stadion24.booking.repository.GameFeedbackRepository;
import com.stadion24.stadium.entity.OwnerWallet;
import com.stadion24.stadium.entity.PayoutRequest;
import com.stadion24.stadium.entity.PlatformWithdrawal;
import com.stadion24.stadium.entity.Stadium;
import com.stadion24.stadium.repository.*;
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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;
    private final PayoutRequestRepository payoutRequestRepository;
    private final OwnerWalletRepository ownerWalletRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final GameFeedbackRepository feedbackRepository;
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder;
    private final PlatformWithdrawalRepository platformWithdrawalRepository;

    public AdminController(StadiumRepository stadiumRepository,
                           StadiumSlotRepository slotRepository,
                           PayoutRequestRepository payoutRequestRepository,
                           OwnerWalletRepository ownerWalletRepository,
                           BookingRepository bookingRepository,
                           UserRepository userRepository,
                           GameFeedbackRepository feedbackRepository,
                           org.springframework.security.crypto.password.PasswordEncoder passwordEncoder,
                           PlatformWithdrawalRepository platformWithdrawalRepository) {
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
        this.payoutRequestRepository = payoutRequestRepository;
        this.ownerWalletRepository = ownerWalletRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
        this.platformWithdrawalRepository = platformWithdrawalRepository;
    }

    // 1. Barcha stadionlar ro'yxati (faol va nofaol)
    @GetMapping("/stadiums")
    public ResponseEntity<List<Stadium>> getAllStadiums() {
        return ResponseEntity.ok(stadiumRepository.findAll());
    }

    // 2. Stadionni tasdiqlash / faollashtirish (isActive = true/false)
    @PostMapping("/stadiums/{id}/activate")
    public ResponseEntity<Stadium> toggleStadiumStatus(@PathVariable Long id, @RequestParam boolean active) {
        Stadium stadium = stadiumRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));
        stadium.setIsActive(active);
        return ResponseEntity.ok(stadiumRepository.save(stadium));
    }

    // 3. Barcha Payout so'rovlari ro'yxati
    @GetMapping("/payouts")
    public ResponseEntity<List<PayoutRequest>> getAllPayouts(@RequestParam(required = false) String status) {
        if (status != null && !status.isBlank()) {
            return ResponseEntity.ok(payoutRequestRepository.findAllByStatus(status.toUpperCase()));
        }
        return ResponseEntity.ok(payoutRequestRepository.findAll());
    }

    // 4. Payout so'rovini tasdiqlash ("To'landi" - APPROVED)
    @PostMapping("/payouts/{id}/approve")
    public ResponseEntity<PayoutRequest> approvePayout(@PathVariable Long id) {
        PayoutRequest request = payoutRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("So'rov topilmadi: " + id));

        request.setStatus("APPROVED");
        return ResponseEntity.ok(payoutRequestRepository.save(request));
    }

    // 5. Payout so'rovini rad etish (REJECTED va mablag'ni qaytarish)
    @PostMapping("/payouts/{id}/reject")
    @Transactional
    public ResponseEntity<PayoutRequest> rejectPayout(@PathVariable Long id) {
        PayoutRequest request = payoutRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("So'rov topilmadi: " + id));

        if ("PENDING".equals(request.getStatus())) {
            request.setStatus("REJECTED");
            // Balansga qaytarish
            OwnerWallet wallet = ownerWalletRepository.findByOwnerId(request.getOwnerId())
                    .orElse(null);
            if (wallet != null) {
                wallet.setBalance(wallet.getBalance().add(request.getAmount()));
                ownerWalletRepository.save(wallet);
            }
            payoutRequestRepository.save(request);
        }

        return ResponseEntity.ok(request);
    }

    // 6. Platforma statistikasi va tushgan komissiyalar
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getAdminStats() {
        List<Booking> completedBookings = bookingRepository.findAllByStatus("COMPLETED");
        BigDecimal totalCommission = BigDecimal.valueOf(completedBookings.size() * 30000L);

        List<PlatformWithdrawal> withdrawals = platformWithdrawalRepository.findAllByOrderByCreatedAtDesc();
        BigDecimal withdrawn = withdrawals.stream()
                .map(PlatformWithdrawal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal available = totalCommission.subtract(withdrawn).max(BigDecimal.ZERO);

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalStadiums", stadiumRepository.count());
        stats.put("completedGames", completedBookings.size());
        stats.put("totalPlatformCommission", totalCommission);
        stats.put("withdrawnCommission", withdrawn);
        stats.put("availableCommission", available);
        stats.put("pendingPayouts", payoutRequestRepository.findAllByStatus("PENDING").size());
        stats.put("withdrawals", withdrawals);

        return ResponseEntity.ok(stats);
    }

    // 6.1. Platforma komissiyasini yechib olish
    @PostMapping("/commission/withdraw")
    @Transactional
    public ResponseEntity<?> withdrawPlatformCommission(@RequestBody Map<String, Object> body) {
        if (!body.containsKey("amount") || body.get("amount") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Yechiladigan summa kiritilmadi!"));
        }
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Summa 0 dan katta bo'lishi shart!"));
        }

        List<Booking> completedBookings = bookingRepository.findAllByStatus("COMPLETED");
        BigDecimal totalCommission = BigDecimal.valueOf(completedBookings.size() * 30000L);
        BigDecimal withdrawn = platformWithdrawalRepository.findAll().stream()
                .map(PlatformWithdrawal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal available = totalCommission.subtract(withdrawn).max(BigDecimal.ZERO);

        if (amount.compareTo(available) > 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Yechish uchun komissiya qoldig'i yetarli emas!"));
        }

        String note = body.containsKey("note") && body.get("note") != null ? body.get("note").toString().trim() : "Platforma daromadi yechildi";
        PlatformWithdrawal pw = new PlatformWithdrawal(amount, note);
        platformWithdrawalRepository.save(pw);

        return ResponseEntity.ok(Map.of("message", "Komissiya muvaffaqiyatli yechildi!", "withdrawal", pw));
    }

    // 7. Berilgan sana va vaqt oralig'i uchun avtomatik slotlar yaratish (23:59 gacha)
    @PostMapping("/stadiums/{stadiumId}/generate-slots")
    public ResponseEntity<String> generateDailySlots(
            @PathVariable Long stadiumId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) String startTime,
            @RequestParam(required = false) String endTime,
            @RequestParam(required = false) Integer startHour,
            @RequestParam(required = false) Integer endHour,
            @RequestParam(required = false, defaultValue = "60") Integer durationMinutes) {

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

    // 8. Foydalanuvchilar qoldirgan barcha fikrlar va shikoyatlar (Kommentariyalar)
    @GetMapping("/feedbacks")
    public ResponseEntity<List<Map<String, Object>>> getAllFeedbacks() {
        List<GameFeedback> feedbacks = feedbackRepository.findAllByOrderByCreatedAtDesc();
        List<Map<String, Object>> result = new ArrayList<>();
        for (GameFeedback f : feedbacks) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", f.getId());
            map.put("bookingId", f.getBookingId());
            map.put("isSuccessful", f.getIsSuccessful());
            map.put("rating", f.getRating());
            map.put("comment", f.getComment());
            map.put("contactPhone", f.getContactPhone());
            map.put("createdAt", f.getCreatedAt());

            userRepository.findById(f.getUserId()).ifPresent(u -> {
                map.put("userName", u.getFullName());
                map.put("userPhone", u.getPhoneNumber() != null ? u.getPhoneNumber() : u.getUsername());
            });

            if (f.getStadiumId() != null) {
                stadiumRepository.findById(f.getStadiumId()).ifPresent(s -> {
                    map.put("stadiumName", s.getName());
                });
            }
            result.add(map);
        }
        return ResponseEntity.ok(result);
    }

    // 9. Baholar statistikasi (5 yulduzli tizim)
    @GetMapping("/ratings")
    public ResponseEntity<Map<String, Object>> getRatingStats() {
        List<GameFeedback> feedbacks = feedbackRepository.findAllByOrderByCreatedAtDesc();
        int count = 0;
        int sum = 0;
        Map<Integer, Integer> starCounts = new HashMap<>();
        for (int i = 1; i <= 5; i++) starCounts.put(i, 0);

        List<Map<String, Object>> ratedItems = new ArrayList<>();
        for (GameFeedback f : feedbacks) {
            if (f.getRating() != null && f.getRating() > 0) {
                count++;
                sum += f.getRating();
                starCounts.put(f.getRating(), starCounts.getOrDefault(f.getRating(), 0) + 1);

                Map<String, Object> item = new HashMap<>();
                item.put("id", f.getId());
                item.put("rating", f.getRating());
                item.put("comment", f.getComment());
                item.put("createdAt", f.getCreatedAt());
                userRepository.findById(f.getUserId()).ifPresent(u -> {
                    item.put("userName", u.getFullName());
                    item.put("userPhone", u.getPhoneNumber() != null ? u.getPhoneNumber() : u.getUsername());
                });
                if (f.getStadiumId() != null) {
                    stadiumRepository.findById(f.getStadiumId()).ifPresent(s -> item.put("stadiumName", s.getName()));
                }
                ratedItems.add(item);
            }
        }
        double avg = count > 0 ? (double) sum / count : 0.0;

        Map<String, Object> resp = new HashMap<>();
        resp.put("totalRatings", count);
        resp.put("averageRating", Math.round(avg * 10.0) / 10.0);
        resp.put("starCounts", starCounts);
        resp.put("items", ratedItems);
        return ResponseEntity.ok(resp);
    }

    // 10. Userlar ma'lumotlari ro'yxati (ID va telefon raqamlari)
    @GetMapping("/users")
    public ResponseEntity<List<Map<String, Object>>> getAllUsers() {
        List<User> users = userRepository.findAllByRole(Role.ROLE_USER);
        List<Map<String, Object>> list = new ArrayList<>();
        for (User u : users) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", u.getId());
            map.put("fullName", u.getFullName());
            map.put("phoneNumber", u.getPhoneNumber() != null ? u.getPhoneNumber() : u.getUsername());
            map.put("username", u.getUsername());
            map.put("avatarUrl", u.getAvatarUrl());
            map.put("createdAt", u.getCreatedAt());
            list.add(map);
        }
        return ResponseEntity.ok(list);
    }

    // 11. Ownerlar ma'lumotlari ro'yxati (ID, telefon raqamlari, stadionlar soni va hamyon ma'lumotlari)
    @GetMapping("/owners")
    public ResponseEntity<List<Map<String, Object>>> getAllOwners() {
        List<User> owners = userRepository.findAllByRole(Role.ROLE_STADIUM_OWNER);
        List<Map<String, Object>> list = new ArrayList<>();
        for (User o : owners) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", o.getId());
            map.put("fullName", o.getFullName());
            map.put("phoneNumber", o.getPhoneNumber() != null ? o.getPhoneNumber() : o.getUsername());
            map.put("username", o.getUsername());
            map.put("avatarUrl", o.getAvatarUrl());
            map.put("createdAt", o.getCreatedAt());
            map.put("stadiumsCount", stadiumRepository.findAllByOwnerId(o.getId()).size());

            OwnerWallet w = ownerWalletRepository.findByOwnerId(o.getId())
                    .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(o.getId())));
            map.put("walletBalance", w.getBalance());
            map.put("walletFrozenBalance", w.getFrozenBalance());
            map.put("walletCashIncome", w.getCashIncome());
            map.put("isWalletFrozen", w.isFrozen());

            list.add(map);
        }
        return ResponseEntity.ok(list);
    }

    // 11.1. Admin tomonidan Maydon egasi hamyonidan pul yechish
    @PostMapping("/owners/{ownerId}/wallet/withdraw")
    @Transactional
    public ResponseEntity<?> adminWithdrawOwnerWallet(@PathVariable Long ownerId, @RequestBody Map<String, Object> body) {
        if (!body.containsKey("amount") || body.get("amount") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Yechiladigan summa kiritilmadi!"));
        }
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Summa 0 dan katta bo'lishi shart!"));
        }

        OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Maydon egasi hamyoni topilmadi!"));

        if (Boolean.TRUE.equals(w.isFrozen())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Hamyon muzlatilgan! Avval hamyonni faollashtiring."));
        }

        if (w.getBalance().compareTo(amount) < 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Hamyon balansida yetarli mablag' mavjud emas!"));
        }

        w.setBalance(w.getBalance().subtract(amount));
        ownerWalletRepository.save(w);

        String note = body.containsKey("note") && body.get("note") != null ? body.get("note").toString() : "Admin tomonidan yechildi";
        return ResponseEntity.ok(Map.of(
                "message", "Mablag' muvaffaqiyatli yechildi!",
                "newBalance", w.getBalance(),
                "note", note
        ));
    }

    // 11.2. Admin tomonidan Maydon egasi hamyoniga pul kiritish (balans to'ldirish)
    @PostMapping("/owners/{ownerId}/wallet/deposit")
    @Transactional
    public ResponseEntity<?> adminDepositOwnerWallet(@PathVariable Long ownerId, @RequestBody Map<String, Object> body) {
        if (!body.containsKey("amount") || body.get("amount") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Kiritiladigan summa belgilanmadi!"));
        }
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity.badRequest().body(Map.of("error", "Summa 0 dan katta bo'lishi shart!"));
        }

        OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(ownerId)));

        w.setBalance(w.getBalance().add(amount));
        ownerWalletRepository.save(w);

        String note = body.containsKey("note") && body.get("note") != null ? body.get("note").toString() : "Admin tomonidan hisob to'ldirildi";
        return ResponseEntity.ok(Map.of(
                "message", "Mablag' muvaffaqiyatli qo'shildi!",
                "newBalance", w.getBalance(),
                "note", note
        ));
    }

    // 11.3. Admin tomonidan Maydon egasi hamyonini muzlatish / faollashtirish
    @PostMapping("/owners/{ownerId}/wallet/toggle-freeze")
    @Transactional
    public ResponseEntity<?> adminToggleFreezeOwnerWallet(@PathVariable Long ownerId) {
        OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(ownerId)));

        boolean newStatus = !Boolean.TRUE.equals(w.isFrozen());
        w.setFrozen(newStatus);
        ownerWalletRepository.save(w);

        return ResponseEntity.ok(Map.of(
                "message", newStatus ? "Hamyon muvaffaqiyatli muzlatildi!" : "Hamyon qayta faollashtirildi!",
                "isFrozen", newStatus
        ));
    }

    // 12. Har bir ownerning O'yinlari haqida batafsil ma'lumot kartochkalari ro'yxati
    @GetMapping("/owner-games")
    public ResponseEntity<List<Map<String, Object>>> getOwnerGamesCards() {
        List<Booking> bookings = bookingRepository.findAll();
        List<Map<String, Object>> result = new ArrayList<>();
        for (Booking b : bookings) {
            Map<String, Object> card = new HashMap<>();
            card.put("bookingId", b.getId());
            card.put("status", b.getStatus());
            card.put("depositAmount", b.getDepositAmount());
            card.put("createdAt", b.getCreatedAt());

            stadiumRepository.findById(b.getStadiumId()).ifPresent(s -> {
                card.put("stadiumName", s.getName());
                card.put("stadiumAddress", s.getAddress());
                card.put("ownerId", s.getOwnerId());
                userRepository.findById(s.getOwnerId()).ifPresent(o -> {
                    card.put("ownerName", o.getFullName());
                    card.put("ownerPhone", o.getPhoneNumber() != null ? o.getPhoneNumber() : o.getUsername());
                });
            });

            userRepository.findById(b.getUserId()).ifPresent(u -> {
                card.put("clientName", u.getFullName());
                card.put("clientUsername", u.getUsername());
                card.put("clientPhone", u.getPhoneNumber() != null ? u.getPhoneNumber() : "");
            });

            slotRepository.findById(b.getSlotId()).ifPresent(sl -> {
                card.put("startTime", sl.getStartTime());
                card.put("endTime", sl.getEndTime());
            });

            result.add(card);
        }
        result.sort((a, b) -> ((Long) b.get("bookingId")).compareTo((Long) a.get("bookingId")));
        return ResponseEntity.ok(result);
    }

    // 13. Admin tomonidan maydon egasi (Owner) akkaunti yaratish (login va parol bilan)
    @PostMapping("/owners")
    @Transactional
    public ResponseEntity<?> createOwner(@RequestBody com.stadion24.auth.dto.AuthDtos.CreateOwnerRequest req) {
        if (req.username() == null || req.username().isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Login (foydalanuvchi nomi) kiritilishi shart!"));
        }
        if (req.password() == null || req.password().trim().length() < 4) {
            return ResponseEntity.badRequest().body(Map.of("error", "Parol kamida 4 ta belgidan iborat bo'lishi shart!"));
        }
        String username = req.username().trim();
        if (userRepository.existsByUsername(username)) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ushbu login band qilingan, boshqa login tanlang!"));
        }

        String phone = req.phoneNumber() != null ? req.phoneNumber().trim() : null;
        if (phone != null && !phone.isBlank()) {
            String cleaned = phone.replaceAll("[\\s\\-\\(\\)]", "");
            if (cleaned.startsWith("998") && !cleaned.startsWith("+")) {
                cleaned = "+" + cleaned;
            }
            phone = cleaned;
            if (userRepository.existsByPhoneNumber(phone)) {
                return ResponseEntity.badRequest().body(Map.of("error", "Ushbu telefon raqam allaqachon mavjud!"));
            }
        }

        User owner = new User(
                req.fullName() != null && !req.fullName().isBlank() ? req.fullName().trim() : "Maydon Egasi",
                username,
                passwordEncoder.encode(req.password().trim()),
                Role.ROLE_STADIUM_OWNER,
                "LOCAL"
        );
        owner.setPhoneNumber(phone);
        owner = userRepository.save(owner);

        // Hamyon yaratish
        if (ownerWalletRepository.findByOwnerId(owner.getId()).isEmpty()) {
            OwnerWallet wallet = new OwnerWallet(owner.getId(), BigDecimal.ZERO, BigDecimal.ZERO);
            ownerWalletRepository.save(wallet);
        }

        Map<String, Object> resp = new HashMap<>();
        resp.put("id", owner.getId());
        resp.put("fullName", owner.getFullName());
        resp.put("username", owner.getUsername());
        resp.put("phoneNumber", owner.getPhoneNumber());
        resp.put("message", "Maydon egasi muvaffaqiyatli yaratildi!");
        return ResponseEntity.ok(resp);
    }
}
