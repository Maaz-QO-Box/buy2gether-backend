package com.buy2gether.web.rest;

import com.buy2gether.repository.ProductRepository;
import com.buy2gether.security.SecurityUtils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Turns a spoken sentence (any Indian language) into cart items, using Sarvam. */
@RestController
@RequestMapping("/api/voice")
@Transactional(readOnly = true)
public class SarvamUnderstandResource {

    private static final Logger LOG = LoggerFactory.getLogger(SarvamUnderstandResource.class);
    private static final String SARVAM_URL = "https://api.sarvam.ai/v1/chat/completions";
    private static final int MAX_PER_WINDOW = 40;
    private static final long WINDOW_MS = 600_000L;

    private final ProductRepository productRepository;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public SarvamUnderstandResource(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public record UnderstandRequest(@NotBlank @Size(max = 300) String text) {}

    private boolean allowed(String login) {
        long now = System.currentTimeMillis();
        Deque<Long> q = hits.computeIfAbsent(login, k -> new ArrayDeque<>());
        synchronized (q) {
            while (!q.isEmpty() && now - q.peekFirst() > WINDOW_MS) {
                q.pollFirst();
            }
            if (q.size() >= MAX_PER_WINDOW) {
                return false;
            }
            q.addLast(now);
            return true;
        }
    }

    private ResponseEntity<Map<String, Object>> reply(List<Map<String, Object>> items) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("items", items);
        return ResponseEntity.ok(m);
    }

    @PostMapping("/understand")
    public ResponseEntity<Map<String, Object>> understand(@Valid @RequestBody UnderstandRequest req) {
        String login = SecurityUtils.getCurrentUserLogin().orElse(null);
        if (login == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        String key = System.getenv("SARVAM_API_KEY");
        if (key == null || key.isBlank() || !allowed(login)) {
            return reply(List.of());
        }
        try {
            Map<String, String> byLower = new LinkedHashMap<>();
            StringBuilder catalog = new StringBuilder();
            for (var p : productRepository.findAll()) {
                if (!Boolean.TRUE.equals(p.getActive()) || byLower.size() >= 60) {
                    continue;
                }
                byLower.put(p.getName().toLowerCase(Locale.ROOT), p.getName());
                if (catalog.length() > 0) {
                    catalog.append("; ");
                }
                catalog.append(p.getName()).append(" (per ").append(p.getUnit()).append(")");
            }
            if (byLower.isEmpty()) {
                return reply(List.of());
            }
            String system =
                "You help a shopper in India add groceries to a cart. The shopper's sentence may be in English, Telugu, Hindi, Kannada or Tamil, " +
                "and English words may be written in that language's letters (for example the Telugu letters for 'sun flower oil' mean Sunflower Oil). " +
                "Catalog (name, unit): " + catalog + ". " +
                "If the shopper asks to buy or add one or more catalog items, answer ONLY with JSON like {\"items\":[{\"product\":\"Sunflower Oil\",\"qty\":2}]}. " +
                "The product must be copied exactly from the catalog. qty is a number in that product's unit; half means 0.5; if no number is said, use 1. " +
                "If the shopper is only asking a question (price, savings, deadline) or names something that is not in the catalog, answer {\"items\":[]}. " +
                "No other text.";
            List<Map<String, String>> msgs = new ArrayList<>();
            msgs.add(Map.of("role", "system", "content", system));
            msgs.add(Map.of("role", "user", "content", req.text()));
            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", System.getenv().getOrDefault("SARVAM_CHAT_MODEL", "sarvam-105b-conversations"));
            body.put("messages", msgs);
            body.put("max_tokens", 500);
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(SARVAM_URL))
                .timeout(Duration.ofSeconds(15))
                .header("api-subscription-key", key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();
            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                LOG.warn("Sarvam understand returned status {}", res.statusCode());
                return reply(List.of());
            }
            String text = mapper.readTree(res.body()).path("choices").path(0).path("message").path("content").asText("");
            text = text.replaceAll("(?s)<think>.*?</think>", "").trim();
            int s = text.indexOf('{');
            int e = text.lastIndexOf('}');
            if (s < 0 || e <= s) {
                return reply(List.of());
            }
            JsonNode items = mapper.readTree(text.substring(s, e + 1)).path("items");
            List<Map<String, Object>> out = new ArrayList<>();
            for (JsonNode n : items) {
                String name = byLower.get(n.path("product").asText("").trim().toLowerCase(Locale.ROOT));
                double qty = n.path("qty").asDouble(1);
                if (name != null && qty > 0 && qty <= 100) {
                    Map<String, Object> item = new LinkedHashMap<>();
                    item.put("product", name);
                    item.put("qty", qty);
                    out.add(item);
                }
            }
            return reply(out);
        } catch (Exception ex) {
            LOG.error("Sarvam understand failed", ex);
            return reply(List.of());
        }
    }
}