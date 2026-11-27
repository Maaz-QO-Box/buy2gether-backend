package com.buy2gether.service;

import com.buy2gether.domain.*; // for static metamodels
import com.buy2gether.domain.Campaign;
import com.buy2gether.repository.CampaignRepository;
import com.buy2gether.service.criteria.CampaignCriteria;
import com.buy2gether.service.dto.CampaignDTO;
import com.buy2gether.service.mapper.CampaignMapper;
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
 * Service for executing complex queries for {@link Campaign} entities in the database.
 * The main input is a {@link CampaignCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link CampaignDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class CampaignQueryService extends QueryService<Campaign> {

    private static final Logger LOG = LoggerFactory.getLogger(CampaignQueryService.class);

    private final CampaignRepository campaignRepository;

    private final CampaignMapper campaignMapper;

    public CampaignQueryService(CampaignRepository campaignRepository, CampaignMapper campaignMapper) {
        this.campaignRepository = campaignRepository;
        this.campaignMapper = campaignMapper;
    }

    /**
     * Return a {@link Page} of {@link CampaignDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<CampaignDTO> findByCriteria(CampaignCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Campaign> specification = createSpecification(criteria);
        return campaignRepository.findAll(specification, page).map(campaignMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(CampaignCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Campaign> specification = createSpecification(criteria);
        return campaignRepository.count(specification);
    }

    /**
     * Function to convert {@link CampaignCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Campaign> createSpecification(CampaignCriteria criteria) {
        Specification<Campaign> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Campaign_.id),
                buildRangeSpecification(criteria.getConfirmedQty(), Campaign_.confirmedQty),
                buildRangeSpecification(criteria.getHouseholds(), Campaign_.households),
                buildSpecification(criteria.getStatus(), Campaign_.status),
                buildSpecification(criteria.getFulfilStatus(), Campaign_.fulfilStatus),
                buildRangeSpecification(criteria.getClosesAt(), Campaign_.closesAt),
                buildSpecification(criteria.getProductId(), root -> root.join(Campaign_.product, JoinType.LEFT).get(Product_.id)),
                buildSpecification(criteria.getSocietyId(), root -> root.join(Campaign_.society, JoinType.LEFT).get(Society_.id))
            );
        }
        return specification;
    }
}
