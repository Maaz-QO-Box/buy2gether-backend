package com.buy2gether.service.dto;

import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.FulfilStatus;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.Campaign} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class CampaignDTO implements Serializable {

    private Long id;

    @NotNull
    @DecimalMin(value = "0")
    private BigDecimal confirmedQty;

    @NotNull
    @Min(value = 0)
    private Integer households;

    @NotNull
    private CampaignStatus status;

    @NotNull
    private FulfilStatus fulfilStatus;

    private Instant closesAt;

    @NotNull
    private ProductDTO product;

    @NotNull
    private SocietyDTO society;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public BigDecimal getConfirmedQty() {
        return confirmedQty;
    }

    public void setConfirmedQty(BigDecimal confirmedQty) {
        this.confirmedQty = confirmedQty;
    }

    public Integer getHouseholds() {
        return households;
    }

    public void setHouseholds(Integer households) {
        this.households = households;
    }

    public CampaignStatus getStatus() {
        return status;
    }

    public void setStatus(CampaignStatus status) {
        this.status = status;
    }

    public FulfilStatus getFulfilStatus() {
        return fulfilStatus;
    }

    public void setFulfilStatus(FulfilStatus fulfilStatus) {
        this.fulfilStatus = fulfilStatus;
    }

    public Instant getClosesAt() {
        return closesAt;
    }

    public void setClosesAt(Instant closesAt) {
        this.closesAt = closesAt;
    }

    public ProductDTO getProduct() {
        return product;
    }

    public void setProduct(ProductDTO product) {
        this.product = product;
    }

    public SocietyDTO getSociety() {
        return society;
    }

    public void setSociety(SocietyDTO society) {
        this.society = society;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof CampaignDTO)) {
            return false;
        }

        CampaignDTO campaignDTO = (CampaignDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, campaignDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "CampaignDTO{" +
            "id=" + getId() +
            ", confirmedQty=" + getConfirmedQty() +
            ", households=" + getHouseholds() +
            ", status='" + getStatus() + "'" +
            ", fulfilStatus='" + getFulfilStatus() + "'" +
            ", closesAt='" + getClosesAt() + "'" +
            ", product=" + getProduct() +
            ", society=" + getSociety() +
            "}";
    }
}
