package com.buy2gether.domain;

import com.buy2gether.domain.enumeration.InvoiceType;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

/**
 * A Invoice.
 */
@Entity
@Table(name = "invoice")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class Invoice implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 30)
    @Column(name = "invoice_number", length = 30, nullable = false)
    private String invoiceNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private InvoiceType type;

    @NotNull
    @Column(name = "issue_date", nullable = false)
    private LocalDate issueDate;

    @Size(max = 150)
    @Column(name = "buyer_name", length = 150)
    private String buyerName;

    @Size(max = 15)
    @Column(name = "buyer_gstin", length = 15)
    private String buyerGstin;

    @Size(max = 60)
    @Column(name = "place_of_supply", length = 60)
    private String placeOfSupply;

    @NotNull
    @Column(name = "taxable_amount", precision = 21, scale = 2, nullable = false)
    private BigDecimal taxableAmount;

    @Column(name = "cgst", precision = 21, scale = 2)
    private BigDecimal cgst;

    @Column(name = "sgst", precision = 21, scale = 2)
    private BigDecimal sgst;

    @Column(name = "igst", precision = 21, scale = 2)
    private BigDecimal igst;

    @NotNull
    @Column(name = "total", precision = 21, scale = 2, nullable = false)
    private BigDecimal total;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user" }, allowSetters = true)
    private SupplierProfile supplier;

    @ManyToOne(fetch = FetchType.LAZY)
    @JsonIgnoreProperties(value = { "user", "society", "lines" }, allowSetters = true)
    private CustomerOrder order;

    @ManyToOne(fetch = FetchType.LAZY)
    private Society society;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "invoice")
    @JsonIgnoreProperties(value = { "invoice" }, allowSetters = true)
    private Set<InvoiceLine> lines = new HashSet<>();

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public Invoice id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInvoiceNumber() {
        return this.invoiceNumber;
    }

    public Invoice invoiceNumber(String invoiceNumber) {
        this.setInvoiceNumber(invoiceNumber);
        return this;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public InvoiceType getType() {
        return this.type;
    }

    public Invoice type(InvoiceType type) {
        this.setType(type);
        return this;
    }

    public void setType(InvoiceType type) {
        this.type = type;
    }

    public LocalDate getIssueDate() {
        return this.issueDate;
    }

    public Invoice issueDate(LocalDate issueDate) {
        this.setIssueDate(issueDate);
        return this;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public String getBuyerName() {
        return this.buyerName;
    }

    public Invoice buyerName(String buyerName) {
        this.setBuyerName(buyerName);
        return this;
    }

    public void setBuyerName(String buyerName) {
        this.buyerName = buyerName;
    }

    public String getBuyerGstin() {
        return this.buyerGstin;
    }

    public Invoice buyerGstin(String buyerGstin) {
        this.setBuyerGstin(buyerGstin);
        return this;
    }

    public void setBuyerGstin(String buyerGstin) {
        this.buyerGstin = buyerGstin;
    }

    public String getPlaceOfSupply() {
        return this.placeOfSupply;
    }

    public Invoice placeOfSupply(String placeOfSupply) {
        this.setPlaceOfSupply(placeOfSupply);
        return this;
    }

    public void setPlaceOfSupply(String placeOfSupply) {
        this.placeOfSupply = placeOfSupply;
    }

    public BigDecimal getTaxableAmount() {
        return this.taxableAmount;
    }

    public Invoice taxableAmount(BigDecimal taxableAmount) {
        this.setTaxableAmount(taxableAmount);
        return this;
    }

    public void setTaxableAmount(BigDecimal taxableAmount) {
        this.taxableAmount = taxableAmount;
    }

    public BigDecimal getCgst() {
        return this.cgst;
    }

    public Invoice cgst(BigDecimal cgst) {
        this.setCgst(cgst);
        return this;
    }

    public void setCgst(BigDecimal cgst) {
        this.cgst = cgst;
    }

    public BigDecimal getSgst() {
        return this.sgst;
    }

    public Invoice sgst(BigDecimal sgst) {
        this.setSgst(sgst);
        return this;
    }

    public void setSgst(BigDecimal sgst) {
        this.sgst = sgst;
    }

    public BigDecimal getIgst() {
        return this.igst;
    }

    public Invoice igst(BigDecimal igst) {
        this.setIgst(igst);
        return this;
    }

    public void setIgst(BigDecimal igst) {
        this.igst = igst;
    }

    public BigDecimal getTotal() {
        return this.total;
    }

    public Invoice total(BigDecimal total) {
        this.setTotal(total);
        return this;
    }

    public void setTotal(BigDecimal total) {
        this.total = total;
    }

    public SupplierProfile getSupplier() {
        return this.supplier;
    }

    public void setSupplier(SupplierProfile supplierProfile) {
        this.supplier = supplierProfile;
    }

    public Invoice supplier(SupplierProfile supplierProfile) {
        this.setSupplier(supplierProfile);
        return this;
    }

    public CustomerOrder getOrder() {
        return this.order;
    }

    public void setOrder(CustomerOrder customerOrder) {
        this.order = customerOrder;
    }

    public Invoice order(CustomerOrder customerOrder) {
        this.setOrder(customerOrder);
        return this;
    }

    public Society getSociety() {
        return this.society;
    }

    public void setSociety(Society society) {
        this.society = society;
    }

    public Invoice society(Society society) {
        this.setSociety(society);
        return this;
    }

    public Set<InvoiceLine> getLines() {
        return this.lines;
    }

    public void setLines(Set<InvoiceLine> invoiceLines) {
        if (this.lines != null) {
            this.lines.forEach(i -> i.setInvoice(null));
        }
        if (invoiceLines != null) {
            invoiceLines.forEach(i -> i.setInvoice(this));
        }
        this.lines = invoiceLines;
    }

    public Invoice lines(Set<InvoiceLine> invoiceLines) {
        this.setLines(invoiceLines);
        return this;
    }

    public Invoice addLines(InvoiceLine invoiceLine) {
        this.lines.add(invoiceLine);
        invoiceLine.setInvoice(this);
        return this;
    }

    public Invoice removeLines(InvoiceLine invoiceLine) {
        this.lines.remove(invoiceLine);
        invoiceLine.setInvoice(null);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Invoice)) {
            return false;
        }
        return getId() != null && getId().equals(((Invoice) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "Invoice{" +
            "id=" + getId() +
            ", invoiceNumber='" + getInvoiceNumber() + "'" +
            ", type='" + getType() + "'" +
            ", issueDate='" + getIssueDate() + "'" +
            ", buyerName='" + getBuyerName() + "'" +
            ", buyerGstin='" + getBuyerGstin() + "'" +
            ", placeOfSupply='" + getPlaceOfSupply() + "'" +
            ", taxableAmount=" + getTaxableAmount() +
            ", cgst=" + getCgst() +
            ", sgst=" + getSgst() +
            ", igst=" + getIgst() +
            ", total=" + getTotal() +
            "}";
    }
}
