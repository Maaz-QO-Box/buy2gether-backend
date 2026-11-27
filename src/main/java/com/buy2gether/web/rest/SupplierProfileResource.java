package com.buy2gether.web.rest;

import com.buy2gether.repository.SupplierProfileRepository;
import com.buy2gether.service.SupplierProfileService;
import com.buy2gether.service.dto.SupplierProfileDTO;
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
 * REST controller for managing {@link com.buy2gether.domain.SupplierProfile}.
 */
@RestController
@RequestMapping("/api/supplier-profiles")
public class SupplierProfileResource {

    private static final Logger LOG = LoggerFactory.getLogger(SupplierProfileResource.class);

    private static final String ENTITY_NAME = "supplierProfile";

    @Value("${jhipster.clientApp.name}")
    private String applicationName;

    private final SupplierProfileService supplierProfileService;

    private final SupplierProfileRepository supplierProfileRepository;

    public SupplierProfileResource(SupplierProfileService supplierProfileService, SupplierProfileRepository supplierProfileRepository) {
        this.supplierProfileService = supplierProfileService;
        this.supplierProfileRepository = supplierProfileRepository;
    }

    /**
     * {@code POST  /supplier-profiles} : Create a new supplierProfile.
     *
     * @param supplierProfileDTO the supplierProfileDTO to create.
     * @return the {@link ResponseEntity} with status {@code 201 (Created)} and with body the new supplierProfileDTO, or with status {@code 400 (Bad Request)} if the supplierProfile has already an ID.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PostMapping("")
    public ResponseEntity<SupplierProfileDTO> createSupplierProfile(@Valid @RequestBody SupplierProfileDTO supplierProfileDTO)
        throws URISyntaxException {
        LOG.debug("REST request to save SupplierProfile : {}", supplierProfileDTO);
        if (supplierProfileDTO.getId() != null) {
            throw new BadRequestAlertException("A new supplierProfile cannot already have an ID", ENTITY_NAME, "idexists");
        }
        supplierProfileDTO = supplierProfileService.save(supplierProfileDTO);
        return ResponseEntity.created(new URI("/api/supplier-profiles/" + supplierProfileDTO.getId()))
            .headers(HeaderUtil.createEntityCreationAlert(applicationName, false, ENTITY_NAME, supplierProfileDTO.getId().toString()))
            .body(supplierProfileDTO);
    }

    /**
     * {@code PUT  /supplier-profiles/:id} : Updates an existing supplierProfile.
     *
     * @param id the id of the supplierProfileDTO to save.
     * @param supplierProfileDTO the supplierProfileDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supplierProfileDTO,
     * or with status {@code 400 (Bad Request)} if the supplierProfileDTO is not valid,
     * or with status {@code 500 (Internal Server Error)} if the supplierProfileDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PutMapping("/{id}")
    public ResponseEntity<SupplierProfileDTO> updateSupplierProfile(
        @PathVariable(value = "id", required = false) final Long id,
        @Valid @RequestBody SupplierProfileDTO supplierProfileDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to update SupplierProfile : {}, {}", id, supplierProfileDTO);
        if (supplierProfileDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supplierProfileDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supplierProfileRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        supplierProfileDTO = supplierProfileService.update(supplierProfileDTO);
        return ResponseEntity.ok()
            .headers(HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, supplierProfileDTO.getId().toString()))
            .body(supplierProfileDTO);
    }

    /**
     * {@code PATCH  /supplier-profiles/:id} : Partial updates given fields of an existing supplierProfile, field will ignore if it is null
     *
     * @param id the id of the supplierProfileDTO to save.
     * @param supplierProfileDTO the supplierProfileDTO to update.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the updated supplierProfileDTO,
     * or with status {@code 400 (Bad Request)} if the supplierProfileDTO is not valid,
     * or with status {@code 404 (Not Found)} if the supplierProfileDTO is not found,
     * or with status {@code 500 (Internal Server Error)} if the supplierProfileDTO couldn't be updated.
     * @throws URISyntaxException if the Location URI syntax is incorrect.
     */
    @PatchMapping(value = "/{id}", consumes = { "application/json", "application/merge-patch+json" })
    public ResponseEntity<SupplierProfileDTO> partialUpdateSupplierProfile(
        @PathVariable(value = "id", required = false) final Long id,
        @NotNull @RequestBody SupplierProfileDTO supplierProfileDTO
    ) throws URISyntaxException {
        LOG.debug("REST request to partial update SupplierProfile partially : {}, {}", id, supplierProfileDTO);
        if (supplierProfileDTO.getId() == null) {
            throw new BadRequestAlertException("Invalid id", ENTITY_NAME, "idnull");
        }
        if (!Objects.equals(id, supplierProfileDTO.getId())) {
            throw new BadRequestAlertException("Invalid ID", ENTITY_NAME, "idinvalid");
        }

        if (!supplierProfileRepository.existsById(id)) {
            throw new BadRequestAlertException("Entity not found", ENTITY_NAME, "idnotfound");
        }

        Optional<SupplierProfileDTO> result = supplierProfileService.partialUpdate(supplierProfileDTO);

        return ResponseUtil.wrapOrNotFound(
            result,
            HeaderUtil.createEntityUpdateAlert(applicationName, false, ENTITY_NAME, supplierProfileDTO.getId().toString())
        );
    }

    /**
     * {@code GET  /supplier-profiles} : get all the supplierProfiles.
     *
     * @param eagerload flag to eager load entities from relationships (This is applicable for many-to-many).
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and the list of supplierProfiles in body.
     */
    @GetMapping("")
    public List<SupplierProfileDTO> getAllSupplierProfiles(
        @RequestParam(name = "eagerload", required = false, defaultValue = "true") boolean eagerload
    ) {
        LOG.debug("REST request to get all SupplierProfiles");
        return supplierProfileService.findAll();
    }

    /**
     * {@code GET  /supplier-profiles/:id} : get the "id" supplierProfile.
     *
     * @param id the id of the supplierProfileDTO to retrieve.
     * @return the {@link ResponseEntity} with status {@code 200 (OK)} and with body the supplierProfileDTO, or with status {@code 404 (Not Found)}.
     */
    @GetMapping("/{id}")
    public ResponseEntity<SupplierProfileDTO> getSupplierProfile(@PathVariable("id") Long id) {
        LOG.debug("REST request to get SupplierProfile : {}", id);
        Optional<SupplierProfileDTO> supplierProfileDTO = supplierProfileService.findOne(id);
        return ResponseUtil.wrapOrNotFound(supplierProfileDTO);
    }

    /**
     * {@code DELETE  /supplier-profiles/:id} : delete the "id" supplierProfile.
     *
     * @param id the id of the supplierProfileDTO to delete.
     * @return the {@link ResponseEntity} with status {@code 204 (NO_CONTENT)}.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupplierProfile(@PathVariable("id") Long id) {
        LOG.debug("REST request to delete SupplierProfile : {}", id);
        supplierProfileService.delete(id);
        return ResponseEntity.noContent()
            .headers(HeaderUtil.createEntityDeletionAlert(applicationName, false, ENTITY_NAME, id.toString()))
            .build();
    }
}
