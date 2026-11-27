package com.buy2gether.service;

import com.buy2gether.domain.*; // for static metamodels
import com.buy2gether.domain.Product;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.service.criteria.ProductCriteria;
import com.buy2gether.service.dto.ProductDTO;
import com.buy2gether.service.mapper.ProductMapper;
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
 * Service for executing complex queries for {@link Product} entities in the database.
 * The main input is a {@link ProductCriteria} which gets converted to {@link Specification},
 * in a way that all the filters must apply.
 * It returns a {@link Page} of {@link ProductDTO} which fulfills the criteria.
 */
@Service
@Transactional(readOnly = true)
public class ProductQueryService extends QueryService<Product> {

    private static final Logger LOG = LoggerFactory.getLogger(ProductQueryService.class);

    private final ProductRepository productRepository;

    private final ProductMapper productMapper;

    public ProductQueryService(ProductRepository productRepository, ProductMapper productMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
    }

    /**
     * Return a {@link Page} of {@link ProductDTO} which matches the criteria from the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @param page The page, which should be returned.
     * @return the matching entities.
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO> findByCriteria(ProductCriteria criteria, Pageable page) {
        LOG.debug("find by criteria : {}, page: {}", criteria, page);
        final Specification<Product> specification = createSpecification(criteria);
        return productRepository.findAll(specification, page).map(productMapper::toDto);
    }

    /**
     * Return the number of matching entities in the database.
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the number of matching entities.
     */
    @Transactional(readOnly = true)
    public long countByCriteria(ProductCriteria criteria) {
        LOG.debug("count by criteria : {}", criteria);
        final Specification<Product> specification = createSpecification(criteria);
        return productRepository.count(specification);
    }

    /**
     * Function to convert {@link ProductCriteria} to a {@link Specification}
     * @param criteria The object which holds all the filters, which the entities should match.
     * @return the matching {@link Specification} of the entity.
     */
    protected Specification<Product> createSpecification(ProductCriteria criteria) {
        Specification<Product> specification = Specification.where(null);
        if (criteria != null) {
            // This has to be called first, because the distinct method returns null
            specification = Specification.allOf(
                Boolean.TRUE.equals(criteria.getDistinct()) ? distinct(criteria.getDistinct()) : null,
                buildRangeSpecification(criteria.getId(), Product_.id),
                buildStringSpecification(criteria.getName(), Product_.name),
                buildStringSpecification(criteria.getNameTe(), Product_.nameTe),
                buildStringSpecification(criteria.getNameHi(), Product_.nameHi),
                buildStringSpecification(criteria.getNameKn(), Product_.nameKn),
                buildStringSpecification(criteria.getNameTa(), Product_.nameTa),
                buildSpecification(criteria.getUnit(), Product_.unit),
                buildRangeSpecification(criteria.getRegularPrice(), Product_.regularPrice),
                buildRangeSpecification(criteria.getFloorPrice(), Product_.floorPrice),
                buildRangeSpecification(criteria.getGstRate(), Product_.gstRate),
                buildStringSpecification(criteria.getHsnCode(), Product_.hsnCode),
                buildStringSpecification(criteria.getImageKey(), Product_.imageKey),
                buildStringSpecification(criteria.getKeywords(), Product_.keywords),
                buildSpecification(criteria.getFresh(), Product_.fresh),
                buildSpecification(criteria.getActive(), Product_.active),
                buildRangeSpecification(criteria.getStock(), Product_.stock),
                buildRangeSpecification(criteria.getClosesAt(), Product_.closesAt),
                buildSpecification(criteria.getCategoryId(), root -> root.join(Product_.category, JoinType.LEFT).get(Category_.id)),
                buildSpecification(criteria.getSupplierId(), root -> root.join(Product_.supplier, JoinType.LEFT).get(SupplierProfile_.id)),
                buildSpecification(criteria.getTiersId(), root -> root.join(Product_.tiers, JoinType.LEFT).get(PriceTier_.id))
            );
        }
        return specification;
    }
}
