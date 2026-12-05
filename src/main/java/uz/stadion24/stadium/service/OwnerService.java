package uz.stadion24.stadium.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.stadion24.booking.entity.Booking;
import uz.stadion24.booking.entity.StadiumSlot;
import uz.stadion24.booking.repository.BookingRepository;
import uz.stadion24.booking.service.BookingService;
import uz.stadion24.payment.service.PaymentService;
import uz.stadion24.stadium.entity.OwnerWallet;
import uz.stadion24.stadium.entity.PayoutRequest;
import uz.stadion24.stadium.entity.Stadium;
import uz.stadion24.stadium.repository.OwnerWalletRepository;
import uz.stadion24.stadium.repository.PayoutRequestRepository;
import uz.stadion24.stadium.repository.StadiumRepository;
import uz.stadion24.stadium.repository.StadiumSlotRepository;
import uz.stadion24.web.ViewModels.*;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class OwnerService {

    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final PaymentService paymentService;
    private final StadiumService stadiumService;
    private final OwnerWalletRepository ownerWalletRepository;
    private final PayoutRequestRepository payoutRequestRepository;

    public OwnerService(StadiumRepository stadiumRepository,
                        StadiumSlotRepository slotRepository,
                        BookingRepository bookingRepository,
                        BookingService bookingService,
                        PaymentService paymentService,
                        StadiumService stadiumService,
                        OwnerWalletRepository ownerWalletRepository,
                        PayoutRequestRepository payoutRequestRepository) {
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
        this.stadiumService = stadiumService;
        this.ownerWalletRepository = ownerWalletRepository;
        this.payoutRequestRepository = payoutRequestRepository;
    }

    @Transactional
    public WalletView wallet(long ownerId) {
        OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(ownerId)));
        return new WalletView(w.getBalance(), w.getFrozenBalance(), w.getCashIncome(), Boolean.TRUE.equals(w.isFrozen()));
    }

    public List<StadiumView> stadiums(long ownerId) {
        return stadiumRepository.findAllByOwnerId(ownerId).stream()
                .map(s -> stadiumService.toView(s, null))
                .toList();
    }

    public List<BookingView> bookings(long ownerId) {
        List<Stadium> myStadiums = stadiumRepository.findAllByOwnerId(ownerId);
        List<Booking> all = new ArrayList<>();
        for (Stadium s : myStadiums) {
            all.addAll(bookingRepository.findAllByStadiumId(s.getId()));
        }
        return all.stream()
                .sorted(Comparator.comparing(Booking::getId).reversed())
                .map(bookingService::toView)
                .toList();
    }

    @Transactional
    public void add(long ownerId, NewStadium form, String imageUrl) {
        Stadium s = new Stadium();
        s.setOwnerId(ownerId);
        s.setName(form.name().trim());
        s.setAddress(form.address().trim());
        s.setHourlyPrice(form.hourlyPrice());
        s.setDepositPercent(form.depositPercent() != null ? form.depositPercent() : 30);
        s.setLatitude(form.latitude());
        s.setLongitude(form.longitude());
        s.setImageUrl(imageUrl);
        s.setIsActive(true);
        stadiumRepository.save(s);
    }

    @Transactional
    public void edit(long stadiumId, long actorId, boolean isAdmin, EditStadium form, String imageUrl) {
        Stadium stadium = requireOwnedStadium(stadiumId, actorId, isAdmin);
        if (form.name() != null && !form.name().isBlank()) stadium.setName(form.name().trim());
        if (form.address() != null && !form.address().isBlank()) stadium.setAddress(form.address().trim());
        if (form.hourlyPrice() != null) stadium.setHourlyPrice(form.hourlyPrice());
        if (form.depositPercent() != null) stadium.setDepositPercent(form.depositPercent());
        if (imageUrl != null && !imageUrl.isBlank()) stadium.setImageUrl(imageUrl);
        stadiumRepository.save(stadium);
    }

    @Transactional
    public List<SlotView> slots(long stadiumId, long actorId, boolean isAdmin, LocalDate date) {
        requireOwnedStadium(stadiumId, actorId, isAdmin);
        return stadiumService.slots(stadiumId, date);
    }

    @Transactional
    public String generateSlots(long stadiumId, long actorId, boolean isAdmin,
                                LocalDate date, LocalTime startTime, LocalTime endTime, int durationMinutes) {
        requireOwnedStadium(stadiumId, actorId, isAdmin);
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("Tugash vaqti boshlanish vaqtidan keyin bo'lishi kerak!");
        }
        int duration = durationMinutes > 0
                ? durationMinutes
                : Math.max(1, (int) Duration.between(startTime, endTime).toMinutes());

        LocalDateTime current = date.atTime(startTime);
        LocalDateTime limit = date.atTime(endTime);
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
        }
        return "Muvaffaqiyatli " + createdCount + " ta yangi slot ochildi!";
    }

    @Transactional
    public BookingView reserveCashSlot(long slotId, long actorId, boolean isAdmin) {
        StadiumSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot topilmadi!"));
        requireOwnedStadium(slot.getStadiumId(), actorId, isAdmin);
        BookingView b = bookingService.reserve(actorId, slotId);
        paymentService.init(b.id(), "CASH", actorId, true, isAdmin);
        return b;
    }

    @Transactional
    public SlotView deleteSlot(long slotId, long actorId, boolean isAdmin) {
        StadiumSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot topilmadi!"));
        requireOwnedStadium(slot.getStadiumId(), actorId, isAdmin);

        if ("BOOKED".equalsIgnoreCase(slot.getStatus()) || "HELD".equalsIgnoreCase(slot.getStatus())) {
            throw new IllegalStateException("Band qilingan slotni o'chirib bo'lmaydi!");
        }
        SlotView view = stadiumService.toSlotView(slot);
        slotRepository.delete(slot);
        return view;
    }

    @Transactional
    public String complete(long bookingId, long actorId, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));
        requireOwnedStadium(booking.getStadiumId(), actorId, isAdmin);
        bookingService.completeGame(bookingId);
        return "O'yin yakunlandi. Komissiya ajratilib, qoldiq mablag' balansingizga o'tkazildi.";
    }

    @Transactional
    public void payoutRequest(long ownerId, String cardNumber, long amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Noto'g'ri summa kiritildi!");
        }
        if (cardNumber == null || cardNumber.length() < 16) {
            throw new IllegalArgumentException("Karta raqami noto'g'ri!");
        }
        OwnerWallet wallet = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseThrow(() -> new IllegalArgumentException("Hamyon topilmadi!"));

        if (Boolean.TRUE.equals(wallet.isFrozen())) {
            throw new IllegalStateException("Hamyoningiz administrator tomonidan muzlatilgan!");
        }
        BigDecimal reqAmount = BigDecimal.valueOf(amount);
        if (wallet.getBalance().compareTo(reqAmount) < 0) {
            throw new IllegalStateException("Balansda yetarli mablag' mavjud emas!");
        }

        wallet.setBalance(wallet.getBalance().subtract(reqAmount));
        ownerWalletRepository.save(wallet);

        payoutRequestRepository.save(new PayoutRequest(ownerId, reqAmount, cardNumber));
    }

    private Stadium requireOwnedStadium(long stadiumId, long actorId, boolean isAdmin) {
        Stadium stadium = stadiumRepository.findById(stadiumId)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi!"));
        if (!isAdmin && !stadium.getOwnerId().equals(actorId)) {
            throw new AccessDeniedException("Ushbu stadion sizga tegishli emas!");
        }
        return stadium;
    }
}
