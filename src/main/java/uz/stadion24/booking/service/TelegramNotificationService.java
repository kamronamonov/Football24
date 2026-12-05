package uz.stadion24.booking.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

@Service
public class TelegramNotificationService {

    @Value("${telegram.bot.token:}")
    private String botToken;

    @Value("${telegram.admin.chat-id:0}")
    private Long adminChatId;

    private final RestTemplate restTemplate = new RestTemplate();

    public void notifyAdminOnPayment(Long bookingId, String stadiumName, String timeRange, String clientName, String amount) {
        if (adminChatId == null || adminChatId == 0) return;
        String text = """
                💰 <b>Yangi zaklad to'lovi qabul qilindi!</b>
                
                🧾 <b>Bron ID:</b> #%d
                🏟 <b>Stadion:</b> %s
                ⏰ <b>Vaqt:</b> %s
                👤 <b>User:</b> %s
                💵 <b>Kelib tushgan zaklad:</b> %s so'm
                📌 <i>Komissiya (30 000 so'm) o'yin tasdiqlangach ajratiladi.</i>
                """.formatted(bookingId, stadiumName, timeRange, clientName != null ? clientName : "User", amount);
        sendMessage(adminChatId, text);
    }

    public void notifyOwnerOnPayment(Long ownerChatId, Long bookingId, String stadiumName, String timeRange, String amount) {
        if (ownerChatId == null || ownerChatId == 0) return;
        String text = """
                🔔 <b>Maydoningiz band qilindi!</b>
                
                🏟 <b>Stadion:</b> %s
                ⏰ <b>Vaqti:</b> %s
                💳 <b>Zaklad to'landi:</b> %s so'm
                🧾 <b>Bron ID:</b> #%d
                
                O'yin yakunlangach, shaxsiy kabinetingizdan o'yinni tasdiqlang.
                """.formatted(stadiumName, timeRange, amount, bookingId);
        sendMessage(ownerChatId, text);
    }

    public void sendBookingConfirmation(Long telegramChatId, Long bookingId, String stadiumName, String timeRange, String amount) {
        if (telegramChatId == null || telegramChatId == 0) return;
        String text = """
                ⚽ <b>Bron muvaffaqiyatli tasdiqlandi!</b>
                
                🏟 <b>Stadion:</b> %s
                ⏰ <b>Vaqti:</b> %s
                💳 <b>Zaklad to'landi:</b> %s so'm
                🧾 <b>Bron ID:</b> #%d
                
                O'yin boshlanishidan 10 daqiqa oldin yetib kelishingizni so'raymiz!
                """.formatted(stadiumName, timeRange, amount, bookingId);
        sendMessage(telegramChatId, text);
    }

    public void notifyAdminOnNewRegistration(String fullName, String phone, String role) {
        if (adminChatId == null || adminChatId == 0) return;
        String text = """
                👤 <b>Yangi foydalanuvchi ro'yxatdan o'tdi!</b>
                
                🏷 <b>Ism-familiya:</b> %s
                📞 <b>Telefon:</b> %s
                🎖 <b>Roli:</b> %s
                """.formatted(fullName, phone, role);
        sendMessage(adminChatId, text);
    }

    public void sendMessage(Long chatId, String text) {
        if (chatId == null || botToken == null || botToken.isBlank()) return;
        String url = "https://api.telegram.org/bot" + botToken + "/sendMessage";
        Map<String, Object> body = Map.of(
                "chat_id", chatId,
                "text", text,
                "parse_mode", "HTML"
        );
        try {
            restTemplate.postForEntity(url, body, String.class);
        } catch (Exception e) {
            System.err.println("Telegram notification failed: " + e.getMessage());
        }
    }
}