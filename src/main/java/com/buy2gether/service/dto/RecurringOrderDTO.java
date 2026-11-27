package com.buy2gether.service.dto;

import com.buy2gether.domain.enumeration.Frequency;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.RecurringOrder} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RecurringOrderDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal qty;

    @NotNull
    private Frequency frequency;

    private Boolean paused;

    private Boolean skipNext;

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

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public Frequency getFrequency() {
        return frequency;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public Boolean getPaused() {
        return paused;
    }

    public void setPaused(Boolean paused) {
        this.paused = paused;
    }

    public Boolean getSkipNext() {
        return skipNext;
    }

    public void setSkipNext(Boolean skipNext) {
        this.skipNext = skipNext;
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
        if (!(o instanceof RecurringOrderDTO)) {
            return false;
        }

        RecurringOrderDTO recurringOrderDTO = (RecurringOrderDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, recurringOrderDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RecurringOrderDTO{" +
            "id=" + getId() +
            ", qty=" + getQty() +
            ", frequency='" + getFrequency() + "'" +
            ", paused='" + getPaused() + "'" +
            ", skipNext='" + getSkipNext() + "'" +
            ", user=" + getUser() +
            ", product=" + getProduct() +
            "}";
    }
}
