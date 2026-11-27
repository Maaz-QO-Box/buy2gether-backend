package com.buy2gether.domain;

import static com.buy2gether.domain.InvoiceLineTestSamples.*;
import static com.buy2gether.domain.InvoiceTestSamples.*;
import static org.assertj.core.api.Assertions.assertThat;

import com.buy2gether.web.rest.TestUtil;
import org.junit.jupiter.api.Test;

class InvoiceLineTest {

    @Test
    void equalsVerifier() throws Exception {
        TestUtil.equalsVerifier(InvoiceLine.class);
        InvoiceLine invoiceLine1 = getInvoiceLineSample1();
        InvoiceLine invoiceLine2 = new InvoiceLine();
        assertThat(invoiceLine1).isNotEqualTo(invoiceLine2);

        invoiceLine2.setId(invoiceLine1.getId());
        assertThat(invoiceLine1).isEqualTo(invoiceLine2);

        invoiceLine2 = getInvoiceLineSample2();
        assertThat(invoiceLine1).isNotEqualTo(invoiceLine2);
    }

    @Test
    void invoiceTest() {
        InvoiceLine invoiceLine = getInvoiceLineRandomSampleGenerator();
        Invoice invoiceBack = getInvoiceRandomSampleGenerator();

        invoiceLine.setInvoice(invoiceBack);
        assertThat(invoiceLine.getInvoice()).isEqualTo(invoiceBack);

        invoiceLine.invoice(null);
        assertThat(invoiceLine.getInvoice()).isNull();
    }
}
