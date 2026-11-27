package com.buy2gether.service;

import com.buy2gether.domain.PriceEvent;
import com.buy2gether.repository.PriceEventRepository;
import com.buy2gether.service.dto.PriceEventDTO;
import com.buy2gether.service.mapper.PriceEventMapper;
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
 * Service Implementation for managing {@link com.buy2gether.domain.PriceEvent}.
 */
@Service
@Transactional
public class PriceEventService {

    private static final Logger LOG = LoggerFactory.getLogger(PriceEventService.class);

    private final PriceEventRepository priceEventRepository;

    private final PriceEventMapper priceEventMapper;

    public PriceEventService(PriceEventRepository priceEventRepository, PriceEventMapper priceEventMapper) {
        this.priceEventRepository = priceEventRepository;
        this.priceEventMapper = priceEventMapper;
    }

    /**
     * Save a priceEvent.
     *
     * @param priceEventDTO the entity to save.
     * @return the persisted entity.
     */
    public PriceEventDTO save(PriceEventDTO priceEventDTO) {
        LOG.debug("Request to save PriceEvent : {}", priceEventDTO);
        PriceEvent priceEvent = priceEventMapper.toEntity(priceEventDTO);
        priceEvent = priceEventRepository.save(priceEvent);
        return priceEventMapper.toDto(priceEvent);
    }

    /**
     * Update a priceEvent.
     *
     * @param priceEventDTO the entity to save.
     * @return the persisted entity.
     */
    public PriceEventDTO update(PriceEventDTO priceEventDTO) {
        LOG.debug("Request to update PriceEvent : {}", priceEventDTO);
        PriceEvent priceEvent = priceEventMapper.toEntity(priceEventDTO);
        priceEvent = priceEventRepository.save(priceEvent);
        return priceEventMapper.toDto(priceEvent);
    }

    /**
     * Partially update a priceEvent.
     *
     * @param priceEventDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<PriceEventDTO> partialUpdate(PriceEventDTO priceEventDTO) {
        LOG.debug("Request to partially update PriceEvent : {}", priceEventDTO);

        return priceEventRepository
            .findById(priceEventDTO.getId())
            .map(existingPriceEvent -> {
                priceEventMapper.partialUpdate(existingPriceEvent, priceEventDTO);

                return existingPriceEvent;
            })
            .map(priceEventRepository::save)
            .map(priceEventMapper::toDto);
    }

    /**
     * Get all the priceEvents.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<PriceEventDTO> findAll() {
        LOG.debug("Request to get all PriceEvents");
        return priceEventRepository.findAll().stream().map(priceEventMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the priceEvents with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<PriceEventDTO> findAllWithEagerRelationships(Pageable pageable) {
        return priceEventRepository.findAllWithEagerRelationships(pageable).map(priceEventMapper::toDto);
    }

    /**
     * Get one priceEvent by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<PriceEventDTO> findOne(Long id) {
        LOG.debug("Request to get PriceEvent : {}", id);
        return priceEventRepository.findOneWithEagerRelationships(id).map(priceEventMapper::toDto);
    }

    /**
     * Delete the priceEvent by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete PriceEvent : {}", id);
        priceEventRepository.deleteById(id);
    }
}
