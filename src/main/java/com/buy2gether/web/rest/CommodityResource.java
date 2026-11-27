package com.buy2gether.web.rest;

import com.buy2gether.domain.Category;
import com.buy2gether.domain.PriceTier;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.domain.User;
import com.buy2gether.domain.enumeration.Unit;
import com.buy2gether.repository.CategoryRepository;
import com.buy2gether.repository.PriceTierRepository;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.repository.SupplierProfileLookupRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.security.AuthoritiesConstants;
import com.buy2gether.security.SecurityUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/commodities")
@Transactional
public class CommodityResource {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final PriceTierRepository tierRepository;
    private final SupplierProfileLookupRepository supplierRepository;
    private final UserRepository userRepository;

    public CommodityResource(
        ProductRepository productRepository,
        CategoryRepository categoryRepository,
        PriceTierRepository tierRepository,
        SupplierProfileLookupRepository supplierRepository,
        UserRepository userRepository
    ) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.tierRepository = tierRepository;
        this.supplierRepository = supplierRepository;
        this.userRepository = userRepository;
    }

    public record TierRequest(@NotNull @DecimalMin("0.01") BigDecimal minQty, @NotNull @DecimalMin("0.01") BigDecimal price) {}

    public record CommodityRequest(
        @NotBlank @Size(max = 100) String name,
        @Size(max = 100) String nameTe,
        @Size(max = 100) String nameHi,
        @Size(max = 100) String nameKn,
        @Size(max = 100) String nameTa,
        @NotNull Unit unit,
        @NotNull @DecimalMin("0.01") BigDecimal regularPrice,
        @DecimalMin("0.01") BigDecimal floorPrice,
        @DecimalMin("0") BigDecimal gstRate,
        @Size(max = 10) String hsnCode,
        @Size(max = 100) String imageKey,
        @Size(max = 255) String keywords,
        Boolean fresh,
        Boolean active,
        @DecimalMin("0") BigDecimal stock,
        Instant closesAt,
        Long categoryId,
        Long supplierId,
        @Valid List<TierRequest> tiers
    ) {}
    @PostMapping
    public ResponseEntity<Map<String, Object>> create(@Valid @RequestBody CommodityRequest req) {
        Caller c = caller();
        if (c.denied()) {
            return msg(HttpStatus.FORBIDDEN, "Only admins and suppliers can add commodities.");
        }
        SupplierProfile sup = c.supplier();
        if (c.admin() && req.supplierId() != null) {
            sup = supplierRepository.findById(req.supplierId()).orElse(null);
            if (sup == null) {
                return msg(HttpStatus.BAD_REQUEST, "Supplier not found.");
            }
        }
        Category cat = null;
        if (req.categoryId() != null) {
            cat = categoryRepository.findById(req.categoryId()).orElse(null);
            if (cat == null) {
                return msg(HttpStatus.BAD_REQUEST, "Category not found.");
            }
        }
        if (cat == null) {
            return msg(HttpStatus.BAD_REQUEST, "categoryId is required.");
        }
        if (sup == null) {
            return msg(HttpStatus.BAD_REQUEST, "A supplier is required. Admins must send supplierId.");
        }
        Product p = new Product();
        apply(p, req, cat, sup);
        p = productRepository.save(p);
        saveTiers(p, req.tiers());
        return ResponseEntity.status(HttpStatus.CREATED).body(toMap(p));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> update(@PathVariable Long id, @Valid @RequestBody CommodityRequest req) {
        Caller c = caller();
        if (c.denied()) {
            return msg(HttpStatus.FORBIDDEN, "Only admins and suppliers can edit commodities.");
        }
        Product p = productRepository.findById(id).orElse(null);
        if (p == null) {
            return msg(HttpStatus.NOT_FOUND, "Commodity not found.");
        }
        if (!owns(c, p)) {
            return msg(HttpStatus.FORBIDDEN, "You can only edit your own commodities.");
        }
        Category cat = p.getCategory();
        if (req.categoryId() != null) {
            cat = categoryRepository.findById(req.categoryId()).orElse(null);
            if (cat == null) {
                return msg(HttpStatus.BAD_REQUEST, "Category not found.");
            }
        }
        apply(p, req, cat, p.getSupplier());
        p = productRepository.save(p);
        if (req.tiers() != null) {
            saveTiers(p, req.tiers());
        }
        return ResponseEntity.ok(toMap(p));
    }

    private void apply(Product p, CommodityRequest r, Category cat, SupplierProfile sup) {
        p.setName(r.name().trim());
        p.setNameTe(r.nameTe());
        p.setNameHi(r.nameHi());
        p.setNameKn(r.nameKn());
        p.setNameTa(r.nameTa());
        p.setUnit(r.unit());
        p.setRegularPrice(r.regularPrice());
        p.setFloorPrice(r.floorPrice() != null ? r.floorPrice() : r.regularPrice());
        p.setGstRate(r.gstRate() != null ? r.gstRate() : BigDecimal.ZERO);
        p.setHsnCode(r.hsnCode());
        p.setImageKey(r.imageKey());
        p.setKeywords(r.keywords());
        p.setFresh(r.fresh() != null ? r.fresh() : Boolean.FALSE);
        p.setActive(r.active() != null ? r.active() : Boolean.TRUE);
        p.setStock(r.stock() != null ? r.stock() : BigDecimal.ZERO);
        p.setClosesAt(r.closesAt());
        p.setCategory(cat);
        p.setSupplier(sup);
    }

    private void saveTiers(Product p, List<TierRequest> tiers) {
        for (PriceTier old : new java.util.ArrayList<>(p.getTiers())) {
            tierRepository.delete(old);
        }
        p.getTiers().clear();
        if (tiers == null) {
            return;
        }
        for (TierRequest tr : tiers) {
            PriceTier t = new PriceTier();
            t.setMinQty(tr.minQty());
            t.setPrice(tr.price());
            t.setProduct(p);
            t = tierRepository.save(t);
            p.getTiers().add(t);
        }
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, Object>> hide(@PathVariable Long id) {
        Caller c = caller();
        if (c.denied()) {
            return msg(HttpStatus.FORBIDDEN, "Only admins and suppliers can remove commodities.");
        }
        Product p = productRepository.findById(id).orElse(null);
        if (p == null) {
            return msg(HttpStatus.NOT_FOUND, "Commodity not found.");
        }
        if (!owns(c, p)) {
            return msg(HttpStatus.FORBIDDEN, "You can only remove your own commodities.");
        }
        p.setActive(false);
        productRepository.save(p);
        return msg(HttpStatus.OK, "Commodity hidden. Old orders are not affected.");
    }

    @GetMapping("/mine")
    public ResponseEntity<List<Map<String, Object>>> mine() {
        Caller c = caller();
        if (c.denied()) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        List<Map<String, Object>> out = productRepository
            .findAll()
            .stream()
            .filter(p -> c.admin() || (p.getSupplier() != null && p.getSupplier().getId().equals(c.supplier().getId())))
            .map(this::toMap)
            .toList();
        return ResponseEntity.ok(out);
    }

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

    private boolean owns(Caller c, Product p) {
        if (c.admin()) {
            return true;
        }
        return p.getSupplier() != null && c.supplier() != null && p.getSupplier().getId().equals(c.supplier().getId());
    }

    private Map<String, Object> toMap(Product p) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", p.getId());
        m.put("name", p.getName());
        m.put("unit", p.getUnit());
        m.put("regularPrice", p.getRegularPrice());
        m.put("floorPrice", p.getFloorPrice());
        m.put("gstRate", p.getGstRate());
        m.put("stock", p.getStock());
        m.put("active", p.getActive());
        m.put("fresh", p.getFresh());
        m.put("categoryId", p.getCategory() == null ? null : p.getCategory().getId());
        m.put("supplierId", p.getSupplier() == null ? null : p.getSupplier().getId());
        m.put("tiers", p.getTiers().stream().map(t -> Map.of("minQty", t.getMinQty(), "price", t.getPrice())).toList());
        return m;
    }

    private ResponseEntity<Map<String, Object>> msg(HttpStatus status, String text) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("message", text);
        return ResponseEntity.status(status).body(m);
    }
}