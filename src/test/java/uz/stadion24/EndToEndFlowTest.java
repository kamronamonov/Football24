package uz.stadion24;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import uz.stadion24.auth.entity.User;
import uz.stadion24.auth.repository.UserRepository;
import uz.stadion24.booking.entity.Booking;
import uz.stadion24.booking.entity.StadiumSlot;
import uz.stadion24.booking.repository.BookingRepository;
import uz.stadion24.booking.service.BookingService;
import uz.stadion24.stadium.entity.Stadium;
import uz.stadion24.stadium.repository.OwnerWalletRepository;
import uz.stadion24.stadium.repository.PayoutRequestRepository;
import uz.stadion24.stadium.repository.StadiumRepository;
import uz.stadion24.stadium.repository.StadiumSlotRepository;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EndToEndFlowTest {

    @LocalServerPort
    int port;

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired UserRepository userRepository;
    @Autowired StadiumRepository stadiumRepository;
    @Autowired StadiumSlotRepository slotRepository;
    @Autowired BookingRepository bookingRepository;
    @Autowired BookingService bookingService;
    @Autowired OwnerWalletRepository walletRepository;
    @Autowired PayoutRequestRepository payoutRepository;

    @Value("${telegram.bot.token}")
    String botToken;

    private byte[] createSamplePng() throws Exception {
        BufferedImage img = new BufferedImage(100, 80, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(img, "png", baos);
        return baos.toByteArray();
    }

    private String buildValidInitData(long tgId, String firstName, String username) throws Exception {
        String userJson = objectMapper.writeValueAsString(Map.of(
                "id", tgId,
                "first_name", firstName,
                "username", username
        ));
        Map<String, String> params = new TreeMap<>();
        params.put("auth_date", String.valueOf(System.currentTimeMillis() / 1000));
        params.put("query_id", "AAHdF6IQAAAAAN0XohDhrOrc");
        params.put("user", userJson);

        StringBuilder dataCheck = new StringBuilder();
        StringBuilder rawQuery = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (!dataCheck.isEmpty()) {
                dataCheck.append("\n");
                rawQuery.append("&");
            }
            dataCheck.append(e.getKey()).append("=").append(e.getValue());
            rawQuery.append(URLEncoder.encode(e.getKey(), StandardCharsets.UTF_8))
                    .append("=")
                    .append(URLEncoder.encode(e.getValue(), StandardCharsets.UTF_8));
        }

        Mac secretMac = Mac.getInstance("HmacSHA256");
        secretMac.init(new SecretKeySpec("WebAppData".getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] secret = secretMac.doFinal(botToken.getBytes(StandardCharsets.UTF_8));

        Mac dataMac = Mac.getInstance("HmacSHA256");
        dataMac.init(new SecretKeySpec(secret, "HmacSHA256"));
        byte[] hashBytes = dataMac.doFinal(dataCheck.toString().getBytes(StandardCharsets.UTF_8));

        StringBuilder hex = new StringBuilder();
        for (byte b : hashBytes) hex.append(String.format("%02x", b));

        return rawQuery + "&hash=" + hex;
    }

    private MockHttpSession loginAs(String username, String password) throws Exception {
        MvcResult res = mvc.perform(post("/login")
                        .with(csrf())
                        .param("username", username)
                        .param("password", password))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();
        return (MockHttpSession) res.getRequest().getSession(false);
    }

    @Test
    void fullAuthUserOwnerAdminAndUploadFlows() throws Exception {
        // 1. Unauthenticated redirect + /login + /app.js accessible
        mvc.perform(get("/"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrlPattern("**/login"));

        mvc.perform(get("/login"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("STADION24")))
                .andExpect(content().string(containsString("_csrf")));

        mvc.perform(get("/app.js"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("htmx:configRequest")));

        // 2. Register user & check session + logout + login with phone
        MvcResult regRes = mvc.perform(post("/register")
                        .with(csrf())
                        .param("fullName", "Ali Valiyev")
                        .param("username", "ali_user")
                        .param("phoneNumber", "+998901112233")
                        .param("password", "pass1234"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"))
                .andReturn();

        MockHttpSession userSession = (MockHttpSession) regRes.getRequest().getSession(false);
        assertThat(userSession).isNotNull();

        mvc.perform(get("/").session(userSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ali Valiyev")));

        // Logout invalidates session
        mvc.perform(post("/logout").session(userSession).with(csrf()))
                .andExpect(status().is3xxRedirection());

        // Login with +998 phone number
        userSession = loginAs("+998901112233", "pass1234");

        // Regular user cannot access /admin or /owner
        mvc.perform(get("/admin/payouts").session(userSession))
                .andExpect(status().isForbidden());
        mvc.perform(get("/owner/stadiums").session(userSession))
                .andExpect(status().isForbidden());

        // 3. Telegram WebApp /auth/telegram invalid + valid HMAC-SHA256
        mvc.perform(post("/auth/telegram")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"initData\":\"user=%7B%22id%22%3A99%7D&hash=bad\"}"))
                .andExpect(status().isUnauthorized());

        String validInitData = buildValidInitData(777888L, "TG User", "tg_tester");
        MvcResult tgRes = mvc.perform(post("/auth/telegram")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("initData", validInitData))))
                .andExpect(status().isOk())
                .andReturn();
        MockHttpSession tgSession = (MockHttpSession) tgRes.getRequest().getSession(false);
        assertThat(tgSession).isNotNull();
        mvc.perform(get("/").session(tgSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("TG User")));

        // 4. Admin creates an Owner
        MockHttpSession adminSession = loginAs("admin", "admin");
        mvc.perform(get("/").session(adminSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Admin")));

        mvc.perform(post("/admin/owners")
                        .session(adminSession)
                        .with(csrf())
                        .param("fullName", "Sardor Egasi")
                        .param("phoneNumber", "+998907778899")
                        .param("username", "owner1")
                        .param("password", "owner123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Sardor Egasi")));

        // 5. Owner adds stadium with image upload, edits via PUT multipart, generates slots
        MockHttpSession ownerSession = loginAs("owner1", "owner123");
        byte[] png = createSamplePng();
        MockMultipartFile stadiumImg = new MockMultipartFile("image", "field.png", "image/png", png);

        mvc.perform(multipart("/owner/stadiums")
                        .file(stadiumImg)
                        .session(ownerSession)
                        .with(csrf())
                        .param("name", "Bunyodkor Arena")
                        .param("address", "Chilonzor 12")
                        .param("hourlyPrice", "200000")
                        .param("depositPercent", "30")
                        .param("latitude", "41.2825")
                        .param("longitude", "69.2135"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bunyodkor Arena")));

        User ownerUser = userRepository.findByUsername("owner1").orElseThrow();
        List<Stadium> ownerStadiums = stadiumRepository.findAllByOwnerId(ownerUser.getId());
        assertThat(ownerStadiums).hasSize(1);
        Stadium stadium = ownerStadiums.get(0);
        assertThat(stadium.getImageUrl()).startsWith("/uploads/stadiums/");

        // Verify uploaded file is served via /uploads/**
        mvc.perform(get(stadium.getImageUrl()).session(ownerSession))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.IMAGE_JPEG));

        // Verify PUT /owner/stadiums/{id} with MultipartFile via MockMvc AND real HTTP Tomcat port
        MockMultipartFile stadiumImg2 = new MockMultipartFile("image", "field2.png", "image/png", png);
        mvc.perform(multipart(HttpMethod.PUT, "/owner/stadiums/" + stadium.getId())
                        .file(stadiumImg2)
                        .session(ownerSession)
                        .with(csrf())
                        .param("name", "Bunyodkor Arena Pro")
                        .param("hourlyPrice", "200000")
                        .param("depositPercent", "30"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bunyodkor Arena Pro")));

        // Also test real HTTP PUT multipart on embedded Tomcat (checks allowCasualMultipartParsing!)
        RestTemplate rt = new RestTemplate();
        HttpHeaders loginGetHeaders = new HttpHeaders();
        ResponseEntity<String> loginPage = rt.getForEntity("http://localhost:" + port + "/login", String.class);
        List<String> cookies = loginPage.getHeaders().get(HttpHeaders.SET_COOKIE);
        String bodyHtml = loginPage.getBody();
        String csrfVal = bodyHtml.split("name=\"_csrf\" content=\"")[1].split("\"")[0];

        HttpHeaders formHeaders = new HttpHeaders();
        formHeaders.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        if (cookies != null) formHeaders.put(HttpHeaders.COOKIE, cookies);
        MultiValueMap<String, String> loginParams = new LinkedMultiValueMap<>();
        loginParams.add("_csrf", csrfVal);
        loginParams.add("username", "owner1");
        loginParams.add("password", "owner123");
        ResponseEntity<String> loggedIn = rt.postForEntity("http://localhost:" + port + "/login",
                new HttpEntity<>(loginParams, formHeaders), String.class);
        List<String> authCookies = loggedIn.getHeaders().get(HttpHeaders.SET_COOKIE);

        ResponseEntity<String> indexPage = rt.exchange("http://localhost:" + port + "/",
                HttpMethod.GET,
                new HttpEntity<>(new HttpHeaders() {{ put(HttpHeaders.COOKIE, authCookies); }}),
                String.class);
        String authCsrf = indexPage.getBody().split("name=\"_csrf\" content=\"")[1].split("\"")[0];

        HttpHeaders putHeaders = new HttpHeaders();
        putHeaders.setContentType(MediaType.MULTIPART_FORM_DATA);
        putHeaders.put(HttpHeaders.COOKIE, authCookies);
        putHeaders.add("X-CSRF-TOKEN", authCsrf);
        MultiValueMap<String, Object> putBody = new LinkedMultiValueMap<>();
        putBody.add("name", "Bunyodkor Tomcat PUT");
        putBody.add("hourlyPrice", "200000");
        putBody.add("depositPercent", "30");
        putBody.add("image", new ByteArrayResource(png) {
            @Override public String getFilename() { return "tomcat.png"; }
        });
        ResponseEntity<String> putRes = rt.exchange(
                "http://localhost:" + port + "/owner/stadiums/" + stadium.getId(),
                HttpMethod.PUT,
                new HttpEntity<>(putBody, putHeaders),
                String.class);
        assertThat(putRes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(putRes.getBody()).contains("Bunyodkor Tomcat PUT");

        // Owner generates slots for tomorrow
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        mvc.perform(post("/owner/slots/generate")
                        .session(ownerSession)
                        .with(csrf())
                        .param("stadiumId", String.valueOf(stadium.getId()))
                        .param("date", tomorrow.toString())
                        .param("startTime", "18:00")
                        .param("endTime", "20:00")
                        .param("durationMinutes", "60"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("18:00 - 19:00")))
                .andExpect(content().string(containsString("19:00 - 20:00")));

        List<StadiumSlot> slots = slotRepository.findAllByStadiumIdAndStartTimeBetween(
                stadium.getId(), tomorrow.atStartOfDay(), tomorrow.atTime(23, 59));
        assertThat(slots).hasSize(2);
        Long slot1Id = slots.get(0).getId();

        // 6. User flow: browse, location, slots, reserve, timer, cancel, re-reserve, pay, feedback, profile
        mvc.perform(get("/tab/stadiums").session(userSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Bunyodkor Tomcat PUT")));

        mvc.perform(post("/location").session(userSession).with(csrf())
                        .param("lat", "41.3111").param("lon", "69.2797").param("address", "Markaz"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Markaz")));

        mvc.perform(get("/stadiums/" + stadium.getId() + "/slots")
                        .session(userSession)
                        .param("date", tomorrow.toString()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("18:00 - 19:00")));

        mvc.perform(get("/m/book/" + slot1Id).session(userSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("60 000 so")));

        // Reserve -> PENDING 10-min hold
        mvc.perform(post("/bookings/reserve/" + slot1Id).session(userSession).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Muzlatilgan vaqt")));

        Booking heldBooking = bookingRepository.findBySlotId(slot1Id).orElseThrow();
        assertThat(heldBooking.getStatus()).isEqualTo("PENDING");

        mvc.perform(get("/bookings/" + heldBooking.getId() + "/timer").session(userSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("font-mono")));

        // User cannot pay with CASH (only owner/admin can)
        mvc.perform(post("/payments/" + heldBooking.getId() + "/CASH").session(userSession).with(csrf()))
                .andExpect(status().isForbidden());

        // User can init PAYME -> HX-Redirect
        mvc.perform(post("/payments/" + heldBooking.getId() + "/PAYME").session(userSession).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(header().exists("HX-Redirect"));

        // Cancel & re-reserve & simulate successful payment
        mvc.perform(post("/bookings/" + heldBooking.getId() + "/cancel").session(userSession).with(csrf()))
                .andExpect(status().isOk());
        assertThat(slotRepository.findById(slot1Id).orElseThrow().getStatus()).isEqualTo("FREE");

        mvc.perform(post("/bookings/reserve/" + slot1Id).session(userSession).with(csrf()))
                .andExpect(status().isOk());
        Booking activeBooking = bookingRepository.findAllByUserId(
                        userRepository.findByUsername("ali_user").orElseThrow().getId())
                .stream().filter(b -> "PENDING".equals(b.getStatus())).findFirst().orElseThrow();

        bookingService.processSuccessfulPayment(activeBooking.getId());

        // User submits feedback
        mvc.perform(post("/feedbacks/" + activeBooking.getId())
                        .session(userSession)
                        .with(csrf())
                        .param("ok", "true")
                        .param("rating", "5")
                        .param("comment", "Zo'r maydon!"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Fikr qoldirilgan")));

        // User updates profile with avatar via PUT /profile
        MockMultipartFile avatarFile = new MockMultipartFile("avatar", "avatar.png", "image/png", png);
        mvc.perform(multipart(HttpMethod.PUT, "/profile")
                        .file(avatarFile)
                        .session(userSession)
                        .with(csrf())
                        .param("fullName", "Ali Updated"))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Trigger", containsString("Profil saqlandi")));

        mvc.perform(get("/tab/profile").session(userSession))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Ali Updated")))
                .andExpect(content().string(containsString("/uploads/avatars/")));

        // 7. Owner completes game (60,000 - 30,000 commission = 30,000 balance) & requests payout
        mvc.perform(post("/owner/bookings/" + activeBooking.getId() + "/complete")
                        .session(ownerSession)
                        .with(csrf()))
                .andExpect(status().isOk());

        assertThat(walletRepository.findByOwnerId(ownerUser.getId()).orElseThrow().getBalance().longValue())
                .isEqualTo(30000L);

        mvc.perform(post("/owner/payout")
                        .session(ownerSession)
                        .with(csrf())
                        .param("cardNumber", "8600 1111 2222 3333")
                        .param("amount", "30000"))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Trigger", containsString("walletChanged")));

        Long payoutId = payoutRepository.findAllByOwnerId(ownerUser.getId()).get(0).getId();

        // 8. Admin views all tabs, approves payout, withdraws commission
        for (String sub : List.of("stats", "payouts", "feedbacks", "ratings", "users", "owners", "games", "stadiums", "slots")) {
            mvc.perform(get("/admin/" + sub).session(adminSession))
                    .andExpect(status().isOk());
        }

        mvc.perform(post("/admin/payouts/" + payoutId + "/approve")
                        .session(adminSession)
                        .with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tasdiqlangan")));

        mvc.perform(post("/admin/commission/withdraw")
                        .session(adminSession)
                        .with(csrf())
                        .param("amount", "30000")
                        .param("note", "Test yechish"))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Trigger", containsString("statsChanged")));

        // Verify expired timer frees slot
        Long slot2Id = slots.get(1).getId();
        mvc.perform(post("/bookings/reserve/" + slot2Id).session(userSession).with(csrf()))
                .andExpect(status().isOk());
        Booking expBooking = bookingRepository.findBySlotId(slot2Id).orElseThrow();
        expBooking.setCreatedAt(LocalDateTime.now().minusMinutes(11));
        bookingRepository.save(expBooking);

        mvc.perform(get("/bookings/" + expBooking.getId() + "/timer").session(userSession))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Refresh", "true"));
        assertThat(slotRepository.findById(slot2Id).orElseThrow().getStatus()).isEqualTo("FREE");

        // 9. Verify all remaining modals, owner cash booking, slot delete, payout reject refund, and IDOR checks
        mvc.perform(get("/m/location").session(userSession)).andExpect(status().isOk());
        mvc.perform(get("/tab/owner").session(ownerSession)).andExpect(status().isOk());
        mvc.perform(get("/owner/wallet").session(ownerSession)).andExpect(status().isOk());
        mvc.perform(get("/owner/add").session(ownerSession)).andExpect(status().isOk());
        mvc.perform(get("/owner/slots").session(ownerSession)).andExpect(status().isOk());
        mvc.perform(get("/owner/bookings").session(ownerSession)).andExpect(status().isOk());
        mvc.perform(get("/m/stadium/" + stadium.getId()).session(ownerSession)).andExpect(status().isOk());
        mvc.perform(get("/m/payout").session(ownerSession)).andExpect(status().isOk());

        // Owner books slot2 via CASH and deletes an extra generated slot
        mvc.perform(post("/owner/slots/" + slot2Id + "/cash").session(ownerSession).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(header().string("HX-Trigger", containsString("walletChanged")));

        LocalDate dayAfter = tomorrow.plusDays(1);
        mvc.perform(post("/admin/slots/generate").session(adminSession).with(csrf())
                        .param("stadiumId", String.valueOf(stadium.getId()))
                        .param("date", dayAfter.toString())
                        .param("startHour", "10")
                        .param("endHour", "11"))
                .andExpect(status().isOk());
        Long extraSlotId = slotRepository.findAllByStadiumIdAndStartTimeBetween(
                stadium.getId(), dayAfter.atStartOfDay(), dayAfter.atTime(23, 59)).get(0).getId();

        // Cross-user IDOR check: regular user cannot delete owner's slot or edit owner's stadium
        mvc.perform(delete("/owner/slots/" + extraSlotId).session(userSession).with(csrf()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/m/stadium/" + stadium.getId()).session(userSession))
                .andExpect(status().isForbidden());
        mvc.perform(get("/m/pay/" + activeBooking.getId()).session(tgSession))
                .andExpect(status().isForbidden());

        // Owner deletes free extra slot
        mvc.perform(delete("/owner/slots/" + extraSlotId).session(ownerSession).with(csrf()))
                .andExpect(status().isOk());

        // Admin views modals & manages owner wallet + payout reject refund
        mvc.perform(get("/tab/admin").session(adminSession)).andExpect(status().isOk());
        mvc.perform(get("/m/owner-new").session(adminSession)).andExpect(status().isOk());
        mvc.perform(get("/m/commission").session(adminSession)).andExpect(status().isOk());
        mvc.perform(get("/m/wallet/" + ownerUser.getId() + "/deposit").session(adminSession)).andExpect(status().isOk());
        mvc.perform(get("/m/wallet/" + ownerUser.getId() + "/withdraw").session(adminSession)).andExpect(status().isOk());

        mvc.perform(post("/admin/owners/" + ownerUser.getId() + "/wallet/deposit")
                        .session(adminSession).with(csrf())
                        .param("amount", "50000").param("note", "Bonus"))
                .andExpect(status().isOk());
        mvc.perform(post("/owner/payout")
                        .session(ownerSession).with(csrf())
                        .param("cardNumber", "8600111122223333").param("amount", "50000"))
                .andExpect(status().isOk());
        Long rejectPayoutId = payoutRepository.findAllByOwnerId(ownerUser.getId()).stream()
                .filter(p -> "PENDING".equals(p.getStatus())).findFirst().orElseThrow().getId();
        mvc.perform(post("/admin/payouts/" + rejectPayoutId + "/reject").session(adminSession).with(csrf()))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Rad etilgan")));
        assertThat(walletRepository.findByOwnerId(ownerUser.getId()).orElseThrow().getBalance().longValue())
                .isEqualTo(50000L);

        mvc.perform(post("/admin/owners/" + ownerUser.getId() + "/freeze")
                        .session(adminSession).with(csrf()).param("freeze", "true"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("MUZLATILGAN")));
        mvc.perform(post("/admin/stadiums/" + stadium.getId() + "/activate")
                        .session(adminSession).with(csrf()).param("active", "false"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Tasdiqlash")));
    }
}
