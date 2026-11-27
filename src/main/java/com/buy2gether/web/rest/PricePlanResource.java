package com.buy2gether.web.rest;

import com.buy2gether.repository.PricePlanRepository;
import com.buy2gether.service.PricePlanService;
import com.buy2gether.service.dto.PricePlanDTO;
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
 * REST controller for managing {@link com.buy2gether.domain.PricePlan}.
 */
@RestController
@RequestMapping("/api/price-plans")
public class PricePlanResource {

    private static final Logger LOG = LoggerFactory.getLogger(PricePlanResource.class);

    private static final String ENTITY_NAME = "pricePlan";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final PricePlanService pricePlanService;

    private final PricePlanRepository pricePlanRepository;

    public PricePlanResource(PricePlanService pricePlanService, PricePlanRepository pricePlanRepository) {
        this.pricePlanService = pricePlanService;
        this.pricePlanRepository = pricePlanRepository;
    }

    /**
     * {@code POST  /price-plans} : Create a new pricePlan.
     *
     * @param pricePlanDTO the pricePlanDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new pricePlanDTO, or with status {@code 400 (Bad Request)} if the pricePlan has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<PricePlanDTO> createPricePlan(@Valid @RequestBody PricePlanDTO pricePlanDTO) throws URISyntaxException {
        LOG.debug("REST request to save PricePlan : {}", pricePlanDTO);
        if (pricePlanDTO.getId() != null) {
            throw new BadRequestAlertException("A new pricePlan cannot already have an ID", ENTITY_NAME, "idexists");
        }
        pricePlanDTO = pricePlanService.save(pricePlanDTO);
        return ResponseEntity.created(new URI("/api/price-plans/" + pricePlanDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, pricePlanDTO.getId().toString()))
            .body(pricePlanDTO);
    }

    /**
     * {@code PUT  /price-plans/:id} : Updates an existing pricePlan.
     *
     * @param id the id of the pricePlanDTO to save.
     * @param pricePlanDTO the pricePlanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated pricePlanDTO,
     * or with status {@code 400 (Bad Request)} if the pricePlanDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the pricePlanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PricePlanDTO> updatePricePlan(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody PricePlanDTO pricePlanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update PricePlan : {}, {}", id, pricePlanDTO);
        if (pricePlanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, pricePlanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!pricePlanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        pricePlanDTO = pricePlanService.update(pricePlanDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, pricePlanDTO.getId().toString()))
            .body(pricePlanDTO);
    }

    /**
     * {@code PATCH  /price-plans/:id} : Partial updates given fields of an existing pricePlan, field will ignore if it is null
     *
     * @param id the id of the pricePlanDTO to save.
     * @param pricePlanDTO the pricePlanDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated pricePlanDTO,
     * or with status {@code 400 (Bad Request)} if the pricePlanDTO is not valid,
     * or with status {@code 404 (Not Found)} if the pricePlanDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the pricePlanDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<PricePlanDTO> partialUpdatePricePlan(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody PricePlanDTO pricePlanDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update PricePlan partially : {}, {}", id, pricePlanDTO);
        if (pricePlanDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, pricePlanDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!pricePlanRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<PricePlanDTO> result = pricePlanService.partialUpdate(pricePlanDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, pricePlanDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /price-plans} : get all the pricePlans.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of pricePlans in body.
     */
    @GetMapping("")
    public List<PricePlanDTO> getAllPricePlans(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all PricePlans");
        return pricePlanService.findAll();
    }

    /**
     * {@code GET  /price-plans/:id} : get the "id" pricePlan.
     *
     * @param id the id of the pricePlanDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the pricePlanDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<PricePlanDTO> getPricePlan(@PathVariable("id") Long id) {
        LOG.debug("REST request to get PricePlan : {}", id);
        Optional<PricePlanDTO> pricePlanDTO = pricePlanService.findOne(id);
        return ResponseUtil.wrapOrNotFound(pricePlanDTO);
    }

    /**
     * {@code DELETE  /price-plans/:id} : delete the "id" pricePlan.
     *
     * @param id the id of the pricePlanDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePricePlan(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete PricePlan : {}", id);
        pricePlanService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
