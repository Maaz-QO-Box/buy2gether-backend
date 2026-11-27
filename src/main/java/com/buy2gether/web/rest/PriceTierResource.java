package com.buy2gether.web.rest;

import com.buy2gether.repository.PriceTierRepository;
import com.buy2gether.service.PriceTierService;
import com.buy2gether.service.dto.PriceTierDTO;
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
 * REST controller for managing {@link com.buy2gether.domain.PriceTier}.
 */
@RestController
@RequestMapping("/api/price-tiers")
public class PriceTierResource {

    private static final Logger LOG = LoggerFactory.getLogger(PriceTierResource.class);

    private static final String ENTITY_NAME = "priceTier";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PriceTierService priceTierService;

    private final PriceTierRepository priceTierRepository;

    public PriceTierResource(PriceTierService priceTierService, PriceTierRepository priceTierRepository) {
        this.priceTierService = priceTierService;
        this.priceTierRepository = priceTierRepository;
    }

    /**
     * {@code POST  /price-tiers} : Create a new priceTier.
     *
     * @param priceTierDTO the priceTierDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new priceTierDTO, or with status {@code 400 (Bad Request)} if the priceTier has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PriceTierDTO> createPriceTier(@Valid @RequestBody PriceTierDTO priceTierDTO) throws URISyntaxException {
        LOG.debug("REST request to save PriceTier : {}", priceTierDTO);
        if (priceTierDTO.getId() != null) {
            throw new BadRequestAlertException("A new priceTier cannot already have an ID", ENTITY_NAME, "idexists");
        }
        priceTierDTO = priceTierService.save(priceTierDTO);
        return ResponseEntity.created(new URI("/api/price-tiers/" + priceTierDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, priceTierDTO.getId().toString()))
            .body(priceTierDTO);
    }

    /**
     * {@code PUT  /price-tiers/:id} : Updates an existing priceTier.
     *
     * @param id the id of the priceTierDTO to save.
     * @param priceTierDTO the priceTierDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated priceTierDTO,
     * or with status {@code 400 (Bad Request)} if the priceTierDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the priceTierDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PriceTierDTO> updatePriceTier(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PriceTierDTO priceTierDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update PriceTier : {}, {}", id, priceTierDTO);
        if (priceTierDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, priceTierDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!priceTierRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        priceTierDTO = priceTierService.update(priceTierDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, priceTierDTO.getId().toString()))
            .body(priceTierDTO);
    }

    /**
     * {@code PATCH  /price-tiers/:id} : Partial updates given fields of an existing priceTier, field will ignore if it is null
     *
     * @param id the id of the priceTierDTO to save.
     * @param priceTierDTO the priceTierDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated priceTierDTO,
     * or with status {@code 400 (Bad Request)} if the priceTierDTO is not valid,
     * or with status {@code 404 (Not Found)} if the priceTierDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the priceTierDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PriceTierDTO> partialUpdatePriceTier(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PriceTierDTO priceTierDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update PriceTier partially : {}, {}", id, priceTierDTO);
        if (priceTierDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, priceTierDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!priceTierRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PriceTierDTO> result = priceTierService.partialUpdate(priceTierDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, priceTierDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /price-tiers} : get all the priceTiers.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of priceTiers in body.
     */
    @GetMapping("")
    public List<PriceTierDTO> getAllPriceTiers(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all PriceTiers");
        return priceTierService.findAll();
    }

    /**
     * {@code GET  /price-tiers/:id} : get the "id" priceTier.
     *
     * @param id the id of the priceTierDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the priceTierDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PriceTierDTO> getPriceTier(@PathVariable("id") Long id) {
        LOG.debug("REST request to get PriceTier : {}", id);
        Optional<PriceTierDTO> priceTierDTO = priceTierService.findOne(id);
        return ResponseUtil.wrapOrNotFound(priceTierDTO);
    }

    /**
     * {@code DELETE  /price-tiers/:id} : delete the "id" priceTier.
     *
     * @param id the id of the priceTierDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePriceTier(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete PriceTier : {}", id);
        priceTierService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
