package uz.stadion24.booking.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "stadium_slots")
public class StadiumSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "stadium_id", nullable = false)
    private Long stadiumId;

    @Column(name = "start_time", nullable = false)
    private LocalDateTime startTime;

    @Column(name = "end_time", nullable = false)
    private LocalDateTime endTime;

    @Column(nullable = false)
    private String status; // 'FREE', 'HELD', 'BOOKED', 'MAINTENANCE'

    public StadiumSlot() {}

    // Getters and Setters
    public Long getId() { return id; }
    public Long getStadiumId() { return stadiumId; }
    public void setStadiumId(Long stadiumId) { this.stadiumId = stadiumId; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}