package com.buy2gether.web.rest;

import com.buy2gether.domain.Announcement;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.repository.AnnouncementLookupRepository;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import java.time.Instant;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/society-notices")
@Transactional
public class SocietyNoticeResource {

    private final AnnouncementLookupRepository noticeRepository;
    private final UserProfileLookupRepository profileRepository;
    private final UserRepository userRepository;

    public SocietyNoticeResource(
        AnnouncementLookupRepository noticeRepository,
        UserProfileLookupRepository profileRepository,
        UserRepository userRepository
    ) {
        this.noticeRepository = noticeRepository;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    private User currentUser() {
        return SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
    }

    private UserProfile profileOf(User user) {
        if (user == null) return null;
        UserProfile p = profileRepository.findOneByUserId(user.getId()).orElse(null);
        if (p == null || p.getSociety() == null) return null;
        return p;
    }

    private Map<String, Object> toMap(Announcement a) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", a.getId());
        m.put("text", a.getText());
        m.put("createdAt", String.valueOf(a.getCreatedAt()));
        return m;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        UserProfile me = profileOf(currentUser());
        if (me == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        List<Map<String, Object>> out = new ArrayList<>();
        for (Announcement a : noticeRepository.findAllBySocietyIdOrderByCreatedAtDesc(me.getSociety().getId())) {
            out.add(toMap(a));
        }
        return ResponseEntity.ok(out);
    }

    public record NoticeRequest(String text) {}

    @PostMapping
    public ResponseEntity<?> send(@RequestBody NoticeRequest body) {
        User user = currentUser();
        UserProfile me = profileOf(user);
        if (me == null || me.getAccountType() != AccountType.SOCIETY_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String text = body == null || body.text() == null ? "" : body.text().trim();
        if (text.isEmpty() || text.length() > 500) {
            return ResponseEntity.badRequest().body(Map.of("message", "Notice must be 1 to 500 characters."));
        }
        Announcement a = new Announcement();
        a.setText(text);
        a.setCreatedAt(Instant.now());
        a.setSociety(me.getSociety());
        a.setAuthor(user);
        return ResponseEntity.ok(toMap(noticeRepository.save(a)));
    }
}