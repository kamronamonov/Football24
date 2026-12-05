package uz.stadion24.auth.service;

import com.google.api.client.googleapis.auth.oauth2.*;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import uz.stadion24.auth.dto.AuthDtos.*;
import uz.stadion24.auth.entity.Role;
import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.repository.UserRepository;
import uz.stadion24.auth.util.TelegramAuthValidator;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.stadion24.booking.service.TelegramNotificationService;

import java.util.Collections;
import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final TelegramAuthValidator telegramAuthValidator;
    private final TelegramNotificationService telegramNotificationService;

    @Value("${application.security.google.client-id:YOUR_GOOGLE_CLIENT_ID}")
    private String googleClientId;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       TelegramAuthValidator telegramAuthValidator,
                       TelegramNotificationService telegramNotificationService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.telegramAuthValidator = telegramAuthValidator;
        this.telegramNotificationService = telegramNotificationService;
    }

    // 1. Telefon raqami (+998) orqali ro'yxatdan o'tish
    public AuthResponse register(RegisterRequest req) {
        String rawPhone = (req.phoneNumber() != null && !req.phoneNumber().isBlank())
                ? req.phoneNumber()
                : req.username();

        if (rawPhone == null || rawPhone.isBlank()) {
            throw new IllegalArgumentException("Telefon raqami kiritilishi shart!");
        }

        // Telefon raqamni tozalash va formatlash
        String cleaned = rawPhone.replaceAll("[\\s\\-\\(\\)]", "");
        if (cleaned.startsWith("998") && !cleaned.startsWith("+")) {
            cleaned = "+" + cleaned;
        }

        // Qat'iy tekshiruv: faqat O'zbekiston raqamlari (+998XXXXXXXXX)
        if (!cleaned.matches("^\\+998[0-9]{9}$")) {
            throw new IllegalArgumentException("‼️ Afsuski, botdan faqat O'zbekiston (+998) telefon raqamlari orqali foydalanish mumkin.");
        }

        String username = (req.username() != null && !req.username().isBlank())
                ? req.username().trim()
                : cleaned;

        if (userRepository.existsByPhoneNumber(cleaned)) {
            throw new IllegalArgumentException("Ushbu telefon raqam allaqachon ro'yxatdan o'tgan!");
        }

        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Ushbu login band qilingan, boshqa login tanlang!");
        }

        User user = new User(
                req.fullName(),
                username,
                passwordEncoder.encode(req.password()),
                Role.ROLE_USER,
                "LOCAL"
        );
        user.setPhoneNumber(cleaned);

        if (req.avatarUrl() != null && !req.avatarUrl().isBlank()) {
            user.setAvatarUrl(req.avatarUrl().trim());
        }
        userRepository.save(user);

        // Telegram botga ro'yxatdan o'tish haqida xabar yuborish
        try {
            telegramNotificationService.notifyAdminOnNewRegistration(
                    user.getFullName(),
                    user.getPhoneNumber(),
                    user.getRole().name()
            );
        } catch (Exception ignored) {}

        return buildResponse(user);
    }

    // 2. Telefon raqam (yoki login) va Parol orqali kirish
    public AuthResponse login(LoginRequest req) {
        String raw = req.username().trim();
        String cleanedPhone = raw.replaceAll("[\\s\\-\\(\\)]", "");
        if (cleanedPhone.startsWith("998") && !cleanedPhone.startsWith("+")) {
            cleanedPhone = "+" + cleanedPhone;
        }

        final String searchPhone = cleanedPhone;
        User user = userRepository.findByPhoneNumber(searchPhone)
                .or(() -> userRepository.findByUsername(raw))
                .or(() -> userRepository.findByUsername(searchPhone))
                .orElseThrow(() -> new BadCredentialsException("Telefon raqam yoki parol noto'g'ri!"));

        if (user.getPassword() == null || !passwordEncoder.matches(req.password(), user.getPassword())) {
            throw new BadCredentialsException("Telefon raqam yoki parol noto'g'ri!");
        }

        return buildResponse(user);
    }

    // 3. Google orqali kirish / ro'yxatdan o'tish
    public AuthResponse authenticateGoogle(GoogleAuthRequest req) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), new GsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();

            GoogleIdToken idToken = verifier.verify(req.idToken());
            if (idToken == null) {
                throw new BadCredentialsException("Yaroqsiz Google Token!");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");
            String picture = (String) payload.get("picture");

            User user = userRepository.findByUsername(email).orElseGet(() -> {
                Role assignedRole = Role.ROLE_USER;
                User newUser = new User(name != null ? name : "Google User", email, null, assignedRole, "GOOGLE");
                if (picture != null) newUser.setAvatarUrl(picture);
                return userRepository.save(newUser);
            });

            return buildResponse(user);
        } catch (Exception e) {
            throw new BadCredentialsException("Google orqali autentifikatsiya muvaffaqiyatsiz tugadi: " + e.getMessage());
        }
    }

    @Transactional
    public User registerWebUser(String fullName, String rawUsername, String rawPhone, String password) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException("Ism-familiya kiritilishi shart!");
        }
        if (rawUsername == null || rawUsername.trim().length() < 3) {
            throw new IllegalArgumentException("Login kamida 3 ta belgidan iborat bo'lishi shart!");
        }
        if (password == null || password.trim().length() < 4) {
            throw new IllegalArgumentException("Parol kamida 4 ta belgidan iborat bo'lishi shart!");
        }
        if (rawPhone == null || rawPhone.isBlank()) {
            throw new IllegalArgumentException("Telefon raqami kiritilishi shart!");
        }

        String cleaned = rawPhone.replaceAll("[\\s\\-()]", "");
        if (cleaned.startsWith("998") && !cleaned.startsWith("+")) {
            cleaned = "+" + cleaned;
        }
        if (!cleaned.matches("^\\+998[0-9]{9}$")) {
            throw new IllegalArgumentException("Faqat O'zbekiston (+998) telefon raqamlari qabul qilinadi!");
        }

        String username = rawUsername.trim();
        if (userRepository.existsByPhoneNumber(cleaned)) {
            throw new IllegalArgumentException("Ushbu telefon raqam allaqachon ro'yxatdan o'tgan!");
        }
        if (userRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Ushbu login band qilingan, boshqa login tanlang!");
        }

        User user = new User(
                fullName.trim(),
                username,
                passwordEncoder.encode(password.trim()),
                Role.ROLE_USER,
                "LOCAL"
        );
        user.setPhoneNumber(cleaned);
        user = userRepository.save(user);

        try {
            telegramNotificationService.notifyAdminOnNewRegistration(
                    user.getFullName(),
                    user.getPhoneNumber(),
                    user.getRole().name()
            );
        } catch (Exception ignored) {}

        return user;
    }

    // 4. Telegram orqali parolsiz kirish
    public AuthResponse loginWithTelegram(String initData) {
        User user = authenticateTelegramUser(initData);
        return buildResponse(user);
    }

    @Transactional
    public User authenticateTelegramUser(String initData) {
        var userNode = telegramAuthValidator.extractUser(initData);
        if (userNode == null || !userNode.has("id")) {
            throw new BadCredentialsException("Yaroqsiz Telegram ma'lumotlari!");
        }

        Long telegramId = userNode.get("id").asLong();
        String firstName = userNode.has("first_name") ? userNode.get("first_name").asText() : "Telegram User";
        String lastName = userNode.has("last_name") ? userNode.get("last_name").asText("") : "";
        String fullName = (firstName + " " + lastName).trim();
        String username = userNode.has("username") && !userNode.get("username").asText().isBlank()
                ? userNode.get("username").asText().trim()
                : "tg_" + telegramId;
        String photoUrl = userNode.has("photo_url") ? userNode.get("photo_url").asText() : null;

        return findOrCreateTelegramUser(telegramId, fullName, username, photoUrl);
    }

    public User findOrCreateTelegramUser(Long telegramId, String firstName, String username, String photoUrl) {
        return userRepository.findByTelegramId(telegramId)
                .map(existing -> {
                    if (photoUrl != null && (existing.getAvatarUrl() == null || existing.getAvatarUrl().isBlank())) {
                        existing.setAvatarUrl(photoUrl);
                        userRepository.save(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> {
                    String candidateUsername = (username != null && !username.isBlank()) ? username.trim() : "tg_" + telegramId;
                    if (userRepository.existsByUsername(candidateUsername)) {
                        candidateUsername = "tg_" + telegramId;
                    }
                    User newUser = new User();
                    newUser.setTelegramId(telegramId);
                    newUser.setFullName(firstName != null && !firstName.isBlank() ? firstName : "Foydalanuvchi");
                    newUser.setUsername(candidateUsername);
                    newUser.setRole(Role.ROLE_USER);
                    newUser.setAuthProvider("TELEGRAM");
                    newUser.setAvatarUrl(photoUrl);
                    newUser.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));
                    return userRepository.save(newUser);
                });
    }

    // 5. Profil ma'lumotlarini (ism, avatar rasmi va parol) yangilash
    @Transactional
    public AuthResponse updateProfile(Long userId, UpdateProfileRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Foydalanuvchi topilmadi: " + userId));

        if (req.fullName() != null && !req.fullName().isBlank()) {
            user.setFullName(req.fullName().trim());
        }
        if (req.avatarUrl() != null && !req.avatarUrl().isBlank()) {
            user.setAvatarUrl(req.avatarUrl().trim());
        }

        // Parolni o'zgartirish
        if (req.newPassword() != null && !req.newPassword().isBlank()) {
            String newPwd = req.newPassword().trim();
            if (newPwd.length() < 4) {
                throw new IllegalArgumentException("Yangi parol kamida 4 ta belgidan iborat bo'lishi shart!");
            }
            // Agar foydalanuvchida eski parol mavjud bo'lsa, uni tekshiramiz
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                if (req.oldPassword() == null || req.oldPassword().isBlank() || !passwordEncoder.matches(req.oldPassword(), user.getPassword())) {
                    throw new IllegalArgumentException("Eski parol noto'g'ri kiritildi!");
                }
            }
            user.setPassword(passwordEncoder.encode(newPwd));
        }

        userRepository.save(user);
        return buildResponse(user);
    }

    // 6. Profil ma'lumotlarini olish
    public AuthResponse getProfile(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Foydalanuvchi topilmadi: " + userId));
        return buildResponse(user);
    }

    private AuthResponse buildResponse(User user) {
        return new AuthResponse(
                user.getId(),
                null,
                "Session",
                user.getUsername(),
                user.getPhoneNumber() != null ? user.getPhoneNumber() : user.getUsername(),
                user.getFullName(),
                user.getRole().name(),
                user.getAvatarUrl()
        );
    }
}