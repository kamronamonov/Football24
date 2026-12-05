package uz.stadion24.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.security.UserPrincipal;
import uz.stadion24.auth.service.AuthService;
import uz.stadion24.auth.util.TelegramAuthValidator;

import java.util.Map;

@Controller
public class WebAuthController {

    private final AuthService authService;
    private final TelegramAuthValidator telegramAuthValidator;
    private final SecurityContextRepository securityContextRepository;

    public WebAuthController(AuthService authService,
                             TelegramAuthValidator telegramAuthValidator,
                             SecurityContextRepository securityContextRepository) {
        this.authService = authService;
        this.telegramAuthValidator = telegramAuthValidator;
        this.securityContextRepository = securityContextRepository;
    }

    @GetMapping("/login")
    public String login(@AuthenticationPrincipal UserPrincipal user) {
        if (user != null) {
            return "redirect:/";
        }
        return "login";
    }

    @PostMapping("/register")
    public String register(@RequestParam String fullName,
                           @RequestParam String username,
                           @RequestParam String phoneNumber,
                           @RequestParam String password,
                           Model model,
                           HttpServletRequest request,
                           HttpServletResponse response) {
        try {
            User user = authService.registerWebUser(fullName, username, phoneNumber, password);
            authenticateIntoSession(UserPrincipal.from(user), request, response);
            return "redirect:/";
        } catch (IllegalArgumentException e) {
            model.addAttribute("regError", e.getMessage());
            model.addAttribute("showReg", true);
            return "login";
        }
    }

    @PostMapping("/auth/telegram")
    @ResponseBody
    public ResponseEntity<?> telegramAuth(@RequestBody(required = false) Map<String, String> payload,
                                          HttpServletRequest request,
                                          HttpServletResponse response) {
        String initData = payload != null ? payload.get("initData") : null;
        if (initData == null || initData.isBlank() || !telegramAuthValidator.validate(initData)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid Telegram initData"));
        }

        User user = authService.authenticateTelegramUser(initData);
        authenticateIntoSession(UserPrincipal.from(user), request, response);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    private void authenticateIntoSession(UserPrincipal principal,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        request.getSession(true);
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, null, principal.getAuthorities()));
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, request, response);
    }
}
