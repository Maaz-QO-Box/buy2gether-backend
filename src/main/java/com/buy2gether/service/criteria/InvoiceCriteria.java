package com.buy2gether.service.criteria;

import com.buy2gether.domain.enumeration.InvoiceType;
import java.io.Serializable;
import java.util.Objects;
import java.util.Optional;
import org.springdoc.core.annotations.ParameterObject;
import tech.jhipster.service.Criteria;
import tech.jhipster.service.filter.*;

/**
 * Criteria class for the {@link com.buy2gether.domain.Invoice} entity. This class is used
 * in {@link com.buy2gether.web.rest.InvoiceResource} to receive all the possible filtering options from
 * the Http GET request parameters.
 * For example the following could be a valid request:
 * {@code /invoices?id.greaterThan=5&attr1.contains=something&attr2.specified=false}
 * As Spring is unable to properly convert the types, unless specific {@link Filter} class are used, we need to use
 * fix type specific filters.
 */
@ParameterObject
@SuppressWarnings("common-java:DuplicatedBlocks")
public class InvoiceCriteria implements Serializable, Criteria {

    /**
     * Class for filtering InvoiceType
     */
    public static class InvoiceTypeFilter extends Filter<InvoiceType> {

        public InvoiceTypeFilter() {}

        public InvoiceTypeFilter(InvoiceTypeFilter filter) {
            super(filter);
        }

        @Override
        public InvoiceTypeFilter copy() {
            return new InvoiceTypeFilter(this);
        }
    }

    private static final long serialVersionUID = 1L;

    private LongFilter id;

    private StringFilter invoiceNumber;

    private InvoiceTypeFilter type;

    private LocalDateFilter issueDate;

    private StringFilter buyerName;

    private StringFilter buyerGstin;

    private StringFilter placeOfSupply;

    private BigDecimalFilter taxableAmount;

    private BigDecimalFilter cgst;

    private BigDecimalFilter sgst;

    private BigDecimalFilter igst;

    private BigDecimalFilter total;

    private LongFilter supplierId;

    private LongFilter orderId;

    private LongFilter societyId;

    private LongFilter linesId;

    private Boolean distinct;

    public InvoiceCriteria() {}

    public InvoiceCriteria(InvoiceCriteria other) {
        this.id = other.optionalId().map(LongFilter::copy).orElse(null);
        this.invoiceNumber = other.optionalInvoiceNumber().map(StringFilter::copy).orElse(null);
        this.type = other.optionalType().map(InvoiceTypeFilter::copy).orElse(null);
        this.issueDate = other.optionalIssueDate().map(LocalDateFilter::copy).orElse(null);
        this.buyerName = other.optionalBuyerName().map(StringFilter::copy).orElse(null);
        this.buyerGstin = other.optionalBuyerGstin().map(StringFilter::copy).orElse(null);
        this.placeOfSupply = other.optionalPlaceOfSupply().map(StringFilter::copy).orElse(null);
        this.taxableAmount = other.optionalTaxableAmount().map(BigDecimalFilter::copy).orElse(null);
        this.cgst = other.optionalCgst().map(BigDecimalFilter::copy).orElse(null);
        this.sgst = other.optionalSgst().map(BigDecimalFilter::copy).orElse(null);
        this.igst = other.optionalIgst().map(BigDecimalFilter::copy).orElse(null);
        this.total = other.optionalTotal().map(BigDecimalFilter::copy).orElse(null);
        this.supplierId = other.optionalSupplierId().map(LongFilter::copy).orElse(null);
        this.orderId = other.optionalOrderId().map(LongFilter::copy).orElse(null);
        this.societyId = other.optionalSocietyId().map(LongFilter::copy).orElse(null);
        this.linesId = other.optionalLinesId().map(LongFilter::copy).orElse(null);
        this.distinct = other.distinct;
    }

    @Override
    public InvoiceCriteria copy() {
        return new InvoiceCriteria(this);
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

    public StringFilter getInvoiceNumber() {
        return invoiceNumber;
    }

    public Optional<StringFilter> optionalInvoiceNumber() {
        return Optional.ofNullable(invoiceNumber);
    }

    public StringFilter invoiceNumber() {
        if (invoiceNumber == null) {
            setInvoiceNumber(new StringFilter());
        }
        return invoiceNumber;
    }

    public void setInvoiceNumber(StringFilter invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public InvoiceTypeFilter getType() {
        return type;
    }

    public Optional<InvoiceTypeFilter> optionalType() {
        return Optional.ofNullable(type);
    }

    public InvoiceTypeFilter type() {
        if (type == null) {
            setType(new InvoiceTypeFilter());
        }
        return type;
    }

    public void setType(InvoiceTypeFilter type) {
        this.type = type;
    }

    public LocalDateFilter getIssueDate() {
        return issueDate;
    }

    public Optional<LocalDateFilter> optionalIssueDate() {
        return Optional.ofNullable(issueDate);
    }

    public LocalDateFilter issueDate() {
        if (issueDate == null) {
            setIssueDate(new LocalDateFilter());
        }
        return issueDate;
    }

    public void setIssueDate(LocalDateFilter issueDate) {
        this.issueDate = issueDate;
    }

    public StringFilter getBuyerName() {
        return buyerName;
    }

    public Optional<StringFilter> optionalBuyerName() {
        return Optional.ofNullable(buyerName);
    }

    public StringFilter buyerName() {
        if (buyerName == null) {
            setBuyerName(new StringFilter());
        }
        return buyerName;
    }

    public void setBuyerName(StringFilter buyerName) {
        this.buyerName = buyerName;
    }

    public StringFilter getBuyerGstin() {
        return buyerGstin;
    }

    public Optional<StringFilter> optionalBuyerGstin() {
        return Optional.ofNullable(buyerGstin);
    }

    public StringFilter buyerGstin() {
        if (buyerGstin == null) {
            setBuyerGstin(new StringFilter());
        }
        return buyerGstin;
    }

    public void setBuyerGstin(StringFilter buyerGstin) {
        this.buyerGstin = buyerGstin;
    }

    public StringFilter getPlaceOfSupply() {
        return placeOfSupply;
    }

    public Optional<StringFilter> optionalPlaceOfSupply() {
        return Optional.ofNullable(placeOfSupply);
    }

    public StringFilter placeOfSupply() {
        if (placeOfSupply == null) {
            setPlaceOfSupply(new StringFilter());
        }
        return placeOfSupply;
    }

    public void setPlaceOfSupply(StringFilter placeOfSupply) {
        this.placeOfSupply = placeOfSupply;
    }

    public BigDecimalFilter getTaxableAmount() {
        return taxableAmount;
    }

    public Optional<BigDecimalFilter> optionalTaxableAmount() {
        return Optional.ofNullable(taxableAmount);
    }

    public BigDecimalFilter taxableAmount() {
        if (taxableAmount == null) {
            setTaxableAmount(new BigDecimalFilter());
        }
        return taxableAmount;
    }

    public void setTaxableAmount(BigDecimalFilter taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public BigDecimalFilter getCgst() {
        return cgst;
    }

    public Optional<BigDecimalFilter> optionalCgst() {
        return Optional.ofNullable(cgst);
    }

    public BigDecimalFilter cgst() {
        if (cgst == null) {
            setCgst(new BigDecimalFilter());
        }
        return cgst;
    }

    public void setCgst(BigDecimalFilter cgst) {
        this.cgst = cgst;
    }

    public BigDecimalFilter getSgst() {
        return sgst;
    }

    public Optional<BigDecimalFilter> optionalSgst() {
        return Optional.ofNullable(sgst);
    }

    public BigDecimalFilter sgst() {
        if (sgst == null) {
            setSgst(new BigDecimalFilter());
        }
        return sgst;
    }

    public void setSgst(BigDecimalFilter sgst) {
        this.sgst = sgst;
    }

    public BigDecimalFilter getIgst() {
        return igst;
    }

    public Optional<BigDecimalFilter> optionalIgst() {
        return Optional.ofNullable(igst);
    }

    public BigDecimalFilter igst() {
        if (igst == null) {
            setIgst(new BigDecimalFilter());
        }
        return igst;
    }

    public void setIgst(BigDecimalFilter igst) {
        this.igst = igst;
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

    public LongFilter getSupplierId() {
        return supplierId;
    }

    public Optional<LongFilter> optionalSupplierId() {
        return Optional.ofNullable(supplierId);
    }

    public LongFilter supplierId() {
        if (supplierId == null) {
            setSupplierId(new LongFilter());
        }
        return supplierId;
    }

    public void setSupplierId(LongFilter supplierId) {
        this.supplierId = supplierId;
    }

    public LongFilter getOrderId() {
        return orderId;
    }

    public Optional<LongFilter> optionalOrderId() {
        return Optional.ofNullable(orderId);
    }

    public LongFilter orderId() {
        if (orderId == null) {
            setOrderId(new LongFilter());
        }
        return orderId;
    }

    public void setOrderId(LongFilter orderId) {
        this.orderId = orderId;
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
        final InvoiceCriteria that = (InvoiceCriteria) o;
        return (
            Objects.equals(id, that.id) &&
            Objects.equals(invoiceNumber, that.invoiceNumber) &&
            Objects.equals(type, that.type) &&
            Objects.equals(issueDate, that.issueDate) &&
            Objects.equals(buyerName, that.buyerName) &&
            Objects.equals(buyerGstin, that.buyerGstin) &&
            Objects.equals(placeOfSupply, that.placeOfSupply) &&
            Objects.equals(taxableAmount, that.taxableAmount) &&
            Objects.equals(cgst, that.cgst) &&
            Objects.equals(sgst, that.sgst) &&
            Objects.equals(igst, that.igst) &&
            Objects.equals(total, that.total) &&
            Objects.equals(supplierId, that.supplierId) &&
            Objects.equals(orderId, that.orderId) &&
            Objects.equals(societyId, that.societyId) &&
            Objects.equals(linesId, that.linesId) &&
            Objects.equals(distinct, that.distinct)
        );
    }

    @Override
    public int hashCode() {
        return Objects.hash(
            id,
            invoiceNumber,
            type,
            issueDate,
            buyerName,
            buyerGstin,
            placeOfSupply,
            taxableAmount,
            cgst,
            sgst,
            igst,
            total,
            supplierId,
            orderId,
            societyId,
            linesId,
            distinct
        );
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "InvoiceCriteria{" +
            optionalId().map(f -> "id=" + f + ", ").orElse("") +
            optionalInvoiceNumber().map(f -> "invoiceNumber=" + f + ", ").orElse("") +
            optionalType().map(f -> "type=" + f + ", ").orElse("") +
            optionalIssueDate().map(f -> "issueDate=" + f + ", ").orElse("") +
            optionalBuyerName().map(f -> "buyerName=" + f + ", ").orElse("") +
            optionalBuyerGstin().map(f -> "buyerGstin=" + f + ", ").orElse("") +
            optionalPlaceOfSupply().map(f -> "placeOfSupply=" + f + ", ").orElse("") +
            optionalTaxableAmount().map(f -> "taxableAmount=" + f + ", ").orElse("") +
            optionalCgst().map(f -> "cgst=" + f + ", ").orElse("") +
            optionalSgst().map(f -> "sgst=" + f + ", ").orElse("") +
            optionalIgst().map(f -> "igst=" + f + ", ").orElse("") +
            optionalTotal().map(f -> "total=" + f + ", ").orElse("") +
            optionalSupplierId().map(f -> "supplierId=" + f + ", ").orElse("") +
            optionalOrderId().map(f -> "orderId=" + f + ", ").orElse("") +
            optionalSocietyId().map(f -> "societyId=" + f + ", ").orElse("") +
            optionalLinesId().map(f -> "linesId=" + f + ", ").orElse("") +
            optionalDistinct().map(f -> "distinct=" + f + ", ").orElse("") +
        "}";
    }
}
