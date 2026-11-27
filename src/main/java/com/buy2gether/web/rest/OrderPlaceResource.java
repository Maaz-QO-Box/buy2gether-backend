package com.buy2gether.web.rest;

import com.buy2gether.domain.Campaign;
import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.OrderLine;
import com.buy2gether.domain.PriceTier;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.domain.UserProfile;
import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.FulfilStatus;
import com.buy2gether.domain.enumeration.OrderStatus;
import com.buy2gether.domain.enumeration.PaymentStatus;
import com.buy2gether.repository.CampaignLookupRepository;
import com.buy2gether.repository.CustomerOrderRepository;
import com.buy2gether.repository.OrderLineLookupRepository;
import com.buy2gether.repository.OrderLineRepository;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.repository.UserProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

/**
 * Orders. The shared order-creating code lives in createOrder().
 * - place():     the old "place now" button (order starts as PENDING). To be closed once PayU is live.
 * - quote():     checks a cart and returns the exact total to charge (used before sending the person to PayU).
 * - placePaid(): creates the order AFTER PayU confirmed the payment (order starts as PAID).
 */
@RestController
@RequestMapping("/api/orders")
@Transactional
public class OrderPlaceResource {

    private static final BigDecimal DELIVERY_FEE = new BigDecimal("20");

    private final ProductRepository productRepository;
    private final CampaignLookupRepository campaignRepository;
    private final OrderLineLookupRepository lineLookup;
    private final CustomerOrderRepository orderRepository;
    private final OrderLineRepository orderLineRepository;
    private final UserProfileLookupRepository profileRepository;
    private final UserRepository userRepository;

    public OrderPlaceResource(
        ProductRepository productRepository,
        CampaignLookupRepository campaignRepository,
        OrderLineLookupRepository lineLookup,
        CustomerOrderRepository orderRepository,
        OrderLineRepository orderLineRepository,
        UserProfileLookupRepository profileRepository,
        UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.campaignRepository = campaignRepository;
        this.lineLookup = lineLookup;
        this.orderRepository = orderRepository;
        this.orderLineRepository = orderLineRepository;
        this.profileRepository = profileRepository;
        this.userRepository = userRepository;
    }

    public record LineRequest(@NotNull Long productId, @NotNull @DecimalMin("0.01") BigDecimal qty) {}

    public record PlaceRequest(@NotEmpty @Valid List<LineRequest> lines, @Size(max = 60) String slot) {}

    /** Result of checking a cart before payment: either an error, or the exact total to charge. */
    public record Quote(HttpStatus status, String error, BigDecimal total) {}

    private ResponseEntity<Map<String, Object>> msg(HttpStatus s, String m) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", m);
        return ResponseEntity.status(s).body(body);
    }

    private UserProfile profileFor(String login) {
        User user = userRepository.findOneByLogin(login).orElse(null);
        return user == null ? null : profileRepository.findOneByUserId(user.getId()).orElse(null);
    }

    private UserProfile myProfile() {
        String login = SecurityUtils.getCurrentUserLogin().orElse(null);
        return login == null ? null : profileFor(login);
    }

    private BigDecimal priceFor(Product p, BigDecimal qty) {
        BigDecimal price = p.getRegularPrice();
        List<PriceTier> tiers = new ArrayList<>(p.getTiers());
        tiers.sort(Comparator.comparing(PriceTier::getMinQty));
        for (PriceTier t : tiers) {
            if (qty.compareTo(t.getMinQty()) >= 0) {
                price = t.getPrice();
            }
        }
        if (p.getFloorPrice() != null && price.compareTo(p.getFloorPrice()) < 0) {
            price = p.getFloorPrice();
        }
        return price;
    }

    /** The checks that must pass before an order (or a payment) can start. Returns null when everything is fine. */
    private ResponseEntity<Map<String, Object>> validate(UserProfile prof, List<LineRequest> lines) {
        if (prof == null || prof.getSociety() == null) {
            return msg(HttpStatus.BAD_REQUEST, "Your profile has no society. Complete your profile first.");
        }
        if (!Boolean.TRUE.equals(prof.getApproved())) {
            return msg(HttpStatus.FORBIDDEN, "Your society admin has not approved your account yet.");
        }
        Society soc = prof.getSociety();
        for (LineRequest l : lines) {
            Product p = productRepository.findById(l.productId()).orElse(null);
            if (p == null || !Boolean.TRUE.equals(p.getActive())) {
                return msg(HttpStatus.BAD_REQUEST, "Product " + l.productId() + " is not available.");
            }
            if (p.getStock() != null && l.qty().compareTo(p.getStock()) > 0) {
                return msg(HttpStatus.BAD_REQUEST, p.getName() + " has only " + p.getStock() + " in stock.");
            }
            Campaign pc = campaignRepository.findOneByProductIdAndSocietyId(p.getId(), soc.getId()).orElse(null);
            if (pc != null && pc.getStatus() == CampaignStatus.PAUSED) {
                return msg(HttpStatus.BAD_REQUEST, p.getName() + " is paused by your society admin.");
            }
        }
        return null;
    }

    private ResponseEntity<Map<String, Object>> createOrder(
        UserProfile prof,
        List<LineRequest> lines,
        String slot,
        String orderCode,
        PaymentStatus pay
    ) {
        ResponseEntity<Map<String, Object>> bad = validate(prof, lines);
        if (bad != null) {
            return bad;
        }
        Society soc = prof.getSociety();
        User user = prof.getUser();
        List<Product> prods = new ArrayList<>();
        for (LineRequest l : lines) {
            prods.add(productRepository.findById(l.productId()).orElseThrow());
        }
        CustomerOrder o = new CustomerOrder();
        o.setOrderCode(orderCode != null ? orderCode : "B2G" + (System.currentTimeMillis() % 100000000L));
        o.setStatus(OrderStatus.PLACED);
        o.setPaymentStatus(pay);
        o.setPlacedAt(Instant.now());
        o.setUser(user);
        o.setSociety(soc);
        o.setSlot(slot);
        o.setSubtotal(BigDecimal.ZERO);
        o.setDeliveryFee(DELIVERY_FEE);
        o.setTotal(BigDecimal.ZERO);
        o = orderRepository.save(o);
        BigDecimal subtotal = BigDecimal.ZERO;
        BigDecimal regularTotal = BigDecimal.ZERO;
        List<Map<String, Object>> outLines = new ArrayList<>();
        for (int i = 0; i < lines.size(); i++) {
            Product p = prods.get(i);
            BigDecimal qty = lines.get(i).qty();
            Campaign c = campaignRepository.findOneByProductIdAndSocietyId(p.getId(), soc.getId()).orElse(null);
            if (c == null) {
                c = new Campaign();
                c.setProduct(p);
                c.setSociety(soc);
                c.setConfirmedQty(BigDecimal.ZERO);
                c.setHouseholds(0);
                c.setStatus(CampaignStatus.OPEN);
                c.setFulfilStatus(FulfilStatus.AWAITING);
                c.setClosesAt(p.getClosesAt());
            }
            BigDecimal paid = priceFor(p, c.getConfirmedQty().add(qty));
            boolean first = !lineLookup.existsByOrderUserIdAndProductId(user.getId(), p.getId());
            c.setConfirmedQty(c.getConfirmedQty().add(qty));
            if (first) {
                c.setHouseholds(c.getHouseholds() + 1);
            }
            c = campaignRepository.save(c);
            if (p.getStock() != null) {
                p.setStock(p.getStock().subtract(qty));
                productRepository.save(p);
            }
            BigDecimal lineTotal = paid.multiply(qty).setScale(2, RoundingMode.HALF_UP);
            OrderLine ol = new OrderLine();
            ol.setOrder(o);
            ol.setProduct(p);
            ol.setQty(qty);
            ol.setPaidPrice(paid);
            ol.setGstRate(p.getGstRate());
            ol.setLineTotal(lineTotal);
            orderLineRepository.save(ol);
            subtotal = subtotal.add(lineTotal);
            regularTotal = regularTotal.add(p.getRegularPrice().multiply(qty));
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("productId", p.getId());
            m.put("name", p.getName());
            m.put("qty", qty);
            m.put("paidPrice", paid);
            m.put("campaignConfirmedQty", c.getConfirmedQty());
            m.put("campaignHouseholds", c.getHouseholds());
            outLines.add(m);
        }
        o.setSubtotal(subtotal.setScale(2, RoundingMode.HALF_UP));
        o.setTotal(subtotal.add(DELIVERY_FEE).setScale(2, RoundingMode.HALF_UP));
        o.setSavings(regularTotal.subtract(subtotal).setScale(2, RoundingMode.HALF_UP));
        o = orderRepository.save(o);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("id", o.getId());
        body.put("orderCode", o.getOrderCode());
        body.put("subtotal", o.getSubtotal());
        body.put("deliveryFee", o.getDeliveryFee());
        body.put("total", o.getTotal());
        body.put("savings", o.getSavings());
        body.put("status", o.getStatus());
        body.put("placedAt", o.getPlacedAt());
        body.put("slot", o.getSlot());
        body.put("lines", outLines);
        return ResponseEntity.status(HttpStatus.CREATED).body(body);
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyAuthority('ROLE_ADMIN')")
    @PostMapping("/place")
    public ResponseEntity<Map<String, Object>> place(@Valid @RequestBody PlaceRequest req) {
        return createOrder(myProfile(), req.lines(), req.slot(), null, PaymentStatus.PENDING);
    }

    /** Checks the cart and works out the exact total to charge, without saving anything. */
    public Quote quote(String login, List<LineRequest> lines) {
        UserProfile prof = profileFor(login);
        ResponseEntity<Map<String, Object>> bad = validate(prof, lines);
        if (bad != null) {
            Object m = bad.getBody() == null ? null : bad.getBody().get("message");
            return new Quote(HttpStatus.valueOf(bad.getStatusCode().value()), m == null ? "Cannot place this order." : m.toString(), null);
        }
        Society soc = prof.getSociety();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (LineRequest l : lines) {
            Product p = productRepository.findById(l.productId()).orElseThrow();
            Campaign c = campaignRepository.findOneByProductIdAndSocietyId(p.getId(), soc.getId()).orElse(null);
            BigDecimal already = c == null ? BigDecimal.ZERO : c.getConfirmedQty();
            BigDecimal paid = priceFor(p, already.add(l.qty()));
            subtotal = subtotal.add(paid.multiply(l.qty()).setScale(2, RoundingMode.HALF_UP));
        }
        return new Quote(HttpStatus.OK, null, subtotal.add(DELIVERY_FEE).setScale(2, RoundingMode.HALF_UP));
    }

    /** Creates the order AFTER PayU confirmed the payment. The PayU transaction id becomes the order code. */
    public ResponseEntity<Map<String, Object>> placePaid(String login, List<LineRequest> lines, String slot, String orderCode) {
        return createOrder(profileFor(login), lines, slot, orderCode, PaymentStatus.PAID);
    }

    @GetMapping("/campaigns")
    public ResponseEntity<List<Map<String, Object>>> campaigns() {
        UserProfile prof = myProfile();
        List<Map<String, Object>> out = new ArrayList<>();
        if (prof != null && prof.getSociety() != null) {
            for (Campaign c : campaignRepository.findAllBySocietyId(prof.getSociety().getId())) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("productId", c.getProduct().getId());
                m.put("confirmedQty", c.getConfirmedQty());
                m.put("households", c.getHouseholds());
                out.add(m);
            }
        }
        return ResponseEntity.ok(out);
    }
}