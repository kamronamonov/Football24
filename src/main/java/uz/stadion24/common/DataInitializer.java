package uz.stadion24.common;

import com.stadion24.auth.entity.Role;
import com.stadion24.auth.entity.User;
import com.stadion24.auth.repository.UserRepository;
import com.stadion24.stadium.repository.OwnerWalletRepository;
import com.stadion24.stadium.repository.StadiumRepository;
import com.stadion24.stadium.repository.StadiumSlotRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StadiumRepository stadiumRepository;
    private final StadiumSlotRepository slotRepository;
    private final OwnerWalletRepository ownerWalletRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository,
                           StadiumRepository stadiumRepository,
                           StadiumSlotRepository slotRepository,
                           OwnerWalletRepository ownerWalletRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.stadiumRepository = stadiumRepository;
        this.slotRepository = slotRepository;
        this.ownerWalletRepository = ownerWalletRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Faqat Bosh Administrator (Admin) mavjud bo'lishi ta'minlanadi
        userRepository.findByUsername("admin").orElseGet(() -> {
            User a = new User("Platforma Administratori", "admin", passwordEncoder.encode("admin"), Role.ROLE_ADMIN, "LOCAL");
            a.setTelegramId(3003L);
            return userRepository.save(a);
        });
    }
}
