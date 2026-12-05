package uz.stadion24.payment.repository;

import com.stadion24.payment.entity.PaymeTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymeTransactionRepository extends JpaRepository<PaymeTransaction, Long> {
    Optional<PaymeTransaction> findByPaymeTransId(String paymeTransId);
}