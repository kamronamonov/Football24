package uz.stadion24.payment.service;

import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.repository.BookingRepository;
import com.stadion24.booking.service.BookingService;
import com.stadion24.payment.dto.PaymeRpcDtos.*;
import com.stadion24.payment.entity.PaymeTransaction;
import com.stadion24.payment.repository.PaymeTransactionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

@Service
public class PaymeService {

    private final PaymeTransactionRepository paymeRepo;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;

    public PaymeService(PaymeTransactionRepository paymeRepo,
                        BookingRepository bookingRepository,
                        BookingService bookingService) {
        this.paymeRepo = paymeRepo;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
    }

    // 1. CheckPerformTransaction
    public PaymeRpcResponse checkPerformTransaction(Long id, Map<String, Object> params) {
        @SuppressWarnings("unchecked")
        Map<String, Object> account = (Map<String, Object>) params.get("account");
        if (account == null || !account.containsKey("booking_id")) {
            return PaymeRpcResponse.failure(id, -31050, "Booking ID is missing", "Bron ID ko'rsatilmagan");
        }

        Long bookingId = Long.parseLong(account.get("booking_id").toString());
        long amountInTiyin = ((Number) params.get("amount")).longValue();

        Booking booking = bookingRepository.findById(bookingId).orElse(null);
        if (booking == null) {
            return PaymeRpcResponse.failure(id, -31050, "Booking not found", "Bron topilmadi");
        }

        long requiredDepositTiyin = booking.getDepositAmount() != null
                ? booking.getDepositAmount().multiply(BigDecimal.valueOf(100)).longValue()
                : 0L;

        if (amountInTiyin != requiredDepositTiyin) {
            return PaymeRpcResponse.failure(id, -31001, "Invalid amount", "Zaklad summasi noto'g'ri");
        }

        return PaymeRpcResponse.success(id, Map.of("allow", true));
    }

    // 2. CreateTransaction
    @Transactional
    public PaymeRpcResponse createTransaction(Long id, Map<String, Object> params) {
        String paymeTransId = (String) params.get("id");
        Long paymeTime = ((Number) params.get("time")).longValue();
        @SuppressWarnings("unchecked")
        Map<String, Object> account = (Map<String, Object>) params.get("account");
        if (account == null || !account.containsKey("booking_id")) {
            return PaymeRpcResponse.failure(id, -31050, "Booking ID is missing", "Bron ID ko'rsatilmagan");
        }

        Long bookingId = Long.parseLong(account.get("booking_id").toString());
        long amount = ((Number) params.get("amount")).longValue();

        Optional<PaymeTransaction> existing = paymeRepo.findByPaymeTransId(paymeTransId);
        if (existing.isPresent()) {
            PaymeTransaction tx = existing.get();
            return PaymeRpcResponse.success(id, Map.of(
                    "create_time", tx.getCreateTime(),
                    "transaction", tx.getId().toString(),
                    "state", tx.getState()
            ));
        }

        PaymeTransaction newTx = new PaymeTransaction(paymeTransId, bookingId, BigDecimal.valueOf(amount), paymeTime);
        paymeRepo.save(newTx);

        return PaymeRpcResponse.success(id, Map.of(
                "create_time", newTx.getCreateTime(),
                "transaction", newTx.getId().toString(),
                "state", 1
        ));
    }

    // 3. PerformTransaction
    @Transactional
    public PaymeRpcResponse performTransaction(Long id, Map<String, Object> params) {
        String paymeTransId = (String) params.get("id");

        PaymeTransaction tx = paymeRepo.findByPaymeTransId(paymeTransId).orElse(null);
        if (tx == null) {
            return PaymeRpcResponse.failure(id, -31003, "Transaction not found", "Tranzaksiya topilmadi");
        }

        if (tx.getState() == 1) {
            tx.setState(2); // Completed
            tx.setPerformTime(System.currentTimeMillis());
            paymeRepo.save(tx);

            // Bron statusini yangilash
            bookingService.processSuccessfulPayment(tx.getBookingId());
        }

        return PaymeRpcResponse.success(id, Map.of(
                "transaction", tx.getId().toString(),
                "perform_time", tx.getPerformTime() != null ? tx.getPerformTime() : System.currentTimeMillis(),
                "state", tx.getState()
        ));
    }

    // 4. CheckTransaction
    public PaymeRpcResponse checkTransaction(Long id, Map<String, Object> params) {
        String paymeTransId = (String) params.get("id");
        PaymeTransaction tx = paymeRepo.findByPaymeTransId(paymeTransId).orElse(null);
        if (tx == null) {
            return PaymeRpcResponse.failure(id, -31003, "Transaction not found", "Tranzaksiya topilmadi");
        }

        return PaymeRpcResponse.success(id, Map.of(
                "create_time", tx.getCreateTime() != null ? tx.getCreateTime() : 0L,
                "perform_time", tx.getPerformTime() != null ? tx.getPerformTime() : 0L,
                "cancel_time", tx.getCancelTime() != null ? tx.getCancelTime() : 0L,
                "transaction", tx.getId().toString(),
                "state", tx.getState(),
                "reason", tx.getReason() != null ? tx.getReason() : 0
        ));
    }

    // 5. CancelTransaction
    @Transactional
    public PaymeRpcResponse cancelTransaction(Long id, Map<String, Object> params) {
        String paymeTransId = (String) params.get("id");
        Integer reason = params.containsKey("reason") ? ((Number) params.get("reason")).intValue() : 1;

        PaymeTransaction tx = paymeRepo.findByPaymeTransId(paymeTransId).orElse(null);
        if (tx == null) {
            return PaymeRpcResponse.failure(id, -31003, "Transaction not found", "Tranzaksiya topilmadi");
        }

        if (tx.getState() == 1) {
            tx.setState(-1);
            tx.setCancelTime(System.currentTimeMillis());
            tx.setReason(reason);
            paymeRepo.save(tx);
        } else if (tx.getState() == 2) {
            tx.setState(-2);
            tx.setCancelTime(System.currentTimeMillis());
            tx.setReason(reason);
            paymeRepo.save(tx);
            try {
                bookingService.cancelBooking(tx.getBookingId());
            } catch (Exception ignored) {}
        }

        return PaymeRpcResponse.success(id, Map.of(
                "transaction", tx.getId().toString(),
                "cancel_time", tx.getCancelTime() != null ? tx.getCancelTime() : System.currentTimeMillis(),
                "state", tx.getState()
        ));
    }
}