package com.buy2gether.service;

import com.buy2gether.domain.Society;
import com.buy2gether.repository.SocietyRepository;
import com.buy2gether.service.dto.SocietyDTO;
import com.buy2gether.service.mapper.SocietyMapper;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service Implementation for managing {@link com.buy2gether.domain.Society}.
 */
@Service
@Transactional
public class SocietyService {

    private static final Logger LOG = LoggerFactory.getLogger(SocietyService.class);

    private final SocietyRepository societyRepository;

    private final SocietyMapper societyMapper;

    public SocietyService(SocietyRepository societyRepository, SocietyMapper societyMapper) {
        this.societyRepository = societyRepository;
        this.societyMapper = societyMapper;
    }

    /**
     * Save a society.
     *
     * @param societyDTO the entity to save.
     * @return the persisted entity.
     */
    public SocietyDTO save(SocietyDTO societyDTO) {
        LOG.debug("Request to save Society : {}", societyDTO);
        Society society = societyMapper.toEntity(societyDTO);
        society = societyRepository.save(society);
        return societyMapper.toDto(society);
    }

    /**
     * Update a society.
     *
     * @param societyDTO the entity to save.
     * @return the persisted entity.
     */
    public SocietyDTO update(SocietyDTO societyDTO) {
        LOG.debug("Request to update Society : {}", societyDTO);
        Society society = societyMapper.toEntity(societyDTO);
        society = societyRepository.save(society);
        return societyMapper.toDto(society);
    }

    /**
     * Partially update a society.
     *
     * @param societyDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<SocietyDTO> partialUpdate(SocietyDTO societyDTO) {
        LOG.debug("Request to partially update Society : {}", societyDTO);

        return societyRepository
            .findById(societyDTO.getId())
            .map(existingSociety -> {
                societyMapper.partialUpdate(existingSociety, societyDTO);

                return existingSociety;
            })
            .map(societyRepository::save)
            .map(societyMapper::toDto);
    }

    /**
     * Get all the societies.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<SocietyDTO> findAll() {
        LOG.debug("Request to get all Societies");
        return societyRepository.findAll().stream().map(societyMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get one society by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<SocietyDTO> findOne(Long id) {
        LOG.debug("Request to get Society : {}", id);
        return societyRepository.findById(id).map(societyMapper::toDto);
    }

    /**
     * Delete the society by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Society : {}", id);
        societyRepository.deleteById(id);
    }
}
