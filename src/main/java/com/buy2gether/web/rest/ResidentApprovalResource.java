package com.buy2gether.web.rest;

import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.repository.UserProfileRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.AuthoritiesConstants;
import com.buy2gether.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/residents")
@Transactional
public class ResidentApprovalResource {

    private final UserProfileRepository profileRepository;
    private final UserRepository userRepository;

    public ResidentApprovalResource(UserProfileRepository profileRepository, UserRepository userRepository) {
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public record ApprovalRequest(@NotNull Boolean approved) {}

    private record Caller(boolean admin, Society society) {
        boolean denied() {
            return !admin && society == null;
        }
    }

    private Caller caller() {
        boolean admin = SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN);
        User user = SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
        Society society = null;
        if (user != null) {
            for (UserProfile p : profileRepository.findAllWithToOneRelationships()) {
                if (p.getUser() != null && p.getUser().getId().equals(user.getId()) && p.getAccountType() == AccountType.SOCIETY_ADMIN) {
                    society = p.getSociety();
                }
            }
        }
        return new Caller(admin, society);
    }

    private boolean sameSociety(Caller c, UserProfile p) {
        if (c.admin()) return true;
        return c.society() != null && p.getSociety() != null && c.society().getId().equals(p.getSociety().getId());
    }
    @GetMapping
    public ResponseEntity<?> list() {
        Caller c = caller();
        if (c.denied()) return msg(HttpStatus.FORBIDDEN, "Only a society admin can see residents.");
        List<Map<String, Object>> out = new ArrayList<>();
        for (UserProfile p : profileRepository.findAllWithToOneRelationships()) {
            if (p.getAccountType() != AccountType.RESIDENT) continue;
            if (!sameSociety(c, p)) continue;
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", p.getId());
            User usr = p.getUser();
            String first = usr != null && usr.getFirstName() != null ? usr.getFirstName() : "";
            String last = usr != null && usr.getLastName() != null ? usr.getLastName() : "";
            m.put("name", (first + " " + last).trim());
            m.put("email", usr != null ? usr.getEmail() : null);
            m.put("flat", p.getFlat());
            m.put("approved", Boolean.TRUE.equals(p.getApproved()));
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }

    @PutMapping("/{id}/approval")
    public ResponseEntity<?> setApproval(@PathVariable Long id, @Valid @RequestBody ApprovalRequest req) {
        Caller c = caller();
        if (c.denied()) return msg(HttpStatus.FORBIDDEN, "Only a society admin can do this.");
        UserProfile p = profileRepository.findOneWithToOneRelationships(id).orElse(null);
        if (p == null || p.getAccountType() != AccountType.RESIDENT) return msg(HttpStatus.NOT_FOUND, "Resident not found.");
        if (!sameSociety(c, p)) return msg(HttpStatus.FORBIDDEN, "This resident is not in your society.");
        if (req.approved()) {
            p.setApproved(true);
        } else {
            p.setSociety(null);
            p.setFlat(null);
            p.setApproved(true);
        }
        profileRepository.save(p);
        return msg(HttpStatus.OK, req.approved() ? "Resident approved." : "Resident rejected.");
    }

    private ResponseEntity<?> msg(HttpStatus status, String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("message", text);
        return ResponseEntity.status(status).body(m);
    }
}