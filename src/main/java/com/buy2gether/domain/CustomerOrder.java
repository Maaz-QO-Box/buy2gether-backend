package com.buy2gether.domain;

import com.buy2gether.domain.enumeration.OrderStatus;
import com.buy2gether.domain.enumeration.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

/**
 * A CustomerOrder.
 */
@Entity
@Table(name = "customer_order")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CustomerOrder implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 20)
    @Column(name = "order_code", length = 20, nullable = false)
    private String orderCode;

    @NotNull
    @Column(name = "subtotal", precision = 21, scale = 2, nullable = false)
    private BigDecimal subtotal;

    @NotNull
    @Column(name = "delivery_fee", precision = 21, scale = 2, nullable = false)
    private BigDecimal deliveryFee;

    @Column(name = "gst_amount", precision = 21, scale = 2)
    private BigDecimal gstAmount;

    @NotNull
    @Column(name = "total", precision = 21, scale = 2, nullable = false)
    private BigDecimal total;

    @Column(name = "savings", precision = 21, scale = 2)
    private BigDecimal savings;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false)
    private PaymentStatus paymentStatus;

    @Size(max = 60)
    @Column(name = "payment_ref", length = 60)
    private String paymentRef;

    @Size(max = 60)
    @Column(name = "slot", length = 60)
    private String slot;

    @NotNull
    @Column(name = "placed_at", nullable = false)
    private Instant placedAt;

    @ManyToOne(optional = false)
    @NotNull
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    private Society society;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "order")
    @JsonIgnoreProperties(value = { "order", "product" }, allowSetters = true)
    private Set<OrderLine> lines = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public CustomerOrder id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getOrderCode() {
        return this.orderCode;
    }

    public CustomerOrder orderCode(String orderCode) {
        this.setOrderCode(orderCode);
        return this;
    }

    public void setOrderCode(String orderCode) {
        this.orderCode = orderCode;
    }

    public BigDecimal getSubtotal() {
        return this.subtotal;
    }

    public CustomerOrder subtotal(BigDecimal subtotal) {
        this.setSubtotal(subtotal);
        return this;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getDeliveryFee() {
        return this.deliveryFee;
    }

    public CustomerOrder deliveryFee(BigDecimal deliveryFee) {
        this.setDeliveryFee(deliveryFee);
        return this;
    }

    public void setDeliveryFee(BigDecimal deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimal getGstAmount() {
        return this.gstAmount;
    }

    public CustomerOrder gstAmount(BigDecimal gstAmount) {
        this.setGstAmount(gstAmount);
        return this;
    }

    public void setGstAmount(BigDecimal gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimal getTotal() {
        return this.total;
    }

    public CustomerOrder total(BigDecimal total) {
        this.setTotal(total);
        return this;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public BigDecimal getSavings() {
        return this.savings;
    }

    public CustomerOrder savings(BigDecimal savings) {
        this.setSavings(savings);
        return this;
    }

    public void setSavings(BigDecimal savings) {
        this.savings = savings;
    }

    public OrderStatus getStatus() {
        return this.status;
    }

    public CustomerOrder status(OrderStatus status) {
        this.setStatus(status);
        return this;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public PaymentStatus getPaymentStatus() {
        return this.paymentStatus;
    }

    public CustomerOrder paymentStatus(PaymentStatus paymentStatus) {
        this.setPaymentStatus(paymentStatus);
        return this;
    }

    public void setPaymentStatus(PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public String getPaymentRef() {
        return this.paymentRef;
    }

    public CustomerOrder paymentRef(String paymentRef) {
        this.setPaymentRef(paymentRef);
        return this;
    }

    public void setPaymentRef(String paymentRef) {
        this.paymentRef = paymentRef;
    }

    public String getSlot() {
        return this.slot;
    }

    public CustomerOrder slot(String slot) {
        this.setSlot(slot);
        return this;
    }

    public void setSlot(String slot) {
        this.slot = slot;
    }

    public Instant getPlacedAt() {
        return this.placedAt;
    }

    public CustomerOrder placedAt(Instant placedAt) {
        this.setPlacedAt(placedAt);
        return this;
    }

    public void setPlacedAt(Instant placedAt) {
        this.placedAt = placedAt;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public CustomerOrder user(User user) {
        this.setUser(user);
        return this;
    }

    public Society getSociety() {
        return this.society;
    }

    public void setSociety(Society society) {
        this.society = society;
    }

    public CustomerOrder society(Society society) {
        this.setSociety(society);
        return this;
    }

    public Set<OrderLine> getLines() {
        return this.lines;
    }

    public void setLines(Set<OrderLine> orderLines) {
        if (this.lines != null) {
            this.lines.forEach(i -> i.setOrder(null));
        }
        if (orderLines != null) {
            orderLines.forEach(i -> i.setOrder(this));
        }
        this.lines = orderLines;
    }

    public CustomerOrder lines(Set<OrderLine> orderLines) {
        this.setLines(orderLines);
        return this;
    }

    public CustomerOrder addLines(OrderLine orderLine) {
        this.lines.add(orderLine);
        orderLine.setOrder(this);
        return this;
    }

    public CustomerOrder removeLines(OrderLine orderLine) {
        this.lines.remove(orderLine);
        orderLine.setOrder(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CustomerOrder)) {
            return false;
        }
        return getId() != null && getId().equals(((CustomerOrder) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CustomerOrder{" +
            "id=" + getId() +
            ", orderCode='" + getOrderCode() + "'" +
            ", subtotal=" + getSubtotal() +
            ", deliveryFee=" + getDeliveryFee() +
            ", gstAmount=" + getGstAmount() +
            ", total=" + getTotal() +
            ", savings=" + getSavings() +
            ", status='" + getStatus() + "'" +
            ", paymentStatus='" + getPaymentStatus() + "'" +
            ", paymentRef='" + getPaymentRef() + "'" +
            ", slot='" + getSlot() + "'" +
            ", placedAt='" + getPlacedAt() + "'" +
            "}";
    }
}
