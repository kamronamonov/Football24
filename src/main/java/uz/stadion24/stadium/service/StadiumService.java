package uz.stadion24.stadium.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.stadion24.booking.entity.StadiumSlot;
import uz.stadion24.stadium.entity.Stadium;
import uz.stadion24.stadium.repository.StadiumRepository;
import uz.stadion24.stadium.repository.StadiumSlotRepository;
import uz.stadion24.web.ViewModels.SlotView;
import uz.stadion24.web.ViewModels.StadiumView;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;

@Service
public class StadiumService {

    public static final ZoneId TASHKENT = ZoneId.of("Asia/Tashkent");
    private static final DateTimeFormatter HH_MM = DateTimeFormatter.ofPattern("HH:mm");

    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;

    public StadiumService(StadiumRepository stadiumRepository, StadiumSlotRepository slotRepository) {
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
    }

    public List<StadiumView> nearby(double lat, double lon) {
        return stadiumRepository.findAllByIsActiveTrue().stream()
                .map(s -> {
                    Double dist = (s.getLatitude() != null && s.getLongitude() != null)
                            ? Math.round(haversineKm(lat, lon, s.getLatitude(), s.getLongitude()) * 10.0) / 10.0
                            : null;
                    return toView(s, dist);
                })
                .sorted(Comparator.comparing(
                        StadiumView::distanceKm,
                        Comparator.nullsLast(Double::compareTo)))
                .toList();
    }

    public StadiumView get(long id) {
        Stadium s = stadiumRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi: " + id));
        return toView(s, null);
    }

    public StadiumView getForOwnerOrAdmin(long id, long actorId, boolean isAdmin) {
        Stadium s = stadiumRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Stadion topilmadi: " + id));
        if (!isAdmin && !s.getOwnerId().equals(actorId)) {
            throw new AccessDeniedException("Ushbu stadion sizga tegishli emas!");
        }
        return toView(s, null);
    }

    @Transactional
    public List<SlotView> slots(long stadiumId, LocalDate date) {
        LocalDateTime startOfDay = date.atStartOfDay();
        LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
        List<StadiumSlot> list = slotRepository.findAllByStadiumIdAndStartTimeBetween(stadiumId, startOfDay, endOfDay);

        LocalDateTime now = LocalDateTime.now(TASHKENT);
        boolean modified = false;
        for (StadiumSlot slot : list) {
            if (("FREE".equalsIgnoreCase(slot.getStatus()) || "HELD".equalsIgnoreCase(slot.getStatus()))
                    && slot.getStartTime() != null && slot.getStartTime().isBefore(now)) {
                slot.setStatus("CLOSED");
                modified = true;
            }
        }
        if (modified) {
            slotRepository.saveAll(list);
        }

        return list.stream()
                .sorted(Comparator.comparing(StadiumSlot::getStartTime))
                .map(this::toSlotView)
                .toList();
    }

    public SlotView slot(long slotId) {
        StadiumSlot s = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Slot topilmadi: " + slotId));
        return toSlotView(s);
    }

    public StadiumView toView(Stadium s, Double distanceKm) {
        return new StadiumView(
                s.getId(),
                s.getOwnerId(),
                s.getName(),
                s.getAddress(),
                s.getImageUrl(),
                s.getHourlyPrice() != null ? s.getHourlyPrice() : BigDecimal.ZERO,
                s.getDepositPercent() != null ? s.getDepositPercent() : 30,
                distanceKm,
                Boolean.TRUE.equals(s.getIsActive()),
                s.getLatitude(),
                s.getLongitude()
        );
    }

    public SlotView toSlotView(StadiumSlot s) {
        String st = s.getStatus() != null ? s.getStatus().toUpperCase() : "CLOSED";
        String label = (s.getStartTime() != null && s.getEndTime() != null)
                ? s.getStartTime().toLocalTime().format(HH_MM) + " - " + s.getEndTime().toLocalTime().format(HH_MM)
                : "";
        LocalDate date = s.getStartTime() != null ? s.getStartTime().toLocalDate() : LocalDate.now(TASHKENT);
        return new SlotView(
                s.getId(),
                s.getStadiumId(),
                date,
                label,
                st,
                "FREE".equals(st),
                "HELD".equals(st),
                "BOOKED".equals(st)
        );
    }

    private static double haversineKm(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(Math.max(0.0, 1.0 - a)));
        return 6371.0 * c;
    }
}
