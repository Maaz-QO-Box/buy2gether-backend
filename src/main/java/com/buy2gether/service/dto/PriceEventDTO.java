package com.buy2gether.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.PriceEvent} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PriceEventDTO implements Serializable {

    private Long id;

    @NotNull
    private BigDecimal fromPrice;

    @NotNull
    private BigDecimal toPrice;

    @NotNull
    private BigDecimal confirmedQty;

    @NotNull
    private Instant createdAt;

    @NotNull
    private ProductDTO product;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getFromPrice() {
        return fromPrice;
    }

    public void setFromPrice(BigDecimal fromPrice) {
        this.fromPrice = fromPrice;
    }

    public BigDecimal getToPrice() {
        return toPrice;
    }

    public void setToPrice(BigDecimal toPrice) {
        this.toPrice = toPrice;
    }

    public BigDecimal getConfirmedQty() {
        return confirmedQty;
    }

    public void setConfirmedQty(BigDecimal confirmedQty) {
        this.confirmedQty = confirmedQty;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PriceEventDTO)) {
            return false;
        }

        PriceEventDTO priceEventDTO = (PriceEventDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, priceEventDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PriceEventDTO{" +
            "id=" + getId() +
            ", fromPrice=" + getFromPrice() +
            ", toPrice=" + getToPrice() +
            ", confirmedQty=" + getConfirmedQty() +
            ", createdAt='" + getCreatedAt() + "'" +
            ", product=" + getProduct() +
            "}";
    }
}
