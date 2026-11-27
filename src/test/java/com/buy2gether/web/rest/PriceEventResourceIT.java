package com.buy2gether.web.rest;

import static com.buy2gether.domain.PriceEventAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.PriceEvent;
import com.buy2gether.domain.Product;
import com.buy2gether.repository.PriceEventRepository;
import com.buy2gether.service.PriceEventService;
import com.buy2gether.service.dto.PriceEventDTO;
import com.buy2gether.service.mapper.PriceEventMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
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
 * Integration tests for the {@link PriceEventResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PriceEventResourceIT {

    private static final BigDecimal DEFAULT_FROM_PRICE = new BigDecimal(1);
    private static final BigDecimal UPDATED_FROM_PRICE = new BigDecimal(2);

    private static final BigDecimal DEFAULT_TO_PRICE = new BigDecimal(1);
    private static final BigDecimal UPDATED_TO_PRICE = new BigDecimal(2);

    private static final BigDecimal DEFAULT_CONFIRMED_QTY = new BigDecimal(1);
    private static final BigDecimal UPDATED_CONFIRMED_QTY = new BigDecimal(2);

    private static final Instant DEFAULT_CREATED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CREATED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/price-events";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PriceEventRepository priceEventRepository;

    @Mock
    private PriceEventRepository priceEventRepositoryMock;

    @Autowired
    private PriceEventMapper priceEventMapper;

    @Mock
    private PriceEventService priceEventServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPriceEventMockMvc;

    private PriceEvent priceEvent;

    private PriceEvent insertedPriceEvent;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PriceEvent createEntity(EntityManager em) {
        PriceEvent priceEvent = new PriceEvent()
            .fromPrice(DEFAULT_FROM_PRICE)
            .toPrice(DEFAULT_TO_PRICE)
            .confirmedQty(DEFAULT_CONFIRMED_QTY)
            .createdAt(DEFAULT_CREATED_AT);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        priceEvent.setProduct(product);
        return priceEvent;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PriceEvent createUpdatedEntity(EntityManager em) {
        PriceEvent updatedPriceEvent = new PriceEvent()
            .fromPrice(UPDATED_FROM_PRICE)
            .toPrice(UPDATED_TO_PRICE)
            .confirmedQty(UPDATED_CONFIRMED_QTY)
            .createdAt(UPDATED_CREATED_AT);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createUpdatedEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        updatedPriceEvent.setProduct(product);
        return updatedPriceEvent;
    }

    @BeforeEach
    void initTest() {
        priceEvent = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPriceEvent != null) {
            priceEventRepository.delete(insertedPriceEvent);
            insertedPriceEvent = null;
        }
    }

    @Test
    @Transactional
    void createPriceEvent() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);
        var returnedPriceEventDTO = om.readValue(
            restPriceEventMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PriceEventDTO.class
        );

        // Validate the PriceEvent in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPriceEvent = priceEventMapper.toEntity(returnedPriceEventDTO);
        assertPriceEventUpdatableFieldsEquals(returnedPriceEvent, getPersistedPriceEvent(returnedPriceEvent));

        insertedPriceEvent = returnedPriceEvent;
    }

    @Test
    @Transactional
    void createPriceEventWithExistingId() throws Exception {
        // Create the PriceEvent with an existing ID
        priceEvent.setId(1L);
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPriceEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkFromPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        priceEvent.setFromPrice(null);

        // Create the PriceEvent, which fails.
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        restPriceEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkToPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        priceEvent.setToPrice(null);

        // Create the PriceEvent, which fails.
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        restPriceEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkConfirmedQtyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        priceEvent.setConfirmedQty(null);

        // Create the PriceEvent, which fails.
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        restPriceEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkCreatedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        priceEvent.setCreatedAt(null);

        // Create the PriceEvent, which fails.
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        restPriceEventMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPriceEvents() throws Exception {
        // Initialize the database
        insertedPriceEvent = priceEventRepository.saveAndFlush(priceEvent);

        // Get all the priceEventList
        restPriceEventMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(priceEvent.getId().intValue())))
            .andExpect(jsonPath("$.[*].fromPrice").value(hasItem(sameNumber(DEFAULT_FROM_PRICE))))
            .andExpect(jsonPath("$.[*].toPrice").value(hasItem(sameNumber(DEFAULT_TO_PRICE))))
            .andExpect(jsonPath("$.[*].confirmedQty").value(hasItem(sameNumber(DEFAULT_CONFIRMED_QTY))))
            .andExpect(jsonPath("$.[*].createdAt").value(hasItem(DEFAULT_CREATED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPriceEventsWithEagerRelationshipsIsEnabled() throws Exception {
        when(priceEventServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPriceEventMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(priceEventServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPriceEventsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(priceEventServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPriceEventMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(priceEventRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPriceEvent() throws Exception {
        // Initialize the database
        insertedPriceEvent = priceEventRepository.saveAndFlush(priceEvent);

        // Get the priceEvent
        restPriceEventMockMvc
            .perform(get(ENTITY_API_URL_ID, priceEvent.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(priceEvent.getId().intValue()))
            .andExpect(jsonPath("$.fromPrice").value(sameNumber(DEFAULT_FROM_PRICE)))
            .andExpect(jsonPath("$.toPrice").value(sameNumber(DEFAULT_TO_PRICE)))
            .andExpect(jsonPath("$.confirmedQty").value(sameNumber(DEFAULT_CONFIRMED_QTY)))
            .andExpect(jsonPath("$.createdAt").value(DEFAULT_CREATED_AT.toString()));
    }

    @Test
    @Transactional
    void getNonExistingPriceEvent() throws Exception {
        // Get the priceEvent
        restPriceEventMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPriceEvent() throws Exception {
        // Initialize the database
        insertedPriceEvent = priceEventRepository.saveAndFlush(priceEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the priceEvent
        PriceEvent updatedPriceEvent = priceEventRepository.findById(priceEvent.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPriceEvent are not directly saved in db
        em.detach(updatedPriceEvent);
        updatedPriceEvent
            .fromPrice(UPDATED_FROM_PRICE)
            .toPrice(UPDATED_TO_PRICE)
            .confirmedQty(UPDATED_CONFIRMED_QTY)
            .createdAt(UPDATED_CREATED_AT);
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(updatedPriceEvent);

        restPriceEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, priceEventDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(priceEventDTO))
            )
            .andExpect(status().isOk());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPriceEventToMatchAllProperties(updatedPriceEvent);
    }

    @Test
    @Transactional
    void putNonExistingPriceEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceEvent.setId(longCount.incrementAndGet());

        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPriceEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, priceEventDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(priceEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPriceEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceEvent.setId(longCount.incrementAndGet());

        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceEventMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(priceEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPriceEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceEvent.setId(longCount.incrementAndGet());

        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceEventMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePriceEventWithPatch() throws Exception {
        // Initialize the database
        insertedPriceEvent = priceEventRepository.saveAndFlush(priceEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the priceEvent using partial update
        PriceEvent partialUpdatedPriceEvent = new PriceEvent();
        partialUpdatedPriceEvent.setId(priceEvent.getId());

        partialUpdatedPriceEvent.toPrice(UPDATED_TO_PRICE).confirmedQty(UPDATED_CONFIRMED_QTY).createdAt(UPDATED_CREATED_AT);

        restPriceEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPriceEvent.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPriceEvent))
            )
            .andExpect(status().isOk());

        // Validate the PriceEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPriceEventUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPriceEvent, priceEvent),
            getPersistedPriceEvent(priceEvent)
        );
    }

    @Test
    @Transactional
    void fullUpdatePriceEventWithPatch() throws Exception {
        // Initialize the database
        insertedPriceEvent = priceEventRepository.saveAndFlush(priceEvent);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the priceEvent using partial update
        PriceEvent partialUpdatedPriceEvent = new PriceEvent();
        partialUpdatedPriceEvent.setId(priceEvent.getId());

        partialUpdatedPriceEvent
            .fromPrice(UPDATED_FROM_PRICE)
            .toPrice(UPDATED_TO_PRICE)
            .confirmedQty(UPDATED_CONFIRMED_QTY)
            .createdAt(UPDATED_CREATED_AT);

        restPriceEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPriceEvent.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPriceEvent))
            )
            .andExpect(status().isOk());

        // Validate the PriceEvent in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPriceEventUpdatableFieldsEquals(partialUpdatedPriceEvent, getPersistedPriceEvent(partialUpdatedPriceEvent));
    }

    @Test
    @Transactional
    void patchNonExistingPriceEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceEvent.setId(longCount.incrementAndGet());

        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPriceEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, priceEventDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(priceEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPriceEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceEvent.setId(longCount.incrementAndGet());

        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceEventMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(priceEventDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPriceEvent() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        priceEvent.setId(longCount.incrementAndGet());

        // Create the PriceEvent
        PriceEventDTO priceEventDTO = priceEventMapper.toDto(priceEvent);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPriceEventMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(priceEventDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PriceEvent in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePriceEvent() throws Exception {
        // Initialize the database
        insertedPriceEvent = priceEventRepository.saveAndFlush(priceEvent);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the priceEvent
        restPriceEventMockMvc
            .perform(delete(ENTITY_API_URL_ID, priceEvent.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return priceEventRepository.count();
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

    protected PriceEvent getPersistedPriceEvent(PriceEvent priceEvent) {
        return priceEventRepository.findById(priceEvent.getId()).orElseThrow();
    }

    protected void assertPersistedPriceEventToMatchAllProperties(PriceEvent expectedPriceEvent) {
        assertPriceEventAllPropertiesEquals(expectedPriceEvent, getPersistedPriceEvent(expectedPriceEvent));
    }

    protected void assertPersistedPriceEventToMatchUpdatableProperties(PriceEvent expectedPriceEvent) {
        assertPriceEventAllUpdatablePropertiesEquals(expectedPriceEvent, getPersistedPriceEvent(expectedPriceEvent));
    }
}
