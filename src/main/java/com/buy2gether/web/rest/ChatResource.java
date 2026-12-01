package com.buy2gether.web.rest;

import com.buy2gether.domain.User;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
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
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/chat")
@Transactional(readOnly = true)
public class ChatResource {

    private static final Logger LOG = LoggerFactory.getLogger(ChatResource.class);
    private static final int MAX_PER_WINDOW = 20;
    private static final long WINDOW_MS = 600_000L;
    private static final String SARVAM_URL = "https://api.sarvam.ai/v1/chat/completions";
    private static final String GROQ_URL = "https://api.groq.com/openai/v1/chat/completions";

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final UserProfileLookupRepository profileRepository;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final Map<String, Deque<Long>> hits = new ConcurrentHashMap<>();

    public ChatResource(
        ProductRepository productRepository,
        UserRepository userRepository,
        UserProfileLookupRepository profileRepository
    ) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
        this.profileRepository = profileRepository;
    }

    public record ChatTurn(@Size(max = 500) String role, @Size(max = 500) String content) {}

    public record ChatRequest(@NotBlank @Size(max = 500) String message, @Size(max = 10) List<ChatTurn> history, @Size(max = 2) String lang) {}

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

    private String systemPrompt() {
        String names = productRepository.findAll().stream().filter(p -> Boolean.TRUE.equals(p.getActive()))
            .map(p -> p.getName() + " (per " + p.getUnit() + ", regular price Rs " + p.getRegularPrice() + ", group price steps: " + tierText(p) + ", lowest group price Rs " + p.getFloorPrice() + ")")
            .limit(50)
            .collect(Collectors.joining(", "));
        return "You are the buy2gether assistant. buy2gether helps apartment societies in India " +
            "buy commodities together at lower group prices. Reply in the same language the user writes in. " +
            "Use short plain sentences with no markdown and no lists, because your answer is read aloud. " +
            "If you do not know something about the app, say so. Never invent prices. Group price steps show the price that applies once that quantity is ordered together by the society. A buyer price is locked when the order is placed, and there are no refunds if the price drops later. " +
            "Commodities listed now: " + (names.isEmpty() ? "none yet" : names) + ".";
    }

    private String tierText(com.buy2gether.domain.Product p) {
        String t = p.getTiers().stream()
            .sorted(java.util.Comparator.comparing(com.buy2gether.domain.PriceTier::getMinQty))
            .map(x -> "Rs " + x.getPrice() + " when " + x.getMinQty() + " " + p.getUnit() + " or more are ordered together")
            .collect(Collectors.joining("; "));
        return t.isEmpty() ? "none" : t;
    }

    private String languageRule(String lang) {
        String name = switch (lang == null ? "" : lang) {
            case "te" -> "Telugu";
            case "hi" -> "Hindi";
            case "kn" -> "Kannada";
            case "ta" -> "Tamil";
            default -> "English";
        };
        return " Always answer in " + name + ", using only that language's own script. Never use Chinese or Japanese characters. Keep product names in English.";
    }

    private String buildBody(String system, ChatRequest req, String model) throws Exception {
        List<Map<String, String>> msgs = new ArrayList<>();
        msgs.add(Map.of("role", "system", "content", system + languageRule(req.lang())));
        if (req.history() != null) {
            for (ChatTurn t : req.history()) {
                boolean ok = t != null && t.content() != null && ("user".equals(t.role()) || "assistant".equals(t.role()));
                if (ok) {
                    msgs.add(Map.of("role", t.role(), "content", t.content()));
                }
            }
        }
        msgs.add(Map.of("role", "user", "content", req.message()));
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("messages", msgs);
        body.put("max_tokens", 800);
        return mapper.writeValueAsString(body);
    }

    /** Sends one chat request. Returns the answer text, or null if anything went wrong. */
    private String callProvider(String name, String url, String authHeader, String authValue, String body, int seconds) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(seconds))
                .header(authHeader, authValue)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();
            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                LOG.warn("{} returned status {}", name, res.statusCode());
                return null;
            }
            String text = mapper.readTree(res.body()).path("choices").path(0).path("message").path("content").asText("");
            text = text.replaceAll("(?s)<think>.*?</think>", "").trim();
            if (text.isBlank() || text.contains("<think>")) {
                LOG.warn("{} returned no usable text", name);
                return null;
            }
            return text;
        } catch (Exception e) {
            LOG.error("{} chat call failed", name, e);
            return null;
        }
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> chat(@Valid @RequestBody ChatRequest req) {
        String login = SecurityUtils.getCurrentUserLogin().orElse(null);
        if (login == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }
        if (!allowed(login)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body(Map.of("reply", "You are asking too fast. Please wait a few minutes."));
        }
        String sarvamKey = System.getenv("SARVAM_API_KEY");
        String groqKey = System.getenv("GROQ_API_KEY");
        boolean hasSarvam = sarvamKey != null && !sarvamKey.isBlank();
        boolean hasGroq = groqKey != null && !groqKey.isBlank();
        if (!hasSarvam && !hasGroq) {
            LOG.error("Neither SARVAM_API_KEY nor GROQ_API_KEY is set");
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("reply", "The assistant is not set up yet."));
        }
        String text = null;
        try {
            String system = systemPrompt();
            if (hasSarvam) {
                String model = System.getenv().getOrDefault("SARVAM_CHAT_MODEL", "sarvam-105b-conversations");
                text = callProvider("Sarvam", SARVAM_URL, "api-subscription-key", sarvamKey, buildBody(system, req, model), 20);
            }
            if (text == null && hasGroq) {
                String model = System.getenv().getOrDefault("GROQ_MODEL", "openai/gpt-oss-120b");
                text = callProvider("Groq", GROQ_URL, "Authorization", "Bearer " + groqKey, buildBody(system, req, model), 30);
            }
        } catch (Exception e) {
            LOG.error("Chat call failed", e);
        }
        if (text == null) {
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(Map.of("reply", "The assistant is busy. Please try again."));
        }
        return ResponseEntity.ok(Map.of("reply", text));
    }
}