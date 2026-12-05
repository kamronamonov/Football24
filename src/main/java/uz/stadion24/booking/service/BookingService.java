package uz.stadion24.booking.service;

import com.stadion24.auth.entity.User;
import com.stadion24.auth.repository.UserRepository;
import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.entity.StadiumSlot;
import com.stadion24.booking.repository.BookingRepository;
import com.stadion24.stadium.entity.OwnerWallet;
import com.stadion24.stadium.entity.Stadium;
import com.stadion24.stadium.repository.OwnerWalletRepository;
import com.stadion24.stadium.repository.StadiumRepository;
import com.stadion24.stadium.repository.StadiumSlotRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final StadiumSlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final StadiumRepository stadiumRepository;
    private final UserRepository userRepository;
    private final OwnerWalletRepository ownerWalletRepository;
    private final TelegramNotificationService telegramNotificationService;
    private final com.stadion24.payment.repository.PaymentRepository paymentRepository;

    public BookingService(StadiumSlotRepository slotRepository,
                          BookingRepository bookingRepository,
                          StadiumRepository stadiumRepository,
                          UserRepository userRepository,
                          OwnerWalletRepository ownerWalletRepository,
                          TelegramNotificationService telegramNotificationService,
                          com.stadion24.payment.repository.PaymentRepository paymentRepository) {
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
        this.stadiumRepository = stadiumRepository;
        this.userRepository = userRepository;
        this.ownerWalletRepository = ownerWalletRepository;
        this.telegramNotificationService = telegramNotificationService;
        this.paymentRepository = paymentRepository;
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

            com.stadion24.payment.entity.Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
            boolean isCash = payment != null && payment.getProvider() == com.stadion24.payment.entity.PaymentProvider.CASH;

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

        Stadium stadium = stadiumRepository.findById(booking.getStadiumId())
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));

        OwnerWallet wallet = ownerWalletRepository.findByOwnerId(stadium.getOwnerId())
                .orElseGet(() -> new OwnerWallet(stadium.getOwnerId()));

        com.stadion24.payment.entity.Payment payment = paymentRepository.findByBookingId(booking.getId()).orElse(null);
        boolean isCash = payment != null && payment.getProvider() == com.stadion24.payment.entity.PaymentProvider.CASH;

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
}