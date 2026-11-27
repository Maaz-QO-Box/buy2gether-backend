package com.buy2gether.web.rest;

import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.OrderLine;
import com.buy2gether.domain.User;
import com.buy2gether.repository.CustomerOrderLookupRepository;
import com.buy2gether.repository.OrderLineLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Transactional
public class OrderMineResource {

    private final CustomerOrderLookupRepository orderLookup;
    private final OrderLineLookupRepository lineLookup;
    private final UserRepository userRepository;

    public OrderMineResource(
        CustomerOrderLookupRepository orderLookup,
        OrderLineLookupRepository lineLookup,
        UserRepository userRepository
    ) {
        this.orderLookup = orderLookup;
        this.lineLookup = lineLookup;
        this.userRepository = userRepository;
    }

    @GetMapping("/mine")
    public ResponseEntity<List<Map<String, Object>>> mine() {
        List<Map<String, Object>> out = new ArrayList<>();
        User user = SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
        if (user == null) {
            return ResponseEntity.ok(out);
        }
        for (CustomerOrder o : orderLookup.findAllByUserIdOrderByPlacedAtDesc(user.getId())) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("orderCode", o.getOrderCode());
            m.put("subtotal", o.getSubtotal());
            m.put("deliveryFee", o.getDeliveryFee());
            m.put("total", o.getTotal());
            m.put("savings", o.getSavings());
            m.put("status", o.getStatus().name());
            m.put("placedAt", o.getPlacedAt().toEpochMilli());
            m.put("slot", o.getSlot());
            List<Map<String, Object>> lines = new ArrayList<>();
            for (OrderLine l : lineLookup.findAllByOrderId(o.getId())) {
                Map<String, Object> lm = new LinkedHashMap<>();
                lm.put("productId", l.getProduct().getId());
                lm.put("qty", l.getQty());
                lm.put("paidPrice", l.getPaidPrice());
                lines.add(lm);
            }
            m.put("lines", lines);
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }
}