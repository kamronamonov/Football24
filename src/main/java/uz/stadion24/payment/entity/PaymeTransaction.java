package uz.stadion24.payment.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "payme_transactions")
public class PaymeTransaction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payme_trans_id", unique = true, nullable = false)
    private String paymeTransId;

    @Column(name = "booking_id", nullable = false)
    private Long bookingId;

    @Column(nullable = false)
    private BigDecimal amount; // Tiyinda: 50 000 so'm = 5 000 000 tiyin

    @Column(nullable = false)
    private Integer state; // 1 = Created, 2 = Completed, -1/-2 = Cancelled

    @Column(name = "payme_time")
    private Long paymeTime;

    @Column(name = "create_time")
    private Long createTime;

    @Column(name = "perform_time")
    private Long performTime;

    @Column(name = "cancel_time")
    private Long cancelTime;

    private Integer reason;

    public PaymeTransaction() {}

    public PaymeTransaction(String paymeTransId, Long bookingId, BigDecimal amount, Long paymeTime) {
        this.paymeTransId = paymeTransId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymeTime = paymeTime;
        this.state = 1;
        this.createTime = System.currentTimeMillis();
    }

    // Getters and Setters
    public Long getId() { return id; }
    public String getPaymeTransId() { return paymeTransId; }
    public Long getBookingId() { return bookingId; }
    public BigDecimal getAmount() { return amount; }
    public Integer getState() { return state; }
    public void setState(Integer state) { this.state = state; }
    public Long getCreateTime() { return createTime; }
    public Long getPerformTime() { return performTime; }
    public void setPerformTime(Long performTime) { this.performTime = performTime; }
    public Long getCancelTime() { return cancelTime; }
    public void setCancelTime(Long cancelTime) { this.cancelTime = cancelTime; }
    public Integer getReason() { return reason; }
    public void setReason(Integer reason) { this.reason = reason; }
}