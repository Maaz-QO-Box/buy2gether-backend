package com.buy2gether.web.rest;

import com.buy2gether.repository.PriceEventRepository;
import com.buy2gether.service.PriceEventService;
import com.buy2gether.service.dto.PriceEventDTO;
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
 * REST controller for managing {@link com.buy2gether.domain.PriceEvent}.
 */
@RestController
@RequestMapping("/api/price-events")
public class PriceEventResource {

    private static final Logger LOG = LoggerFactory.getLogger(PriceEventResource.class);

    private static final String ENTITY_NAME = "priceEvent";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PriceEventService priceEventService;

    private final PriceEventRepository priceEventRepository;

    public PriceEventResource(PriceEventService priceEventService, PriceEventRepository priceEventRepository) {
        this.priceEventService = priceEventService;
        this.priceEventRepository = priceEventRepository;
    }

    /**
     * {@code POST  /price-events} : Create a new priceEvent.
     *
     * @param priceEventDTO the priceEventDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new priceEventDTO, or with status {@code 400 (Bad Request)} if the priceEvent has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PriceEventDTO> createPriceEvent(@Valid @RequestBody PriceEventDTO priceEventDTO) throws URISyntaxException {
        LOG.debug("REST request to save PriceEvent : {}", priceEventDTO);
        if (priceEventDTO.getId() != null) {
            throw new BadRequestAlertException("A new priceEvent cannot already have an ID", ENTITY_NAME, "idexists");
        }
        priceEventDTO = priceEventService.save(priceEventDTO);
        return ResponseEntity.created(new URI("/api/price-events/" + priceEventDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, priceEventDTO.getId().toString()))
            .body(priceEventDTO);
    }

    /**
     * {@code PUT  /price-events/:id} : Updates an existing priceEvent.
     *
     * @param id the id of the priceEventDTO to save.
     * @param priceEventDTO the priceEventDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated priceEventDTO,
     * or with status {@code 400 (Bad Request)} if the priceEventDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the priceEventDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PriceEventDTO> updatePriceEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PriceEventDTO priceEventDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update PriceEvent : {}, {}", id, priceEventDTO);
        if (priceEventDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, priceEventDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!priceEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        priceEventDTO = priceEventService.update(priceEventDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, priceEventDTO.getId().toString()))
            .body(priceEventDTO);
    }

    /**
     * {@code PATCH  /price-events/:id} : Partial updates given fields of an existing priceEvent, field will ignore if it is null
     *
     * @param id the id of the priceEventDTO to save.
     * @param priceEventDTO the priceEventDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated priceEventDTO,
     * or with status {@code 400 (Bad Request)} if the priceEventDTO is not valid,
     * or with status {@code 404 (Not Found)} if the priceEventDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the priceEventDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PriceEventDTO> partialUpdatePriceEvent(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PriceEventDTO priceEventDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update PriceEvent partially : {}, {}", id, priceEventDTO);
        if (priceEventDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, priceEventDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!priceEventRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PriceEventDTO> result = priceEventService.partialUpdate(priceEventDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, priceEventDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /price-events} : get all the priceEvents.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of priceEvents in body.
     */
    @GetMapping("")
    public List<PriceEventDTO> getAllPriceEvents(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all PriceEvents");
        return priceEventService.findAll();
    }

    /**
     * {@code GET  /price-events/:id} : get the "id" priceEvent.
     *
     * @param id the id of the priceEventDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the priceEventDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PriceEventDTO> getPriceEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to get PriceEvent : {}", id);
        Optional<PriceEventDTO> priceEventDTO = priceEventService.findOne(id);
        return ResponseUtil.wrapOrNotFound(priceEventDTO);
    }

    /**
     * {@code DELETE  /price-events/:id} : delete the "id" priceEvent.
     *
     * @param id the id of the priceEventDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePriceEvent(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete PriceEvent : {}", id);
        priceEventService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
