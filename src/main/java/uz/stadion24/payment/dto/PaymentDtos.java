package uz.stadion24.payment.dto;

import com.stadion24.payment.entity.PaymentProvider;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class PaymentDtos {

    public record InitPaymentRequest(
            @NotNull Long bookingId,
            @NotNull PaymentProvider provider
    ) {}

    public record InitPaymentResponse(
            Long paymentId,
            Long bookingId,
            BigDecimal amount,
            String paymentUrl
    ) {}

    // Click Webhook DTO
    public record ClickWebhookRequest(
            Long click_trans_id,
            String service_id,
            Long click_paydoc_id,
            String merchant_trans_id, // paymentId
            BigDecimal amount,
            Integer action, // 0 - Prepare, 1 - Complete
            Integer error,
            String sign_time,
            String sign_string
    ) {}

    public record ClickWebhookResponse(
            Long click_trans_id,
            String merchant_trans_id,
            Long merchant_prepare_id,
            Integer error,
            String error_note
    ) {}
}