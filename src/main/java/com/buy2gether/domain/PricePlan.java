package com.buy2gether.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * A PricePlan.
 */
@Entity
@Table(name = "price_plan")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class PricePlan implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Min(value = 1)
    @Column(name = "months", nullable = false)
    private Integer months;

    @NotNull
    @Column(name = "locked_price", precision = 21, scale = 2, nullable = false)
    private BigDecimal lockedPrice;

    @NotNull
    @Column(name = "qty_per_month", precision = 21, scale = 2, nullable = false)
    private BigDecimal qtyPerMonth;

    @NotNull
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "active")
    private Boolean active;

    @ManyToOne(optional = false)
    @NotNull
    private User user;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "category", "supplier", "tiers" }, allowSetters = true)
    private Product product;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public PricePlan id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getMonths() {
        return this.months;
    }

    public PricePlan months(Integer months) {
        this.setMonths(months);
        return this;
    }

    public void setMonths(Integer months) {
        this.months = months;
    }

    public BigDecimal getLockedPrice() {
        return this.lockedPrice;
    }

    public PricePlan lockedPrice(BigDecimal lockedPrice) {
        this.setLockedPrice(lockedPrice);
        return this;
    }

    public void setLockedPrice(BigDecimal lockedPrice) {
        this.lockedPrice = lockedPrice;
    }

    public BigDecimal getQtyPerMonth() {
        return this.qtyPerMonth;
    }

    public PricePlan qtyPerMonth(BigDecimal qtyPerMonth) {
        this.setQtyPerMonth(qtyPerMonth);
        return this;
    }

    public void setQtyPerMonth(BigDecimal qtyPerMonth) {
        this.qtyPerMonth = qtyPerMonth;
    }

    public LocalDate getStartDate() {
        return this.startDate;
    }

    public PricePlan startDate(LocalDate startDate) {
        this.setStartDate(startDate);
        return this;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public Boolean getActive() {
        return this.active;
    }

    public PricePlan active(Boolean active) {
        this.setActive(active);
        return this;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public PricePlan user(User user) {
        this.setUser(user);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public PricePlan product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof PricePlan)) {
            return false;
        }
        return getId() != null && getId().equals(((PricePlan) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "PricePlan{" +
            "id=" + getId() +
            ", months=" + getMonths() +
            ", lockedPrice=" + getLockedPrice() +
            ", qtyPerMonth=" + getQtyPerMonth() +
            ", startDate='" + getStartDate() + "'" +
            ", active='" + getActive() + "'" +
            "}";
    }
}
