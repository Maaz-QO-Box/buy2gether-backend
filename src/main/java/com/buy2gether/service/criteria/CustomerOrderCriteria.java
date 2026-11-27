package com.buy2gether.service.criteria;

import com.buy2gether.domain.enumeration.OrderStatus;
import com.buy2gether.domain.enumeration.PaymentStatus;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.buy2gether.domain.CustomerOrder} entity. This class is used
 * in {@link com.buy2gether.web.rest.CustomerOrderResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /customer-orders?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CustomerOrderCriteria implements Serializable, Criteria {

    /**
     * Class for filtering OrderStatus
     */
    public static class OrderStatusFilter extends Filter<OrderStatus> {

        public OrderStatusFilter() {}

        public OrderStatusFilter(OrderStatusFilter filter) {
            super(filter);
        }

        @Override
        public OrderStatusFilter copy() {
            return new OrderStatusFilter(this);
        }
    }

    /**
     * Class for filtering PaymentStatus
     */
    public static class PaymentStatusFilter extends Filter<PaymentStatus> {

        public PaymentStatusFilter() {}

        public PaymentStatusFilter(PaymentStatusFilter filter) {
            super(filter);
        }

        @Override
        public PaymentStatusFilter copy() {
            return new PaymentStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter orderCode;

    private BigDecimalFilter subtotal;

    private BigDecimalFilter deliveryFee;

    private BigDecimalFilter gstAmount;

    private BigDecimalFilter total;

    private BigDecimalFilter savings;

    private OrderStatusFilter status;

    private PaymentStatusFilter paymentStatus;

    private StringFilter paymentRef;

    private StringFilter slot;

    private InstantFilter placedAt;

    private LongFilter userId;

    private LongFilter societyId;

    private LongFilter linesId;

    private Boolean distinct;

    public CustomerOrderCriteria() {}

    public CustomerOrderCriteria(CustomerOrderCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.orderCode = other.optionalOrderCode().map(StringFilter::copy).orElse(null);
        this.subtotal = other.optionalSubtotal().map(BigDecimalFilter::copy).orElse(null);
        this.deliveryFee = other.optionalDeliveryFee().map(BigDecimalFilter::copy).orElse(null);
        this.gstAmount = other.optionalGstAmount().map(BigDecimalFilter::copy).orElse(null);
        this.total = other.optionalTotal().map(BigDecimalFilter::copy).orElse(null);
        this.savings = other.optionalSavings().map(BigDecimalFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(OrderStatusFilter::copy).orElse(null);
        this.paymentStatus = other.optionalPaymentStatus().map(PaymentStatusFilter::copy).orElse(null);
        this.paymentRef = other.optionalPaymentRef().map(StringFilter::copy).orElse(null);
        this.slot = other.optionalSlot().map(StringFilter::copy).orElse(null);
        this.placedAt = other.optionalPlacedAt().map(InstantFilter::copy).orElse(null);
        this.userId = other.optionalUserId().map(LongFilter::copy).orElse(null);
        this.societyId = other.optionalSocietyId().map(LongFilter::copy).orElse(null);
        this.linesId = other.optionalLinesId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public CustomerOrderCriteria copy() {
        return new CustomerOrderCriteria(this);
    }

    public LongFilter getId() {
        return id;
    }

    public Optional<LongFilter> optionalId() {
        return Optional.ofNullable(id);
    }

    public LongFilter id() {
        if (id == null) {
            setId(new LongFilter());
        }
        return id;
    }

    public void setId(LongFilter id) {
        this.id = id;
    }

    public StringFilter getOrderCode() {
        return orderCode;
    }

    public Optional<StringFilter> optionalOrderCode() {
        return Optional.ofNullable(orderCode);
    }

    public StringFilter orderCode() {
        if (orderCode == null) {
            setOrderCode(new StringFilter());
        }
        return orderCode;
    }

    public void setOrderCode(StringFilter orderCode) {
        this.orderCode = orderCode;
    }

    public BigDecimalFilter getSubtotal() {
        return subtotal;
    }

    public Optional<BigDecimalFilter> optionalSubtotal() {
        return Optional.ofNullable(subtotal);
    }

    public BigDecimalFilter subtotal() {
        if (subtotal == null) {
            setSubtotal(new BigDecimalFilter());
        }
        return subtotal;
    }

    public void setSubtotal(BigDecimalFilter subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimalFilter getDeliveryFee() {
        return deliveryFee;
    }

    public Optional<BigDecimalFilter> optionalDeliveryFee() {
        return Optional.ofNullable(deliveryFee);
    }

    public BigDecimalFilter deliveryFee() {
        if (deliveryFee == null) {
            setDeliveryFee(new BigDecimalFilter());
        }
        return deliveryFee;
    }

    public void setDeliveryFee(BigDecimalFilter deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public BigDecimalFilter getGstAmount() {
        return gstAmount;
    }

    public Optional<BigDecimalFilter> optionalGstAmount() {
        return Optional.ofNullable(gstAmount);
    }

    public BigDecimalFilter gstAmount() {
        if (gstAmount == null) {
            setGstAmount(new BigDecimalFilter());
        }
        return gstAmount;
    }

    public void setGstAmount(BigDecimalFilter gstAmount) {
        this.gstAmount = gstAmount;
    }

    public BigDecimalFilter getTotal() {
        return total;
    }

    public Optional<BigDecimalFilter> optionalTotal() {
        return Optional.ofNullable(total);
    }

    public BigDecimalFilter total() {
        if (total == null) {
            setTotal(new BigDecimalFilter());
        }
        return total;
    }

    public void setTotal(BigDecimalFilter total) {
        this.total = total;
    }

    public BigDecimalFilter getSavings() {
        return savings;
    }

    public Optional<BigDecimalFilter> optionalSavings() {
        return Optional.ofNullable(savings);
    }

    public BigDecimalFilter savings() {
        if (savings == null) {
            setSavings(new BigDecimalFilter());
        }
        return savings;
    }

    public void setSavings(BigDecimalFilter savings) {
        this.savings = savings;
    }

    public OrderStatusFilter getStatus() {
        return status;
    }

    public Optional<OrderStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public OrderStatusFilter status() {
        if (status == null) {
            setStatus(new OrderStatusFilter());
        }
        return status;
    }

    public void setStatus(OrderStatusFilter status) {
        this.status = status;
    }

    public PaymentStatusFilter getPaymentStatus() {
        return paymentStatus;
    }

    public Optional<PaymentStatusFilter> optionalPaymentStatus() {
        return Optional.ofNullable(paymentStatus);
    }

    public PaymentStatusFilter paymentStatus() {
        if (paymentStatus == null) {
            setPaymentStatus(new PaymentStatusFilter());
        }
        return paymentStatus;
    }

    public void setPaymentStatus(PaymentStatusFilter paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public StringFilter getPaymentRef() {
        return paymentRef;
    }

    public Optional<StringFilter> optionalPaymentRef() {
        return Optional.ofNullable(paymentRef);
    }

    public StringFilter paymentRef() {
        if (paymentRef == null) {
            setPaymentRef(new StringFilter());
        }
        return paymentRef;
    }

    public void setPaymentRef(StringFilter paymentRef) {
        this.paymentRef = paymentRef;
    }

    public StringFilter getSlot() {
        return slot;
    }

    public Optional<StringFilter> optionalSlot() {
        return Optional.ofNullable(slot);
    }

    public StringFilter slot() {
        if (slot == null) {
            setSlot(new StringFilter());
        }
        return slot;
    }

    public void setSlot(StringFilter slot) {
        this.slot = slot;
    }

    public InstantFilter getPlacedAt() {
        return placedAt;
    }

    public Optional<InstantFilter> optionalPlacedAt() {
        return Optional.ofNullable(placedAt);
    }

    public InstantFilter placedAt() {
        if (placedAt == null) {
            setPlacedAt(new InstantFilter());
        }
        return placedAt;
    }

    public void setPlacedAt(InstantFilter placedAt) {
        this.placedAt = placedAt;
    }

    public LongFilter getUserId() {
        return userId;
    }

    public Optional<LongFilter> optionalUserId() {
        return Optional.ofNullable(userId);
    }

    public LongFilter userId() {
        if (userId == null) {
            setUserId(new LongFilter());
        }
        return userId;
    }

    public void setUserId(LongFilter userId) {
        this.userId = userId;
    }

    public LongFilter getSocietyId() {
        return societyId;
    }

    public Optional<LongFilter> optionalSocietyId() {
        return Optional.ofNullable(societyId);
    }

    public LongFilter societyId() {
        if (societyId == null) {
            setSocietyId(new LongFilter());
        }
        return societyId;
    }

    public void setSocietyId(LongFilter societyId) {
        this.societyId = societyId;
    }

    public LongFilter getLinesId() {
        return linesId;
    }

    public Optional<LongFilter> optionalLinesId() {
        return Optional.ofNullable(linesId);
    }

    public LongFilter linesId() {
        if (linesId == null) {
            setLinesId(new LongFilter());
        }
        return linesId;
    }

    public void setLinesId(LongFilter linesId) {
        this.linesId = linesId;
    }

    public Boolean getDistinct() {
        return distinct;
    }

    public Optional<Boolean> optionalDistinct() {
        return Optional.ofNullable(distinct);
    }

    public Boolean distinct() {
        if (distinct == null) {
            setDistinct(true);
        }
        return distinct;
    }

    public void setDistinct(Boolean distinct) {
        this.distinct = distinct;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        final CustomerOrderCriteria that = (CustomerOrderCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(orderCode, that.orderCode) &&
            Objects.equals(subtotal, that.subtotal) &&
            Objects.equals(deliveryFee, that.deliveryFee) &&
            Objects.equals(gstAmount, that.gstAmount) &&
            Objects.equals(total, that.total) &&
            Objects.equals(savings, that.savings) &&
            Objects.equals(status, that.status) &&
            Objects.equals(paymentStatus, that.paymentStatus) &&
            Objects.equals(paymentRef, that.paymentRef) &&
            Objects.equals(slot, that.slot) &&
            Objects.equals(placedAt, that.placedAt) &&
            Objects.equals(userId, that.userId) &&
            Objects.equals(societyId, that.societyId) &&
            Objects.equals(linesId, that.linesId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            orderCode,
            subtotal,
            deliveryFee,
            gstAmount,
            total,
            savings,
            status,
            paymentStatus,
            paymentRef,
            slot,
            placedAt,
            userId,
            societyId,
            linesId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CustomerOrderCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalOrderCode().map(f -> "orderCode=" + f + ", ").orElse("") +
            optionalSubtotal().map(f -> "subtotal=" + f + ", ").orElse("") +
            optionalDeliveryFee().map(f -> "deliveryFee=" + f + ", ").orElse("") +
            optionalGstAmount().map(f -> "gstAmount=" + f + ", ").orElse("") +
            optionalTotal().map(f -> "total=" + f + ", ").orElse("") +
            optionalSavings().map(f -> "savings=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalPaymentStatus().map(f -> "paymentStatus=" + f + ", ").orElse("") +
            optionalPaymentRef().map(f -> "paymentRef=" + f + ", ").orElse("") +
            optionalSlot().map(f -> "slot=" + f + ", ").orElse("") +
            optionalPlacedAt().map(f -> "placedAt=" + f + ", ").orElse("") +
            optionalUserId().map(f -> "userId=" + f + ", ").orElse("") +
            optionalSocietyId().map(f -> "societyId=" + f + ", ").orElse("") +
            optionalLinesId().map(f -> "linesId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
