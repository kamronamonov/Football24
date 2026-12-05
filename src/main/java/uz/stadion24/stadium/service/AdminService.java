package uz.stadion24.stadium.service;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.stadion24.auth.entity.Role;
import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.repository.UserRepository;
import uz.stadion24.booking.entity.Booking;
import uz.stadion24.booking.entity.GameFeedback;
import uz.stadion24.booking.entity.StadiumSlot;
import uz.stadion24.booking.repository.BookingRepository;
import uz.stadion24.booking.repository.GameFeedbackRepository;
import uz.stadion24.stadium.entity.OwnerWallet;
import uz.stadion24.stadium.entity.PayoutRequest;
import uz.stadion24.stadium.entity.PlatformWithdrawal;
import uz.stadion24.stadium.entity.Stadium;
import uz.stadion24.stadium.repository.OwnerWalletRepository;
import uz.stadion24.stadium.repository.PayoutRequestRepository;
import uz.stadion24.stadium.repository.PlatformWithdrawalRepository;
import uz.stadion24.stadium.repository.StadiumRepository;
import uz.stadion24.stadium.repository.StadiumSlotRepository;
import uz.stadion24.web.ViewModels.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@PreAuthorize("hasRole('ADMIN')")
public class AdminService {

    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter CREATED_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter ISO_MINUTE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;
    private final PayoutRequestRepository payoutRequestRepository;
    private final OwnerWalletRepository ownerWalletRepository;
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final GameFeedbackRepository feedbackRepository;
    private final PasswordEncoder passwordEncoder;
    private final PlatformWithdrawalRepository platformWithdrawalRepository;
    private final StadiumService stadiumService;

    public AdminService(StadiumRepository stadiumRepository,
                        StadiumSlotRepository slotRepository,
                        PayoutRequestRepository payoutRequestRepository,
                        OwnerWalletRepository ownerWalletRepository,
                        BookingRepository bookingRepository,
                        UserRepository userRepository,
                        GameFeedbackRepository feedbackRepository,
                        PasswordEncoder passwordEncoder,
                        PlatformWithdrawalRepository platformWithdrawalRepository,
                        StadiumService stadiumService) {
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
        this.payoutRequestRepository = payoutRequestRepository;
        this.ownerWalletRepository = ownerWalletRepository;
        this.bookingRepository = bookingRepository;
        this.userRepository = userRepository;
        this.feedbackRepository = feedbackRepository;
        this.passwordEncoder = passwordEncoder;
        this.platformWithdrawalRepository = platformWithdrawalRepository;
        this.stadiumService = stadiumService;
    }

    public AdminStatsView stats() {
        List<Booking> completedBookings = bookingRepository.findAllByStatus("COMPLETED");
        BigDecimal total = BigDecimal.valueOf(completedBookings.size() * 30000L);
        BigDecimal withdrawn = platformWithdrawalRepository.findAll().stream()
                .map(PlatformWithdrawal::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal available = total.subtract(withdrawn).max(BigDecimal.ZERO);
        return new AdminStatsView(stadiumRepository.count(), available, total, withdrawn);
    }

    public List<PayoutView> payouts() {
        return payoutRequestRepository.findAll().stream()
                .sorted(Comparator.comparing(PayoutRequest::getId).reversed())
                .map(p -> new PayoutView(p.getId(), p.getOwnerId(), p.getAmount(), p.getCardNumber(), p.getStatus()))
                .toList();
    }

    @Transactional
    public void payoutAction(long id, String action) {
        PayoutRequest req = payoutRequestRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("So'rov topilmadi: " + id));
        if ("approve".equalsIgnoreCase(action)) {
            req.setStatus("APPROVED");
            payoutRequestRepository.save(req);
        } else if ("reject".equalsIgnoreCase(action)) {
            if ("PENDING".equalsIgnoreCase(req.getStatus())) {
                req.setStatus("REJECTED");
                payoutRequestRepository.save(req);
                ownerWalletRepository.findByOwnerId(req.getOwnerId()).ifPresent(w -> {
                    w.setBalance(w.getBalance().add(req.getAmount()));
                    ownerWalletRepository.save(w);
                });
            }
        } else {
            throw new IllegalArgumentException("Noma'lum amal: " + action);
        }
    }

    public List<FeedbackView> feedbacks() {
        List<GameFeedback> list = feedbackRepository.findAllByOrderByCreatedAtDesc();
        List<FeedbackView> out = new ArrayList<>();
        for (GameFeedback f : list) {
            String userName = userRepository.findById(f.getUserId())
                    .map(User::getFullName)
                    .orElse("Foydalanuvchi");
            String stadiumName = f.getStadiumId() != null
                    ? stadiumRepository.findById(f.getStadiumId()).map(Stadium::getName).orElse("-")
                    : "-";
            out.add(new FeedbackView(
                    f.getId(),
                    f.getUserId(),
                    userName,
                    stadiumName,
                    f.getContactPhone(),
                    Boolean.TRUE.equals(f.getIsSuccessful()),
                    f.getRating() != null ? f.getRating() : 5,
                    f.getComment()
            ));
        }
        return out;
    }

    public RatingStatsView ratings() {
        List<GameFeedback> list = feedbackRepository.findAllByOrderByCreatedAtDesc();
        int count = 0;
        int sum = 0;
        List<RatingItemView> items = new ArrayList<>();
        for (GameFeedback f : list) {
            if (f.getRating() != null && f.getRating() > 0) {
                count++;
                sum += f.getRating();
                items.add(new RatingItemView(f.getId(), f.getUserId(), f.getRating(), f.getComment()));
            }
        }
        double avg = count > 0 ? Math.round(((double) sum / count) * 10.0) / 10.0 : 0.0;
        return new RatingStatsView(avg, count, items);
    }

    public List<UserView> users() {
        return userRepository.findAllByRole(Role.ROLE_USER).stream()
                .map(u -> new UserView(u.getId(), u.getFullName(), u.getUsername(), u.getPhoneNumber()))
                .toList();
    }

    @Transactional
    public List<OwnerView> owners() {
        List<User> owners = userRepository.findAllByRole(Role.ROLE_STADIUM_OWNER);
        List<OwnerView> out = new ArrayList<>();
        for (User o : owners) {
            OwnerWallet w = ownerWalletRepository.findByOwnerId(o.getId())
                    .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(o.getId())));
            int stadiumsCount = stadiumRepository.findAllByOwnerId(o.getId()).size();
            out.add(new OwnerView(
                    o.getId(),
                    o.getFullName(),
                    o.getUsername(),
                    o.getPhoneNumber() != null ? o.getPhoneNumber() : o.getUsername(),
                    Boolean.TRUE.equals(w.isFrozen()),
                    w.getBalance(),
                    w.getCashIncome(),
                    w.getFrozenBalance(),
                    stadiumsCount
            ));
        }
        return out;
    }

    public List<StadiumView> stadiums() {
        return stadiumRepository.findAll().stream()
                .map(s -> stadiumService.toView(s, null))
                .toList();
    }

    @Transactional
    public void activate(long id, boolean active) {
        Stadium s = stadiumRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi: " + id));
        s.setIsActive(active);
        stadiumRepository.save(s);
    }

    @Transactional
    public void createOwner(NewOwner f) {
        if (f.username() == null || f.username().isBlank()) {
            throw new IllegalArgumentException("Login kiritilishi shart!");
        }
        if (f.password() == null || f.password().trim().length() < 4) {
            throw new IllegalArgumentException("Parol kamida 4 ta belgidan iborat bo'lishi shart!");
        }
        String username = f.username().trim();
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Ushbu login band qilingan!");
        }
        String phone = f.phoneNumber() != null ? f.phoneNumber().trim() : null;
        if (phone != null && !phone.isBlank()) {
            String cleaned = phone.replaceAll("[\\s\\-()]", "");
            if (cleaned.startsWith("998") && !cleaned.startsWith("+")) {
                cleaned = "+" + cleaned;
            }
            phone = cleaned;
            if (userRepository.existsByPhoneNumber(phone)) {
                throw new IllegalArgumentException("Ushbu telefon raqam allaqachon mavjud!");
            }
        }
        User owner = new User(
                f.fullName() != null && !f.fullName().isBlank() ? f.fullName().trim() : "Maydon Egasi",
                username,
                passwordEncoder.encode(f.password().trim()),
                Role.ROLE_STADIUM_OWNER,
                "LOCAL"
        );
        owner.setPhoneNumber(phone);
        owner = userRepository.save(owner);

        if (ownerWalletRepository.findByOwnerId(owner.getId()).isEmpty()) {
            ownerWalletRepository.save(new OwnerWallet(owner.getId(), BigDecimal.ZERO, BigDecimal.ZERO));
        }
    }

    @Transactional
    public void freeze(long ownerId, boolean freeze) {
        OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(ownerId)));
        w.setFrozen(freeze);
        ownerWalletRepository.save(w);
    }

    public BigDecimal ownerBalance(long ownerId) {
        return ownerWalletRepository.findByOwnerId(ownerId)
                .map(OwnerWallet::getBalance)
                .orElse(BigDecimal.ZERO);
    }

    @Transactional
    public String walletAction(long ownerId, String action, long amount, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Summa 0 dan katta bo'lishi shart!");
        }
        BigDecimal amt = BigDecimal.valueOf(amount);
        if ("withdraw".equalsIgnoreCase(action)) {
            OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                    .orElseThrow(() -> new IllegalArgumentException("Maydon egasi hamyoni topilmadi!"));
            if (Boolean.TRUE.equals(w.isFrozen())) {
                throw new IllegalStateException("Hamyon muzlatilgan!");
            }
            if (w.getBalance().compareTo(amt) < 0) {
                throw new IllegalStateException("Hamyon balansida yetarli mablag' mavjud emas!");
            }
            w.setBalance(w.getBalance().subtract(amt));
            ownerWalletRepository.save(w);
            return "Mablag' muvaffaqiyatli yechildi!";
        } else if ("deposit".equalsIgnoreCase(action)) {
            OwnerWallet w = ownerWalletRepository.findByOwnerId(ownerId)
                    .orElseGet(() -> ownerWalletRepository.save(new OwnerWallet(ownerId)));
            w.setBalance(w.getBalance().add(amt));
            ownerWalletRepository.save(w);
            return "Mablag' muvaffaqiyatli qo'shildi!";
        }
        throw new IllegalArgumentException("Noma'lum amal: " + action);
    }

    @Transactional
    public void withdrawCommission(long amount, String note) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Summa 0 dan katta bo'lishi shart!");
        }
        BigDecimal amt = BigDecimal.valueOf(amount);
        BigDecimal available = stats().available();
        if (amt.compareTo(available) > 0) {
            throw new IllegalStateException("Yechish uchun komissiya qoldig'i yetarli emas!");
        }
        String finalNote = (note != null && !note.isBlank()) ? note.trim() : "Platforma daromadi yechildi";
        platformWithdrawalRepository.save(new PlatformWithdrawal(amt, finalNote));
    }

    @Transactional
    public String generateSlots(long stadiumId, LocalDate date, int startHour, int endHour) {
        LocalTime startT = LocalTime.of(Math.max(0, Math.min(23, startHour)), 0);
        LocalTime endT = endHour >= 24 ? LocalTime.of(23, 59) : LocalTime.of(Math.max(1, endHour), 0);
        if (!endT.isAfter(startT)) {
            throw new IllegalArgumentException("Tugash soati boshlanish soatidan katta bo'lishi kerak!");
        }
        LocalDateTime current = date.atTime(startT);
        LocalDateTime limit = date.atTime(endT);
        int createdCount = 0;
        while (current.isBefore(limit)) {
            LocalDateTime slotStart = current;
            LocalDateTime slotEnd = current.plusMinutes(60);
            if (slotEnd.isAfter(limit)) slotEnd = limit;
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
            current = current.plusMinutes(60);
        }
        return "Muvaffaqiyatli " + createdCount + " ta yangi slot ochildi!";
    }

    public List<OwnerGameView> ownerGames() {
        List<Booking> all = bookingRepository.findAll().stream()
                .sorted(Comparator.comparing(Booking::getId).reversed())
                .toList();
        List<OwnerGameView> out = new ArrayList<>();
        for (Booking b : all) {
            Stadium st = b.getStadiumId() != null ? stadiumRepository.findById(b.getStadiumId()).orElse(null) : null;
            User owner = (st != null && st.getOwnerId() != null)
                    ? userRepository.findById(st.getOwnerId()).orElse(null) : null;
            User client = b.getUserId() != null ? userRepository.findById(b.getUserId()).orElse(null) : null;
            StadiumSlot slot = b.getSlotId() != null ? slotRepository.findById(b.getSlotId()).orElse(null) : null;

            String startTime = slot != null && slot.getStartTime() != null
                    ? slot.getStartTime().format(ISO_MINUTE_FMT) : "";
            String timeLabel = slot != null && slot.getStartTime() != null && slot.getEndTime() != null
                    ? slot.getStartTime().toLocalTime().format(TIME_FMT) + " - " + slot.getEndTime().toLocalTime().format(TIME_FMT)
                    + " (" + slot.getStartTime().toLocalDate() + ")"
                    : "#" + b.getSlotId();

            out.add(new OwnerGameView(
                    b.getId(),
                    st != null && st.getOwnerId() != null ? st.getOwnerId() : 0L,
                    owner != null ? owner.getFullName() : "Egasi",
                    owner != null ? (owner.getPhoneNumber() != null ? owner.getPhoneNumber() : owner.getUsername()) : "",
                    b.getStatus(),
                    b.getCreatedAt() != null ? b.getCreatedAt().format(CREATED_FMT) : "",
                    st != null ? st.getName() : "Stadion #" + b.getStadiumId(),
                    timeLabel,
                    startTime,
                    client != null ? client.getUsername() : "user",
                    client != null && client.getPhoneNumber() != null ? client.getPhoneNumber() : "",
                    b.getDepositAmount() != null ? b.getDepositAmount() : BigDecimal.ZERO
            ));
        }
        return out;
    }
}
