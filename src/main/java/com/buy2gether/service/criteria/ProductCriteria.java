package com.buy2gether.service.criteria;

import com.buy2gether.domain.enumeration.Unit;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.buy2gether.domain.Product} entity. This class is used
 * in {@link com.buy2gether.web.rest.ProductResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /products?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductCriteria implements Serializable, Criteria {

    /**
     * Class for filtering Unit
     */
    public static class UnitFilter extends Filter<Unit> {

        public UnitFilter() {}

        public UnitFilter(UnitFilter filter) {
            super(filter);
        }

        @Override
        public UnitFilter copy() {
            return new UnitFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter name;

    private StringFilter nameTe;

    private StringFilter nameHi;

    private StringFilter nameKn;

    private StringFilter nameTa;

    private UnitFilter unit;

    private BigDecimalFilter regularPrice;

    private BigDecimalFilter floorPrice;

    private BigDecimalFilter gstRate;

    private StringFilter hsnCode;

    private StringFilter imageKey;

    private StringFilter keywords;

    private BooleanFilter fresh;

    private BooleanFilter active;

    private BigDecimalFilter stock;

    private InstantFilter closesAt;

    private LongFilter categoryId;

    private LongFilter supplierId;

    private LongFilter tiersId;

    private Boolean distinct;

    public ProductCriteria() {}

    public ProductCriteria(ProductCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.name = other.optionalName().map(StringFilter::copy).orElse(null);
        this.nameTe = other.optionalNameTe().map(StringFilter::copy).orElse(null);
        this.nameHi = other.optionalNameHi().map(StringFilter::copy).orElse(null);
        this.nameKn = other.optionalNameKn().map(StringFilter::copy).orElse(null);
        this.nameTa = other.optionalNameTa().map(StringFilter::copy).orElse(null);
        this.unit = other.optionalUnit().map(UnitFilter::copy).orElse(null);
        this.regularPrice = other.optionalRegularPrice().map(BigDecimalFilter::copy).orElse(null);
        this.floorPrice = other.optionalFloorPrice().map(BigDecimalFilter::copy).orElse(null);
        this.gstRate = other.optionalGstRate().map(BigDecimalFilter::copy).orElse(null);
        this.hsnCode = other.optionalHsnCode().map(StringFilter::copy).orElse(null);
        this.imageKey = other.optionalImageKey().map(StringFilter::copy).orElse(null);
        this.keywords = other.optionalKeywords().map(StringFilter::copy).orElse(null);
        this.fresh = other.optionalFresh().map(BooleanFilter::copy).orElse(null);
        this.active = other.optionalActive().map(BooleanFilter::copy).orElse(null);
        this.stock = other.optionalStock().map(BigDecimalFilter::copy).orElse(null);
        this.closesAt = other.optionalClosesAt().map(InstantFilter::copy).orElse(null);
        this.categoryId = other.optionalCategoryId().map(LongFilter::copy).orElse(null);
        this.supplierId = other.optionalSupplierId().map(LongFilter::copy).orElse(null);
        this.tiersId = other.optionalTiersId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public ProductCriteria copy() {
        return new ProductCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getName() {
        return name;
    }

    public Optional<StringFilter> optionalName() {
        return Optional.ofNullable(name);
    }

    public StringFilter name() {
        if (name == null) {
            setName(new StringFilter());
        }
        return name;
    }

    public void setName(StringFilter name) {
        this.name = name;
    }

    public StringFilter getNameTe() {
        return nameTe;
    }

    public Optional<StringFilter> optionalNameTe() {
        return Optional.ofNullable(nameTe);
    }

    public StringFilter nameTe() {
        if (nameTe == null) {
            setNameTe(new StringFilter());
        }
        return nameTe;
    }

    public void setNameTe(StringFilter nameTe) {
        this.nameTe = nameTe;
    }

    public StringFilter getNameHi() {
        return nameHi;
    }

    public Optional<StringFilter> optionalNameHi() {
        return Optional.ofNullable(nameHi);
    }

    public StringFilter nameHi() {
        if (nameHi == null) {
            setNameHi(new StringFilter());
        }
        return nameHi;
    }

    public void setNameHi(StringFilter nameHi) {
        this.nameHi = nameHi;
    }

    public StringFilter getNameKn() {
        return nameKn;
    }

    public Optional<StringFilter> optionalNameKn() {
        return Optional.ofNullable(nameKn);
    }

    public StringFilter nameKn() {
        if (nameKn == null) {
            setNameKn(new StringFilter());
        }
        return nameKn;
    }

    public void setNameKn(StringFilter nameKn) {
        this.nameKn = nameKn;
    }

    public StringFilter getNameTa() {
        return nameTa;
    }

    public Optional<StringFilter> optionalNameTa() {
        return Optional.ofNullable(nameTa);
    }

    public StringFilter nameTa() {
        if (nameTa == null) {
            setNameTa(new StringFilter());
        }
        return nameTa;
    }

    public void setNameTa(StringFilter nameTa) {
        this.nameTa = nameTa;
    }

    public UnitFilter getUnit() {
        return unit;
    }

    public Optional<UnitFilter> optionalUnit() {
        return Optional.ofNullable(unit);
    }

    public UnitFilter unit() {
        if (unit == null) {
            setUnit(new UnitFilter());
        }
        return unit;
    }

    public void setUnit(UnitFilter unit) {
        this.unit = unit;
    }

    public BigDecimalFilter getRegularPrice() {
        return regularPrice;
    }

    public Optional<BigDecimalFilter> optionalRegularPrice() {
        return Optional.ofNullable(regularPrice);
    }

    public BigDecimalFilter regularPrice() {
        if (regularPrice == null) {
            setRegularPrice(new BigDecimalFilter());
        }
        return regularPrice;
    }

    public void setRegularPrice(BigDecimalFilter regularPrice) {
        this.regularPrice = regularPrice;
    }

    public BigDecimalFilter getFloorPrice() {
        return floorPrice;
    }

    public Optional<BigDecimalFilter> optionalFloorPrice() {
        return Optional.ofNullable(floorPrice);
    }

    public BigDecimalFilter floorPrice() {
        if (floorPrice == null) {
            setFloorPrice(new BigDecimalFilter());
        }
        return floorPrice;
    }

    public void setFloorPrice(BigDecimalFilter floorPrice) {
        this.floorPrice = floorPrice;
    }

    public BigDecimalFilter getGstRate() {
        return gstRate;
    }

    public Optional<BigDecimalFilter> optionalGstRate() {
        return Optional.ofNullable(gstRate);
    }

    public BigDecimalFilter gstRate() {
        if (gstRate == null) {
            setGstRate(new BigDecimalFilter());
        }
        return gstRate;
    }

    public void setGstRate(BigDecimalFilter gstRate) {
        this.gstRate = gstRate;
    }

    public StringFilter getHsnCode() {
        return hsnCode;
    }

    public Optional<StringFilter> optionalHsnCode() {
        return Optional.ofNullable(hsnCode);
    }

    public StringFilter hsnCode() {
        if (hsnCode == null) {
            setHsnCode(new StringFilter());
        }
        return hsnCode;
    }

    public void setHsnCode(StringFilter hsnCode) {
        this.hsnCode = hsnCode;
    }

    public StringFilter getImageKey() {
        return imageKey;
    }

    public Optional<StringFilter> optionalImageKey() {
        return Optional.ofNullable(imageKey);
    }

    public StringFilter imageKey() {
        if (imageKey == null) {
            setImageKey(new StringFilter());
        }
        return imageKey;
    }

    public void setImageKey(StringFilter imageKey) {
        this.imageKey = imageKey;
    }

    public StringFilter getKeywords() {
        return keywords;
    }

    public Optional<StringFilter> optionalKeywords() {
        return Optional.ofNullable(keywords);
    }

    public StringFilter keywords() {
        if (keywords == null) {
            setKeywords(new StringFilter());
        }
        return keywords;
    }

    public void setKeywords(StringFilter keywords) {
        this.keywords = keywords;
    }

    public BooleanFilter getFresh() {
        return fresh;
    }

    public Optional<BooleanFilter> optionalFresh() {
        return Optional.ofNullable(fresh);
    }

    public BooleanFilter fresh() {
        if (fresh == null) {
            setFresh(new BooleanFilter());
        }
        return fresh;
    }

    public void setFresh(BooleanFilter fresh) {
        this.fresh = fresh;
    }

    public BooleanFilter getActive() {
        return active;
    }

    public Optional<BooleanFilter> optionalActive() {
        return Optional.ofNullable(active);
    }

    public BooleanFilter active() {
        if (active == null) {
            setActive(new BooleanFilter());
        }
        return active;
    }

    public void setActive(BooleanFilter active) {
        this.active = active;
    }

    public BigDecimalFilter getStock() {
        return stock;
    }

    public Optional<BigDecimalFilter> optionalStock() {
        return Optional.ofNullable(stock);
    }

    public BigDecimalFilter stock() {
        if (stock == null) {
            setStock(new BigDecimalFilter());
        }
        return stock;
    }

    public void setStock(BigDecimalFilter stock) {
        this.stock = stock;
    }

    public InstantFilter getClosesAt() {
        return closesAt;
    }

    public Optional<InstantFilter> optionalClosesAt() {
        return Optional.ofNullable(closesAt);
    }

    public InstantFilter closesAt() {
        if (closesAt == null) {
            setClosesAt(new InstantFilter());
        }
        return closesAt;
    }

    public void setClosesAt(InstantFilter closesAt) {
        this.closesAt = closesAt;
    }

    public LongFilter getCategoryId() {
        return categoryId;
    }

    public Optional<LongFilter> optionalCategoryId() {
        return Optional.ofNullable(categoryId);
    }

    public LongFilter categoryId() {
        if (categoryId == null) {
            setCategoryId(new LongFilter());
        }
        return categoryId;
    }

    public void setCategoryId(LongFilter categoryId) {
        this.categoryId = categoryId;
    }

    public LongFilter getSupplierId() {
        return supplierId;
    }

    public Optional<LongFilter> optionalSupplierId() {
        return Optional.ofNullable(supplierId);
    }

    public LongFilter supplierId() {
        if (supplierId == null) {
            setSupplierId(new LongFilter());
        }
        return supplierId;
    }

    public void setSupplierId(LongFilter supplierId) {
        this.supplierId = supplierId;
    }

    public LongFilter getTiersId() {
        return tiersId;
    }

    public Optional<LongFilter> optionalTiersId() {
        return Optional.ofNullable(tiersId);
    }

    public LongFilter tiersId() {
        if (tiersId == null) {
            setTiersId(new LongFilter());
        }
        return tiersId;
    }

    public void setTiersId(LongFilter tiersId) {
        this.tiersId = tiersId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final ProductCriteria that = (ProductCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(name, that.name) &&
            Objects.equals(nameTe, that.nameTe) &&
            Objects.equals(nameHi, that.nameHi) &&
            Objects.equals(nameKn, that.nameKn) &&
            Objects.equals(nameTa, that.nameTa) &&
            Objects.equals(unit, that.unit) &&
            Objects.equals(regularPrice, that.regularPrice) &&
            Objects.equals(floorPrice, that.floorPrice) &&
            Objects.equals(gstRate, that.gstRate) &&
            Objects.equals(hsnCode, that.hsnCode) &&
            Objects.equals(imageKey, that.imageKey) &&
            Objects.equals(keywords, that.keywords) &&
            Objects.equals(fresh, that.fresh) &&
            Objects.equals(active, that.active) &&
            Objects.equals(stock, that.stock) &&
            Objects.equals(closesAt, that.closesAt) &&
            Objects.equals(categoryId, that.categoryId) &&
            Objects.equals(supplierId, that.supplierId) &&
            Objects.equals(tiersId, that.tiersId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            name,
            nameTe,
            nameHi,
            nameKn,
            nameTa,
            unit,
            regularPrice,
            floorPrice,
            gstRate,
            hsnCode,
            imageKey,
            keywords,
            fresh,
            active,
            stock,
            closesAt,
            categoryId,
            supplierId,
            tiersId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalName().map(f -> "name=" + f + ", ").orElse("") +
            optionalNameTe().map(f -> "nameTe=" + f + ", ").orElse("") +
            optionalNameHi().map(f -> "nameHi=" + f + ", ").orElse("") +
            optionalNameKn().map(f -> "nameKn=" + f + ", ").orElse("") +
            optionalNameTa().map(f -> "nameTa=" + f + ", ").orElse("") +
            optionalUnit().map(f -> "unit=" + f + ", ").orElse("") +
            optionalRegularPrice().map(f -> "regularPrice=" + f + ", ").orElse("") +
            optionalFloorPrice().map(f -> "floorPrice=" + f + ", ").orElse("") +
            optionalGstRate().map(f -> "gstRate=" + f + ", ").orElse("") +
            optionalHsnCode().map(f -> "hsnCode=" + f + ", ").orElse("") +
            optionalImageKey().map(f -> "imageKey=" + f + ", ").orElse("") +
            optionalKeywords().map(f -> "keywords=" + f + ", ").orElse("") +
            optionalFresh().map(f -> "fresh=" + f + ", ").orElse("") +
            optionalActive().map(f -> "active=" + f + ", ").orElse("") +
            optionalStock().map(f -> "stock=" + f + ", ").orElse("") +
            optionalClosesAt().map(f -> "closesAt=" + f + ", ").orElse("") +
            optionalCategoryId().map(f -> "categoryId=" + f + ", ").orElse("") +
            optionalSupplierId().map(f -> "supplierId=" + f + ", ").orElse("") +
            optionalTiersId().map(f -> "tiersId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
