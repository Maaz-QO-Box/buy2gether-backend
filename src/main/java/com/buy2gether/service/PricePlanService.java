package com.buy2gether.service;

import com.buy2gether.domain.PricePlan;
import com.buy2gether.repository.PricePlanRepository;
import com.buy2gether.service.dto.PricePlanDTO;
import com.buy2gether.service.mapper.PricePlanMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.buy2gether.domain.PricePlan}.
 */
@Service
@Transactional
public class PricePlanService {

    private static final Logger LOG = LoggerFactory.getLogger(PricePlanService.class);

    private final PricePlanRepository pricePlanRepository;

    private final PricePlanMapper pricePlanMapper;

    public PricePlanService(PricePlanRepository pricePlanRepository, PricePlanMapper pricePlanMapper) {
        this.pricePlanRepository = pricePlanRepository;
        this.pricePlanMapper = pricePlanMapper;
    }

    /**
     * Save a pricePlan.
     *
     * @param pricePlanDTO the entity to save.
     * @return the persisted entity.
     */
    public PricePlanDTO save(PricePlanDTO pricePlanDTO) {
        LOG.debug("Request to save PricePlan : {}", pricePlanDTO);
        PricePlan pricePlan = pricePlanMapper.toEntity(pricePlanDTO);
        pricePlan = pricePlanRepository.save(pricePlan);
        return pricePlanMapper.toDto(pricePlan);
    }

    /**
     * Update a pricePlan.
     *
     * @param pricePlanDTO the entity to save.
     * @return the persisted entity.
     */
    public PricePlanDTO update(PricePlanDTO pricePlanDTO) {
        LOG.debug("Request to update PricePlan : {}", pricePlanDTO);
        PricePlan pricePlan = pricePlanMapper.toEntity(pricePlanDTO);
        pricePlan = pricePlanRepository.save(pricePlan);
        return pricePlanMapper.toDto(pricePlan);
    }

    /**
     * Partially update a pricePlan.
     *
     * @param pricePlanDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PricePlanDTO> partialUpdate(PricePlanDTO pricePlanDTO) {
        LOG.debug("Request to partially update PricePlan : {}", pricePlanDTO);

        return pricePlanRepository
            .findById(pricePlanDTO.getId())
            .map(existingPricePlan -> {
                pricePlanMapper.partialUpdate(existingPricePlan, pricePlanDTO);

                return existingPricePlan;
            })
            .map(pricePlanRepository::save)
            .map(pricePlanMapper::toDto);
    }

    /**
     * Get all the pricePlans.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<PricePlanDTO> findAll() {
        LOG.debug("Request to get all PricePlans");
        return pricePlanRepository.findAll().stream().map(pricePlanMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the pricePlans with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PricePlanDTO> findAllWithEagerRelationships(Pageable pageable) {
        return pricePlanRepository.findAllWithEagerRelationships(pageable).map(pricePlanMapper::toDto);
    }

    /**
     * Get one pricePlan by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PricePlanDTO> findOne(Long id) {
        LOG.debug("Request to get PricePlan : {}", id);
        return pricePlanRepository.findOneWithEagerRelationships(id).map(pricePlanMapper::toDto);
    }

    /**
     * Delete the pricePlan by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PricePlan : {}", id);
        pricePlanRepository.deleteById(id);
    }
}
