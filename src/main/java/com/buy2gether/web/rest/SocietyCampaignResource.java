package com.buy2gether.web.rest;

import com.buy2gether.domain.Campaign;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.FulfilStatus;
import com.buy2gether.repository.CampaignLookupRepository;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import java.math.BigDecimal;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/society-campaigns")
@Transactional
public class SocietyCampaignResource {

    private final ProductRepository productRepository;
    private final CampaignLookupRepository campaignRepository;
    private final UserProfileLookupRepository profileRepository;
    private final UserRepository userRepository;

    public SocietyCampaignResource(
        ProductRepository productRepository,
        CampaignLookupRepository campaignRepository,
        UserProfileLookupRepository profileRepository,
        UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.campaignRepository = campaignRepository;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    private UserProfile adminProfile() {
        User user = SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
        UserProfile p = user == null ? null : profileRepository.findOneByUserId(user.getId()).orElse(null);
        if (p == null || p.getSociety() == null || p.getAccountType() != AccountType.SOCIETY_ADMIN) return null;
        return p;
    }

    @GetMapping
    public ResponseEntity<?> list() {
        UserProfile me = adminProfile();
        if (me == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        Map<Long, Campaign> byProduct = new HashMap<>();
        for (Campaign c : campaignRepository.findAllBySocietyId(me.getSociety().getId())) {
            byProduct.put(c.getProduct().getId(), c);
        }
        List<Map<String, Object>> out = new ArrayList<>();
        for (Product p : productRepository.findAll()) {
            if (!Boolean.TRUE.equals(p.getActive())) continue;
            Campaign c = byProduct.get(p.getId());
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("productId", p.getId());
            m.put("name", p.getName());
            m.put("unit", String.valueOf(p.getUnit()));
            m.put("confirmedQty", c == null ? BigDecimal.ZERO : c.getConfirmedQty());
            m.put("households", c == null ? 0 : c.getHouseholds());
            m.put("status", c == null || c.getStatus() == null ? "OPEN" : c.getStatus().name());
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }
    public record PauseRequest(boolean paused) {}

    @PutMapping("/{productId}/pause")
    public ResponseEntity<?> pause(@PathVariable Long productId, @RequestBody PauseRequest req) {
        UserProfile me = adminProfile();
        if (me == null) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        Product p = productRepository.findById(productId).orElse(null);
        if (p == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        Campaign c = campaignRepository.findOneByProductIdAndSocietyId(productId, me.getSociety().getId()).orElse(null);
        if (c == null) {
            c = new Campaign();
            c.setProduct(p);
            c.setSociety(me.getSociety());
            c.setConfirmedQty(BigDecimal.ZERO);
            c.setHouseholds(0);
            c.setFulfilStatus(FulfilStatus.AWAITING);
            c.setClosesAt(p.getClosesAt());
        }
        c.setStatus(req.paused() ? CampaignStatus.PAUSED : CampaignStatus.OPEN);
        campaignRepository.save(c);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("productId", productId);
        m.put("status", c.getStatus().name());
        return ResponseEntity.ok(m);
    }
}