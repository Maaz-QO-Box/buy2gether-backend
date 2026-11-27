package com.buy2gether.domain;

import static com.buy2gether.domain.CustomerOrderTestSamples.*;
import static com.buy2gether.domain.InvoiceLineTestSamples.*;
import static com.buy2gether.domain.InvoiceTestSamples.*;
import static com.buy2gether.domain.SocietyTestSamples.*;
import static com.buy2gether.domain.SupplierProfileTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class InvoiceTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(Invoice.class);
        Invoice invoice1 = getInvoiceSample1();
        Invoice invoice2 = new Invoice();
        assertThat(invoice1).isNotEqualTo(invoice2);

        invoice2.setId(invoice1.getId());
        assertThat(invoice1).isEqualTo(invoice2);

        invoice2 = getInvoiceSample2();
        assertThat(invoice1).isNotEqualTo(invoice2);
    }

    @Test
    void supplierTest() {
        Invoice invoice = getInvoiceRandomSampleGenerator();
        SupplierProfile supplierProfileBack = getSupplierProfileRandomSampleGenerator();

        invoice.setSupplier(supplierProfileBack);
        assertThat(invoice.getSupplier()).isEqualTo(supplierProfileBack);

        invoice.supplier(null);
        assertThat(invoice.getSupplier()).isNull();
    }

    @Test
    void orderTest() {
        Invoice invoice = getInvoiceRandomSampleGenerator();
        CustomerOrder customerOrderBack = getCustomerOrderRandomSampleGenerator();

        invoice.setOrder(customerOrderBack);
        assertThat(invoice.getOrder()).isEqualTo(customerOrderBack);

        invoice.order(null);
        assertThat(invoice.getOrder()).isNull();
    }

    @Test
    void societyTest() {
        Invoice invoice = getInvoiceRandomSampleGenerator();
        Society societyBack = getSocietyRandomSampleGenerator();

        invoice.setSociety(societyBack);
        assertThat(invoice.getSociety()).isEqualTo(societyBack);

        invoice.society(null);
        assertThat(invoice.getSociety()).isNull();
    }

    @Test
    void linesTest() {
        Invoice invoice = getInvoiceRandomSampleGenerator();
        InvoiceLine invoiceLineBack = getInvoiceLineRandomSampleGenerator();

        invoice.addLines(invoiceLineBack);
        assertThat(invoice.getLines()).containsOnly(invoiceLineBack);
        assertThat(invoiceLineBack.getInvoice()).isEqualTo(invoice);

        invoice.removeLines(invoiceLineBack);
        assertThat(invoice.getLines()).doesNotContain(invoiceLineBack);
        assertThat(invoiceLineBack.getInvoice()).isNull();

        invoice.lines(new HashSet<>(Set.of(invoiceLineBack)));
        assertThat(invoice.getLines()).containsOnly(invoiceLineBack);
        assertThat(invoiceLineBack.getInvoice()).isEqualTo(invoice);

        invoice.setLines(new HashSet<>());
        assertThat(invoice.getLines()).doesNotContain(invoiceLineBack);
        assertThat(invoiceLineBack.getInvoice()).isNull();
    }
}
