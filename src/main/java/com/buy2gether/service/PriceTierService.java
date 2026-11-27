package com.buy2gether.service;

import com.buy2gether.domain.PriceTier;
import com.buy2gether.repository.PriceTierRepository;
import com.buy2gether.service.dto.PriceTierDTO;
import com.buy2gether.service.mapper.PriceTierMapper;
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
 * Service Implementation for managing {@link com.buy2gether.domain.PriceTier}.
 */
@Service
@Transactional
public class PriceTierService {

    private static final Logger LOG = LoggerFactory.getLogger(PriceTierService.class);

    private final PriceTierRepository priceTierRepository;

    private final PriceTierMapper priceTierMapper;

    public PriceTierService(PriceTierRepository priceTierRepository, PriceTierMapper priceTierMapper) {
        this.priceTierRepository = priceTierRepository;
        this.priceTierMapper = priceTierMapper;
    }

    /**
     * Save a priceTier.
     *
     * @param priceTierDTO the entity to save.
     * @return the persisted entity.
     */
    public PriceTierDTO save(PriceTierDTO priceTierDTO) {
        LOG.debug("Request to save PriceTier : {}", priceTierDTO);
        PriceTier priceTier = priceTierMapper.toEntity(priceTierDTO);
        priceTier = priceTierRepository.save(priceTier);
        return priceTierMapper.toDto(priceTier);
    }

    /**
     * Update a priceTier.
     *
     * @param priceTierDTO the entity to save.
     * @return the persisted entity.
     */
    public PriceTierDTO update(PriceTierDTO priceTierDTO) {
        LOG.debug("Request to update PriceTier : {}", priceTierDTO);
        PriceTier priceTier = priceTierMapper.toEntity(priceTierDTO);
        priceTier = priceTierRepository.save(priceTier);
        return priceTierMapper.toDto(priceTier);
    }

    /**
     * Partially update a priceTier.
     *
     * @param priceTierDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PriceTierDTO> partialUpdate(PriceTierDTO priceTierDTO) {
        LOG.debug("Request to partially update PriceTier : {}", priceTierDTO);

        return priceTierRepository
            .findById(priceTierDTO.getId())
            .map(existingPriceTier -> {
                priceTierMapper.partialUpdate(existingPriceTier, priceTierDTO);

                return existingPriceTier;
            })
            .map(priceTierRepository::save)
            .map(priceTierMapper::toDto);
    }

    /**
     * Get all the priceTiers.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<PriceTierDTO> findAll() {
        LOG.debug("Request to get all PriceTiers");
        return priceTierRepository.findAll().stream().map(priceTierMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the priceTiers with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PriceTierDTO> findAllWithEagerRelationships(Pageable pageable) {
        return priceTierRepository.findAllWithEagerRelationships(pageable).map(priceTierMapper::toDto);
    }

    /**
     * Get one priceTier by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PriceTierDTO> findOne(Long id) {
        LOG.debug("Request to get PriceTier : {}", id);
        return priceTierRepository.findOneWithEagerRelationships(id).map(priceTierMapper::toDto);
    }

    /**
     * Delete the priceTier by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PriceTier : {}", id);
        priceTierRepository.deleteById(id);
    }
}
