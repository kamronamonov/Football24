package uz.stadion24.payment.controller;

import com.stadion24.payment.dto.PaymentDtos.*;
import com.stadion24.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // TZ: /api/v1/bookings/{id}/pay-deposit ga mos so'rov
    @PostMapping("/init")
    public ResponseEntity<InitPaymentResponse> initPayment(@Valid @RequestBody InitPaymentRequest request) {
        return ResponseEntity.ok(paymentService.initPayment(request));
    }

    // Click Merchant API webhook uchun (JSON va application/x-www-form-urlencoded formatlarini qabul qiladi)
    @PostMapping(value = "/webhook/click", consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_FORM_URLENCODED_VALUE, MediaType.ALL_VALUE})
    public ResponseEntity<ClickWebhookResponse> clickWebhook(
            @RequestBody(required = false) ClickWebhookRequest jsonRequest,
            @RequestParam(required = false) Map<String, String> formParams) {

        ClickWebhookRequest req = jsonRequest;
        if (req == null && formParams != null && !formParams.isEmpty()) {
            try {
                req = new ClickWebhookRequest(
                        formParams.containsKey("click_trans_id") ? Long.parseLong(formParams.get("click_trans_id")) : null,
                        formParams.get("service_id"),
                        formParams.containsKey("click_paydoc_id") ? Long.parseLong(formParams.get("click_paydoc_id")) : null,
                        formParams.get("merchant_trans_id"),
                        formParams.containsKey("amount") ? new BigDecimal(formParams.get("amount")) : null,
                        formParams.containsKey("action") ? Integer.parseInt(formParams.get("action")) : null,
                        formParams.containsKey("error") ? Integer.parseInt(formParams.get("error")) : null,
                        formParams.get("sign_time"),
                        formParams.get("sign_string")
                );
            } catch (Exception e) {
                return ResponseEntity.ok(new ClickWebhookResponse(null, null, null, -8, "Invalid parameter"));
            }
        }
        if (req == null) {
            return ResponseEntity.ok(new ClickWebhookResponse(null, null, null, -8, "Empty request"));
        }
        return ResponseEntity.ok(paymentService.handleClickWebhook(req));
    }
}