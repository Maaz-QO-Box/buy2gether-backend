package com.buy2gether.service;

import com.buy2gether.domain.RecurringOrder;
import com.buy2gether.repository.RecurringOrderRepository;
import com.buy2gether.service.dto.RecurringOrderDTO;
import com.buy2gether.service.mapper.RecurringOrderMapper;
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
 * Service Implementation for managing {@link com.buy2gether.domain.RecurringOrder}.
 */
@Service
@Transactional
public class RecurringOrderService {

    private static final Logger LOG = LoggerFactory.getLogger(RecurringOrderService.class);

    private final RecurringOrderRepository recurringOrderRepository;

    private final RecurringOrderMapper recurringOrderMapper;

    public RecurringOrderService(RecurringOrderRepository recurringOrderRepository, RecurringOrderMapper recurringOrderMapper) {
        this.recurringOrderRepository = recurringOrderRepository;
        this.recurringOrderMapper = recurringOrderMapper;
    }

    /**
     * Save a recurringOrder.
     *
     * @param recurringOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public RecurringOrderDTO save(RecurringOrderDTO recurringOrderDTO) {
        LOG.debug("Request to save RecurringOrder : {}", recurringOrderDTO);
        RecurringOrder recurringOrder = recurringOrderMapper.toEntity(recurringOrderDTO);
        recurringOrder = recurringOrderRepository.save(recurringOrder);
        return recurringOrderMapper.toDto(recurringOrder);
    }

    /**
     * Update a recurringOrder.
     *
     * @param recurringOrderDTO the entity to save.
     * @return the persisted entity.
     */
    public RecurringOrderDTO update(RecurringOrderDTO recurringOrderDTO) {
        LOG.debug("Request to update RecurringOrder : {}", recurringOrderDTO);
        RecurringOrder recurringOrder = recurringOrderMapper.toEntity(recurringOrderDTO);
        recurringOrder = recurringOrderRepository.save(recurringOrder);
        return recurringOrderMapper.toDto(recurringOrder);
    }

    /**
     * Partially update a recurringOrder.
     *
     * @param recurringOrderDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<RecurringOrderDTO> partialUpdate(RecurringOrderDTO recurringOrderDTO) {
        LOG.debug("Request to partially update RecurringOrder : {}", recurringOrderDTO);

        return recurringOrderRepository
            .findById(recurringOrderDTO.getId())
            .map(existingRecurringOrder -> {
                recurringOrderMapper.partialUpdate(existingRecurringOrder, recurringOrderDTO);

                return existingRecurringOrder;
            })
            .map(recurringOrderRepository::save)
            .map(recurringOrderMapper::toDto);
    }

    /**
     * Get all the recurringOrders.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<RecurringOrderDTO> findAll() {
        LOG.debug("Request to get all RecurringOrders");
        return recurringOrderRepository
            .findAll()
            .stream()
            .map(recurringOrderMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the recurringOrders with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<RecurringOrderDTO> findAllWithEagerRelationships(Pageable pageable) {
        return recurringOrderRepository.findAllWithEagerRelationships(pageable).map(recurringOrderMapper::toDto);
    }

    /**
     * Get one recurringOrder by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<RecurringOrderDTO> findOne(Long id) {
        LOG.debug("Request to get RecurringOrder : {}", id);
        return recurringOrderRepository.findOneWithEagerRelationships(id).map(recurringOrderMapper::toDto);
    }

    /**
     * Delete the recurringOrder by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete RecurringOrder : {}", id);
        recurringOrderRepository.deleteById(id);
    }
}
