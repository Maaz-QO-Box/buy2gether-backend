package com.buy2gether.web.rest;

import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.OrderLine;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.domain.User;
import com.buy2gether.domain.enumeration.OrderStatus;
import com.buy2gether.repository.CustomerOrderRepository;
import com.buy2gether.repository.SupplierProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.AuthoritiesConstants;
import com.buy2gether.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@Transactional
public class OrderStatusResource {

    private final CustomerOrderRepository orderRepository;
    private final SupplierProfileLookupRepository supplierRepository;
    private final UserRepository userRepository;

    public OrderStatusResource(
        CustomerOrderRepository orderRepository,
        SupplierProfileLookupRepository supplierRepository,
        UserRepository userRepository
    ) {
        this.orderRepository = orderRepository;
        this.supplierRepository = supplierRepository;
        this.userRepository = userRepository;
    }

    public record StatusRequest(@NotNull OrderStatus status) {}

    private record Caller(boolean admin, SupplierProfile supplier) {
        boolean denied() {
            return !admin && supplier == null;
        }
    }
    private Caller caller() {
        boolean admin = SecurityUtils.hasCurrentUserThisAuthority(AuthoritiesConstants.ADMIN);
        User user = SecurityUtils.getCurrentUserLogin().flatMap(userRepository::findOneByLogin).orElse(null);
        SupplierProfile sp = user == null ? null : supplierRepository.findOneByUserId(user.getId()).orElse(null);
        return new Caller(admin, sp);
    }

    private boolean mine(Caller c, OrderLine l) {
        if (c.admin()) return true;
        Product p = l.getProduct();
        return c.supplier() != null && p != null && p.getSupplier() != null && c.supplier().getId().equals(p.getSupplier().getId());
    }

    private boolean owns(Caller c, CustomerOrder o) {
        if (c.admin()) return true;
        for (OrderLine l : o.getLines()) {
            if (mine(c, l)) return true;
        }
        return false;
    }

    private Map<String, Object> toMap(Caller c, CustomerOrder o) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", o.getId());
        m.put("orderCode", o.getOrderCode());
        m.put("status", o.getStatus());
        m.put("total", o.getTotal());
        m.put("placedAt", o.getPlacedAt());
        m.put("slot", o.getSlot());
        m.put("societyId", o.getSociety() == null ? null : o.getSociety().getId());
        m.put("buyer", o.getUser() == null ? null : o.getUser().getLogin());
        List<Map<String, Object>> lines = new ArrayList<>();
        for (OrderLine l : o.getLines()) {
            if (!mine(c, l)) continue;
            Map<String, Object> lm = new LinkedHashMap<>();
            lm.put("product", l.getProduct() == null ? null : l.getProduct().getName());
            lm.put("qty", l.getQty());
            lm.put("paidPrice", l.getPaidPrice());
            lines.add(lm);
        }
        m.put("lines", lines);
        return m;
    }

    @GetMapping("/supplier")
    public ResponseEntity<List<Map<String, Object>>> supplierOrders() {
        Caller c = caller();
        if (c.denied()) return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        List<CustomerOrder> all = new ArrayList<>(orderRepository.findAll());
        all.sort(Comparator.comparing(CustomerOrder::getPlacedAt, Comparator.nullsLast(Comparator.reverseOrder())));
        List<Map<String, Object>> out = new ArrayList<>();
        for (CustomerOrder o : all) {
            if (owns(c, o)) out.add(toMap(c, o));
        }
        return ResponseEntity.ok(out);
    }
    private ResponseEntity<Object> msg(HttpStatus s, String text) {
        Map<String, String> m = new LinkedHashMap<>();
        m.put("message", text);
        return ResponseEntity.status(s).body(m);
    }

    private boolean allowed(OrderStatus from, OrderStatus to) {
        if (from == null) return false;
        switch (from) {
            case PLACED:
                return to == OrderStatus.PACKED || to == OrderStatus.CANCELLED;
            case PACKED:
                return to == OrderStatus.OUT_FOR_DELIVERY || to == OrderStatus.CANCELLED;
            case OUT_FOR_DELIVERY:
                return to == OrderStatus.DELIVERED;
            default:
                return false;
        }
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Object> changeStatus(@PathVariable Long id, @Valid @RequestBody StatusRequest req) {
        Caller c = caller();
        if (c.denied()) return msg(HttpStatus.FORBIDDEN, "Only suppliers and admins can change order status");
        CustomerOrder o = orderRepository.findById(id).orElse(null);
        if (o == null) return msg(HttpStatus.NOT_FOUND, "Order not found");
        if (!owns(c, o)) return msg(HttpStatus.FORBIDDEN, "This order has none of your products");
        if (!allowed(o.getStatus(), req.status())) {
            return msg(HttpStatus.BAD_REQUEST, "Cannot move order from " + o.getStatus() + " to " + req.status());
        }
        o.setStatus(req.status());
        orderRepository.save(o);
        return ResponseEntity.ok(toMap(c, o));
    }
}