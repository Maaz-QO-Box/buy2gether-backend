package com.buy2gether.service.dto;

import com.buy2gether.domain.enumeration.Unit;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.Product} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class ProductDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 120)
    private String name;

    @Size(max = 120)
    private String nameTe;

    @Size(max = 120)
    private String nameHi;

    @Size(max = 120)
    private String nameKn;

    @Size(max = 120)
    private String nameTa;

    @NotNull
    private Unit unit;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal regularPrice;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal floorPrice;

    @DecimalMin(value = "0")
    @DecimalMax(value = "28")
    private BigDecimal gstRate;

    @Size(max = 10)
    private String hsnCode;

    @Size(max = 60)
    private String imageKey;

    @Size(max = 1000)
    private String keywords;

    private Boolean fresh;

    private Boolean active;

    @DecimalMin(value = "0")
    private BigDecimal stock;

    private Instant closesAt;

    @NotNull
    private CategoryDTO category;

    @NotNull
    private SupplierProfileDTO supplier;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNameTe() {
        return nameTe;
    }

    public void setNameTe(String nameTe) {
        this.nameTe = nameTe;
    }

    public String getNameHi() {
        return nameHi;
    }

    public void setNameHi(String nameHi) {
        this.nameHi = nameHi;
    }

    public String getNameKn() {
        return nameKn;
    }

    public void setNameKn(String nameKn) {
        this.nameKn = nameKn;
    }

    public String getNameTa() {
        return nameTa;
    }

    public void setNameTa(String nameTa) {
        this.nameTa = nameTa;
    }

    public Unit getUnit() {
        return unit;
    }

    public void setUnit(Unit unit) {
        this.unit = unit;
    }

    public BigDecimal getRegularPrice() {
        return regularPrice;
    }

    public void setRegularPrice(BigDecimal regularPrice) {
        this.regularPrice = regularPrice;
    }

    public BigDecimal getFloorPrice() {
        return floorPrice;
    }

    public void setFloorPrice(BigDecimal floorPrice) {
        this.floorPrice = floorPrice;
    }

    public BigDecimal getGstRate() {
        return gstRate;
    }

    public void setGstRate(BigDecimal gstRate) {
        this.gstRate = gstRate;
    }

    public String getHsnCode() {
        return hsnCode;
    }

    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
    }

    public String getKeywords() {
        return keywords;
    }

    public void setKeywords(String keywords) {
        this.keywords = keywords;
    }

    public Boolean getFresh() {
        return fresh;
    }

    public void setFresh(Boolean fresh) {
        this.fresh = fresh;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public BigDecimal getStock() {
        return stock;
    }

    public void setStock(BigDecimal stock) {
        this.stock = stock;
    }

    public Instant getClosesAt() {
        return closesAt;
    }

    public void setClosesAt(Instant closesAt) {
        this.closesAt = closesAt;
    }

    public CategoryDTO getCategory() {
        return category;
    }

    public void setCategory(CategoryDTO category) {
        this.category = category;
    }

    public SupplierProfileDTO getSupplier() {
        return supplier;
    }

    public void setSupplier(SupplierProfileDTO supplier) {
        this.supplier = supplier;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ProductDTO)) {
            return false;
        }

        ProductDTO productDTO = (ProductDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, productDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "ProductDTO{" +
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
            ", category=" + getCategory() +
            ", supplier=" + getSupplier() +
            "}";
    }
}
