package com.buy2gether.web.rest;

import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.OrderStatus;
import com.buy2gether.repository.CampaignLookupRepository;
import com.buy2gether.repository.CustomerOrderLookupRepository;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.repository.ProfileBySocietyRepository;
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
@RequestMapping("/api/society-overview")
@Transactional(readOnly = true)
public class SocietyOverviewResource {

    private final CustomerOrderLookupRepository orderRepository;
    private final ProfileBySocietyRepository societyProfiles;
    private final UserProfileLookupRepository profileRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final CampaignLookupRepository campaignRepository;

    public SocietyOverviewResource(
        CustomerOrderLookupRepository orderRepository,
        ProfileBySocietyRepository societyProfiles,
        UserProfileLookupRepository profileRepository,
        UserRepository userRepository,
        ProductRepository productRepository,
        CampaignLookupRepository campaignRepository
    ) {
        this.orderRepository = orderRepository;
        this.societyProfiles = societyProfiles;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
        this.campaignRepository = campaignRepository;
    }

    @GetMapping
    public ResponseEntity<?> overview() {
        User user = SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
        UserProfile me = user == null ? null : profileRepository.findOneByUserId(user.getId()).orElse(null);
        if (me == null || me.getSociety() == null || me.getAccountType() != AccountType.SOCIETY_ADMIN) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Long sid = me.getSociety().getId();
        int approved = 0;
        int pending = 0;
        for (UserProfile p : societyProfiles.findAllBySocietyId(sid)) {
            if (p.getAccountType() != AccountType.RESIDENT) continue;
            if (Boolean.TRUE.equals(p.getApproved())) approved++;
            else pending++;
        }
        int orders = 0;
        int delivered = 0;
        BigDecimal spent = BigDecimal.ZERO;
        BigDecimal saved = BigDecimal.ZERO;
        for (CustomerOrder o : orderRepository.findAllBySocietyId(sid)) {
            if (o.getStatus() == OrderStatus.CANCELLED) continue;
            orders++;
            if (o.getStatus() == OrderStatus.DELIVERED) delivered++;
            if (o.getTotal() != null) spent = spent.add(o.getTotal());
            if (o.getSavings() != null) saved = saved.add(o.getSavings());
        }
        Set<Long> paused = new HashSet<>();
        for (var c : campaignRepository.findAllBySocietyId(sid)) {
            if (c.getStatus() == CampaignStatus.PAUSED) paused.add(c.getProduct().getId());
        }
        int active = 0;
        for (var p : productRepository.findAll()) {
            if (Boolean.TRUE.equals(p.getActive()) && !paused.contains(p.getId())) active++;
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("approvedResidents", approved);
        m.put("pendingResidents", pending);
        m.put("orders", orders);
        m.put("delivered", delivered);
        m.put("totalSpent", spent);
        m.put("totalSaved", saved);
        m.put("activeCampaigns", active);
        return ResponseEntity.ok(m);
    }
}