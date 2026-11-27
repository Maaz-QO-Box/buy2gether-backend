package com.buy2gether.web.rest;

import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.AccountType;
import com.buy2gether.repository.CustomerOrderLookupRepository;
import com.buy2gether.repository.UserProfileRepository;
import com.buy2gether.security.AuthoritiesConstants;
import com.buy2gether.security.SecurityUtils;
import java.math.BigDecimal;
import java.time.ZoneId;
import java.util.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/analytics")
@Transactional(readOnly = true)
public class AdminAnalyticsResource {

    private final UserProfileRepository profileRepository;
    private final CustomerOrderLookupRepository orderRepository;

    public AdminAnalyticsResource(UserProfileRepository profileRepository, CustomerOrderLookupRepository orderRepository) {
        this.profileRepository = profileRepository;
        this.orderRepository = orderRepository;
    }

    @GetMapping("/overview")
    public ResponseEntity<?> overview() {
        if (!SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        Map<Long, Map<String, BigDecimal>> byUser = new HashMap<>();
        Map<Long, Integer> counts = new HashMap<>();
        for (CustomerOrder o : orderRepository.findAll()) {
            if (o.getUser() == null || o.getPlacedAt() == null || o.getTotal() == null) continue;
            String ym = o.getPlacedAt().atZone(ZoneId.of("Asia/Kolkata")).toLocalDate().toString().substring(0, 7);
            byUser.computeIfAbsent(o.getUser().getId(), k -> new TreeMap<>()).merge(ym, o.getTotal(), BigDecimal::add);
            counts.merge(o.getUser().getId(), 1, Integer::sum);
        }        List<Map<String, Object>> residents = new ArrayList<>();
        Map<String, Map<String, Object>> societies = new LinkedHashMap<>();
        for (UserProfile p : profileRepository.findAllWithToOneRelationships()) {
            if (p.getAccountType() != AccountType.RESIDENT || p.getUser() == null) continue;
            User u = p.getUser();
            Map<String, BigDecimal> months = byUser.getOrDefault(u.getId(), new TreeMap<>());
            BigDecimal total = BigDecimal.ZERO;
            for (BigDecimal v : months.values()) total = total.add(v);
            String sName = p.getSociety() != null ? p.getSociety().getName() : "No society";
            String fn = u.getFirstName() == null ? "" : u.getFirstName();
            String ln = u.getLastName() == null ? "" : u.getLastName();
            Map<String, Object> r = new LinkedHashMap<>();
            r.put("id", p.getId());
            r.put("name", (fn + " " + ln).trim());
            r.put("email", u.getEmail());
            r.put("flat", p.getFlat());
            r.put("society", sName);
            r.put("approved", p.getApproved());
            r.put("orders", counts.getOrDefault(u.getId(), 0));
            r.put("total", total);
            r.put("months", months);
            residents.add(r);
            Map<String, Object> s = societies.get(sName);
            if (s == null) {
                s = new LinkedHashMap<>();
                s.put("society", sName);
                s.put("residents", 0);
                s.put("orders", 0);
                s.put("total", BigDecimal.ZERO);
                s.put("months", new TreeMap<String, BigDecimal>());
                societies.put(sName, s);
            }
            s.put("residents", (Integer) s.get("residents") + 1);
            s.put("orders", (Integer) s.get("orders") + counts.getOrDefault(u.getId(), 0));
            s.put("total", ((BigDecimal) s.get("total")).add(total));
            @SuppressWarnings("unchecked")
            Map<String, BigDecimal> sm = (Map<String, BigDecimal>) s.get("months");
            for (Map.Entry<String, BigDecimal> e : months.entrySet()) sm.merge(e.getKey(), e.getValue(), BigDecimal::add);
        }
        List<Map<String, Object>> sl = new ArrayList<>(societies.values());
        sl.sort((a, b) -> ((BigDecimal) b.get("total")).compareTo((BigDecimal) a.get("total")));
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("residents", residents);
        out.put("societies", sl);
        return ResponseEntity.ok(out);
    }
}