package uz.stadion24.payment.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

public class PaymeRpcDtos {

    // Kiruvchi RPC so'rov formati
    public record PaymeRpcRequest(
            String method,
            Map<String, Object> params,
            Long id
    ) {}

    // Chiquvchi RPC javob formati
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record PaymeRpcResponse(
            Long id,
            Object result,
            PaymeRpcError error
    ) {
        public static PaymeRpcResponse success(Long id, Object result) {
            return new PaymeRpcResponse(id, result, null);
        }

        public static PaymeRpcResponse failure(Long id, int code, String messageEn, String messageUz) {
            return new PaymeRpcResponse(id, null, new PaymeRpcError(code, messageEn, Map.of("uz", messageUz, "en", messageEn)));
        }
    }

    public record PaymeRpcError(
            int code,
            String message,
            Map<String, String> data
    ) {}
}