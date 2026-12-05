package uz.stadion24.stadium.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;

@Entity
@Table(name = "owner_wallets")
public class OwnerWallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_id", unique = true, nullable = false)
    private Long ownerId;

    @Column(nullable = false)
    private BigDecimal balance = BigDecimal.ZERO; // Yechib olish mumkin bo'lgan qism (faqat Click/Payme)

    @Column(nullable = false)
    private BigDecimal frozenBalance = BigDecimal.ZERO; // O'yini o'tmagan online zakladlar

    @Column(name = "cash_income", nullable = false)
    private BigDecimal cashIncome = BigDecimal.ZERO; // Naqd pul tushumlari (online balansga aralashmaydi)

    @Column(name = "is_frozen", nullable = false)
    private Boolean isFrozen = false; // Hamyon muzlatilgan holati

    public OwnerWallet() {}

    public OwnerWallet(Long ownerId) {
        this.ownerId = ownerId;
        this.balance = BigDecimal.ZERO;
        this.frozenBalance = BigDecimal.ZERO;
        this.cashIncome = BigDecimal.ZERO;
        this.isFrozen = false;
    }

    public OwnerWallet(Long ownerId, BigDecimal balance, BigDecimal frozenBalance) {
        this.ownerId = ownerId;
        this.balance = balance != null ? balance : BigDecimal.ZERO;
        this.frozenBalance = frozenBalance != null ? frozenBalance : BigDecimal.ZERO;
        this.cashIncome = BigDecimal.ZERO;
        this.isFrozen = false;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getFrozenBalance() {
        return frozenBalance;
    }

    public void setFrozenBalance(BigDecimal frozenBalance) {
        this.frozenBalance = frozenBalance;
    }

    public BigDecimal getCashIncome() {
        return cashIncome != null ? cashIncome : BigDecimal.ZERO;
    }

    public void setCashIncome(BigDecimal cashIncome) {
        this.cashIncome = cashIncome;
    }

    public Boolean isFrozen() {
        return isFrozen != null && isFrozen;
    }

    public void setFrozen(Boolean frozen) {
        this.isFrozen = frozen;
    }
}
