package com.buy2gether.domain;

import com.buy2gether.domain.enumeration.Unit;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * A Product.
 */
@Entity
@Table(name = "product")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Product implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 120)
    @Column(name = "name", length = 120, nullable = false)
    private String name;

    @Size(max = 120)
    @Column(name = "name_te", length = 120)
    private String nameTe;

    @Size(max = 120)
    @Column(name = "name_hi", length = 120)
    private String nameHi;

    @Size(max = 120)
    @Column(name = "name_kn", length = 120)
    private String nameKn;

    @Size(max = 120)
    @Column(name = "name_ta", length = 120)
    private String nameTa;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "unit", nullable = false)
    private Unit unit;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "regular_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal regularPrice;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "floor_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal floorPrice;

    @DecimalMin(value = "0")
    @DecimalMax(value = "28")
    @Column(name = "gst_rate", precision = 21, scale = 2)
    private BigDecimal gstRate;

    @Size(max = 10)
    @Column(name = "hsn_code", length = 10)
    private String hsnCode;

    @Size(max = 60)
    @Column(name = "image_key", length = 60)
    private String imageKey;

    @Size(max = 1000)
    @Column(name = "keywords", length = 1000)
    private String keywords;

    @Column(name = "fresh")
    private Boolean fresh;

    @Column(name = "active")
    private Boolean active;

    @DecimalMin(value = "0")
    @Column(name = "stock", precision = 21, scale = 2)
    private BigDecimal stock;

    @Column(name = "closes_at")
    private Instant closesAt;

    @ManyToOne(optional = false)
    @NotNull
    private Category category;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "user" }, allowSetters = true)
    private SupplierProfile supplier;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "product")
    @JsonIgnoreProperties(value = { "product" }, allowSetters = true)
    private Set<PriceTier> tiers = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Product id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return this.name;
    }

    public Product name(String name) {
        this.setName(name);
        return this;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameTe() {
        return this.nameTe;
    }

    public Product nameTe(String nameTe) {
        this.setNameTe(nameTe);
        return this;
    }

    public void setNameTe(String nameTe) {
        this.nameTe = nameTe;
    }

    public String getNameHi() {
        return this.nameHi;
    }

    public Product nameHi(String nameHi) {
        this.setNameHi(nameHi);
        return this;
    }

    public void setNameHi(String nameHi) {
        this.nameHi = nameHi;
    }

    public String getNameKn() {
        return this.nameKn;
    }

    public Product nameKn(String nameKn) {
        this.setNameKn(nameKn);
        return this;
    }

    public void setNameKn(String nameKn) {
        this.nameKn = nameKn;
    }

    public String getNameTa() {
        return this.nameTa;
    }

    public Product nameTa(String nameTa) {
        this.setNameTa(nameTa);
        return this;
    }

    public void setNameTa(String nameTa) {
        this.nameTa = nameTa;
    }

    public Unit getUnit() {
        return this.unit;
    }

    public Product unit(Unit unit) {
        this.setUnit(unit);
        return this;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public BigDecimal getRegularPrice() {
        return this.regularPrice;
    }

    public Product regularPrice(BigDecimal regularPrice) {
        this.setRegularPrice(regularPrice);
        return this;
    }

    public void setRegularPrice(BigDecimal regularPrice) {
        this.regularPrice = regularPrice;
    }

    public BigDecimal getFloorPrice() {
        return this.floorPrice;
    }

    public Product floorPrice(BigDecimal floorPrice) {
        this.setFloorPrice(floorPrice);
        return this;
    }

    public void setFloorPrice(BigDecimal floorPrice) {
        this.floorPrice = floorPrice;
    }

    public BigDecimal getGstRate() {
        return this.gstRate;
    }

    public Product gstRate(BigDecimal gstRate) {
        this.setGstRate(gstRate);
        return this;
    }

    public void setGstRate(BigDecimal gstRate) {
        this.gstRate = gstRate;
    }

    public String getHsnCode() {
        return this.hsnCode;
    }

    public Product hsnCode(String hsnCode) {
        this.setHsnCode(hsnCode);
        return this;
    }

    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
    }

    public String getImageKey() {
        return this.imageKey;
    }

    public Product imageKey(String imageKey) {
        this.setImageKey(imageKey);
        return this;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getKeywords() {
        return this.keywords;
    }

    public Product keywords(String keywords) {
        this.setKeywords(keywords);
        return this;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public Boolean getFresh() {
        return this.fresh;
    }

    public Product fresh(Boolean fresh) {
        this.setFresh(fresh);
        return this;
    }

    public void setFresh(Boolean fresh) {
        this.fresh = fresh;
    }

    public Boolean getActive() {
        return this.active;
    }

    public Product active(Boolean active) {
        this.setActive(active);
        return this;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public BigDecimal getStock() {
        return this.stock;
    }

    public Product stock(BigDecimal stock) {
        this.setStock(stock);
        return this;
    }

    public void setStock(BigDecimal stock) {
        this.stock = stock;
    }

    public Instant getClosesAt() {
        return this.closesAt;
    }

    public Product closesAt(Instant closesAt) {
        this.setClosesAt(closesAt);
        return this;
    }

    public void setClosesAt(Instant closesAt) {
        this.closesAt = closesAt;
    }

    public Category getCategory() {
        return this.category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public Product category(Category category) {
        this.setCategory(category);
        return this;
    }

    public SupplierProfile getSupplier() {
        return this.supplier;
    }

    public void setSupplier(SupplierProfile supplierProfile) {
        this.supplier = supplierProfile;
    }

    public Product supplier(SupplierProfile supplierProfile) {
        this.setSupplier(supplierProfile);
        return this;
    }

    public Set<PriceTier> getTiers() {
        return this.tiers;
    }

    public void setTiers(Set<PriceTier> priceTiers) {
        if (this.tiers != null) {
            this.tiers.forEach(i -> i.setProduct(null));
        }
        if (priceTiers != null) {
            priceTiers.forEach(i -> i.setProduct(this));
        }
        this.tiers = priceTiers;
    }

    public Product tiers(Set<PriceTier> priceTiers) {
        this.setTiers(priceTiers);
        return this;
    }

    public Product addTiers(PriceTier priceTier) {
        this.tiers.add(priceTier);
        priceTier.setProduct(this);
        return this;
    }

    public Product removeTiers(PriceTier priceTier) {
        this.tiers.remove(priceTier);
        priceTier.setProduct(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Product)) {
            return false;
        }
        return getId() != null && getId().equals(((Product) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Product{" +
            "id=" + getId() +
            ", name='" + getName() + "'" +
            ", nameTe='" + getNameTe() + "'" +
            ", nameHi='" + getNameHi() + "'" +
            ", nameKn='" + getNameKn() + "'" +
            ", nameTa='" + getNameTa() + "'" +
            ", unit='" + getUnit() + "'" +
            ", regularPrice=" + getRegularPrice() +
            ", floorPrice=" + getFloorPrice() +
            ", gstRate=" + getGstRate() +
            ", hsnCode='" + getHsnCode() + "'" +
            ", imageKey='" + getImageKey() + "'" +
            ", keywords='" + getKeywords() + "'" +
            ", fresh='" + getFresh() + "'" +
            ", active='" + getActive() + "'" +
            ", stock=" + getStock() +
            ", closesAt='" + getClosesAt() + "'" +
            "}";
    }
}
