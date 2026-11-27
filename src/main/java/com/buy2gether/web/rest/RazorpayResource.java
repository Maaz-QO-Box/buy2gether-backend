package com.buy2gether.web.rest;

import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Razorpay payments (test mode with rzp_test_ keys).
 *
 * 1) POST /api/payments/razorpay/start  (logged in): checks the cart, works out the exact total, creates a Razorpay
 *    order for it (the cart is saved in the order's notes) and gives the website the order id and the PUBLIC key id.
 * 2) POST /api/payments/razorpay/verify (logged in): checks Razorpay's signature with the SECRET, reads the order back
 *    from Razorpay, and ONLY THEN creates our order as PAID. A repeated call never creates a second order.
 *
 * Settings come from environment variables typed in the java tab (never saved in a file):
 *   RAZORPAY_KEY_ID, RAZORPAY_KEY_SECRET
 */
@RestController
public class RazorpayResource {

    private static final Logger LOG = LoggerFactory.getLogger(RazorpayResource.class);
    private static final String ORDERS_API = "https://api.razorpay.com/v1/orders";
    private static final Object PLACE_LOCK = new Object();

    private final OrderPlaceResource orders;
    private final UserRepository users;
    private final UserProfileLookupRepository profiles;
    private final EntityManager em;
    private final ObjectMapper json;
    private final String keyId;
    private final String keySecret;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public RazorpayResource(
        OrderPlaceResource orders,
        UserRepository users,
        UserProfileLookupRepository profiles,
        EntityManager em,
        ObjectMapper json,
        @Value("${RAZORPAY_KEY_ID:}") String keyId,
        @Value("${RAZORPAY_KEY_SECRET:}") String keySecret
    ) {
        this.orders = orders;
        this.users = users;
        this.profiles = profiles;
        this.em = em;
        this.json = json;
        this.keyId = keyId.trim();
        this.keySecret = keySecret.trim();
    }

    public record VerifyRequest(@NotBlank String orderId, @NotBlank String paymentId, @NotBlank String signature) {}

    @PostMapping("/api/payments/razorpay/start")
    public ResponseEntity<Map<String, Object>> start(@Valid @RequestBody OrderPlaceResource.PlaceRequest req) {
        if (notConfigured()) {
            return msg(HttpStatus.SERVICE_UNAVAILABLE, "Payment is not set up yet.");
        }
        String login = SecurityUtils.getCurrentUserLogin().orElse(null);
        User user = login == null ? null : users.findOneByLogin(login).orElse(null);
        if (user == null) {
            return msg(HttpStatus.UNAUTHORIZED, "Please log in again.");
        }
        OrderPlaceResource.Quote q = orders.quote(login, req.lines());
        if (q.error() != null) {
            return msg(q.status(), q.error());
        }

        StringBuilder lineText = new StringBuilder();
        for (OrderPlaceResource.LineRequest l : req.lines()) {
            if (lineText.length() > 0) {
                lineText.append(',');
            }
            lineText.append(l.productId()).append(':').append(l.qty().stripTrailingZeros().toPlainString());
        }
        String slot = req.slot() == null ? "" : req.slot();
        if (lineText.length() > 250 || slot.length() > 250 || login.length() > 250) {
            return msg(HttpStatus.BAD_REQUEST, "Too many items for one payment. Please split your order.");
        }

        long paise = q.total().setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
        if (paise < 100) {
            return msg(HttpStatus.BAD_REQUEST, "The minimum payment is Rs 1.");
        }
        String receipt = "B2G" + (System.currentTimeMillis() % 100000000L) + ThreadLocalRandom.current().nextInt(10, 100);

        Map<String, Object> notes = new LinkedHashMap<>();
        notes.put("lines", lineText.toString());
        notes.put("login", login);
        notes.put("slot", slot);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("amount", paise);
        body.put("currency", "INR");
        body.put("receipt", receipt);
        body.put("notes", notes);

        String razorpayOrderId;
        try {
            HttpRequest r = HttpRequest.newBuilder(URI.create(ORDERS_API))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", basicAuth())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
            HttpResponse<String> resp = http.send(r, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                LOG.warn("Razorpay order create failed: status {}, body {}", resp.statusCode(), resp.body());
                return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
            }
            razorpayOrderId = json.readTree(resp.body()).path("id").asText("");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
        } catch (Exception e) {
            LOG.warn("Razorpay order create error: {}", e.toString());
            return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
        }
        if (razorpayOrderId.isBlank()) {
            return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
        }

        String name = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String email = user.getEmail() == null || user.getEmail().isBlank() ? login : user.getEmail();
        String phone = profiles.findOneByUserId(user.getId()).map(UserProfile::getPhone).orElse("");
        String digits = phone == null ? "" : phone.replaceAll("\\D", "");
        phone = digits.length() >= 10 ? digits.substring(digits.length() - 10) : "";

        Map<String, Object> out = new LinkedHashMap<>();
        out.put("keyId", keyId);
        out.put("orderId", razorpayOrderId);
        out.put("amount", paise);
        out.put("currency", "INR");
        out.put("receipt", receipt);
        out.put("name", name);
        out.put("email", email);
        out.put("phone", phone);
        return ResponseEntity.ok(out);
    }

    @PostMapping("/api/payments/razorpay/verify")
    public ResponseEntity<Map<String, Object>> verify(@Valid @RequestBody VerifyRequest req) {
        if (notConfigured()) {
            return msg(HttpStatus.SERVICE_UNAVAILABLE, "Payment is not set up yet.");
        }
        String login = SecurityUtils.getCurrentUserLogin().orElse(null);
        if (login == null) {
            return msg(HttpStatus.UNAUTHORIZED, "Please log in again.");
        }
        String orderId = req.orderId().trim();
        String paymentId = req.paymentId().trim();
        if (!orderId.matches("order_[A-Za-z0-9]+") || !paymentId.matches("pay_[A-Za-z0-9]+")) {
            return msg(HttpStatus.BAD_REQUEST, "Payment could not be verified.");
        }
        // Razorpay's rule: signature = HMAC-SHA256(order_id + "|" + payment_id, key secret), as hex
        String expected = hmacSha256(orderId + "|" + paymentId);
        String got = req.signature().trim().toLowerCase(Locale.ROOT);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), got.getBytes(StandardCharsets.UTF_8))) {
            LOG.warn("Razorpay signature did not match (order {}, payment {})", orderId, paymentId);
            return msg(HttpStatus.BAD_REQUEST, "Payment could not be verified.");
        }

        // Read the order back from Razorpay, so the cart comes from Razorpay and not from the browser.
        JsonNode order;
        try {
            HttpRequest r = HttpRequest.newBuilder(URI.create(ORDERS_API + "/" + orderId))
                .timeout(Duration.ofSeconds(20))
                .header("Authorization", basicAuth())
                .GET()
                .build();
            HttpResponse<String> resp = http.send(r, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                LOG.error("PAID BUT NO ORDER: could not read Razorpay order {} (status {})", orderId, resp.statusCode());
                return noOrder(orderId);
            }
            order = json.readTree(resp.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            LOG.error("PAID BUT NO ORDER: interrupted reading Razorpay order {}", orderId);
            return noOrder(orderId);
        } catch (Exception e) {
            LOG.error("PAID BUT NO ORDER: error reading Razorpay order {}: {}", orderId, e.toString());
            return noOrder(orderId);
        }

        JsonNode notes = order.path("notes");
        String owner = notes.path("login").asText("");
        if (!login.equals(owner)) {
            LOG.warn("Razorpay order {} belongs to another user", orderId);
            return msg(HttpStatus.FORBIDDEN, "This payment belongs to another account.");
        }
        String receipt = order.path("receipt").asText("").replaceAll("[^A-Za-z0-9_-]", "");
        String lineText = notes.path("lines").asText("");
        String slot = notes.path("slot").asText("");
        if (receipt.isBlank() || lineText.isBlank()) {
            LOG.error("PAID BUT NO ORDER: Razorpay order {} has no receipt or cart", orderId);
            return noOrder(orderId);
        }

        synchronized (PLACE_LOCK) {
            if (alreadyHasOrder(receipt)) {
                return ok(receipt, null);
            }
            try {
                ResponseEntity<Map<String, Object>> r = orders.placePaid(login, parseLines(lineText), slot, receipt);
                if (!r.getStatusCode().is2xxSuccessful() || r.getBody() == null) {
                    LOG.error("PAID BUT NO ORDER: order {}, payment {}, user {}, reason {}", orderId, paymentId, login, r.getBody());
                    return noOrder(receipt);
                }
                Object total = r.getBody().get("total");
                long paidPaise = order.path("amount").asLong(-1);
                BigDecimal totalPaise = new BigDecimal(String.valueOf(total)).setScale(2, RoundingMode.HALF_UP).movePointRight(2);
                if (totalPaise.compareTo(BigDecimal.valueOf(paidPaise)) != 0) {
                    LOG.warn("PAID AMOUNT DIFFERS from order total: receipt {}, paid paise {}, order total {}", receipt, paidPaise, total);
                }
                return ok(receipt, total);
            } catch (Exception e) {
                LOG.error("PAID BUT ORDER FAILED: order {}, payment {}: {}", orderId, paymentId, e.toString());
                return noOrder(receipt);
            }
        }
    }

    private boolean notConfigured() {
        return keyId.isBlank() || keySecret.isBlank();
    }

    private String basicAuth() {
        return "Basic " + Base64.getEncoder().encodeToString((keyId + ":" + keySecret).getBytes(StandardCharsets.UTF_8));
    }

    private boolean alreadyHasOrder(String code) {
        Long n = em.createQuery("select count(o) from CustomerOrder o where o.orderCode = :c", Long.class)
            .setParameter("c", code)
            .getSingleResult();
        return n != null && n > 0;
    }

    private static List<OrderPlaceResource.LineRequest> parseLines(String text) {
        List<OrderPlaceResource.LineRequest> out = new ArrayList<>();
        for (String part : text.split(",")) {
            String[] x = part.split(":");
            out.add(new OrderPlaceResource.LineRequest(Long.valueOf(x[0]), new BigDecimal(x[1])));
        }
        return out;
    }

    private String hmacSha256(String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(keySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] d = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private ResponseEntity<Map<String, Object>> ok(String ref, Object total) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("ref", ref);
        if (total != null) {
            out.put("total", total);
        }
        return ResponseEntity.ok(out);
    }

    private ResponseEntity<Map<String, Object>> noOrder(String ref) {
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("message", "Payment received but the order could not be saved. Please contact support with this reference.");
        out.put("ref", ref);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(out);
    }

    private ResponseEntity<Map<String, Object>> msg(HttpStatus status, String text) {
        return ResponseEntity.status(status).body(Map.of("message", text));
    }
}