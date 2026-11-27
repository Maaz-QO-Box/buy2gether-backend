package com.buy2gether.service.criteria;

import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.FulfilStatus;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.buy2gether.domain.Campaign} entity. This class is used
 * in {@link com.buy2gether.web.rest.CampaignResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /campaigns?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CampaignCriteria implements Serializable, Criteria {

    /**
     * Class for filtering CampaignStatus
     */
    public static class CampaignStatusFilter extends Filter<CampaignStatus> {

        public CampaignStatusFilter() {}

        public CampaignStatusFilter(CampaignStatusFilter filter) {
            super(filter);
        }

        @Override
        public CampaignStatusFilter copy() {
            return new CampaignStatusFilter(this);
        }
    }

    /**
     * Class for filtering FulfilStatus
     */
    public static class FulfilStatusFilter extends Filter<FulfilStatus> {

        public FulfilStatusFilter() {}

        public FulfilStatusFilter(FulfilStatusFilter filter) {
            super(filter);
        }

        @Override
        public FulfilStatusFilter copy() {
            return new FulfilStatusFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private BigDecimalFilter confirmedQty;

    private IntegerFilter households;

    private CampaignStatusFilter status;

    private FulfilStatusFilter fulfilStatus;

    private InstantFilter closesAt;

    private LongFilter productId;

    private LongFilter societyId;

    private Boolean distinct;

    public CampaignCriteria() {}

    public CampaignCriteria(CampaignCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.confirmedQty = other.optionalConfirmedQty().map(BigDecimalFilter::copy).orElse(null);
        this.households = other.optionalHouseholds().map(IntegerFilter::copy).orElse(null);
        this.status = other.optionalStatus().map(CampaignStatusFilter::copy).orElse(null);
        this.fulfilStatus = other.optionalFulfilStatus().map(FulfilStatusFilter::copy).orElse(null);
        this.closesAt = other.optionalClosesAt().map(InstantFilter::copy).orElse(null);
        this.productId = other.optionalProductId().map(LongFilter::copy).orElse(null);
        this.societyId = other.optionalSocietyId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public CampaignCriteria copy() {
        return new CampaignCriteria(this);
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

    public BigDecimalFilter getConfirmedQty() {
        return confirmedQty;
    }

    public Optional<BigDecimalFilter> optionalConfirmedQty() {
        return Optional.ofNullable(confirmedQty);
    }

    public BigDecimalFilter confirmedQty() {
        if (confirmedQty == null) {
            setConfirmedQty(new BigDecimalFilter());
        }
        return confirmedQty;
    }

    public void setConfirmedQty(BigDecimalFilter confirmedQty) {
        this.confirmedQty = confirmedQty;
    }

    public IntegerFilter getHouseholds() {
        return households;
    }

    public Optional<IntegerFilter> optionalHouseholds() {
        return Optional.ofNullable(households);
    }

    public IntegerFilter households() {
        if (households == null) {
            setHouseholds(new IntegerFilter());
        }
        return households;
    }

    public void setHouseholds(IntegerFilter households) {
        this.households = households;
    }

    public CampaignStatusFilter getStatus() {
        return status;
    }

    public Optional<CampaignStatusFilter> optionalStatus() {
        return Optional.ofNullable(status);
    }

    public CampaignStatusFilter status() {
        if (status == null) {
            setStatus(new CampaignStatusFilter());
        }
        return status;
    }

    public void setStatus(CampaignStatusFilter status) {
        this.status = status;
    }

    public FulfilStatusFilter getFulfilStatus() {
        return fulfilStatus;
    }

    public Optional<FulfilStatusFilter> optionalFulfilStatus() {
        return Optional.ofNullable(fulfilStatus);
    }

    public FulfilStatusFilter fulfilStatus() {
        if (fulfilStatus == null) {
            setFulfilStatus(new FulfilStatusFilter());
        }
        return fulfilStatus;
    }

    public void setFulfilStatus(FulfilStatusFilter fulfilStatus) {
        this.fulfilStatus = fulfilStatus;
    }

    public InstantFilter getClosesAt() {
        return closesAt;
    }

    public Optional<InstantFilter> optionalClosesAt() {
        return Optional.ofNullable(closesAt);
    }

    public InstantFilter closesAt() {
        if (closesAt == null) {
            setClosesAt(new InstantFilter());
        }
        return closesAt;
    }

    public void setClosesAt(InstantFilter closesAt) {
        this.closesAt = closesAt;
    }

    public LongFilter getProductId() {
        return productId;
    }

    public Optional<LongFilter> optionalProductId() {
        return Optional.ofNullable(productId);
    }

    public LongFilter productId() {
        if (productId == null) {
            setProductId(new LongFilter());
        }
        return productId;
    }

    public void setProductId(LongFilter productId) {
        this.productId = productId;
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
        final CampaignCriteria that = (CampaignCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(confirmedQty, that.confirmedQty) &&
            Objects.equals(households, that.households) &&
            Objects.equals(status, that.status) &&
            Objects.equals(fulfilStatus, that.fulfilStatus) &&
            Objects.equals(closesAt, that.closesAt) &&
            Objects.equals(productId, that.productId) &&
            Objects.equals(societyId, that.societyId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, confirmedQty, households, status, fulfilStatus, closesAt, productId, societyId, distinct);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CampaignCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalConfirmedQty().map(f -> "confirmedQty=" + f + ", ").orElse("") +
            optionalHouseholds().map(f -> "households=" + f + ", ").orElse("") +
            optionalStatus().map(f -> "status=" + f + ", ").orElse("") +
            optionalFulfilStatus().map(f -> "fulfilStatus=" + f + ", ").orElse("") +
            optionalClosesAt().map(f -> "closesAt=" + f + ", ").orElse("") +
            optionalProductId().map(f -> "productId=" + f + ", ").orElse("") +
            optionalSocietyId().map(f -> "societyId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
