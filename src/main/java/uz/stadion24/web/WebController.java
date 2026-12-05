package uz.stadion24.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;
import uz.stadion24.auth.security.UserPrincipal;
import uz.stadion24.auth.service.UserService;
import uz.stadion24.booking.service.BookingService;
import uz.stadion24.payment.service.PaymentService;
import uz.stadion24.service.FileService;
import uz.stadion24.stadium.service.AdminService;
import uz.stadion24.stadium.service.OwnerService;
import uz.stadion24.stadium.service.StadiumService;
import uz.stadion24.web.ViewModels.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Controller
public class WebController {

    private static final String F = "fragments";
    private static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");

    private final StadiumService stadiums;
    private final BookingService bookings;
    private final PaymentService payments;
    private final OwnerService owner;
    private final AdminService admin;
    private final UserService users;
    private final FileService files;
    private final SecurityContextRepository securityContextRepository;

    public WebController(StadiumService stadiums,
                         BookingService bookings,
                         PaymentService payments,
                         OwnerService owner,
                         AdminService admin,
                         UserService users,
                         FileService files,
                         SecurityContextRepository securityContextRepository) {
        this.stadiums = stadiums;
        this.bookings = bookings;
        this.payments = payments;
        this.owner = owner;
        this.admin = admin;
        this.users = users;
        this.files = files;
        this.securityContextRepository = securityContextRepository;
    }

    // ---------- Sahifa ----------
    @GetMapping("/")
    public String index(@AuthenticationPrincipal UserPrincipal u, Model m) {
        var tabs = new ArrayList<Tab>();
        if (u.isAdmin()) tabs.add(new Tab("admin", "Admin"));
        if (u.isOwner() || u.isAdmin()) tabs.add(new Tab("owner", "Maydon egasi"));
        tabs.addAll(List.of(
                new Tab("stadiums", "Maydonlar"),
                new Tab("my-games", "O'yinlarim"),
                new Tab("profile", "Profil")
        ));
        m.addAttribute("tabs", tabs)
                .addAttribute("user", u)
                .addAttribute("roleLabel", u.roleLabel());
        return "index";
    }

    @GetMapping("/tab/{t}")
    public String tab(@PathVariable String t, @AuthenticationPrincipal UserPrincipal u, Model m, HttpSession s) {
        return switch (t) {
            case "stadiums" -> stadiumsView(s, m);
            case "my-games" -> {
                m.addAttribute("bookings", bookings.mine(u.id()))
                        .addAttribute("phone", u.phoneOr("+998"));
                yield F + " :: my-games";
            }
            case "profile" -> {
                m.addAttribute("user", u);
                yield F + " :: profile";
            }
            case "owner" -> {
                if (!u.isPrivileged()) throw new AccessDeniedException("Ruxsat yo'q");
                m.addAttribute("w", owner.wallet(u.id()))
                        .addAttribute("subs", List.of(
                                new Tab("stadiums", "Maydonlarim"),
                                new Tab("bookings", "O'yinlar & Split"),
                                new Tab("slots", "Slot ochish"),
                                new Tab("add", "+ Yangi")
                        ));
                yield F + " :: owner";
            }
            case "admin" -> {
                if (!u.isAdmin()) throw new AccessDeniedException("Ruxsat yo'q");
                m.addAttribute("st", admin.stats())
                        .addAttribute("subs", List.of(
                                new Tab("payouts", "Payoutlar"),
                                new Tab("feedbacks", "Izohlar"),
                                new Tab("ratings", "Baholar"),
                                new Tab("users", "Foydalanuvchilar"),
                                new Tab("owners", "Maydon egalari"),
                                new Tab("games", "O'yinlar"),
                                new Tab("stadiums", "Maydonlar"),
                                new Tab("slots", "Slot ochish")
                        ));
                yield F + " :: admin";
            }
            default -> throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        };
    }

    // ---------- Maydonlar va slotlar ----------
    private String stadiumsView(HttpSession s, Model m) {
        Loc loc = (Loc) Optional.ofNullable(s.getAttribute("loc"))
                .orElse(new Loc(41.2825, 69.2135, "Toshkent, Chilonzor"));
        m.addAttribute("address", loc.address())
                .addAttribute("stadiums", stadiums.nearby(loc.lat(), loc.lon()))
                .addAttribute("areas", List.of(
                        new Area("Chilonzor", 41.2825, 69.2135),
                        new Area("Yunusobod", 41.35, 69.28),
                        new Area("Markaz", 41.3111, 69.2797),
                        new Area("M. Ulug'bek", 41.33, 69.33),
                        new Area("Sergeli", 41.22, 69.22),
                        new Area("Samarqand", 39.6542, 66.9597)
                ));
        return F + " :: stadiums";
    }

    @GetMapping("/stadiums")
    public String setArea(@RequestParam double lat, @RequestParam double lon, @RequestParam String address,
                          HttpSession s, Model m) {
        s.setAttribute("loc", new Loc(lat, lon, address));
        return stadiumsView(s, m);
    }

    @PostMapping("/location")
    public String setLoc(Loc loc, HttpSession s, Model m) {
        s.setAttribute("loc", loc);
        return stadiumsView(s, m);
    }

    @GetMapping("/m/location")
    public String mLoc(HttpSession s, Model m) {
        Loc l = (Loc) Optional.ofNullable(s.getAttribute("loc"))
                .orElse(new Loc(41.2825, 69.2135, "Toshkent"));
        m.addAttribute("lat", l.lat())
                .addAttribute("lon", l.lon())
                .addAttribute("address", l.address());
        return F + " :: m-location";
    }

    @GetMapping("/stadiums/{id}/slots")
    public String slots(@PathVariable long id, @RequestParam(required = false) LocalDate date, Model m) {
        LocalDate d = date != null ? date : LocalDate.now(TASHKENT);
        m.addAttribute("stadium", stadiums.get(id))
                .addAttribute("date", d)
                .addAttribute("slots", stadiums.slots(id, d));
        return F + " :: slots";
    }

    // ---------- Bron va to'lov ----------
    @GetMapping("/m/book/{slotId}")
    public String mBook(@PathVariable long slotId, Model m) {
        var slot = stadiums.slot(slotId);
        var st = stadiums.get(slot.stadiumId());
        BigDecimal deposit = st.hourlyPrice()
                .multiply(BigDecimal.valueOf(st.depositPercent()))
                .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);
        m.addAttribute("slot", slot)
                .addAttribute("stadium", st)
                .addAttribute("deposit", deposit);
        return F + " :: m-book";
    }

    @PostMapping("/bookings/reserve/{slotId}")
    public String reserve(@PathVariable long slotId, @AuthenticationPrincipal UserPrincipal u,
                          Model m, HttpServletResponse r) {
        try {
            BookingView b = bookings.reserve(u.id(), slotId);
            return pay(b, u, m);
        } catch (Exception e) {
            r.setHeader("HX-Trigger", toast(e.getMessage(), "error"));
            r.setHeader("HX-Reswap", "none");
            return F + " :: blank";
        }
    }

    @GetMapping("/m/pay/{id}")
    public String mPay(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u, Model m) {
        return pay(bookings.get(id, u.id(), u.isAdmin()), u, m);
    }

    private String pay(BookingView b, UserPrincipal u, Model m) {
        m.addAttribute("b", b)
                .addAttribute("providers", u.isPrivileged() ? List.of("PAYME", "CLICK", "CASH") : List.of("PAYME", "CLICK"));
        return F + " :: m-pay";
    }

    @GetMapping("/bookings/{id}/timer")
    public Object timer(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u, Model m) {
        BookingView b = bookings.get(id, u.id(), u.isAdmin());
        if (!"PENDING".equals(b.status()) || b.secondsLeft() <= 0) {
            bookings.expireIfTimedOut(id, u.id(), u.isAdmin());
            return ResponseEntity.ok().header("HX-Refresh", "true").build();
        }
        m.addAttribute("b", b);
        return F + " :: timer";
    }

    @PostMapping("/bookings/{id}/cancel")
    public String cancel(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u,
                         Model m, HttpServletResponse r) {
        bookings.cancel(id, u.id(), u.isAdmin());
        r.setHeader("HX-Trigger", toast("Slot muzlatishdan chiqarildi.", "info"));
        return tab("my-games", u, m, null);
    }

    @PostMapping("/payments/{id}/{provider}")
    public Object payInit(@PathVariable long id, @PathVariable String provider,
                          @AuthenticationPrincipal UserPrincipal u, Model m, HttpServletResponse r) {
        var res = payments.init(id, provider, u.id(), u.isPrivileged(), u.isAdmin());
        if ("CASH".equalsIgnoreCase(provider) || res.url() == null) {
            r.setHeader("HX-Trigger", toast("✅ Buyurtma naqd to'lov orqali tasdiqlandi!", "success"));
            return tab("my-games", u, m, null);
        }
        return ResponseEntity.ok().header("HX-Redirect", res.url()).build();
    }

    @PostMapping("/feedbacks/{bookingId}")
    public String feedback(@PathVariable long bookingId,
                           @AuthenticationPrincipal UserPrincipal u,
                           @RequestParam boolean ok,
                           @RequestParam(defaultValue = "5") int rating,
                           @RequestParam(defaultValue = "") String comment,
                           @RequestParam(defaultValue = "") String contactPhone,
                           Model m, HttpServletResponse r) {
        if (!ok && (comment.isBlank() || !contactPhone.matches("\\+998\\d{9}"))) {
            r.setHeader("HX-Trigger", toast("Muammoni yozing va +998 raqamingizni kiriting!", "error"));
            r.setHeader("HX-Reswap", "none");
            return F + " :: blank";
        }
        bookings.feedback(bookingId, u.id(), u.isAdmin(), ok, ok ? rating : 1,
                comment.isBlank() ? "O'yin yaxshi o'tdi" : comment, contactPhone);
        m.addAttribute("bookings", List.of(bookings.get(bookingId, u.id(), u.isAdmin())))
                .addAttribute("phone", u.phoneOr("+998"));
        r.setHeader("HX-Trigger", toast("Rahmat! Biz sizga yaqin orada aloqaga chiqamiz.", "success"));
        return F + " :: my-games";
    }

    @PutMapping("/profile")
    public String profile(@AuthenticationPrincipal UserPrincipal u,
                          @RequestParam String fullName,
                          @RequestParam(required = false) MultipartFile avatar,
                          @RequestParam(required = false) String oldPassword,
                          @RequestParam(required = false) String newPassword,
                          HttpServletRequest request,
                          HttpServletResponse r) {
        String avatarUrl = (avatar != null && !avatar.isEmpty()) ? files.save(avatar, "avatars", 512) : null;
        UserPrincipal updated = users.update(u.id(), fullName, avatarUrl, oldPassword, newPassword);
        u.updateProfileInfo(updated.getFullName(), updated.getAvatarUrl());
        securityContextRepository.saveContext(SecurityContextHolder.getContext(), request, r);
        r.setHeader("HX-Trigger", toast("✅ Profil saqlandi!", "success"));
        return F + " :: blank";
    }

    // ---------- Maydon egasi ----------
    @GetMapping("/owner/wallet")
    public String wallet(@AuthenticationPrincipal UserPrincipal u, Model m) {
        m.addAttribute("w", owner.wallet(u.id()));
        return F + " :: wallet";
    }

    @GetMapping("/owner/stadiums")
    public String oStadiums(@AuthenticationPrincipal UserPrincipal u, Model m) {
        m.addAttribute("stadiums", owner.stadiums(u.id()));
        return F + " :: owner-stadiums";
    }

    @GetMapping("/owner/bookings")
    public String oBookings(@AuthenticationPrincipal UserPrincipal u, Model m) {
        m.addAttribute("bookings", owner.bookings(u.id()));
        return F + " :: owner-bookings";
    }

    @GetMapping("/owner/add")
    public String oAdd() {
        return F + " :: owner-add";
    }

    @GetMapping("/owner/slots")
    public String oSlots(@AuthenticationPrincipal UserPrincipal u, Model m) {
        m.addAttribute("stadiums", owner.stadiums(u.id()))
                .addAttribute("today", LocalDate.now(TASHKENT));
        return F + " :: owner-slots";
    }

    @GetMapping("/m/stadium/{id}")
    public String mStadium(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u, Model m) {
        m.addAttribute("s", stadiums.getForOwnerOrAdmin(id, u.id(), u.isAdmin()));
        return F + " :: m-stadium";
    }

    @GetMapping("/m/payout")
    public String mPayout() {
        return F + " :: m-payout";
    }

    @PostMapping("/owner/stadiums")
    public String addStadium(@AuthenticationPrincipal UserPrincipal u,
                             NewStadium form,
                             @RequestParam(required = false) MultipartFile image,
                             Model m, HttpServletResponse r) {
        String imgUrl = (image != null && !image.isEmpty()) ? files.save(image, "stadiums", 1280) : null;
        owner.add(u.id(), form, imgUrl);
        r.setHeader("HX-Trigger", toast("✅ Yangi maydon qo'shildi!", "success"));
        return oStadiums(u, m);
    }

    @PutMapping("/owner/stadiums/{id}")
    public String editStadium(@PathVariable long id,
                              @AuthenticationPrincipal UserPrincipal u,
                              EditStadium form,
                              @RequestParam(required = false) MultipartFile image,
                              Model m, HttpServletResponse r) {
        String imgUrl = (image != null && !image.isEmpty()) ? files.save(image, "stadiums", 1280) : null;
        owner.edit(id, u.id(), u.isAdmin(), form, imgUrl);
        r.setHeader("HX-Trigger", toast("✅ Yangilandi!", "success"));
        return oStadiums(u, m);
    }

    @GetMapping("/owner/slots/list")
    public String slotList(@RequestParam(required = false) Long stadiumId,
                           @RequestParam(required = false) LocalDate date,
                           @AuthenticationPrincipal UserPrincipal u, Model m) {
        if (stadiumId == null) {
            m.addAttribute("slots", List.of());
            return F + " :: slot-list";
        }
        LocalDate d = date != null ? date : LocalDate.now(TASHKENT);
        m.addAttribute("slots", owner.slots(stadiumId, u.id(), u.isAdmin(), d));
        return F + " :: slot-list";
    }

    @PostMapping("/owner/slots/generate")
    public String gen(@AuthenticationPrincipal UserPrincipal u,
                      @RequestParam long stadiumId,
                      @RequestParam LocalDate date,
                      @RequestParam LocalTime startTime,
                      @RequestParam LocalTime endTime,
                      @RequestParam int durationMinutes,
                      Model m, HttpServletResponse r) {
        int dur = durationMinutes == 0 ? (int) Duration.between(startTime, endTime).toMinutes() : durationMinutes;
        String msg = owner.generateSlots(stadiumId, u.id(), u.isAdmin(), date, startTime, endTime, dur);
        r.setHeader("HX-Trigger", toast("✅ " + msg, "success"));
        return slotList(stadiumId, date, u, m);
    }

    @PostMapping("/owner/slots/{id}/cash")
    public String cash(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u,
                       Model m, HttpServletResponse r) {
        BookingView b = owner.reserveCashSlot(id, u.id(), u.isAdmin());
        r.setHeader("HX-Trigger", "{\"walletChanged\":true," + toastBody("Naqd to'lov bilan band qilindi!", "success") + "}");
        return slotList(b.stadiumId(), b.date(), u, m);
    }

    @DeleteMapping("/owner/slots/{id}")
    public String delSlot(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u, Model m) {
        var s = owner.deleteSlot(id, u.id(), u.isAdmin());
        return slotList(s.stadiumId(), s.date(), u, m);
    }

    @PostMapping("/owner/bookings/{id}/complete")
    public String complete(@PathVariable long id, @AuthenticationPrincipal UserPrincipal u,
                           Model m, HttpServletResponse r) {
        String msg = owner.complete(id, u.id(), u.isAdmin());
        r.setHeader("HX-Trigger", "{\"walletChanged\":true," + toastBody(msg, "success") + "}");
        return oBookings(u, m);
    }

    @PostMapping("/owner/payout")
    public String payout(@AuthenticationPrincipal UserPrincipal u,
                         @RequestParam String cardNumber,
                         @RequestParam long amount,
                         HttpServletResponse r) {
        owner.payoutRequest(u.id(), cardNumber.replaceAll("\\s+", ""), amount);
        r.setHeader("HX-Trigger", "{\"walletChanged\":true,"
                + toastBody("So'rov yuborildi. Admin tasdiqlagach kartangizga tushadi.", "success") + "}");
        return F + " :: blank";
    }

    // ---------- Admin ----------
    @GetMapping("/admin/stats")
    public String stats(Model m) {
        m.addAttribute("st", admin.stats());
        return F + " :: admin-stats";
    }

    @GetMapping("/admin/payouts")
    public String payouts(Model m) {
        m.addAttribute("payouts", admin.payouts());
        return F + " :: admin-payouts";
    }

    @GetMapping("/admin/feedbacks")
    public String fb(Model m) {
        m.addAttribute("feedbacks", admin.feedbacks());
        return F + " :: admin-feedbacks";
    }

    @GetMapping("/admin/ratings")
    public String ratings(Model m) {
        var r = admin.ratings();
        m.addAttribute("avg", r.average())
                .addAttribute("total", r.total())
                .addAttribute("items", r.items());
        return F + " :: admin-ratings";
    }

    @GetMapping("/admin/users")
    public String usersList(Model m) {
        m.addAttribute("users", admin.users());
        return F + " :: admin-users";
    }

    @GetMapping("/admin/owners")
    public String owners(Model m) {
        m.addAttribute("owners", admin.owners());
        return F + " :: admin-owners";
    }

    @GetMapping("/admin/stadiums")
    public String aStadiums(Model m) {
        m.addAttribute("stadiums", admin.stadiums());
        return F + " :: admin-stadiums";
    }

    @GetMapping("/admin/slots")
    public String aSlots(Model m) {
        m.addAttribute("stadiums", admin.stadiums())
                .addAttribute("today", LocalDate.now(TASHKENT));
        return F + " :: admin-slots";
    }

    @GetMapping("/admin/games")
    public String games(@RequestParam(required = false) String date, Model m) {
        var all = admin.ownerGames();
        m.addAttribute("date", date)
                .addAttribute("games", (date == null || date.isBlank())
                        ? all
                        : all.stream().filter(g -> g.startTime() != null && g.startTime().startsWith(date)).toList());
        return F + " :: admin-games";
    }

    @PostMapping("/admin/payouts/{id}/{action}")
    public String payoutAction(@PathVariable long id, @PathVariable String action, Model m, HttpServletResponse r) {
        admin.payoutAction(id, action);
        r.setHeader("HX-Trigger", "statsChanged");
        return payouts(m);
    }

    @PostMapping("/admin/stadiums/{id}/activate")
    public String activate(@PathVariable long id, @RequestParam boolean active, Model m, HttpServletResponse r) {
        admin.activate(id, active);
        r.setHeader("HX-Trigger", "statsChanged");
        return aStadiums(m);
    }

    @PostMapping("/admin/owners")
    public String newOwner(NewOwner f, Model m, HttpServletResponse r) {
        admin.createOwner(f);
        r.setHeader("HX-Trigger", toast("✅ Maydon egasi yaratildi. Login: " + f.username(), "success"));
        return owners(m);
    }

    @PostMapping("/admin/owners/{id}/freeze")
    public String freeze(@PathVariable long id, @RequestParam boolean freeze, Model m) {
        admin.freeze(id, freeze);
        return owners(m);
    }

    @GetMapping("/m/owner-new")
    public String mOwnerNew() {
        return F + " :: m-owner-new";
    }

    @GetMapping("/m/wallet/{id}/{action}")
    public String mWallet(@PathVariable long id, @PathVariable String action, Model m) {
        m.addAttribute("ownerId", id)
                .addAttribute("action", action)
                .addAttribute("balance", admin.ownerBalance(id));
        return F + " :: m-wallet";
    }

    @PostMapping("/admin/owners/{id}/wallet/{action}")
    public String walletAction(@PathVariable long id, @PathVariable String action,
                               @RequestParam long amount, @RequestParam(defaultValue = "") String note,
                               Model m, HttpServletResponse r) {
        r.setHeader("HX-Trigger", toast(admin.walletAction(id, action, amount, note), "success"));
        return owners(m);
    }

    @GetMapping("/m/commission")
    public String mCommission(Model m) {
        m.addAttribute("available", admin.stats().available());
        return F + " :: m-commission";
    }

    @PostMapping("/admin/commission/withdraw")
    public String withdraw(@RequestParam long amount, @RequestParam(defaultValue = "") String note, HttpServletResponse r) {
        admin.withdrawCommission(amount, note);
        r.setHeader("HX-Trigger", "{\"statsChanged\":true," + toastBody("Komissiya yechib olindi!", "success") + "}");
        return F + " :: blank";
    }

    @PostMapping("/admin/slots/generate")
    public String aGen(@RequestParam long stadiumId, @RequestParam LocalDate date,
                       @RequestParam int startHour, @RequestParam int endHour, HttpServletResponse r) {
        r.setHeader("HX-Trigger", toast("✅ " + admin.generateSlots(stadiumId, date, startHour, endHour), "success"));
        return F + " :: blank";
    }

    // ---------- Xatoliklarni HTMX toast uchun qaytarish ----------
    @ExceptionHandler({IllegalArgumentException.class, IllegalStateException.class})
    public ResponseEntity<String> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.badRequest().body(ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<String> handleForbidden(AccessDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ex.getMessage());
    }

    // ---------- Yordamchi ----------
    static String toastBody(String msg, String type) {
        String safe = msg == null ? "" : msg.replace("\\", "\\\\").replace("\"", "'");
        return "\"toast\":{\"msg\":\"" + safe + "\",\"type\":\"" + type + "\"}";
    }

    static String toast(String msg, String type) {
        return "{" + toastBody(msg, type) + "}";
    }
}

/** Shablonlarda ${@fmt...} sifatida ishlatiladi */
@Component("fmt")
class Fmt {
    public final String defaultImg = "https://images.unsplash.com/photo-1529900245534-5e117498260a?w=600&auto=format&fit=crop&q=80";
    public final String defaultAvatar = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=200&auto=format&fit=crop&q=80";
    private static final Map<String, String> ST = Map.ofEntries(
            Map.entry("CONFIRMED", "Tasdiqlangan"),
            Map.entry("COMPLETED", "Tayyor"),
            Map.entry("CANCELLED", "Bekor qilingan"),
            Map.entry("EXPIRED", "Bekor qilingan"),
            Map.entry("PENDING", "Kutilmoqda"),
            Map.entry("HELD", "10 min kutish"),
            Map.entry("FREE", "Bo'sh"),
            Map.entry("CLOSED", "Yopilgan"),
            Map.entry("PAID", "To'langan"),
            Map.entry("REJECTED", "Rad etilgan"),
            Map.entry("APPROVED", "Tasdiqlangan")
    );

    public String status(String s) {
        return s == null ? "" : ST.getOrDefault(s.toUpperCase(), s);
    }

    public String sum(Number n) {
        return String.format(Locale.US, "%,d so'm", n == null ? 0 : n.longValue()).replace(',', ' ');
    }

    public String timer(long sec) {
        return "%02d:%02d".formatted(Math.max(sec, 0) / 60, Math.max(sec, 0) % 60);
    }
}
