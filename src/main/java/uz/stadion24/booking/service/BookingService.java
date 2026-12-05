package uz.stadion24.booking.service;

import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.repository.UserRepository;
import uz.stadion24.booking.entity.*;
import uz.stadion24.booking.repository.BookingRepository;
import uz.stadion24.booking.repository.GameFeedbackRepository;
import uz.stadion24.payment.repository.PaymentRepository;
import uz.stadion24.stadium.entity.*;
import uz.stadion24.stadium.repository.*;
import uz.stadion24.web.ViewModels.BookingView;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class BookingService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");

    private final StadiumSlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final StadiumRepository stadiumRepository;
    private final UserRepository userRepository;
    private final OwnerWalletRepository ownerWalletRepository;
    private final TelegramNotificationService telegramNotificationService;
    private final PaymentRepository paymentRepository;
    private final GameFeedbackRepository feedbackRepository;

    public BookingService(StadiumSlotRepository slotRepository,
                          BookingRepository bookingRepository,
                          StadiumRepository stadiumRepository,
                          UserRepository userRepository,
                          OwnerWalletRepository ownerWalletRepository,
                          TelegramNotificationService telegramNotificationService,
                          PaymentRepository paymentRepository,
                          GameFeedbackRepository feedbackRepository) {
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
        this.stadiumRepository = stadiumRepository;
        this.userRepository = userRepository;
        this.ownerWalletRepository = ownerWalletRepository;
        this.telegramNotificationService = telegramNotificationService;
        this.paymentRepository = paymentRepository;
        this.feedbackRepository = feedbackRepository;
    }

    @Transactional
    public Booking reserveSlot(Long userId, Long slotId) {
        StadiumSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot topilmadi!"));

        if (!"FREE".equalsIgnoreCase(slot.getStatus())) {
            throw new IllegalStateException("Ushbu vaqt band qilingan yoki boshqa user tomonidan tanlangan!");
        }

        if (slot.getStartTime() != null && slot.getStartTime().isBefore(LocalDateTime.now())) {
            slot.setStatus("CLOSED");
            slotRepository.save(slot);
            throw new IllegalStateException("Ushbu slotning vaqti o'tib ketgan!");
        }

        Stadium stadium = stadiumRepository.findById(slot.getStadiumId())
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));
        if (!Boolean.TRUE.equals(stadium.getIsActive())) {
            throw new IllegalStateException("Ushbu stadion hozirda faol emas!");
        }

        // 1. Slot statusini HELD (muzlatilgan) ga o'tkazamiz
        slot.setStatus("HELD");
        slotRepository.save(slot);

        // 2. Zaklad summasini hisoblaymiz (masalan: narxning 30% i)
        int depositPercent = stadium.getDepositPercent() != null ? stadium.getDepositPercent() : 30;
        BigDecimal deposit = stadium.getHourlyPrice()
                .multiply(BigDecimal.valueOf(depositPercent))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

        // 3. PENDING holatdagi bron yaratamiz
        Booking booking = new Booking();
        booking.setUserId(userId);
        booking.setSlotId(slot.getId());
        booking.setStadiumId(stadium.getId());
        booking.setStatus("PENDING");
        booking.setDepositAmount(deposit);

        return bookingRepository.save(booking);
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findAllByUserId(userId);
    }

    @Transactional
    public Booking processSuccessfulPayment(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));

        if ("CONFIRMED".equalsIgnoreCase(booking.getStatus()) || "COMPLETED".equalsIgnoreCase(booking.getStatus())) {
            return booking;
        }

        // 1. Bron holatini yangilash
        booking.setStatus("CONFIRMED");
        Booking savedBooking = bookingRepository.save(booking);

        // 2. Bog'langan slotni BOOKED qilish
        StadiumSlot slot = null;
        if (booking.getSlotId() != null) {
            slot = slotRepository.findById(booking.getSlotId()).orElse(null);
            if (slot != null) {
                slot.setStatus("BOOKED");
                slotRepository.save(slot);
            }
        }

        // 3. Stadion va OwnerWallet ni yangilash (frozenBalance ga zaklad qo'shiladi)
        Stadium stadium = stadiumRepository.findById(booking.getStadiumId()).orElse(null);
        User user = userRepository.findById(booking.getUserId()).orElse(null);

        if (stadium != null && stadium.getOwnerId() != null) {
            BigDecimal deposit = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO;
            OwnerWallet wallet = ownerWalletRepository.findByOwnerId(stadium.getOwnerId())
                    .orElseGet(() -> new OwnerWallet(stadium.getOwnerId()));

            uz.stadion24.payment.entity.Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
            boolean isCash = payment != null && payment.getProvider() == uz.stadion24.payment.entity.PaymentProvider.CASH;

            if (isCash) {
                // Naqd to'lov: online hamyon balansiga aralashmaydi, alohida cashIncome ga yoziladi
                wallet.setCashIncome(wallet.getCashIncome().add(deposit));
            } else {
                // Click / Payme: online frozenBalance ga zaklad qo'shiladi
                wallet.setFrozenBalance(wallet.getFrozenBalance().add(deposit));
            }
            ownerWalletRepository.save(wallet);

            User owner = userRepository.findById(stadium.getOwnerId()).orElse(null);

            String timeRange = "";
            if (slot != null && slot.getStartTime() != null && slot.getEndTime() != null) {
                timeRange = slot.getStartTime().toLocalTime().toString().substring(0, 5) + " - " +
                        slot.getEndTime().toLocalTime().toString().substring(0, 5) + " (" +
                        slot.getStartTime().toLocalDate() + ")";
            }
            String amountStr = String.format("%,d", deposit.longValue()).replace(',', ' ');

            // Telegram orqali xabar yuborish
            telegramNotificationService.notifyAdminOnPayment(
                    booking.getId(),
                    stadium.getName(),
                    timeRange,
                    user != null ? user.getFullName() : "User",
                    amountStr
            );

            if (owner != null && owner.getTelegramId() != null) {
                telegramNotificationService.notifyOwnerOnPayment(
                        owner.getTelegramId(),
                        booking.getId(),
                        stadium.getName(),
                        timeRange,
                        amountStr
                );
            }

            if (user != null && user.getTelegramId() != null) {
                telegramNotificationService.sendBookingConfirmation(
                        user.getTelegramId(),
                        booking.getId(),
                        stadium.getName(),
                        timeRange,
                        amountStr
                );
            }
        }

        return savedBooking;
    }

    @Transactional
    public Booking completeGame(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));

        if ("COMPLETED".equalsIgnoreCase(booking.getStatus())) {
            return booking;
        }
        if (!"CONFIRMED".equalsIgnoreCase(booking.getStatus()) && !"PAID".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalStateException("Faqat tasdiqlangan o'yinni yakunlash mumkin!");
        }

        Stadium stadium = stadiumRepository.findById(booking.getStadiumId())
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));

        OwnerWallet wallet = ownerWalletRepository.findByOwnerId(stadium.getOwnerId())
                .orElseGet(() -> new OwnerWallet(stadium.getOwnerId()));

        uz.stadion24.payment.entity.Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
        boolean isCash = payment != null && payment.getProvider() == uz.stadion24.payment.entity.PaymentProvider.CASH;

        if (!isCash) {
            BigDecimal deposit = booking.getDepositAmount() != null ? booking.getDepositAmount() : BigDecimal.ZERO;
            BigDecimal commission = BigDecimal.valueOf(30000);
            BigDecimal ownerShare = deposit.compareTo(commission) > 0 ? deposit.subtract(commission) : BigDecimal.ZERO;

            // Frozen balance dan yechiladi, Owner balance ga faqat online ulush qo'shiladi
            wallet.setFrozenBalance(wallet.getFrozenBalance().subtract(deposit).max(BigDecimal.ZERO));
            wallet.setBalance(wallet.getBalance().add(ownerShare));
            ownerWalletRepository.save(wallet);
        }

        booking.setStatus("COMPLETED");
        return bookingRepository.save(booking);
    }

    @Transactional
    public Booking cancelBooking(Long bookingId) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));

        booking.setStatus("CANCELLED");

        if (booking.getSlotId() != null) {
            slotRepository.findById(booking.getSlotId()).ifPresent(slot -> {
                slot.setStatus("FREE");
                slotRepository.save(slot);
            });
        }

        return bookingRepository.save(booking);
    }

    public List<BookingView> mine(Long userId) {
        return bookingRepository.findAllByUserId(userId).stream()
                .sorted(Comparator.comparing(Booking::getId).reversed())
                .map(this::toView)
                .toList();
    }

    public BookingView get(Long bookingId, Long actorUserId, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));
        checkOwnerOrAdmin(booking, actorUserId, isAdmin);
        return toView(booking);
    }

    @Transactional
    public BookingView reserve(Long userId, Long slotId) {
        Booking booking = reserveSlot(userId, slotId);
        return toView(booking);
    }

    @Transactional
    public void cancel(Long bookingId, Long actorUserId, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));
        checkOwnerOrAdmin(booking, actorUserId, isAdmin);
        if (!"PENDING".equalsIgnoreCase(booking.getStatus())) {
            return;
        }
        cancelBooking(bookingId);
    }

    @Transactional
    public void expireIfTimedOut(Long bookingId, Long actorUserId, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));
        checkOwnerOrAdmin(booking, actorUserId, isAdmin);
        if ("PENDING".equalsIgnoreCase(booking.getStatus()) && computeSecondsLeft(booking) <= 0) {
            booking.setStatus("EXPIRED");
            bookingRepository.save(booking);
            if (booking.getSlotId() != null) {
                slotRepository.findById(booking.getSlotId()).ifPresent(slot -> {
                    if ("HELD".equalsIgnoreCase(slot.getStatus())) {
                        slot.setStatus("FREE");
                        slotRepository.save(slot);
                    }
                });
            }
        }
    }

    @Transactional
    public void feedback(Long bookingId, Long actorUserId, boolean isAdmin,
                         boolean ok, int rating, String comment, String contactPhone) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));
        checkOwnerOrAdmin(booking, actorUserId, isAdmin);
        if (Boolean.TRUE.equals(booking.getFeedbackSubmitted())) {
            throw new IllegalStateException("Bu o'yin uchun fikr allaqachon yuborilgan.");
        }
        if (!"CONFIRMED".equalsIgnoreCase(booking.getStatus()) && !"COMPLETED".equalsIgnoreCase(booking.getStatus())) {
            throw new IllegalStateException("Faqat tasdiqlangan yoki yakunlangan o'yin uchun fikr qoldirish mumkin.");
        }

        GameFeedback fb = new GameFeedback(
                booking.getId(),
                booking.getUserId(),
                booking.getStadiumId(),
                ok,
                Math.max(1, Math.min(5, rating)),
                comment,
                contactPhone
        );
        feedbackRepository.save(fb);
        booking.setFeedbackSubmitted(true);
        bookingRepository.save(booking);
    }

    public BookingView toView(Booking b) {
        Stadium stadium = b.getStadiumId() != null ? stadiumRepository.findById(b.getStadiumId()).orElse(null) : null;
        StadiumSlot slot = b.getSlotId() != null ? slotRepository.findById(b.getSlotId()).orElse(null) : null;

        LocalDate date = slot != null && slot.getStartTime() != null ? slot.getStartTime().toLocalDate() : LocalDate.now();
        String timeLabel = slot != null && slot.getStartTime() != null && slot.getEndTime() != null
                ? slot.getStartTime().toLocalTime().format(TIME_FMT) + " - " + slot.getEndTime().toLocalTime().format(TIME_FMT) + " (" + date + ")"
                : "#" + b.getSlotId();

        return new BookingView(
                b.getId(),
                b.getStadiumId(),
                date,
                stadium != null ? stadium.getName() : "Stadion #" + b.getStadiumId(),
                stadium != null ? stadium.getImageUrl() : null,
                timeLabel,
                b.getDepositAmount() != null ? b.getDepositAmount() : BigDecimal.ZERO,
                b.getStatus(),
                Boolean.TRUE.equals(b.getFeedbackSubmitted()),
                computeSecondsLeft(b)
        );
    }

    private void checkOwnerOrAdmin(Booking booking, Long actorUserId, boolean isAdmin) {
        if (isAdmin) return;
        if (booking.getUserId().equals(actorUserId)) return;
        Stadium stadium = stadiumRepository.findById(booking.getStadiumId()).orElse(null);
        if (stadium != null && stadium.getOwnerId().equals(actorUserId)) return;
        throw new AccessDeniedException("Ushbu buyurtmaga ruxsat yo'q!");
    }

    private long computeSecondsLeft(Booking b) {
        if (!"PENDING".equalsIgnoreCase(b.getStatus()) || b.getCreatedAt() == null) {
            return 0L;
        }
        long elapsed = Duration.between(b.getCreatedAt(), LocalDateTime.now()).getSeconds();
        return Math.max(0L, 600L - elapsed);
    }
}