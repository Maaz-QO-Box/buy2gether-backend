package com.buy2gether.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A PriceEvent.
 */
@Entity
@Table(name = "price_event")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PriceEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Column(name = "from_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal fromPrice;

    @NotNull
    @Column(name = "to_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal toPrice;

    @NotNull
    @Column(name = "confirmed_qty", precision = 21, scale = 2, nullable = false)
    private BigDecimal confirmedQty;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "category", "supplier", "tiers" }, allowSetters = true)
    private Product product;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PriceEvent id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getFromPrice() {
        return this.fromPrice;
    }

    public PriceEvent fromPrice(BigDecimal fromPrice) {
        this.setFromPrice(fromPrice);
        return this;
    }

    public void setFromPrice(BigDecimal fromPrice) {
        this.fromPrice = fromPrice;
    }

    public BigDecimal getToPrice() {
        return this.toPrice;
    }

    public PriceEvent toPrice(BigDecimal toPrice) {
        this.setToPrice(toPrice);
        return this;
    }

    public void setToPrice(BigDecimal toPrice) {
        this.toPrice = toPrice;
    }

    public BigDecimal getConfirmedQty() {
        return this.confirmedQty;
    }

    public PriceEvent confirmedQty(BigDecimal confirmedQty) {
        this.setConfirmedQty(confirmedQty);
        return this;
    }

    public void setConfirmedQty(BigDecimal confirmedQty) {
        this.confirmedQty = confirmedQty;
    }

    public Instant getCreatedAt() {
        return this.createdAt;
    }

    public PriceEvent createdAt(Instant createdAt) {
        this.setCreatedAt(createdAt);
        return this;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public PriceEvent product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PriceEvent)) {
            return false;
        }
        return getId() != null && getId().equals(((PriceEvent) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PriceEvent{" +
            "id=" + getId() +
            ", fromPrice=" + getFromPrice() +
            ", toPrice=" + getToPrice() +
            ", confirmedQty=" + getConfirmedQty() +
            ", createdAt='" + getCreatedAt() + "'" +
            "}";
    }
}
