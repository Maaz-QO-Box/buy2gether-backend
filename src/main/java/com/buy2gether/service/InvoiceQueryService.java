package com.buy2gether.service;

import com.buy2gether.domain.*; // for static metamodels
import com.buy2gether.domain.Invoice;
import com.buy2gether.repository.InvoiceRepository;
import com.buy2gether.service.criteria.InvoiceCriteria;
import com.buy2gether.service.dto.InvoiceDTO;
import com.buy2gether.service.mapper.InvoiceMapper;
import jakarta.persistence.criteria.JoinType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tech.jhipster.service.QueryService;

/**
 * Service for executing complex queries for {@link Invoice} entities in the database.
 * The main input is a {@link InvoiceCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link InvoiceDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class InvoiceQueryService extends QueryService<Invoice> {

    private static final Logger LOG = LoggerFactory.getLogger(InvoiceQueryService.class);

    private final InvoiceRepository invoiceRepository;

    private final InvoiceMapper invoiceMapper;

    public InvoiceQueryService(InvoiceRepository invoiceRepository, InvoiceMapper invoiceMapper) {
        this.invoiceRepository = invoiceRepository;
        this.invoiceMapper = invoiceMapper;
    }

    /**
     * Return a {@link Page} of {@link InvoiceDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<InvoiceDTO> findByCriteria(InvoiceCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Invoice> specification = createSpecification(criteria);
        return invoiceRepository.findAll(specification, page).map(invoiceMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(InvoiceCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Invoice> specification = createSpecification(criteria);
        return invoiceRepository.count(specification);
    }

    /**
     * Function to convert {@link InvoiceCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Invoice> createSpecification(InvoiceCriteria criteria) {
        Specification<Invoice> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Invoice_.id),
                buildStringSpecification(criteria.getInvoiceNumber(), Invoice_.invoiceNumber),
                buildSpecification(criteria.getType(), Invoice_.type),
                buildRangeSpecification(criteria.getIssueDate(), Invoice_.issueDate),
                buildStringSpecification(criteria.getBuyerName(), Invoice_.buyerName),
                buildStringSpecification(criteria.getBuyerGstin(), Invoice_.buyerGstin),
                buildStringSpecification(criteria.getPlaceOfSupply(), Invoice_.placeOfSupply),
                buildRangeSpecification(criteria.getTaxableAmount(), Invoice_.taxableAmount),
                buildRangeSpecification(criteria.getCgst(), Invoice_.cgst),
                buildRangeSpecification(criteria.getSgst(), Invoice_.sgst),
                buildRangeSpecification(criteria.getIgst(), Invoice_.igst),
                buildRangeSpecification(criteria.getTotal(), Invoice_.total),
                buildSpecification(criteria.getSupplierId(), root -> root.join(Invoice_.supplier, JoinType.LEFT).get(SupplierProfile_.id)),
                buildSpecification(criteria.getOrderId(), root -> root.join(Invoice_.order, JoinType.LEFT).get(CustomerOrder_.id)),
                buildSpecification(criteria.getSocietyId(), root -> root.join(Invoice_.society, JoinType.LEFT).get(Society_.id)),
                buildSpecification(criteria.getLinesId(), root -> root.join(Invoice_.lines, JoinType.LEFT).get(InvoiceLine_.id))
            );
        }
        return specification;
    }
}
