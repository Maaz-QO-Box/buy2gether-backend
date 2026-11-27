package com.buy2gether.domain;

import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.FulfilStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;

/**
 * A Campaign.
 */
@Entity
@Table(name = "campaign")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Campaign implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "confirmed_qty", precision = 21, scale = 2, nullable = false)
    private BigDecimal confirmedQty;

    @NotNull
    @Min(value = 0)
    @Column(name = "households", nullable = false)
    private Integer households;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CampaignStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "fulfil_status", nullable = false)
    private FulfilStatus fulfilStatus;

    @Column(name = "closes_at")
    private Instant closesAt;

    @ManyToOne(optional = false)
    @NotNull
    @JsonIgnoreProperties(value = { "category", "supplier", "tiers" }, allowSetters = true)
    private Product product;

    @ManyToOne(optional = false)
    @NotNull
    private Society society;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Campaign id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getConfirmedQty() {
        return this.confirmedQty;
    }

    public Campaign confirmedQty(BigDecimal confirmedQty) {
        this.setConfirmedQty(confirmedQty);
        return this;
    }

    public void setConfirmedQty(BigDecimal confirmedQty) {
        this.confirmedQty = confirmedQty;
    }

    public Integer getHouseholds() {
        return this.households;
    }

    public Campaign households(Integer households) {
        this.setHouseholds(households);
        return this;
    }

    public void setHouseholds(Integer households) {
        this.households = households;
    }

    public CampaignStatus getStatus() {
        return this.status;
    }

    public Campaign status(CampaignStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(CampaignStatus status) {
        this.status = status;
    }

    public FulfilStatus getFulfilStatus() {
        return this.fulfilStatus;
    }

    public Campaign fulfilStatus(FulfilStatus fulfilStatus) {
        this.setFulfilStatus(fulfilStatus);
        return this;
    }

    public void setFulfilStatus(FulfilStatus fulfilStatus) {
        this.fulfilStatus = fulfilStatus;
    }

    public Instant getClosesAt() {
        return this.closesAt;
    }

    public Campaign closesAt(Instant closesAt) {
        this.setClosesAt(closesAt);
        return this;
    }

    public void setClosesAt(Instant closesAt) {
        this.closesAt = closesAt;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public Campaign product(Product product) {
        this.setProduct(product);
        return this;
    }

    public Society getSociety() {
        return this.society;
    }

    public void setSociety(Society society) {
        this.society = society;
    }

    public Campaign society(Society society) {
        this.setSociety(society);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Campaign)) {
            return false;
        }
        return getId() != null && getId().equals(((Campaign) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Campaign{" +
            "id=" + getId() +
            ", confirmedQty=" + getConfirmedQty() +
            ", households=" + getHouseholds() +
            ", status='" + getStatus() + "'" +
            ", fulfilStatus='" + getFulfilStatus() + "'" +
            ", closesAt='" + getClosesAt() + "'" +
            "}";
    }
}
