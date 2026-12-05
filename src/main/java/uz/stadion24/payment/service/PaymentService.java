package uz.stadion24.payment.service;

import uz.stadion24.booking.entity.Booking;
import uz.stadion24.booking.repository.BookingRepository;
import uz.stadion24.booking.service.BookingService;
import uz.stadion24.payment.dto.PaymentDtos.*;
import uz.stadion24.payment.entity.Payment;
import uz.stadion24.payment.entity.PaymentProvider;
import uz.stadion24.payment.entity.PaymentStatus;
import uz.stadion24.payment.repository.PaymentRepository;
import uz.stadion24.stadium.entity.Stadium;
import uz.stadion24.stadium.repository.StadiumRepository;
import uz.stadion24.web.ViewModels.PayInitResult;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final StadiumRepository stadiumRepository;

    @Value("${application.payment.click.service-id:12345}")
    private String clickServiceId;

    @Value("${application.payment.click.merchant-id:67890}")
    private String clickMerchantId;

    @Value("${application.payment.click.secret-key:}")
    private String clickSecretKey;

    @Value("${application.payment.payme.merchant-id:test_merchant_id}")
    private String paymeMerchantId;

    public PaymentService(PaymentRepository paymentRepository,
                          BookingRepository bookingRepository,
                          BookingService bookingService,
                          StadiumRepository stadiumRepository) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.stadiumRepository = stadiumRepository;
    }

    @Transactional
    public PayInitResult init(long bookingId, String providerName, long actorUserId, boolean isPrivileged, boolean isAdmin) {
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + bookingId));

        boolean isBookingOwner = booking.getUserId().equals(actorUserId);
        boolean isStadiumOwner = stadiumRepository.findById(booking.getStadiumId())
                .map(Stadium::getOwnerId)
                .map(oid -> oid.equals(actorUserId))
                .orElse(false);

        if (!isAdmin && !isBookingOwner && !isStadiumOwner) {
            throw new AccessDeniedException("Ushbu to'lovni amalga oshirishga ruxsatingiz yo'q!");
        }

        PaymentProvider provider = PaymentProvider.valueOf(providerName.trim().toUpperCase());
        if (provider == PaymentProvider.CASH && !isPrivileged) {
            throw new AccessDeniedException("Naqd to'lov faqat maydon egasi yoki admin uchun!");
        }

        InitPaymentResponse res = initPayment(new InitPaymentRequest(bookingId, provider));
        return new PayInitResult(provider == PaymentProvider.CASH ? null : res.paymentUrl());
    }

    // 1. To'lovni boshlash (Init Payment)
    @Transactional
    public InitPaymentResponse initPayment(InitPaymentRequest request) {
        Booking booking = bookingRepository.findById(request.bookingId())
                .orElseThrow(() -> new IllegalArgumentException("Bron topilmadi: " + request.bookingId()));

        BigDecimal depositAmount = booking.getDepositAmount() != null
                ? booking.getDepositAmount()
                : BigDecimal.valueOf(50000);

        Payment payment = new Payment(request.bookingId(), depositAmount, request.provider());

        if (request.provider() == PaymentProvider.CASH) {
            payment.setStatus(PaymentStatus.PAID);
            payment.setTransactionId("CASH-" + System.currentTimeMillis());
            paymentRepository.save(payment);

            bookingService.processSuccessfulPayment(payment.getBookingId());

            return new InitPaymentResponse(
                    payment.getId(),
                    payment.getBookingId(),
                    payment.getAmount(),
                    "CASH_SUCCESS"
            );
        }

        paymentRepository.save(payment);

        String paymentUrl = generatePaymentUrl(payment);

        return new InitPaymentResponse(
                payment.getId(),
                payment.getBookingId(),
                payment.getAmount(),
                paymentUrl
        );
    }

    // 2. Click Webhook qayta ishlash (Prepare va Complete fazalari)
    @Transactional
    public ClickWebhookResponse handleClickWebhook(ClickWebhookRequest req) {
        // 1. Imzo tekshiruvi (MD5 sign check)
        if (clickSecretKey != null && !clickSecretKey.isBlank() && !"YOUR_CLICK_SECRET_KEY".equals(clickSecretKey)) {
            String expectedSign;
            if (req.action() != null && req.action() == 1) {
                String prepareId = req.merchant_trans_id(); // yoki merchant_prepare_id
                expectedSign = org.springframework.util.DigestUtils.md5DigestAsHex((
                        req.click_trans_id() + "" +
                        req.service_id() + "" +
                        clickSecretKey + "" +
                        req.merchant_trans_id() + "" +
                        prepareId + "" +
                        req.amount() + "" +
                        req.action() + "" +
                        req.sign_time()
                ).getBytes(StandardCharsets.UTF_8));
            } else {
                expectedSign = org.springframework.util.DigestUtils.md5DigestAsHex((
                        req.click_trans_id() + "" +
                        req.service_id() + "" +
                        clickSecretKey + "" +
                        req.merchant_trans_id() + "" +
                        req.amount() + "" +
                        req.action() + "" +
                        req.sign_time()
                ).getBytes(StandardCharsets.UTF_8));
            }
            if (req.sign_string() != null && !req.sign_string().equalsIgnoreCase(expectedSign)) {
                return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), null, -1, "SIGN CHECK FAILED");
            }
        }

        Long paymentId;
        try {
            paymentId = Long.parseLong(req.merchant_trans_id());
        } catch (Exception e) {
            return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), null, -5, "User/Order not found");
        }

        Payment payment = paymentRepository.findById(paymentId).orElse(null);
        if (payment == null) {
            return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), null, -5, "User/Order not found");
        }

        Booking booking = bookingRepository.findById(payment.getBookingId()).orElse(null);
        if (booking == null) {
            return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), null, -5, "Booking not found");
        }

        // Summani tekshirish
        if (req.amount() != null && req.amount().compareTo(payment.getAmount()) != 0) {
            return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), null, -2, "Incorrect parameter amount");
        }

        // Action 0: Prepare bosqichi
        if (req.action() != null && req.action() == 0) {
            return new ClickWebhookResponse(
                    req.click_trans_id(),
                    req.merchant_trans_id(),
                    payment.getId(),
                    0,
                    "Success"
            );
        }

        // Action 1: Complete bosqichi
        if (req.action() != null && req.action() == 1) {
            if (payment.getStatus() == PaymentStatus.PAID) {
                return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), payment.getId(), 0, "Already paid");
            }

            payment.setTransactionId(String.valueOf(req.click_trans_id()));
            payment.setStatus(PaymentStatus.PAID);
            paymentRepository.save(payment);

            // Booking holatini CONFIRMED ga o'tkazish va egasining hamyoniga zakladni muzlatish
            bookingService.processSuccessfulPayment(payment.getBookingId());

            return new ClickWebhookResponse(
                    req.click_trans_id(),
                    req.merchant_trans_id(),
                    payment.getId(),
                    0,
                    "Success"
            );
        }

        return new ClickWebhookResponse(req.click_trans_id(), req.merchant_trans_id(), null, -3, "Action not found");
    }

    private String generatePaymentUrl(Payment payment) {
        if (payment.getProvider() == PaymentProvider.CLICK) {
            return String.format(
                    "https://my.click.uz/services/pay?service_id=%s&merchant_id=%s&amount=%s&transaction_param=%s",
                    clickServiceId,
                    clickMerchantId,
                    payment.getAmount().toPlainString(),
                    payment.getId()
            );
        }

        // Payme Checkout: m=merchant_id;ac.booking_id=ID;a=amount_in_tiyin
        long amountInTiyin = payment.getAmount().multiply(BigDecimal.valueOf(100)).longValue();
        String params = "m=" + paymeMerchantId + ";ac.booking_id=" + payment.getBookingId() + ";a=" + amountInTiyin;
        String base64 = Base64.getEncoder().encodeToString(params.getBytes(StandardCharsets.UTF_8));
        return "https://checkout.paycom.uz/" + base64;
    }
}