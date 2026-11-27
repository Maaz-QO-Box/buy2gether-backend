package com.buy2gether.service.dto;

import jakarta.validation.constraints.*;
import java.io.Serializable;
import java.util.Objects;

/**
 * A DTO for the {@link com.buy2gether.domain.SupplierProfile} entity.
 */
@SuppressWarnings("common-java:DuplicatedBlocks")
public class SupplierProfileDTO implements Serializable {

    private Long id;

    @NotNull
    @Size(max = 150)
    private String companyName;

    @Size(max = 15)
    private String gstin;

    @Size(max = 10)
    private String pan;

    @Size(max = 255)
    private String address;

    @Size(max = 80)
    private String city;

    @Size(max = 60)
    private String state;

    @Size(max = 10)
    private String pincode;

    @Size(max = 10)
    private String invoicePrefix;

    private Long nextInvoiceNo;

    private Boolean gstRegistered;

    @NotNull
    private UserDTO user;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getGstin() {
        return gstin;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPincode() {
        return pincode;
    }

    public void setPincode(String pincode) {
        this.pincode = pincode;
    }

    public String getInvoicePrefix() {
        return invoicePrefix;
    }

    public void setInvoicePrefix(String invoicePrefix) {
        this.invoicePrefix = invoicePrefix;
    }

    public Long getNextInvoiceNo() {
        return nextInvoiceNo;
    }

    public void setNextInvoiceNo(Long nextInvoiceNo) {
        this.nextInvoiceNo = nextInvoiceNo;
    }

    public Boolean getGstRegistered() {
        return gstRegistered;
    }

    public void setGstRegistered(Boolean gstRegistered) {
        this.gstRegistered = gstRegistered;
    }

    public UserDTO getUser() {
        return user;
    }

    public void setUser(UserDTO user) {
        this.user = user;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof SupplierProfileDTO)) {
            return false;
        }

        SupplierProfileDTO supplierProfileDTO = (SupplierProfileDTO) o;
        if (this.id == null) {
            return false;
        }
        return Objects.equals(this.id, supplierProfileDTO.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.id);
    }

    // prettier-ignore
    @Override
    public String toString() {
        return "SupplierProfileDTO{" +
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
            ", user=" + getUser() +
            "}";
    }
}
