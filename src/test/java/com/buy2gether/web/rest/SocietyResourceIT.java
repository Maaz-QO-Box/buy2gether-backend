package com.buy2gether.web.rest;

import static com.buy2gether.domain.SocietyAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.Society;
import com.buy2gether.repository.SocietyRepository;
import com.buy2gether.service.dto.SocietyDTO;
import com.buy2gether.service.mapper.SocietyMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link SocietyResource} REST controller.
 */
@IntegrationTest
@AutoConfigureMockMvc
@WithMockUser
class SocietyResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_CITY = "AAAAAAAAAA";
    private static final String UPDATED_CITY = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_DELIVERY_SLOT = "AAAAAAAAAA";
    private static final String UPDATED_DELIVERY_SLOT = "BBBBBBBBBB";

    private static final Boolean DEFAULT_VERIFIED = false;
    private static final Boolean UPDATED_VERIFIED = true;

    private static final String ENTITY_API_URL = "/api/societies";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SocietyRepository societyRepository;

    @Autowired
    private SocietyMapper societyMapper;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSocietyMockMvc;

    private Society society;

    private Society insertedSociety;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Society createEntity() {
        return new Society()
            .name(DEFAULT_NAME)
            .city(DEFAULT_CITY)
            .address(DEFAULT_ADDRESS)
            .deliverySlot(DEFAULT_DELIVERY_SLOT)
            .verified(DEFAULT_VERIFIED);
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Society createUpdatedEntity() {
        return new Society()
            .name(UPDATED_NAME)
            .city(UPDATED_CITY)
            .address(UPDATED_ADDRESS)
            .deliverySlot(UPDATED_DELIVERY_SLOT)
            .verified(UPDATED_VERIFIED);
    }

    @BeforeEach
    void initTest() {
        society = createEntity();
    }

    @AfterEach
    void cleanup() {
        if (insertedSociety != null) {
            societyRepository.delete(insertedSociety);
            insertedSociety = null;
        }
    }

    @Test
    @Transactional
    void createSociety() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);
        var returnedSocietyDTO = om.readValue(
            restSocietyMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SocietyDTO.class
        );

        // Validate the Society in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSociety = societyMapper.toEntity(returnedSocietyDTO);
        assertSocietyUpdatableFieldsEquals(returnedSociety, getPersistedSociety(returnedSociety));

        insertedSociety = returnedSociety;
    }

    @Test
    @Transactional
    void createSocietyWithExistingId() throws Exception {
        // Create the Society with an existing ID
        society.setId(1L);
        SocietyDTO societyDTO = societyMapper.toDto(society);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSocietyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        society.setName(null);

        // Create the Society, which fails.
        SocietyDTO societyDTO = societyMapper.toDto(society);

        restSocietyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCityIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        society.setCity(null);

        // Create the Society, which fails.
        SocietyDTO societyDTO = societyMapper.toDto(society);

        restSocietyMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSocieties() throws Exception {
        // Initialize the database
        insertedSociety = societyRepository.saveAndFlush(society);

        // Get all the societyList
        restSocietyMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(society.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].city").value(hasItem(DEFAULT_CITY)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].deliverySlot").value(hasItem(DEFAULT_DELIVERY_SLOT)))
            .andExpect(jsonPath("$.[*].verified").value(hasItem(DEFAULT_VERIFIED)));
    }

    @Test
    @Transactional
    void getSociety() throws Exception {
        // Initialize the database
        insertedSociety = societyRepository.saveAndFlush(society);

        // Get the society
        restSocietyMockMvc
            .perform(get(ENTITY_API_URL_ID, society.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(society.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.city").value(DEFAULT_CITY))
            .andExpect(jsonPath("$.address").value(DEFAULT_ADDRESS))
            .andExpect(jsonPath("$.deliverySlot").value(DEFAULT_DELIVERY_SLOT))
            .andExpect(jsonPath("$.verified").value(DEFAULT_VERIFIED));
    }

    @Test
    @Transactional
    void getNonExistingSociety() throws Exception {
        // Get the society
        restSocietyMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSociety() throws Exception {
        // Initialize the database
        insertedSociety = societyRepository.saveAndFlush(society);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the society
        Society updatedSociety = societyRepository.findById(society.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSociety are not directly saved in db
        em.detach(updatedSociety);
        updatedSociety
            .name(UPDATED_NAME)
            .city(UPDATED_CITY)
            .address(UPDATED_ADDRESS)
            .deliverySlot(UPDATED_DELIVERY_SLOT)
            .verified(UPDATED_VERIFIED);
        SocietyDTO societyDTO = societyMapper.toDto(updatedSociety);

        restSocietyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, societyDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO))
            )
            .andExpect(status().isOk());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSocietyToMatchAllProperties(updatedSociety);
    }

    @Test
    @Transactional
    void putNonExistingSociety() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        society.setId(longCount.incrementAndGet());

        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSocietyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, societyDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSociety() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        society.setId(longCount.incrementAndGet());

        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocietyMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(societyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSociety() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        society.setId(longCount.incrementAndGet());

        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocietyMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(societyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSocietyWithPatch() throws Exception {
        // Initialize the database
        insertedSociety = societyRepository.saveAndFlush(society);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the society using partial update
        Society partialUpdatedSociety = new Society();
        partialUpdatedSociety.setId(society.getId());

        partialUpdatedSociety.city(UPDATED_CITY).deliverySlot(UPDATED_DELIVERY_SLOT).verified(UPDATED_VERIFIED);

        restSocietyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSociety.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSociety))
            )
            .andExpect(status().isOk());

        // Validate the Society in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSocietyUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedSociety, society), getPersistedSociety(society));
    }

    @Test
    @Transactional
    void fullUpdateSocietyWithPatch() throws Exception {
        // Initialize the database
        insertedSociety = societyRepository.saveAndFlush(society);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the society using partial update
        Society partialUpdatedSociety = new Society();
        partialUpdatedSociety.setId(society.getId());

        partialUpdatedSociety
            .name(UPDATED_NAME)
            .city(UPDATED_CITY)
            .address(UPDATED_ADDRESS)
            .deliverySlot(UPDATED_DELIVERY_SLOT)
            .verified(UPDATED_VERIFIED);

        restSocietyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSociety.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSociety))
            )
            .andExpect(status().isOk());

        // Validate the Society in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSocietyUpdatableFieldsEquals(partialUpdatedSociety, getPersistedSociety(partialUpdatedSociety));
    }

    @Test
    @Transactional
    void patchNonExistingSociety() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        society.setId(longCount.incrementAndGet());

        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSocietyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, societyDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(societyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSociety() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        society.setId(longCount.incrementAndGet());

        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocietyMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(societyDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSociety() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        society.setId(longCount.incrementAndGet());

        // Create the Society
        SocietyDTO societyDTO = societyMapper.toDto(society);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSocietyMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(societyDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Society in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSociety() throws Exception {
        // Initialize the database
        insertedSociety = societyRepository.saveAndFlush(society);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the society
        restSocietyMockMvc
            .perform(delete(ENTITY_API_URL_ID, society.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return societyRepository.count();
    }

    protected void assertIncrementedRepositoryCount(long countBefore) {
        assertThat(countBefore + 1).isEqualTo(getRepositoryCount());
    }

    protected void assertDecrementedRepositoryCount(long countBefore) {
        assertThat(countBefore - 1).isEqualTo(getRepositoryCount());
    }

    protected void assertSameRepositoryCount(long countBefore) {
        assertThat(countBefore).isEqualTo(getRepositoryCount());
    }

    protected Society getPersistedSociety(Society society) {
        return societyRepository.findById(society.getId()).orElseThrow();
    }

    protected void assertPersistedSocietyToMatchAllProperties(Society expectedSociety) {
        assertSocietyAllPropertiesEquals(expectedSociety, getPersistedSociety(expectedSociety));
    }

    protected void assertPersistedSocietyToMatchUpdatableProperties(Society expectedSociety) {
        assertSocietyAllUpdatablePropertiesEquals(expectedSociety, getPersistedSociety(expectedSociety));
    }
}
