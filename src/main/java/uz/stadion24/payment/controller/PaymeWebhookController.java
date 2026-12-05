package uz.stadion24.payment.controller;

import com.stadion24.payment.dto.PaymeRpcDtos.*;
import com.stadion24.payment.service.PaymeService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

@RestController
@RequestMapping("/api/v1/payments/webhook")
public class PaymeWebhookController {

    private final PaymeService paymeService;

    @Value("${application.payment.payme.secret-key:test_secret_key_123}")
    private String paymeSecretKey;

    public PaymeWebhookController(PaymeService paymeService) {
        this.paymeService = paymeService;
    }

    @PostMapping("/payme")
    public ResponseEntity<PaymeRpcResponse> handlePaymeRpc(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authHeader,
            @RequestBody PaymeRpcRequest request) {

        // 1. Basic Auth tekshirish
        if (!isAuthorized(authHeader)) {
            return ResponseEntity.ok(PaymeRpcResponse.failure(request.id(), -32504, "Insufficient privilege", "Ruxsat yo'q"));
        }

        // 2. Metodlarni marshrutlash (Routing)
        PaymeRpcResponse response = switch (request.method()) {
            case "CheckPerformTransaction" -> paymeService.checkPerformTransaction(request.id(), request.params());
            case "CreateTransaction" -> paymeService.createTransaction(request.id(), request.params());
            case "PerformTransaction" -> paymeService.performTransaction(request.id(), request.params());
            case "CheckTransaction" -> paymeService.checkTransaction(request.id(), request.params());
            case "CancelTransaction" -> paymeService.cancelTransaction(request.id(), request.params());
            default -> PaymeRpcResponse.failure(request.id(), -32601, "Method not found", "Metod topilmadi");
        };

        return ResponseEntity.ok(response);
    }

    private boolean isAuthorized(String authHeader) {
        if (authHeader == null || !authHeader.startsWith("Basic ")) return false;
        String credentials = new String(Base64.getDecoder().decode(authHeader.substring(6)), StandardCharsets.UTF_8);
        String[] parts = credentials.split(":");
        return parts.length == 2 && paymeSecretKey.equals(parts[1]);
    }
}