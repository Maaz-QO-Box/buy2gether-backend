package com.buy2gether.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.InvoiceLine} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InvoiceLineDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 200)
    private String description;

    @Size(max = 10)
    private String hsnCode;

    @NotNull
    private BigDecimal qty;

    @Size(max = 10)
    private String unit;

    @NotNull
    private BigDecimal rate;

    @NotNull
    private BigDecimal taxable;

    private BigDecimal gstRate;

    private BigDecimal taxAmount;

    @NotNull
    private BigDecimal lineTotal;

    @NotNull
    private InvoiceDTO invoice;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getHsnCode() {
        return hsnCode;
    }

    public void setHsnCode(String hsnCode) {
        this.hsnCode = hsnCode;
    }

    public BigDecimal getQty() {
        return qty;
    }

    public void setQty(BigDecimal qty) {
        this.qty = qty;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public void setRate(BigDecimal rate) {
        this.rate = rate;
    }

    public BigDecimal getTaxable() {
        return taxable;
    }

    public void setTaxable(BigDecimal taxable) {
        this.taxable = taxable;
    }

    public BigDecimal getGstRate() {
        return gstRate;
    }

    public void setGstRate(BigDecimal gstRate) {
        this.gstRate = gstRate;
    }

    public BigDecimal getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(BigDecimal taxAmount) {
        this.taxAmount = taxAmount;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    public InvoiceDTO getInvoice() {
        return invoice;
    }

    public void setInvoice(InvoiceDTO invoice) {
        this.invoice = invoice;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof InvoiceLineDTO)) {
            return false;
        }

        InvoiceLineDTO invoiceLineDTO = (InvoiceLineDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, invoiceLineDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InvoiceLineDTO{" +
            "id=" + getId() +
            ", description='" + getDescription() + "'" +
            ", hsnCode='" + getHsnCode() + "'" +
            ", qty=" + getQty() +
            ", unit='" + getUnit() + "'" +
            ", rate=" + getRate() +
            ", taxable=" + getTaxable() +
            ", gstRate=" + getGstRate() +
            ", taxAmount=" + getTaxAmount() +
            ", lineTotal=" + getLineTotal() +
            ", invoice=" + getInvoice() +
            "}";
    }
}
