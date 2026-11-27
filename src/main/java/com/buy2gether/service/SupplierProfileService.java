package com.buy2gether.service;

import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.repository.SupplierProfileRepository;
import com.buy2gether.service.dto.SupplierProfileDTO;
import com.buy2gether.service.mapper.SupplierProfileMapper;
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
 * Service Implementation for managing {@link com.buy2gether.domain.SupplierProfile}.
 */
@Service
@Transactional
public class SupplierProfileService {

    private static final Logger LOG = LoggerFactory.getLogger(SupplierProfileService.class);

    private final SupplierProfileRepository supplierProfileRepository;

    private final SupplierProfileMapper supplierProfileMapper;

    public SupplierProfileService(SupplierProfileRepository supplierProfileRepository, SupplierProfileMapper supplierProfileMapper) {
        this.supplierProfileRepository = supplierProfileRepository;
        this.supplierProfileMapper = supplierProfileMapper;
    }

    /**
     * Save a supplierProfile.
     *
     * @param supplierProfileDTO the entity to save.
     * @return the persisted entity.
     */
    public SupplierProfileDTO save(SupplierProfileDTO supplierProfileDTO) {
        LOG.debug("Request to save SupplierProfile : {}", supplierProfileDTO);
        SupplierProfile supplierProfile = supplierProfileMapper.toEntity(supplierProfileDTO);
        supplierProfile = supplierProfileRepository.save(supplierProfile);
        return supplierProfileMapper.toDto(supplierProfile);
    }

    /**
     * Update a supplierProfile.
     *
     * @param supplierProfileDTO the entity to save.
     * @return the persisted entity.
     */
    public SupplierProfileDTO update(SupplierProfileDTO supplierProfileDTO) {
        LOG.debug("Request to update SupplierProfile : {}", supplierProfileDTO);
        SupplierProfile supplierProfile = supplierProfileMapper.toEntity(supplierProfileDTO);
        supplierProfile = supplierProfileRepository.save(supplierProfile);
        return supplierProfileMapper.toDto(supplierProfile);
    }

    /**
     * Partially update a supplierProfile.
     *
     * @param supplierProfileDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SupplierProfileDTO> partialUpdate(SupplierProfileDTO supplierProfileDTO) {
        LOG.debug("Request to partially update SupplierProfile : {}", supplierProfileDTO);

        return supplierProfileRepository
            .findById(supplierProfileDTO.getId())
            .map(existingSupplierProfile -> {
                supplierProfileMapper.partialUpdate(existingSupplierProfile, supplierProfileDTO);

                return existingSupplierProfile;
            })
            .map(supplierProfileRepository::save)
            .map(supplierProfileMapper::toDto);
    }

    /**
     * Get all the supplierProfiles.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<SupplierProfileDTO> findAll() {
        LOG.debug("Request to get all SupplierProfiles");
        return supplierProfileRepository
            .findAll()
            .stream()
            .map(supplierProfileMapper::toDto)
            .collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the supplierProfiles with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<SupplierProfileDTO> findAllWithEagerRelationships(Pageable pageable) {
        return supplierProfileRepository.findAllWithEagerRelationships(pageable).map(supplierProfileMapper::toDto);
    }

    /**
     * Get one supplierProfile by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SupplierProfileDTO> findOne(Long id) {
        LOG.debug("Request to get SupplierProfile : {}", id);
        return supplierProfileRepository.findOneWithEagerRelationships(id).map(supplierProfileMapper::toDto);
    }

    /**
     * Delete the supplierProfile by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete SupplierProfile : {}", id);
        supplierProfileRepository.deleteById(id);
    }
}
