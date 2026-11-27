package com.buy2gether.web.rest;

import com.buy2gether.repository.RecurringOrderRepository;
import com.buy2gether.service.RecurringOrderService;
import com.buy2gether.service.dto.RecurringOrderDTO;
import com.buy2gether.web.rest.errors.BadRequestAlertException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tech.jhipster.web.util.HeaderUtil;
import tech.jhipster.web.util.ResponseUtil;

/**
 * REST controller for managing {@link com.buy2gether.domain.RecurringOrder}.
 */
@RestController
@RequestMapping("/api/recurring-orders")
public class RecurringOrderResource {

    private static final Logger LOG = LoggerFactory.getLogger(RecurringOrderResource.class);

    private static final String ENTITY_NAME = "recurringOrder";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final RecurringOrderService recurringOrderService;

    private final RecurringOrderRepository recurringOrderRepository;

    public RecurringOrderResource(RecurringOrderService recurringOrderService, RecurringOrderRepository recurringOrderRepository) {
        this.recurringOrderService = recurringOrderService;
        this.recurringOrderRepository = recurringOrderRepository;
    }

    /**
     * {@code POST  /recurring-orders} : Create a new recurringOrder.
     *
     * @param recurringOrderDTO the recurringOrderDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new recurringOrderDTO, or with status {@code 400 (Bad Request)} if the recurringOrder has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<RecurringOrderDTO> createRecurringOrder(@Valid @RequestBody RecurringOrderDTO recurringOrderDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save RecurringOrder : {}", recurringOrderDTO);
        if (recurringOrderDTO.getId() != null) {
            throw new BadRequestAlertException("A new recurringOrder cannot already have an ID", ENTITY_NAME, "idexists");
        }
        recurringOrderDTO = recurringOrderService.save(recurringOrderDTO);
        return ResponseEntity.created(new URI("/api/recurring-orders/" + recurringOrderDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, recurringOrderDTO.getId().toString()))
            .body(recurringOrderDTO);
    }

    /**
     * {@code PUT  /recurring-orders/:id} : Updates an existing recurringOrder.
     *
     * @param id the id of the recurringOrderDTO to save.
     * @param recurringOrderDTO the recurringOrderDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated recurringOrderDTO,
     * or with status {@code 400 (Bad Request)} if the recurringOrderDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the recurringOrderDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<RecurringOrderDTO> updateRecurringOrder(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody RecurringOrderDTO recurringOrderDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update RecurringOrder : {}, {}", id, recurringOrderDTO);
        if (recurringOrderDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, recurringOrderDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!recurringOrderRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        recurringOrderDTO = recurringOrderService.update(recurringOrderDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, recurringOrderDTO.getId().toString()))
            .body(recurringOrderDTO);
    }

    /**
     * {@code PATCH  /recurring-orders/:id} : Partial updates given fields of an existing recurringOrder, field will ignore if it is null
     *
     * @param id the id of the recurringOrderDTO to save.
     * @param recurringOrderDTO the recurringOrderDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated recurringOrderDTO,
     * or with status {@code 400 (Bad Request)} if the recurringOrderDTO is not valid,
     * or with status {@code 404 (Not Found)} if the recurringOrderDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the recurringOrderDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<RecurringOrderDTO> partialUpdateRecurringOrder(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody RecurringOrderDTO recurringOrderDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update RecurringOrder partially : {}, {}", id, recurringOrderDTO);
        if (recurringOrderDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, recurringOrderDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!recurringOrderRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<RecurringOrderDTO> result = recurringOrderService.partialUpdate(recurringOrderDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, recurringOrderDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /recurring-orders} : get all the recurringOrders.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of recurringOrders in body.
     */
    @GetMapping("")
    public List<RecurringOrderDTO> getAllRecurringOrders(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all RecurringOrders");
        return recurringOrderService.findAll();
    }

    /**
     * {@code GET  /recurring-orders/:id} : get the "id" recurringOrder.
     *
     * @param id the id of the recurringOrderDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the recurringOrderDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<RecurringOrderDTO> getRecurringOrder(@PathVariable("id") Long id) {
        LOG.debug("REST request to get RecurringOrder : {}", id);
        Optional<RecurringOrderDTO> recurringOrderDTO = recurringOrderService.findOne(id);
        return ResponseUtil.wrapOrNotFound(recurringOrderDTO);
    }

    /**
     * {@code DELETE  /recurring-orders/:id} : delete the "id" recurringOrder.
     *
     * @param id the id of the recurringOrderDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRecurringOrder(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete RecurringOrder : {}", id);
        recurringOrderService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
