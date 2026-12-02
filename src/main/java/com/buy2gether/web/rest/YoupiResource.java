package com.buy2gether.web.rest;

import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.annotation.PostConstruct;
import jakarta.persistence.EntityManager;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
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
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * UPI payments through YouPI-PG (self-hosted UPI gateway).
 *
 * 1) POST /api/payments/youpi/start   (logged in): checks the cart, works out the exact total, creates a payment in
 *    YouPI-PG (the cart travels in the payment metadata) and returns the checkout link.
 * 2) POST /api/payments/youpi/webhook (NO login, protected by the HMAC-SHA256 signature): YouPI-PG reports the outcome.
 *    The order is created ONCE, only on the event named in YOUPI_FULFIL_ON (default RECONCILED, which means the bank
 *    statement matched). An alert alone (OBSERVED_SUCCESS) is not a bank settlement.
 *    In MANUAL_UPI mode YouPI-PG only sends MANUAL_REVIEW. That claim is saved in the youpi_claim table.
 * 3) GET  /api/payments/youpi/status  (logged in): tells the cart page how the payment is going.
 * 4) GET  /api/admin/youpi/claims                       (ADMIN only): lists the saved manual claims.
 * 5) POST /api/admin/youpi/claims/{paymentId}/approve   (ADMIN only): after the admin has checked the bank account,
 *    asks YouPI-PG again, checks the amount and creates the order once.
 *    Both /api/admin/** routes are locked to the ADMIN authority in SecurityConfiguration.
 *
 * Settings come from environment variables typed in the java tab (never saved in a file):
 *   YOUPI_MERCHANT_KEY, YOUPI_WEBHOOK_SECRET (required)
 *   YOUPI_API_URL (default http://localhost:6100), YOUPI_MERCHANT_ID (default demo merchant id),
 *   YOUPI_FULFIL_ON (RECONCILED or OBSERVED_SUCCESS), YOUPI_RETURN_URL
 */
@RestController
public class YoupiResource {

    private static final Logger LOG = LoggerFactory.getLogger(YoupiResource.class);
    private static final Object PLACE_LOCK = new Object();
    private static final Object CLAIM_LOCK = new Object();

    private final OrderPlaceResource orders;
    private final UserRepository users;
    private final UserProfileLookupRepository profiles;
    private final EntityManager em;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;
    private final String apiUrl;
    private final String merchantId;
    private final String merchantKey;
    private final String webhookSecret;
    private final String fulfilOn;
    private final String returnUrl;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

    public YoupiResource(
        OrderPlaceResource orders,
        UserRepository users,
        UserProfileLookupRepository profiles,
        EntityManager em,
        JdbcTemplate jdbc,
        ObjectMapper json,
        @Value("${YOUPI_API_URL:http://localhost:6100}") String apiUrl,
        @Value("${YOUPI_MERCHANT_ID:00000000-0000-0000-0000-000000000001}") String merchantId,
        @Value("${YOUPI_MERCHANT_KEY:}") String merchantKey,
        @Value("${YOUPI_WEBHOOK_SECRET:}") String webhookSecret,
        @Value("${YOUPI_FULFIL_ON:RECONCILED}") String fulfilOn,
        @Value("${YOUPI_RETURN_URL:http://localhost:5173/app/orders}") String returnUrl
    ) {
        this.orders = orders;
        this.users = users;
        this.profiles = profiles;
        this.em = em;
        this.jdbc = jdbc;
        this.json = json;
        this.apiUrl = apiUrl.trim().replaceAll("/+$", "");
        this.merchantId = merchantId.trim();
        this.merchantKey = merchantKey.trim();
        this.webhookSecret = webhookSecret.trim();
        this.fulfilOn = "OBSERVED_SUCCESS".equalsIgnoreCase(fulfilOn.trim()) ? "OBSERVED_SUCCESS" : "RECONCILED";
        this.returnUrl = returnUrl.trim();
    }

    // Makes the small table that remembers manual claims (safe to run every start).
    @PostConstruct
    void createClaimTable() {
        try {
            jdbc.execute(
                "create table if not exists youpi_claim ("
                    + "payment_id varchar(64) primary key, "
                    + "receipt varchar(64) not null, "
                    + "user_login varchar(255) not null, "
                    + "line_text varchar(1000) not null, "
                    + "slot varchar(255), "
                    + "paise bigint not null, "
                    + "utr varchar(40), "
                    + "status varchar(16) not null, "
                    + "created_at timestamp not null, "
                    + "approved_at timestamp)"
            );
        } catch (Exception e) {
            LOG.error("Could not create the youpi_claim table: {}", e.toString());
        }
    }

    @PostMapping("/api/payments/youpi/start")
    public ResponseEntity<Map<String, Object>> start(@Valid @RequestBody OrderPlaceResource.PlaceRequest req) {
        if (merchantKey.isBlank() || webhookSecret.isBlank()) {
            return msg(HttpStatus.SERVICE_UNAVAILABLE, "UPI payment is not set up yet.");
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
        if (lineText.length() > 900 || slot.length() > 250 || login.length() > 250) {
            return msg(HttpStatus.BAD_REQUEST, "Too many items for one payment. Please split your order.");
        }
        long paise = q.total().setScale(2, RoundingMode.HALF_UP).movePointRight(2).longValueExact();
        if (paise < 100) {
            return msg(HttpStatus.BAD_REQUEST, "The minimum payment is Rs 1.");
        }
        String receipt = "B2G" + (System.currentTimeMillis() % 100000000L) + ThreadLocalRandom.current().nextInt(10, 100);

        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("lines", lineText.toString());
        meta.put("login", login);
        meta.put("slot", slot);
        meta.put("paise", String.valueOf(paise));

        String name = user.getFirstName() == null ? "" : user.getFirstName().trim();
        String email = user.getEmail() == null || user.getEmail().isBlank() ? "" : user.getEmail();
        String phone = profiles.findOneByUserId(user.getId()).map(UserProfile::getPhone).orElse("");
        String digits = phone == null ? "" : phone.replaceAll("\\D", "");
        phone = digits.length() >= 10 ? digits.substring(digits.length() - 10) : "";
        Map<String, Object> customer = new LinkedHashMap<>();
        if (!name.isBlank()) {
            customer.put("name", name);
        }
        if (!email.isBlank()) {
            customer.put("email", email);
        }
        if (!phone.isBlank()) {
            customer.put("phoneNumber", phone);
        }

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("orderId", receipt);
        body.put("amount", BigDecimal.valueOf(paise, 2).toPlainString());
        body.put("currency", "INR");
        body.put("description", "buy2gether group order " + receipt);
        body.put("returnUrl", returnUrl);
        String youpiTestMethod = System.getenv("YOUPI_METHOD");
        if (youpiTestMethod != null && !youpiTestMethod.isBlank()) {
            body.put("method", youpiTestMethod.trim());
        }
        if (!customer.isEmpty()) {
            body.put("customer", customer);
        }
        body.put("metadata", meta);

        try {
            HttpRequest r = HttpRequest.newBuilder(URI.create(apiUrl + "/api/v1/payments"))
                .timeout(Duration.ofSeconds(20))
                .header("Content-Type", "application/json")
                .header("X-Merchant-Id", merchantId)
                .header("X-Merchant-Key", merchantKey)
                .header("Idempotency-Key", receipt)
                .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(body)))
                .build();
            HttpResponse<String> resp = http.send(r, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 409) {
                return msg(HttpStatus.CONFLICT, "You already have a UPI payment open. Finish or cancel it first.");
            }
            if (resp.statusCode() / 100 != 2) {
                LOG.warn("YouPI create payment failed: status {}", resp.statusCode());
                return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
            }
            JsonNode n = json.readTree(resp.body());
            String paymentId = n.path("paymentId").asText("");
            String checkoutUrl = n.path("checkoutUrl").asText("");
            if (paymentId.isBlank() || checkoutUrl.isBlank()) {
                LOG.warn("YouPI create payment: reply had no paymentId or checkoutUrl");
                return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
            }
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("paymentId", paymentId);
            out.put("checkoutUrl", checkoutUrl);
            out.put("receipt", receipt);
            out.put("amount", paise);
            return ResponseEntity.ok(out);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
        } catch (Exception e) {
            LOG.warn("YouPI create payment error: {}", e.toString());
            return msg(HttpStatus.BAD_GATEWAY, "Could not start the payment. Please try again.");
        }
    }

    @PostMapping("/api/payments/youpi/webhook")
    public ResponseEntity<Map<String, Object>> webhook(
        @RequestBody byte[] raw,
        @RequestHeader(value = "X-Gateway-Signature", required = false) String signature
    ) {
        if (webhookSecret.isBlank()) {
            return msg(HttpStatus.SERVICE_UNAVAILABLE, "Not set up.");
        }
        String expected = "sha256=" + hmacSha256(raw);
        String got = signature == null ? "" : signature.trim().toLowerCase(Locale.ROOT);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), got.getBytes(StandardCharsets.UTF_8))) {
            LOG.warn("YouPI webhook: signature did not match");
            return msg(HttpStatus.UNAUTHORIZED, "Invalid signature.");
        }
        JsonNode p;
        try {
            p = json.readTree(raw);
        } catch (Exception e) {
            return msg(HttpStatus.BAD_REQUEST, "Bad payload.");
        }
        String event = p.path("event").asText("");
        String receipt = p.path("orderId").asText("").replaceAll("[^A-Za-z0-9_-]", "");
        if ("MANUAL_REVIEW".equals(event)) {
            LOG.warn("YouPI MANUAL REVIEW needed for order {}", receipt);
            saveClaim(p, receipt);
            return received();
        }
        if (!fulfilOn.equals(event)) {
            LOG.info("YouPI event {} for order {} noted, waiting for {}", event, receipt, fulfilOn);
            return received();
        }
        if ("RECONCILED".equals(fulfilOn)
            && !("UPI".equals(p.path("method").asText("")) && "RECONCILED".equals(p.path("settlementState").asText("")))) {
            LOG.warn("YouPI RECONCILED event for order {} is not a UPI reconciled payment, ignored", receipt);
            return received();
        }
        JsonNode meta = p.path("metadata");
        String login = meta.path("login").asText("");
        String lineText = meta.path("lines").asText("");
        String slot = meta.path("slot").asText("");
        long expectedPaise = meta.path("paise").asLong(-1);
        long paidPaise = p.path("amountPaise").asLong(-1);
        if (!receipt.matches("B2G[0-9]+") || login.isBlank() || lineText.isBlank() || expectedPaise < 100) {
            LOG.error("PAID BUT NO ORDER: YouPI payment for order {} has no usable cart data", receipt);
            return received();
        }
        if (paidPaise != expectedPaise) {
            LOG.error("PAID AMOUNT DIFFERS: order {}, paid paise {}, expected paise {}. Check by hand.", receipt, paidPaise, expectedPaise);
            return received();
        }
        synchronized (PLACE_LOCK) {
            if (alreadyHasOrder(receipt, null)) {
                return received();
            }
            try {
                ResponseEntity<Map<String, Object>> r = orders.placePaid(login, parseLines(lineText), slot, receipt);
                if (!r.getStatusCode().is2xxSuccessful() || r.getBody() == null) {
                    LOG.error("PAID BUT NO ORDER: order {}, user {}, reason {}", receipt, login, r.getBody());
                    return received();
                }
                LOG.info("YouPI order created: {}", receipt);
                return received();
            } catch (Exception e) {
                LOG.error("PAID BUT ORDER FAILED (YouPI will retry): order {}: {}", receipt, e.toString());
                return msg(HttpStatus.INTERNAL_SERVER_ERROR, "Order could not be saved yet.");
            }
        }
    }

    @GetMapping("/api/payments/youpi/status")
    public ResponseEntity<Map<String, Object>> status(@RequestParam("paymentId") String paymentId) {
        String login = SecurityUtils.getCurrentUserLogin().orElse(null);
        if (login == null) {
            return msg(HttpStatus.UNAUTHORIZED, "Please log in again.");
        }
        if (merchantKey.isBlank() || !paymentId.matches("[A-Za-z0-9-]{8,64}")) {
            return msg(HttpStatus.BAD_REQUEST, "Payment could not be checked.");
        }
        try {
            HttpRequest r = HttpRequest.newBuilder(URI.create(apiUrl + "/api/v1/payments/" + paymentId))
                .timeout(Duration.ofSeconds(15))
                .header("X-Merchant-Id", merchantId)
                .header("X-Merchant-Key", merchantKey)
                .GET()
                .build();
            HttpResponse<String> resp = http.send(r, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() / 100 != 2) {
                return msg(HttpStatus.BAD_GATEWAY, "Could not check the payment right now.");
            }
            JsonNode n = json.readTree(resp.body());
            if (!login.equals(n.path("metadata").path("login").asText(""))) {
                return msg(HttpStatus.FORBIDDEN, "This payment belongs to another account.");
            }
            String receipt = n.path("orderId").asText("").replaceAll("[^A-Za-z0-9_-]", "");
            String st = n.path("status").asText("").toUpperCase(Locale.ROOT);
            String state;
            if (alreadyHasOrder(receipt, login)) {
                state = "paid";
            } else if (st.equals("SUCCESS") || st.equals("OBSERVED_SUCCESS") || st.equals("RECONCILED")) {
                state = "waiting_bank";
            } else if (st.equals("MANUAL_REVIEW")) {
                state = "review";
            } else if (st.equals("FAILED") || st.equals("EXPIRED") || st.equals("CANCELLED")) {
                state = st.toLowerCase(Locale.ROOT);
            } else {
                state = "pending";
            }
            Map<String, Object> out = new LinkedHashMap<>();
            out.put("state", state);
            out.put("ref", receipt);
            return ResponseEntity.ok(out);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return msg(HttpStatus.BAD_GATEWAY, "Could not check the payment right now.");
        } catch (Exception e) {
            LOG.warn("YouPI status error: {}", e.toString());
            return msg(HttpStatus.BAD_GATEWAY, "Could not check the payment right now.");
        }
    }

    // ADMIN only (see SecurityConfiguration: /api/admin/** needs the ADMIN authority).
    // Lists the saved manual claims, newest first.
    @GetMapping("/api/admin/youpi/claims")
    public ResponseEntity<List<Map<String, Object>>> claims() {
        List<Map<String, Object>> out = new ArrayList<>();
        try {
            List<Map<String, Object>> rows = jdbc.queryForList(
                "select payment_id, receipt, user_login, paise, utr, status, created_at from youpi_claim order by created_at desc limit 50"
            );
            for (Map<String, Object> row : rows) {
                String receipt = String.valueOf(row.get("receipt"));
                long paise = ((Number) row.get("paise")).longValue();
                Map<String, Object> c = new LinkedHashMap<>();
                c.put("paymentId", String.valueOf(row.get("payment_id")));
                c.put("receipt", receipt);
                c.put("login", String.valueOf(row.get("user_login")));
                c.put("amount", BigDecimal.valueOf(paise, 2).toPlainString());
                c.put("utr", row.get("utr") == null ? "" : String.valueOf(row.get("utr")));
                c.put("status", alreadyHasOrder(receipt, null) ? "APPROVED" : String.valueOf(row.get("status")));
                c.put("createdAt", String.valueOf(row.get("created_at")));
                out.add(c);
            }
        } catch (Exception e) {
            LOG.warn("YouPI claims list error: {}", e.toString());
        }
        return ResponseEntity.ok(out);
    }

    // ADMIN only. The admin has checked the bank account and presses Approve.
    // Everything is read again from YouPI-PG, so nothing saved here is trusted for the cart or the amount.
    @PostMapping("/api/admin/youpi/claims/{paymentId}/approve")
    public ResponseEntity<Map<String, Object>> approve(@PathVariable("paymentId") String paymentId) {
        if (merchantKey.isBlank() || !paymentId.matches("[A-Za-z0-9-]{8,64}")) {
            return msg(HttpStatus.BAD_REQUEST, "The payment id is not valid.");
        }
        JsonNode n;
        try {
            HttpRequest r = HttpRequest.newBuilder(URI.create(apiUrl + "/api/v1/payments/" + paymentId))
                .timeout(Duration.ofSeconds(15))
                .header("X-Merchant-Id", merchantId)
                .header("X-Merchant-Key", merchantKey)
                .GET()
                .build();
            HttpResponse<String> resp = http.send(r, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() == 404) {
                return msg(HttpStatus.NOT_FOUND, "YouPI-PG does not know this payment id.");
            }
            if (resp.statusCode() / 100 != 2) {
                return msg(HttpStatus.BAD_GATEWAY, "Could not reach YouPI-PG. Is the laptop and the tunnel running?");
            }
            n = json.readTree(resp.body());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return msg(HttpStatus.BAD_GATEWAY, "Could not reach YouPI-PG.");
        } catch (Exception e) {
            LOG.warn("YouPI approve lookup error: {}", e.toString());
            return msg(HttpStatus.BAD_GATEWAY, "Could not reach YouPI-PG. Is the laptop and the tunnel running?");
        }

        String receipt = n.path("orderId").asText("").replaceAll("[^A-Za-z0-9_-]", "");
        if (alreadyHasOrder(receipt, null)) {
            markClaimApproved(paymentId);
            Map<String, Object> done = new LinkedHashMap<>();
            done.put("approved", true);
            done.put("already", true);
            done.put("ref", receipt);
            return ResponseEntity.ok(done);
        }
        String st = n.path("status").asText("").toUpperCase(Locale.ROOT);
        JsonNode meta = n.path("metadata");
        String login = meta.path("login").asText("");
        String lineText = meta.path("lines").asText("");
        String slot = meta.path("slot").asText("");
        long expectedPaise = meta.path("paise").asLong(-1);
        long paidPaise = n.path("amountPaise").asLong(-1);
        if (!"MANUAL_UPI".equals(n.path("method").asText(""))) {
            return msg(HttpStatus.CONFLICT, "This is not a manual UPI payment.");
        }
        if (!"MANUAL_REVIEW".equals(st)) {
            return msg(HttpStatus.CONFLICT, "This payment is not waiting for review (its status is " + st + ").");
        }
        if (!receipt.matches("B2G[0-9]+") || login.isBlank() || lineText.isBlank() || expectedPaise < 100) {
            return msg(HttpStatus.CONFLICT, "This payment has no usable cart data.");
        }
        if (paidPaise != expectedPaise) {
            LOG.error("APPROVE REFUSED: order {}, paid paise {}, expected paise {}", receipt, paidPaise, expectedPaise);
            return msg(HttpStatus.CONFLICT, "The amount does not match the cart. Check by hand.");
        }
        synchronized (PLACE_LOCK) {
            if (!alreadyHasOrder(receipt, null)) {
                try {
                    ResponseEntity<Map<String, Object>> res = orders.placePaid(login, parseLines(lineText), slot, receipt);
                    if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
                        String why = String.valueOf(res.getBody());
                        LOG.error("APPROVED BUT NO ORDER: order {}, user {}, reason {}", receipt, login, why);
                        return msg(HttpStatus.BAD_GATEWAY, "The order could not be created: " + (why.length() > 200 ? why.substring(0, 200) : why));
                    }
                } catch (Exception e) {
                    LOG.error("APPROVED BUT ORDER FAILED: order {}: {}", receipt, e.toString());
                    return msg(HttpStatus.INTERNAL_SERVER_ERROR, "The order could not be created.");
                }
            }
        }
        markClaimApproved(paymentId);
        LOG.info("YouPI manual claim approved, order created: {}", receipt);
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("approved", true);
        out.put("already", false);
        out.put("ref", receipt);
        return ResponseEntity.ok(out);
    }

    // Saves a manual claim sent by YouPI-PG so the admin can see it. Never stops the webhook from answering OK.
    private void saveClaim(JsonNode p, String receipt) {
        try {
            String paymentId = p.path("paymentId").asText("").trim();
            JsonNode meta = p.path("metadata");
            String login = meta.path("login").asText("");
            String lineText = meta.path("lines").asText("");
            String slot = meta.path("slot").asText("");
            long paise = meta.path("paise").asLong(-1);
            String utr = p.path("utr").asText("").replaceAll("[^A-Za-z0-9-]", "");
            if (utr.length() > 40) {
                utr = utr.substring(0, 40);
            }
            if (
                !paymentId.matches("[A-Za-z0-9-]{8,64}") ||
                !receipt.matches("B2G[0-9]+") ||
                login.isBlank() ||
                lineText.isBlank() ||
                lineText.length() > 1000 ||
                slot.length() > 255 ||
                paise < 100
            ) {
                LOG.warn("YouPI claim for order {} has no usable data and was not saved", receipt);
                return;
            }
            synchronized (CLAIM_LOCK) {
                Integer n = jdbc.queryForObject("select count(*) from youpi_claim where payment_id = ?", Integer.class, paymentId);
                if (n != null && n > 0) {
                    jdbc.update("update youpi_claim set utr = ? where payment_id = ? and status = 'WAITING'", utr, paymentId);
                    return;
                }
                jdbc.update(
                    "insert into youpi_claim (payment_id, receipt, user_login, line_text, slot, paise, utr, status, created_at) values (?, ?, ?, ?, ?, ?, ?, 'WAITING', ?)",
                    paymentId,
                    receipt,
                    login,
                    lineText,
                    slot,
                    paise,
                    utr,
                    Timestamp.from(Instant.now())
                );
            }
        } catch (Exception e) {
            LOG.warn("YouPI claim could not be saved for order {}: {}", receipt, e.toString());
        }
    }

    private void markClaimApproved(String paymentId) {
        try {
            jdbc.update("update youpi_claim set status = 'APPROVED', approved_at = ? where payment_id = ?", Timestamp.from(Instant.now()), paymentId);
        } catch (Exception e) {
            LOG.warn("YouPI claim could not be marked approved: {}", e.toString());
        }
    }

    private boolean alreadyHasOrder(String code, String login) {
        Long n;
        if (login == null) {
            n = em.createQuery("select count(o) from CustomerOrder o where o.orderCode = :c", Long.class)
                .setParameter("c", code)
                .getSingleResult();
        } else {
            n = em.createQuery("select count(o) from CustomerOrder o where o.orderCode = :c and o.user.login = :l", Long.class)
                .setParameter("c", code)
                .setParameter("l", login)
                .getSingleResult();
        }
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

    private String hmacSha256(byte[] data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] d = mac.doFinal(data);
            StringBuilder sb = new StringBuilder();
            for (byte b : d) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private ResponseEntity<Map<String, Object>> received() {
        return ResponseEntity.ok(Map.of("received", true));
    }

    private ResponseEntity<Map<String, Object>> msg(HttpStatus status, String text) {
        return ResponseEntity.status(status).body(Map.of("message", text));
    }
}