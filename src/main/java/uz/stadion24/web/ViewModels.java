package uz.stadion24.web;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class ViewModels {

    private ViewModels() {}

    public record Tab(String key, String label) {}

    public record Loc(double lat, double lon, String address) {}

    public record Area(String name, double lat, double lon) {}

    public record StadiumView(
            long id,
            long ownerId,
            String name,
            String address,
            String imageUrl,
            BigDecimal hourlyPrice,
            int depositPercent,
            Double distanceKm,
            boolean active,
            Double latitude,
            Double longitude
    ) {}

    public record SlotView(
            long id,
            long stadiumId,
            LocalDate date,
            String label,
            String status,
            boolean free,
            boolean held,
            boolean booked
    ) {}

    public record BookingView(
            long id,
            long stadiumId,
            LocalDate date,
            String stadiumName,
            String stadiumImage,
            String timeLabel,
            BigDecimal depositAmount,
            String status,
            boolean feedbackSubmitted,
            long secondsLeft
    ) {}

    public record PayInitResult(String url) {}

    public record WalletView(
            BigDecimal balance,
            BigDecimal frozenBalance,
            BigDecimal cashIncome,
            boolean frozen
    ) {}

    public record AdminStatsView(
            long totalStadiums,
            BigDecimal available,
            BigDecimal total,
            BigDecimal withdrawn
    ) {}

    public record PayoutView(
            long id,
            long ownerId,
            BigDecimal amount,
            String cardNumber,
            String status
    ) {}

    public record FeedbackView(
            long id,
            long userId,
            String userName,
            String stadiumName,
            String contactPhone,
            boolean successful,
            int rating,
            String comment
    ) {}

    public record RatingItemView(
            long id,
            long userId,
            int rating,
            String comment
    ) {}

    public record RatingStatsView(
            double average,
            int total,
            List<RatingItemView> items
    ) {}

    public record UserView(
            long id,
            String fullName,
            String username,
            String phoneNumber
    ) {}

    public record OwnerView(
            long id,
            String fullName,
            String username,
            String phoneNumber,
            boolean walletFrozen,
            BigDecimal walletBalance,
            BigDecimal walletCashIncome,
            BigDecimal walletFrozenBalance,
            int stadiumsCount
    ) {}

    public record OwnerGameView(
            long bookingId,
            long ownerId,
            String ownerName,
            String ownerPhone,
            String status,
            String createdAtLabel,
            String stadiumName,
            String timeLabel,
            String startTime,
            String clientUsername,
            String clientPhone,
            BigDecimal depositAmount
    ) {}

    public record NewStadium(
            String name,
            String address,
            BigDecimal hourlyPrice,
            Integer depositPercent,
            Double latitude,
            Double longitude
    ) {}

    public record EditStadium(
            String name,
            String address,
            BigDecimal hourlyPrice,
            Integer depositPercent
    ) {}

    public record NewOwner(
            String fullName,
            String phoneNumber,
            String username,
            String password
    ) {}
}
