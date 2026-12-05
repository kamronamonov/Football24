package uz.stadion24.auth.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Map;
import java.util.TreeMap;

@Component
public class TelegramAuthValidator {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${telegram.bot.token}")
    private String botToken;

    public JsonNode extractUser(String initData) {
        if (initData == null || initData.isBlank()) {
            return null;
        }
        try {
            for (String pair : initData.split("&")) {
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                if ("user".equals(key) && parts.length > 1) {
                    String userJson = URLDecoder.decode(parts[1], StandardCharsets.UTF_8);
                    return objectMapper.readTree(userJson);
                }
            }
        } catch (Exception e) {
            return null;
        }
        return null;
    }

    public boolean validate(String initData) {
        if (initData == null || initData.isBlank() || botToken == null || botToken.isBlank()) {
            return false;
        }
        try {
            Map<String, String> params = new TreeMap<>();
            String receivedHash = null;

            for (String pair : initData.split("&")) {
                String[] parts = pair.split("=", 2);
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";

                if ("hash".equals(key)) {
                    receivedHash = value;
                } else {
                    params.put(key, value);
                }
            }

            if (receivedHash == null) return false;

            StringBuilder dataCheckString = new StringBuilder();
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (dataCheckString.length() > 0) dataCheckString.append("\n");
                dataCheckString.append(entry.getKey()).append("=").append(entry.getValue());
            }

            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKey = new SecretKeySpec("WebAppData".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
            hmacSha256.init(secretKey);
            byte[] secret = hmacSha256.doFinal(botToken.getBytes(StandardCharsets.UTF_8));

            Mac dataHmac = Mac.getInstance("HmacSHA256");
            dataHmac.init(new SecretKeySpec(secret, "HmacSHA256"));
            byte[] calculatedHashBytes = dataHmac.doFinal(dataCheckString.toString().getBytes(StandardCharsets.UTF_8));

            StringBuilder calculatedHash = new StringBuilder();
            for (byte b : calculatedHashBytes) {
                calculatedHash.append(String.format("%02x", b));
            }

            return MessageDigest.isEqual(
                    calculatedHash.toString().getBytes(StandardCharsets.UTF_8),
                    receivedHash.toLowerCase().getBytes(StandardCharsets.UTF_8)
            );
        } catch (Exception e) {
            return false;
        }
    }
}
