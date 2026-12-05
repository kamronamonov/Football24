package uz.stadion24.booking.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "game_feedbacks")
public class GameFeedback {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "stadium_id")
    private Long stadiumId;

    @Column(name = "is_successful", nullable = false)
    private Boolean isSuccessful; // true = Ha, false = Yo'q

    private Integer rating; // 1 dan 5 gacha yulduzcha

    @Column(columnDefinition = "TEXT")
    private String comment; // Fikr yoki shikoyat

    @Column(name = "contact_phone")
    private String contactPhone; // Majburiy telefon raqami (agar Yo'q bo'lsa)

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public GameFeedback() {}

    public GameFeedback(Long bookingId, Long userId, Long stadiumId, Boolean isSuccessful, Integer rating, String comment, String contactPhone) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.stadiumId = stadiumId;
        this.isSuccessful = isSuccessful;
        this.rating = rating;
        this.comment = comment;
        this.contactPhone = contactPhone;
    }

    // Getters and Setters
    public Long getId() { return id; }
    public Long getBookingId() { return bookingId; }
    public void setBookingId(Long bookingId) { this.bookingId = bookingId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getStadiumId() { return stadiumId; }
    public void setStadiumId(Long stadiumId) { this.stadiumId = stadiumId; }
    public Boolean getIsSuccessful() { return isSuccessful; }
    public void setIsSuccessful(Boolean isSuccessful) { this.isSuccessful = isSuccessful; }
    public Integer getRating() { return rating; }
    public void setRating(Integer rating) { this.rating = rating; }
    public String getComment() { return comment; }
    public void setComment(String comment) { this.comment = comment; }
    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
