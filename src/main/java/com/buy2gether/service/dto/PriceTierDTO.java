package com.buy2gether.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.PriceTier} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PriceTierDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal minQty;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal price;

    @NotNull
    private ProductDTO product;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getMinQty() {
        return minQty;
    }

    public void setMinQty(BigDecimal minQty) {
        this.minQty = minQty;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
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
        if (!(o instanceof PriceTierDTO)) {
            return false;
        }

        PriceTierDTO priceTierDTO = (PriceTierDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, priceTierDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PriceTierDTO{" +
            "id=" + getId() +
            ", minQty=" + getMinQty() +
            ", price=" + getPrice() +
            ", product=" + getProduct() +
            "}";
    }
}
