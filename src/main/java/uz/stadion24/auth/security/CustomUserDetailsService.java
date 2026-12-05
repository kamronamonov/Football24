package uz.stadion24.auth.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.repository.UserRepository;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String rawInput) throws UsernameNotFoundException {
        if (rawInput == null || rawInput.isBlank()) {
            throw new UsernameNotFoundException("Login yoki telefon kiritilmadi");
        }
        String raw = rawInput.trim();
        String cleanedPhone = raw.replaceAll("[\\s\\-()]", "");
        if (cleanedPhone.startsWith("998") && !cleanedPhone.startsWith("+")) {
            cleanedPhone = "+" + cleanedPhone;
        }
        final String phoneSearch = cleanedPhone;

        User user = userRepository.findByPhoneNumber(phoneSearch)
                .or(() -> userRepository.findByUsername(raw))
                .or(() -> userRepository.findByUsername(phoneSearch))
                .orElseThrow(() -> new UsernameNotFoundException("Foydalanuvchi topilmadi: " + raw));

        return UserPrincipal.from(user);
    }
}
