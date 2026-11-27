package com.buy2gether.service;

import com.buy2gether.domain.OrderLine;
import com.buy2gether.repository.OrderLineRepository;
import com.buy2gether.service.dto.OrderLineDTO;
import com.buy2gether.service.mapper.OrderLineMapper;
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
 * Service Implementation for managing {@link com.buy2gether.domain.OrderLine}.
 */
@Service
@Transactional
public class OrderLineService {

    private static final Logger LOG = LoggerFactory.getLogger(OrderLineService.class);

    private final OrderLineRepository orderLineRepository;

    private final OrderLineMapper orderLineMapper;

    public OrderLineService(OrderLineRepository orderLineRepository, OrderLineMapper orderLineMapper) {
        this.orderLineRepository = orderLineRepository;
        this.orderLineMapper = orderLineMapper;
    }

    /**
     * Save a orderLine.
     *
     * @param orderLineDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderLineDTO save(OrderLineDTO orderLineDTO) {
        LOG.debug("Request to save OrderLine : {}", orderLineDTO);
        OrderLine orderLine = orderLineMapper.toEntity(orderLineDTO);
        orderLine = orderLineRepository.save(orderLine);
        return orderLineMapper.toDto(orderLine);
    }

    /**
     * Update a orderLine.
     *
     * @param orderLineDTO the entity to save.
     * @return the persisted entity.
     */
    public OrderLineDTO update(OrderLineDTO orderLineDTO) {
        LOG.debug("Request to update OrderLine : {}", orderLineDTO);
        OrderLine orderLine = orderLineMapper.toEntity(orderLineDTO);
        orderLine = orderLineRepository.save(orderLine);
        return orderLineMapper.toDto(orderLine);
    }

    /**
     * Partially update a orderLine.
     *
     * @param orderLineDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<OrderLineDTO> partialUpdate(OrderLineDTO orderLineDTO) {
        LOG.debug("Request to partially update OrderLine : {}", orderLineDTO);

        return orderLineRepository
            .findById(orderLineDTO.getId())
            .map(existingOrderLine -> {
                orderLineMapper.partialUpdate(existingOrderLine, orderLineDTO);

                return existingOrderLine;
            })
            .map(orderLineRepository::save)
            .map(orderLineMapper::toDto);
    }

    /**
     * Get all the orderLines.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<OrderLineDTO> findAll() {
        LOG.debug("Request to get all OrderLines");
        return orderLineRepository.findAll().stream().map(orderLineMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the orderLines with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<OrderLineDTO> findAllWithEagerRelationships(Pageable pageable) {
        return orderLineRepository.findAllWithEagerRelationships(pageable).map(orderLineMapper::toDto);
    }

    /**
     * Get one orderLine by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<OrderLineDTO> findOne(Long id) {
        LOG.debug("Request to get OrderLine : {}", id);
        return orderLineRepository.findOneWithEagerRelationships(id).map(orderLineMapper::toDto);
    }

    /**
     * Delete the orderLine by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete OrderLine : {}", id);
        orderLineRepository.deleteById(id);
    }
}
