package com.buy2gether.web.rest;

import static com.buy2gether.domain.RecurringOrderAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.RecurringOrder;
import com.buy2gether.domain.User;
import com.buy2gether.domain.enumeration.Frequency;
import com.buy2gether.repository.RecurringOrderRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.service.RecurringOrderService;
import com.buy2gether.service.dto.RecurringOrderDTO;
import com.buy2gether.service.mapper.RecurringOrderMapper;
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
 * Integration tests for the {@link RecurringOrderResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class RecurringOrderResourceIT {

    private static final BigDecimal DEFAULT_QTY = new BigDecimal(0);
    private static final BigDecimal UPDATED_QTY = new BigDecimal(1);

    private static final Frequency DEFAULT_FREQUENCY = Frequency.WEEKLY;
    private static final Frequency UPDATED_FREQUENCY = Frequency.MONTHLY;

    private static final Boolean DEFAULT_PAUSED = false;
    private static final Boolean UPDATED_PAUSED = true;

    private static final Boolean DEFAULT_SKIP_NEXT = false;
    private static final Boolean UPDATED_SKIP_NEXT = true;

    private static final String ENTITY_API_URL = "/api/recurring-orders";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private RecurringOrderRepository recurringOrderRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private RecurringOrderRepository recurringOrderRepositoryMock;

    @Autowired
    private RecurringOrderMapper recurringOrderMapper;

    @Mock
    private RecurringOrderService recurringOrderServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restRecurringOrderMockMvc;

    private RecurringOrder recurringOrder;

    private RecurringOrder insertedRecurringOrder;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RecurringOrder createEntity(EntityManager em) {
        RecurringOrder recurringOrder = new RecurringOrder()
            .qty(DEFAULT_QTY)
            .frequency(DEFAULT_FREQUENCY)
            .paused(DEFAULT_PAUSED)
            .skipNext(DEFAULT_SKIP_NEXT);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        recurringOrder.setUser(user);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        recurringOrder.setProduct(product);
        return recurringOrder;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static RecurringOrder createUpdatedEntity(EntityManager em) {
        RecurringOrder updatedRecurringOrder = new RecurringOrder()
            .qty(UPDATED_QTY)
            .frequency(UPDATED_FREQUENCY)
            .paused(UPDATED_PAUSED)
            .skipNext(UPDATED_SKIP_NEXT);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedRecurringOrder.setUser(user);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createUpdatedEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        updatedRecurringOrder.setProduct(product);
        return updatedRecurringOrder;
    }

    @BeforeEach
    void initTest() {
        recurringOrder = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedRecurringOrder != null) {
            recurringOrderRepository.delete(insertedRecurringOrder);
            insertedRecurringOrder = null;
        }
    }

    @Test
    @Transactional
    void createRecurringOrder() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);
        var returnedRecurringOrderDTO = om.readValue(
            restRecurringOrderMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(recurringOrderDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            RecurringOrderDTO.class
        );

        // Validate the RecurringOrder in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedRecurringOrder = recurringOrderMapper.toEntity(returnedRecurringOrderDTO);
        assertRecurringOrderUpdatableFieldsEquals(returnedRecurringOrder, getPersistedRecurringOrder(returnedRecurringOrder));

        insertedRecurringOrder = returnedRecurringOrder;
    }

    @Test
    @Transactional
    void createRecurringOrderWithExistingId() throws Exception {
        // Create the RecurringOrder with an existing ID
        recurringOrder.setId(1L);
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restRecurringOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(recurringOrderDTO)))
            .andExpect(status().isBadRequest());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkQtyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        recurringOrder.setQty(null);

        // Create the RecurringOrder, which fails.
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        restRecurringOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(recurringOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFrequencyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        recurringOrder.setFrequency(null);

        // Create the RecurringOrder, which fails.
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        restRecurringOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(recurringOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllRecurringOrders() throws Exception {
        // Initialize the database
        insertedRecurringOrder = recurringOrderRepository.saveAndFlush(recurringOrder);

        // Get all the recurringOrderList
        restRecurringOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(recurringOrder.getId().intValue())))
            .andExpect(jsonPath("$.[*].qty").value(hasItem(sameNumber(DEFAULT_QTY))))
            .andExpect(jsonPath("$.[*].frequency").value(hasItem(DEFAULT_FREQUENCY.toString())))
            .andExpect(jsonPath("$.[*].paused").value(hasItem(DEFAULT_PAUSED)))
            .andExpect(jsonPath("$.[*].skipNext").value(hasItem(DEFAULT_SKIP_NEXT)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllRecurringOrdersWithEagerRelationshipsIsEnabled() throws Exception {
        when(recurringOrderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restRecurringOrderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(recurringOrderServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllRecurringOrdersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(recurringOrderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restRecurringOrderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(recurringOrderRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getRecurringOrder() throws Exception {
        // Initialize the database
        insertedRecurringOrder = recurringOrderRepository.saveAndFlush(recurringOrder);

        // Get the recurringOrder
        restRecurringOrderMockMvc
            .perform(get(ENTITY_API_URL_ID, recurringOrder.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(recurringOrder.getId().intValue()))
            .andExpect(jsonPath("$.qty").value(sameNumber(DEFAULT_QTY)))
            .andExpect(jsonPath("$.frequency").value(DEFAULT_FREQUENCY.toString()))
            .andExpect(jsonPath("$.paused").value(DEFAULT_PAUSED))
            .andExpect(jsonPath("$.skipNext").value(DEFAULT_SKIP_NEXT));
    }

    @Test
    @Transactional
    void getNonExistingRecurringOrder() throws Exception {
        // Get the recurringOrder
        restRecurringOrderMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingRecurringOrder() throws Exception {
        // Initialize the database
        insertedRecurringOrder = recurringOrderRepository.saveAndFlush(recurringOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the recurringOrder
        RecurringOrder updatedRecurringOrder = recurringOrderRepository.findById(recurringOrder.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedRecurringOrder are not directly saved in db
        em.detach(updatedRecurringOrder);
        updatedRecurringOrder.qty(UPDATED_QTY).frequency(UPDATED_FREQUENCY).paused(UPDATED_PAUSED).skipNext(UPDATED_SKIP_NEXT);
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(updatedRecurringOrder);

        restRecurringOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, recurringOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(recurringOrderDTO))
            )
            .andExpect(status().isOk());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedRecurringOrderToMatchAllProperties(updatedRecurringOrder);
    }

    @Test
    @Transactional
    void putNonExistingRecurringOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        recurringOrder.setId(longCount.incrementAndGet());

        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRecurringOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, recurringOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(recurringOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchRecurringOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        recurringOrder.setId(longCount.incrementAndGet());

        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRecurringOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(recurringOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamRecurringOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        recurringOrder.setId(longCount.incrementAndGet());

        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRecurringOrderMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(recurringOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateRecurringOrderWithPatch() throws Exception {
        // Initialize the database
        insertedRecurringOrder = recurringOrderRepository.saveAndFlush(recurringOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the recurringOrder using partial update
        RecurringOrder partialUpdatedRecurringOrder = new RecurringOrder();
        partialUpdatedRecurringOrder.setId(recurringOrder.getId());

        partialUpdatedRecurringOrder.qty(UPDATED_QTY).frequency(UPDATED_FREQUENCY).skipNext(UPDATED_SKIP_NEXT);

        restRecurringOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRecurringOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRecurringOrder))
            )
            .andExpect(status().isOk());

        // Validate the RecurringOrder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRecurringOrderUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedRecurringOrder, recurringOrder),
            getPersistedRecurringOrder(recurringOrder)
        );
    }

    @Test
    @Transactional
    void fullUpdateRecurringOrderWithPatch() throws Exception {
        // Initialize the database
        insertedRecurringOrder = recurringOrderRepository.saveAndFlush(recurringOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the recurringOrder using partial update
        RecurringOrder partialUpdatedRecurringOrder = new RecurringOrder();
        partialUpdatedRecurringOrder.setId(recurringOrder.getId());

        partialUpdatedRecurringOrder.qty(UPDATED_QTY).frequency(UPDATED_FREQUENCY).paused(UPDATED_PAUSED).skipNext(UPDATED_SKIP_NEXT);

        restRecurringOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedRecurringOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedRecurringOrder))
            )
            .andExpect(status().isOk());

        // Validate the RecurringOrder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertRecurringOrderUpdatableFieldsEquals(partialUpdatedRecurringOrder, getPersistedRecurringOrder(partialUpdatedRecurringOrder));
    }

    @Test
    @Transactional
    void patchNonExistingRecurringOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        recurringOrder.setId(longCount.incrementAndGet());

        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restRecurringOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, recurringOrderDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(recurringOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchRecurringOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        recurringOrder.setId(longCount.incrementAndGet());

        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRecurringOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(recurringOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamRecurringOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        recurringOrder.setId(longCount.incrementAndGet());

        // Create the RecurringOrder
        RecurringOrderDTO recurringOrderDTO = recurringOrderMapper.toDto(recurringOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restRecurringOrderMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(recurringOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the RecurringOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteRecurringOrder() throws Exception {
        // Initialize the database
        insertedRecurringOrder = recurringOrderRepository.saveAndFlush(recurringOrder);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the recurringOrder
        restRecurringOrderMockMvc
            .perform(delete(ENTITY_API_URL_ID, recurringOrder.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return recurringOrderRepository.count();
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

    protected RecurringOrder getPersistedRecurringOrder(RecurringOrder recurringOrder) {
        return recurringOrderRepository.findById(recurringOrder.getId()).orElseThrow();
    }

    protected void assertPersistedRecurringOrderToMatchAllProperties(RecurringOrder expectedRecurringOrder) {
        assertRecurringOrderAllPropertiesEquals(expectedRecurringOrder, getPersistedRecurringOrder(expectedRecurringOrder));
    }

    protected void assertPersistedRecurringOrderToMatchUpdatableProperties(RecurringOrder expectedRecurringOrder) {
        assertRecurringOrderAllUpdatablePropertiesEquals(expectedRecurringOrder, getPersistedRecurringOrder(expectedRecurringOrder));
    }
}
