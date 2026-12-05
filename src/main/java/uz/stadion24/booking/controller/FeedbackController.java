package uz.stadion24.booking.controller;

import com.stadion24.booking.entity.Booking;
import com.stadion24.booking.entity.GameFeedback;
import com.stadion24.booking.repository.BookingRepository;
import com.stadion24.booking.repository.GameFeedbackRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/feedbacks")
public class FeedbackController {

    private final GameFeedbackRepository feedbackRepository;
    private final BookingRepository bookingRepository;

    public FeedbackController(GameFeedbackRepository feedbackRepository,
                              BookingRepository bookingRepository) {
        this.feedbackRepository = feedbackRepository;
        this.bookingRepository = bookingRepository;
    }

    public record FeedbackRequest(
            Long bookingId,
            Long userId,
            Boolean isSuccessful,
            Integer rating,
            String comment,
            String contactPhone
    ) {}

    @PostMapping
    public ResponseEntity<?> submitFeedback(@RequestBody FeedbackRequest req) {
        if (req.bookingId() == null || req.isSuccessful() == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Ma'lumotlar to'liq emas!"));
        }

        Booking booking = bookingRepository.findById(req.bookingId())
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi!"));

        if (Boolean.FALSE.equals(req.isSuccessful())) {
            if (req.contactPhone() == null || req.contactPhone().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Muammoni hal qilish uchun telefon raqam kiritish majburiy!"));
            }
        }

        Long finalUserId = req.userId() != null ? req.userId() : booking.getUserId();

        GameFeedback feedback = new GameFeedback(
                req.bookingId(),
                finalUserId,
                booking.getStadiumId(),
                req.isSuccessful(),
                req.rating(),
                req.comment(),
                req.contactPhone()
        );

        GameFeedback saved = feedbackRepository.save(feedback);

        // Booking ustiga belgilaymizki, feedback yuborilgan
        booking.setFeedbackSubmitted(true);
        bookingRepository.save(booking);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "message", req.isSuccessful() ? "Bahoyingiz uchun tashakkur!" : "Biz sizga yaqin orada aloqaga chiqamiz!",
                "feedback", saved
        ));
    }

    @GetMapping("/my")
    public ResponseEntity<List<GameFeedback>> getMyFeedbacks(@RequestParam Long userId) {
        return ResponseEntity.ok(feedbackRepository.findAllByUserId(userId));
    }
}
