package uz.stadion24.auth.security;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import uz.stadion24.auth.entity.Role;
import uz.stadion24.auth.entity.User;

import java.io.Serial;
import java.util.Collection;
import java.util.List;

public class UserPrincipal implements UserDetails {

    @Serial
    private static final long serialVersionUID = 1L;

    private final Long id;
    private final String username;
    private final String password;
    private String fullName;
    private String phoneNumber;
    private String avatarUrl;
    private final Role role;
    private final Long telegramId;

    public UserPrincipal(Long id, String username, String password, String fullName,
                         String phoneNumber, String avatarUrl, Role role, Long telegramId) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.avatarUrl = avatarUrl;
        this.role = role;
        this.telegramId = telegramId;
    }

    public static UserPrincipal from(User user) {
        return new UserPrincipal(
                user.getId(),
                user.getUsername(),
                user.getPassword(),
                user.getFullName(),
                user.getPhoneNumber(),
                user.getAvatarUrl(),
                user.getRole(),
                user.getTelegramId()
        );
    }

    public Long id() { return id; }
    public Long getId() { return id; }
    public String fullName() { return fullName; }
    public String getFullName() { return fullName; }
    public String phoneNumber() { return phoneNumber; }
    public String getPhoneNumber() { return phoneNumber; }
    public String avatarUrl() { return avatarUrl; }
    public String getAvatarUrl() { return avatarUrl; }
    public Role getRole() { return role; }
    public Long getTelegramId() { return telegramId; }

    public void updateProfileInfo(String fullName, String avatarUrl) {
        if (fullName != null && !fullName.isBlank()) {
            this.fullName = fullName;
        }
        if (avatarUrl != null && !avatarUrl.isBlank()) {
            this.avatarUrl = avatarUrl;
        }
    }

    public boolean isAdmin() {
        return role == Role.ROLE_ADMIN;
    }

    public boolean isOwner() {
        return role == Role.ROLE_STADIUM_OWNER;
    }

    public boolean isPrivileged() {
        return isAdmin() || isOwner();
    }

    public String roleLabel() {
        return switch (role) {
            case ROLE_ADMIN -> "admin";
            case ROLE_STADIUM_OWNER -> "Maydon egasi";
            default -> "User";
        };
    }

    public String phoneOr(String fallback) {
        return (phoneNumber != null && !phoneNumber.isBlank()) ? phoneNumber : fallback;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority(role.name()));
    }

    @Override
    public String getPassword() {
        return password;
    }

    @Override
    public String getUsername() {
        return username;
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
