package com.buy2gether.web.rest;

import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.repository.SocietyRepository;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/society-delivery")
@Transactional
public class SocietyDeliveryResource {

    private final SocietyRepository societyRepository;
    private final UserProfileLookupRepository profileRepository;
    private final UserRepository userRepository;

    public SocietyDeliveryResource(
        SocietyRepository societyRepository,
        UserProfileLookupRepository profileRepository,
        UserRepository userRepository
    ) {
        this.societyRepository = societyRepository;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    private UserProfile myProfile() {
        User user = SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
        UserProfile p = user == null ? null : profileRepository.findOneByUserId(user.getId()).orElse(null);
        if (p == null || p.getSociety() == null) return null;
        return p;
    }

    private Map<String, Object> toMap(Society s) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("slot", s.getDeliverySlot() == null ? "" : s.getDeliverySlot());
        return m;
    }

    @GetMapping
    public ResponseEntity<?> get() {
        UserProfile me = myProfile();
        if (me == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        return ResponseEntity.ok(toMap(me.getSociety()));
    }

    public record SlotRequest(String slot) {}

    @PutMapping
    public ResponseEntity<?> set(@RequestBody SlotRequest body) {
        UserProfile me = myProfile();
        if (me == null || me.getAccountType() != AccountType.SOCIETY_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        String slot = body == null || body.slot() == null ? "" : body.slot().trim();
        if (slot.isEmpty() || slot.length() > 100) {
            return ResponseEntity.badRequest().body(Map.of("message", "Slot must be 1 to 100 characters."));
        }
        Society s = me.getSociety();
        s.setDeliverySlot(slot);
        return ResponseEntity.ok(toMap(societyRepository.save(s)));
    }
}