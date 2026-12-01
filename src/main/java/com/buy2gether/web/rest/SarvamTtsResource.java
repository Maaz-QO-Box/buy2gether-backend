package com.buy2gether.web.rest;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Text to speech through Sarvam AI (Bulbul v3).
 * The API key is read from the SARVAM_API_KEY environment variable and never leaves the server.
 */
@RestController
@RequestMapping("/api/voice")
public class SarvamTtsResource {

    private static final Logger LOG = LoggerFactory.getLogger(SarvamTtsResource.class);
    private static final Set<String> LANGS = Set.of("en-IN", "hi-IN", "te-IN", "ta-IN", "kn-IN");
    private static final int MAX_CHARS = 500;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
    private final ObjectMapper mapper = new ObjectMapper();

    @PostMapping("/tts")
    public ResponseEntity<?> tts(@RequestBody Map<String, String> req) {
        String text = req == null ? null : req.get("text");
        String lang = req == null ? null : req.get("lang");
        if (lang == null || lang.isBlank()) {
            lang = "en-IN";
        }
        if (text == null || text.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error", "text is required"));
        }
        text = text.trim();
        if (text.length() > MAX_CHARS) {
            return ResponseEntity.badRequest().body(Map.of("error", "text is too long"));
        }
        if (!LANGS.contains(lang)) {
            return ResponseEntity.badRequest().body(Map.of("error", "language not supported"));
        }

        String key = System.getenv("SARVAM_API_KEY");
        if (key == null || key.isBlank()) {
            return unavailable("voice service is not configured");
        }

        try {
            Map<String, Object> body = new HashMap<>();
            body.put("text", text);
            body.put("target_language_code", lang);
            body.put("model", "bulbul:v3");

            HttpRequest request = HttpRequest.newBuilder(URI.create("https://api.sarvam.ai/text-to-speech"))
                .timeout(Duration.ofSeconds(30))
                .header("api-subscription-key", key)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body)))
                .build();

            HttpResponse<String> res = http.send(request, HttpResponse.BodyHandlers.ofString());
            if (res.statusCode() != 200) {
                LOG.warn("Sarvam TTS failed with status {}", res.statusCode());
                return unavailable("voice service failed");
            }

            JsonNode audios = mapper.readTree(res.body()).path("audios");
            if (!audios.isArray() || audios.size() == 0) {
                LOG.warn("Sarvam TTS returned no audio");
                return unavailable("voice service returned no audio");
            }

            byte[] wav = Base64.getDecoder().decode(audios.get(0).asText());
            return ResponseEntity.ok().contentType(MediaType.parseMediaType("audio/wav")).body(wav);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return unavailable("voice service interrupted");
        } catch (Exception e) {
            LOG.warn("Sarvam TTS error: {}", e.getClass().getSimpleName());
            return unavailable("voice service error");
        }
    }

    private ResponseEntity<?> unavailable(String message) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(Map.of("error", message));
    }
}