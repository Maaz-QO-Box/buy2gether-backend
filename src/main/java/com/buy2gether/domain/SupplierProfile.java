package com.buy2gether.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.io.Serializable;

/**
 * A SupplierProfile.
 */
@Entity
@Table(name = "supplier_profile")
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupplierProfile implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "sequenceGenerator")
    @SequenceGenerator(name = "sequenceGenerator")
    @Column(name = "id")
    private Long id;

    @NotNull
    @Size(max = 150)
    @Column(name = "company_name", length = 150, nullable = false)
    private String companyName;

    @Size(max = 15)
    @Column(name = "gstin", length = 15)
    private String gstin;

    @Size(max = 10)
    @Column(name = "pan", length = 10)
    private String pan;

    @Size(max = 255)
    @Column(name = "address", length = 255)
    private String address;

    @Size(max = 80)
    @Column(name = "city", length = 80)
    private String city;

    @Size(max = 60)
    @Column(name = "state", length = 60)
    private String state;

    @Size(max = 10)
    @Column(name = "pincode", length = 10)
    private String pincode;

    @Size(max = 10)
    @Column(name = "invoice_prefix", length = 10)
    private String invoicePrefix;

    @Column(name = "next_invoice_no")
    private Long nextInvoiceNo;

    @Column(name = "gst_registered")
    private Boolean gstRegistered;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @NotNull
    @JoinColumn(unique = true)
    private User user;

    // jhipster-needle-entity-add-field - JHipster will add fields here

    public Long getId() {
        return this.id;
    }

    public SupplierProfile id(Long id) {
        this.setId(id);
        return this;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return this.companyName;
    }

    public SupplierProfile companyName(String companyName) {
        this.setCompanyName(companyName);
        return this;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getGstin() {
        return this.gstin;
    }

    public SupplierProfile gstin(String gstin) {
        this.setGstin(gstin);
        return this;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }

    public String getPan() {
        return this.pan;
    }

    public SupplierProfile pan(String pan) {
        this.setPan(pan);
        return this;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getAddress() {
        return this.address;
    }

    public SupplierProfile address(String address) {
        this.setAddress(address);
        return this;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return this.city;
    }

    public SupplierProfile city(String city) {
        this.setCity(city);
        return this;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return this.state;
    }

    public SupplierProfile state(String state) {
        this.setState(state);
        return this;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return this.pincode;
    }

    public SupplierProfile pincode(String pincode) {
        this.setPincode(pincode);
        return this;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getInvoicePrefix() {
        return this.invoicePrefix;
    }

    public SupplierProfile invoicePrefix(String invoicePrefix) {
        this.setInvoicePrefix(invoicePrefix);
        return this;
    }

    public void setInvoicePrefix(String invoicePrefix) {
        this.invoicePrefix = invoicePrefix;
    }

    public Long getNextInvoiceNo() {
        return this.nextInvoiceNo;
    }

    public SupplierProfile nextInvoiceNo(Long nextInvoiceNo) {
        this.setNextInvoiceNo(nextInvoiceNo);
        return this;
    }

    public void setNextInvoiceNo(Long nextInvoiceNo) {
        this.nextInvoiceNo = nextInvoiceNo;
    }

    public Boolean getGstRegistered() {
        return this.gstRegistered;
    }

    public SupplierProfile gstRegistered(Boolean gstRegistered) {
        this.setGstRegistered(gstRegistered);
        return this;
    }

    public void setGstRegistered(Boolean gstRegistered) {
        this.gstRegistered = gstRegistered;
    }

    public User getUser() {
        return this.user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public SupplierProfile user(User user) {
        this.setUser(user);
        return this;
    }

    // jhipster-needle-entity-add-getters-setters - JHipster will add getters and setters here

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierProfile)) {
            return false;
        }
        return getId() != null && getId().equals(((SupplierProfile) o).getId());
    }

    @Override
    public int hashCode() {
        // see https://vladmihalcea.com/how-to-implement-equals-and-hashcode-using-the-jpa-entity-identifier/
        return getClass().hashCode();
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupplierProfile{" +
            "id=" + getId() +
            ", companyName='" + getCompanyName() + "'" +
            ", gstin='" + getGstin() + "'" +
            ", pan='" + getPan() + "'" +
            ", address='" + getAddress() + "'" +
            ", city='" + getCity() + "'" +
            ", state='" + getState() + "'" +
            ", pincode='" + getPincode() + "'" +
            ", invoicePrefix='" + getInvoicePrefix() + "'" +
            ", nextInvoiceNo=" + getNextInvoiceNo() +
            ", gstRegistered='" + getGstRegistered() + "'" +
            "}";
    }
}
