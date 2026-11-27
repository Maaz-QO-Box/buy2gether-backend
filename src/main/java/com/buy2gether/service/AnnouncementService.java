package com.buy2gether.service;

import com.buy2gether.domain.Announcement;
import com.buy2gether.repository.AnnouncementRepository;
import com.buy2gether.service.dto.AnnouncementDTO;
import com.buy2gether.service.mapper.AnnouncementMapper;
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
 * Service Implementation for managing {@link com.buy2gether.domain.Announcement}.
 */
@Service
@Transactional
public class AnnouncementService {

    private static final Logger LOG = LoggerFactory.getLogger(AnnouncementService.class);

    private final AnnouncementRepository announcementRepository;

    private final AnnouncementMapper announcementMapper;

    public AnnouncementService(AnnouncementRepository announcementRepository, AnnouncementMapper announcementMapper) {
        this.announcementRepository = announcementRepository;
        this.announcementMapper = announcementMapper;
    }

    /**
     * Save a announcement.
     *
     * @param announcementDTO the entity to save.
     * @return the persisted entity.
     */
    public AnnouncementDTO save(AnnouncementDTO announcementDTO) {
        LOG.debug("Request to save Announcement : {}", announcementDTO);
        Announcement announcement = announcementMapper.toEntity(announcementDTO);
        announcement = announcementRepository.save(announcement);
        return announcementMapper.toDto(announcement);
    }

    /**
     * Update a announcement.
     *
     * @param announcementDTO the entity to save.
     * @return the persisted entity.
     */
    public AnnouncementDTO update(AnnouncementDTO announcementDTO) {
        LOG.debug("Request to update Announcement : {}", announcementDTO);
        Announcement announcement = announcementMapper.toEntity(announcementDTO);
        announcement = announcementRepository.save(announcement);
        return announcementMapper.toDto(announcement);
    }

    /**
     * Partially update a announcement.
     *
     * @param announcementDTO the entity to update partially.
     * @return the persisted entity.
     */
    public Optional<AnnouncementDTO> partialUpdate(AnnouncementDTO announcementDTO) {
        LOG.debug("Request to partially update Announcement : {}", announcementDTO);

        return announcementRepository
            .findById(announcementDTO.getId())
            .map(existingAnnouncement -> {
                announcementMapper.partialUpdate(existingAnnouncement, announcementDTO);

                return existingAnnouncement;
            })
            .map(announcementRepository::save)
            .map(announcementMapper::toDto);
    }

    /**
     * Get all the announcements.
     *
     * @return the list of entities.
     */
    @Transactional(readOnly = true)
    public List<AnnouncementDTO> findAll() {
        LOG.debug("Request to get all Announcements");
        return announcementRepository.findAll().stream().map(announcementMapper::toDto).collect(Collectors.toCollection(LinkedList::new));
    }

    /**
     * Get all the announcements with eager load of many-to-many relationships.
     *
     * @return the list of entities.
     */
    public Page<AnnouncementDTO> findAllWithEagerRelationships(Pageable pageable) {
        return announcementRepository.findAllWithEagerRelationships(pageable).map(announcementMapper::toDto);
    }

    /**
     * Get one announcement by id.
     *
     * @param id the id of the entity.
     * @return the entity.
     */
    @Transactional(readOnly = true)
    public Optional<AnnouncementDTO> findOne(Long id) {
        LOG.debug("Request to get Announcement : {}", id);
        return announcementRepository.findOneWithEagerRelationships(id).map(announcementMapper::toDto);
    }

    /**
     * Delete the announcement by id.
     *
     * @param id the id of the entity.
     */
    public void delete(Long id) {
        LOG.debug("Request to delete Announcement : {}", id);
        announcementRepository.deleteById(id);
    }
}
