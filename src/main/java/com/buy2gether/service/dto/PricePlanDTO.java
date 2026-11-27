package com.buy2gether.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.PricePlan} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PricePlanDTO implements Serializable {

    private Long id;

    @NotNull
    @Min(value = 1)
    private Integer months;

    @NotNull
    private BigDecimal lockedPrice;

    @NotNull
    private BigDecimal qtyPerMonth;

    @NotNull
    private LocalDate startDate;

    private Boolean active;

    @NotNull
    private UserDTO user;

    @NotNull
    private ProductDTO product;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMonths() {
        return months;
    }

    public void setMonths(Integer months) {
        this.months = months;
    }

    public BigDecimal getLockedPrice() {
        return lockedPrice;
    }

    public void setLockedPrice(BigDecimal lockedPrice) {
        this.lockedPrice = lockedPrice;
    }

    public BigDecimal getQtyPerMonth() {
        return qtyPerMonth;
    }

    public void setQtyPerMonth(BigDecimal qtyPerMonth) {
        this.qtyPerMonth = qtyPerMonth;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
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
        if (!(o instanceof PricePlanDTO)) {
            return false;
        }

        PricePlanDTO pricePlanDTO = (PricePlanDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, pricePlanDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PricePlanDTO{" +
            "id=" + getId() +
            ", months=" + getMonths() +
            ", lockedPrice=" + getLockedPrice() +
            ", qtyPerMonth=" + getQtyPerMonth() +
            ", startDate='" + getStartDate() + "'" +
            ", active='" + getActive() + "'" +
            ", user=" + getUser() +
            ", product=" + getProduct() +
            "}";
    }
}
