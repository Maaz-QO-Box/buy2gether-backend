package com.buy2gether.domain;

import com.buy2gether.domain.enumeration.Frequency;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * A RecurringOrder.
 */
@Entity
@Table(name = "recurring_order")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class RecurringOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    @Column(name = "qty", precision = 21, scale = 2, nullable = false)
    private BigDecimal qty;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "frequency", nullable = false)
    private Frequency frequency;

    @Column(name = "paused")
    private Boolean paused;

    @Column(name = "skip_next")
    private Boolean skipNext;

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

    public RecurringOrder id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getQty() {
        return this.qty;
    }

    public RecurringOrder qty(BigDecimal qty) {
        this.setQty(qty);
        return this;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public Frequency getFrequency() {
        return this.frequency;
    }

    public RecurringOrder frequency(Frequency frequency) {
        this.setFrequency(frequency);
        return this;
    }

    public void setFrequency(Frequency frequency) {
        this.frequency = frequency;
    }

    public Boolean getPaused() {
        return this.paused;
    }

    public RecurringOrder paused(Boolean paused) {
        this.setPaused(paused);
        return this;
    }

    public void setPaused(Boolean paused) {
        this.paused = paused;
    }

    public Boolean getSkipNext() {
        return this.skipNext;
    }

    public RecurringOrder skipNext(Boolean skipNext) {
        this.setSkipNext(skipNext);
        return this;
    }

    public void setSkipNext(Boolean skipNext) {
        this.skipNext = skipNext;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public RecurringOrder user(User user) {
        this.setUser(user);
        return this;
    }

    public Product getProduct() {
        return this.product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public RecurringOrder product(Product product) {
        this.setProduct(product);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof RecurringOrder)) {
            return false;
        }
        return getId() != null && getId().equals(((RecurringOrder) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "RecurringOrder{" +
            "id=" + getId() +
            ", qty=" + getQty() +
            ", frequency='" + getFrequency() + "'" +
            ", paused='" + getPaused() + "'" +
            ", skipNext='" + getSkipNext() + "'" +
            "}";
    }
}
