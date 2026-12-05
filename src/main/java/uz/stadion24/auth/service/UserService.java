package uz.stadion24.auth.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.repository.UserRepository;
import uz.stadion24.auth.security.UserPrincipal;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserPrincipal update(long userId, String fullName, String avatarUrl, String oldPassword, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("Foydalanuvchi topilmadi: " + userId));

        if (fullName != null && !fullName.isBlank()) {
            user.setFullName(fullName.trim());
        }
        if (avatarUrl != null && !avatarUrl.isBlank()) {
            user.setAvatarUrl(avatarUrl.trim());
        }
        if (newPassword != null && !newPassword.isBlank()) {
            String newPwd = newPassword.trim();
            if (newPwd.length() < 4) {
                throw new IllegalArgumentException("Yangi parol kamida 4 ta belgidan iborat bo'lishi shart!");
            }
            if (user.getPassword() != null && !user.getPassword().isBlank()) {
                if (oldPassword == null || oldPassword.isBlank()
                        || !passwordEncoder.matches(oldPassword, user.getPassword())) {
                    throw new IllegalArgumentException("Eski parol noto'g'ri kiritildi!");
                }
            }
            user.setPassword(passwordEncoder.encode(newPwd));
        }

        return UserPrincipal.from(userRepository.save(user));
    }
}
