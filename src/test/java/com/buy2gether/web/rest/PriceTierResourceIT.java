package com.buy2gether.web.rest;

import static com.buy2gether.domain.PriceTierAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.PriceTier;
import com.buy2gether.domain.Product;
import com.buy2gether.repository.PriceTierRepository;
import com.buy2gether.service.PriceTierService;
import com.buy2gether.service.dto.PriceTierDTO;
import com.buy2gether.service.mapper.PriceTierMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Random;
import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Integration tests for the {@link PriceTierResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PriceTierResourceIT {

    private static final BigDecimal DEFAULT_MIN_QTY = new BigDecimal(0);
    private static final BigDecimal UPDATED_MIN_QTY = new BigDecimal(1);

    private static final BigDecimal DEFAULT_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_PRICE = new BigDecimal(1);

    private static final String ENTITY_API_URL = "/api/price-tiers";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PriceTierRepository priceTierRepository;

    @Mock
    private PriceTierRepository priceTierRepositoryMock;

    @Autowired
    private PriceTierMapper priceTierMapper;

    @Mock
    private PriceTierService priceTierServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPriceTierMockMvc;

    private PriceTier priceTier;

    private PriceTier insertedPriceTier;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PriceTier createEntity(EntityManager em) {
        PriceTier priceTier = new PriceTier().minQty(DEFAULT_MIN_QTY).price(DEFAULT_PRICE);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        priceTier.setProduct(product);
        return priceTier;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PriceTier createUpdatedEntity(EntityManager em) {
        PriceTier updatedPriceTier = new PriceTier().minQty(UPDATED_MIN_QTY).price(UPDATED_PRICE);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createUpdatedEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        updatedPriceTier.setProduct(product);
        return updatedPriceTier;
    }

    @BeforeEach
    void initTest() {
        priceTier = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPriceTier != null) {
            priceTierRepository.delete(insertedPriceTier);
            insertedPriceTier = null;
        }
    }

    @Test
    @Transactional
    void createPriceTier() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);
        var returnedPriceTierDTO = om.readValue(
            restPriceTierMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceTierDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PriceTierDTO.class
        );

        // Validate the PriceTier in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPriceTier = priceTierMapper.toEntity(returnedPriceTierDTO);
        assertPriceTierUpdatableFieldsEquals(returnedPriceTier, getPersistedPriceTier(returnedPriceTier));

        insertedPriceTier = returnedPriceTier;
    }

    @Test
    @Transactional
    void createPriceTierWithExistingId() throws Exception {
        // Create the PriceTier with an existing ID
        priceTier.setId(1L);
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPriceTierMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceTierDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMinQtyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        priceTier.setMinQty(null);

        // Create the PriceTier, which fails.
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        restPriceTierMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceTierDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        priceTier.setPrice(null);

        // Create the PriceTier, which fails.
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        restPriceTierMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceTierDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPriceTiers() throws Exception {
        // Initialize the database
        insertedPriceTier = priceTierRepository.saveAndFlush(priceTier);

        // Get all the priceTierList
        restPriceTierMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(priceTier.getId().intValue())))
            .andExpect(jsonPath("$.[*].minQty").value(hasItem(sameNumber(DEFAULT_MIN_QTY))))
            .andExpect(jsonPath("$.[*].price").value(hasItem(sameNumber(DEFAULT_PRICE))));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPriceTiersWithEagerRelationshipsIsEnabled() throws Exception {
        when(priceTierServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPriceTierMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(priceTierServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPriceTiersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(priceTierServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPriceTierMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(priceTierRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPriceTier() throws Exception {
        // Initialize the database
        insertedPriceTier = priceTierRepository.saveAndFlush(priceTier);

        // Get the priceTier
        restPriceTierMockMvc
            .perform(get(ENTITY_API_URL_ID, priceTier.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(priceTier.getId().intValue()))
            .andExpect(jsonPath("$.minQty").value(sameNumber(DEFAULT_MIN_QTY)))
            .andExpect(jsonPath("$.price").value(sameNumber(DEFAULT_PRICE)));
    }

    @Test
    @Transactional
    void getNonExistingPriceTier() throws Exception {
        // Get the priceTier
        restPriceTierMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPriceTier() throws Exception {
        // Initialize the database
        insertedPriceTier = priceTierRepository.saveAndFlush(priceTier);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the priceTier
        PriceTier updatedPriceTier = priceTierRepository.findById(priceTier.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPriceTier are not directly saved in db
        em.detach(updatedPriceTier);
        updatedPriceTier.minQty(UPDATED_MIN_QTY).price(UPDATED_PRICE);
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(updatedPriceTier);

        restPriceTierMockMvc
            .perform(
                put(ENTITY_API_URL_ID, priceTierDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(priceTierDTO))
            )
            .andExpect(status().isOk());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPriceTierToMatchAllProperties(updatedPriceTier);
    }

    @Test
    @Transactional
    void putNonExistingPriceTier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceTier.setId(longCount.incrementAndGet());

        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPriceTierMockMvc
            .perform(
                put(ENTITY_API_URL_ID, priceTierDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(priceTierDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPriceTier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceTier.setId(longCount.incrementAndGet());

        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceTierMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(priceTierDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPriceTier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceTier.setId(longCount.incrementAndGet());

        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceTierMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceTierDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePriceTierWithPatch() throws Exception {
        // Initialize the database
        insertedPriceTier = priceTierRepository.saveAndFlush(priceTier);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the priceTier using partial update
        PriceTier partialUpdatedPriceTier = new PriceTier();
        partialUpdatedPriceTier.setId(priceTier.getId());

        restPriceTierMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPriceTier.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPriceTier))
            )
            .andExpect(status().isOk());

        // Validate the PriceTier in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPriceTierUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPriceTier, priceTier),
            getPersistedPriceTier(priceTier)
        );
    }

    @Test
    @Transactional
    void fullUpdatePriceTierWithPatch() throws Exception {
        // Initialize the database
        insertedPriceTier = priceTierRepository.saveAndFlush(priceTier);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the priceTier using partial update
        PriceTier partialUpdatedPriceTier = new PriceTier();
        partialUpdatedPriceTier.setId(priceTier.getId());

        partialUpdatedPriceTier.minQty(UPDATED_MIN_QTY).price(UPDATED_PRICE);

        restPriceTierMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPriceTier.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPriceTier))
            )
            .andExpect(status().isOk());

        // Validate the PriceTier in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPriceTierUpdatableFieldsEquals(partialUpdatedPriceTier, getPersistedPriceTier(partialUpdatedPriceTier));
    }

    @Test
    @Transactional
    void patchNonExistingPriceTier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceTier.setId(longCount.incrementAndGet());

        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPriceTierMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, priceTierDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(priceTierDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPriceTier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceTier.setId(longCount.incrementAndGet());

        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceTierMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(priceTierDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPriceTier() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceTier.setId(longCount.incrementAndGet());

        // Create the PriceTier
        PriceTierDTO priceTierDTO = priceTierMapper.toDto(priceTier);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceTierMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(priceTierDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PriceTier in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePriceTier() throws Exception {
        // Initialize the database
        insertedPriceTier = priceTierRepository.saveAndFlush(priceTier);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the priceTier
        restPriceTierMockMvc
            .perform(delete(ENTITY_API_URL_ID, priceTier.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return priceTierRepository.count();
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

    protected PriceTier getPersistedPriceTier(PriceTier priceTier) {
        return priceTierRepository.findById(priceTier.getId()).orElseThrow();
    }

    protected void assertPersistedPriceTierToMatchAllProperties(PriceTier expectedPriceTier) {
        assertPriceTierAllPropertiesEquals(expectedPriceTier, getPersistedPriceTier(expectedPriceTier));
    }

    protected void assertPersistedPriceTierToMatchUpdatableProperties(PriceTier expectedPriceTier) {
        assertPriceTierAllUpdatablePropertiesEquals(expectedPriceTier, getPersistedPriceTier(expectedPriceTier));
    }
}
