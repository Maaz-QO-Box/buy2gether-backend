package com.buy2gether.web.rest;

import static com.buy2gether.domain.PricePlanAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.PricePlan;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.User;
import com.buy2gether.repository.PricePlanRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.service.PricePlanService;
import com.buy2gether.service.dto.PricePlanDTO;
import com.buy2gether.service.mapper.PricePlanMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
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
 * Integration tests for the {@link PricePlanResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class PricePlanResourceIT {

    private static final Integer DEFAULT_MONTHS = 1;
    private static final Integer UPDATED_MONTHS = 2;

    private static final BigDecimal DEFAULT_LOCKED_PRICE = new BigDecimal(1);
    private static final BigDecimal UPDATED_LOCKED_PRICE = new BigDecimal(2);

    private static final BigDecimal DEFAULT_QTY_PER_MONTH = new BigDecimal(1);
    private static final BigDecimal UPDATED_QTY_PER_MONTH = new BigDecimal(2);

    private static final LocalDate DEFAULT_START_DATE = LocalDate.ofEpochDay(0L);
    private static final LocalDate UPDATED_START_DATE = LocalDate.now(ZoneId.systemDefault());

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final String ENTITY_API_URL = "/api/price-plans";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private PricePlanRepository pricePlanRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private PricePlanRepository pricePlanRepositoryMock;

    @Autowired
    private PricePlanMapper pricePlanMapper;

    @Mock
    private PricePlanService pricePlanServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restPricePlanMockMvc;

    private PricePlan pricePlan;

    private PricePlan insertedPricePlan;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PricePlan createEntity(EntityManager em) {
        PricePlan pricePlan = new PricePlan()
            .months(DEFAULT_MONTHS)
            .lockedPrice(DEFAULT_LOCKED_PRICE)
            .qtyPerMonth(DEFAULT_QTY_PER_MONTH)
            .startDate(DEFAULT_START_DATE)
            .active(DEFAULT_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        pricePlan.setUser(user);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        pricePlan.setProduct(product);
        return pricePlan;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static PricePlan createUpdatedEntity(EntityManager em) {
        PricePlan updatedPricePlan = new PricePlan()
            .months(UPDATED_MONTHS)
            .lockedPrice(UPDATED_LOCKED_PRICE)
            .qtyPerMonth(UPDATED_QTY_PER_MONTH)
            .startDate(UPDATED_START_DATE)
            .active(UPDATED_ACTIVE);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedPricePlan.setUser(user);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createUpdatedEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        updatedPricePlan.setProduct(product);
        return updatedPricePlan;
    }

    @BeforeEach
    void initTest() {
        pricePlan = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedPricePlan != null) {
            pricePlanRepository.delete(insertedPricePlan);
            insertedPricePlan = null;
        }
    }

    @Test
    @Transactional
    void createPricePlan() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);
        var returnedPricePlanDTO = om.readValue(
            restPricePlanMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            PricePlanDTO.class
        );

        // Validate the PricePlan in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedPricePlan = pricePlanMapper.toEntity(returnedPricePlanDTO);
        assertPricePlanUpdatableFieldsEquals(returnedPricePlan, getPersistedPricePlan(returnedPricePlan));

        insertedPricePlan = returnedPricePlan;
    }

    @Test
    @Transactional
    void createPricePlanWithExistingId() throws Exception {
        // Create the PricePlan with an existing ID
        pricePlan.setId(1L);
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restPricePlanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isBadRequest());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkMonthsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pricePlan.setMonths(null);

        // Create the PricePlan, which fails.
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        restPricePlanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkLockedPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pricePlan.setLockedPrice(null);

        // Create the PricePlan, which fails.
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        restPricePlanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkQtyPerMonthIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pricePlan.setQtyPerMonth(null);

        // Create the PricePlan, which fails.
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        restPricePlanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStartDateIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        pricePlan.setStartDate(null);

        // Create the PricePlan, which fails.
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        restPricePlanMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllPricePlans() throws Exception {
        // Initialize the database
        insertedPricePlan = pricePlanRepository.saveAndFlush(pricePlan);

        // Get all the pricePlanList
        restPricePlanMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(pricePlan.getId().intValue())))
            .andExpect(jsonPath("$.[*].months").value(hasItem(DEFAULT_MONTHS)))
            .andExpect(jsonPath("$.[*].lockedPrice").value(hasItem(sameNumber(DEFAULT_LOCKED_PRICE))))
            .andExpect(jsonPath("$.[*].qtyPerMonth").value(hasItem(sameNumber(DEFAULT_QTY_PER_MONTH))))
            .andExpect(jsonPath("$.[*].startDate").value(hasItem(DEFAULT_START_DATE.toString())))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPricePlansWithEagerRelationshipsIsEnabled() throws Exception {
        when(pricePlanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPricePlanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(pricePlanServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllPricePlansWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(pricePlanServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restPricePlanMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(pricePlanRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getPricePlan() throws Exception {
        // Initialize the database
        insertedPricePlan = pricePlanRepository.saveAndFlush(pricePlan);

        // Get the pricePlan
        restPricePlanMockMvc
            .perform(get(ENTITY_API_URL_ID, pricePlan.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(pricePlan.getId().intValue()))
            .andExpect(jsonPath("$.months").value(DEFAULT_MONTHS))
            .andExpect(jsonPath("$.lockedPrice").value(sameNumber(DEFAULT_LOCKED_PRICE)))
            .andExpect(jsonPath("$.qtyPerMonth").value(sameNumber(DEFAULT_QTY_PER_MONTH)))
            .andExpect(jsonPath("$.startDate").value(DEFAULT_START_DATE.toString()))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE));
    }

    @Test
    @Transactional
    void getNonExistingPricePlan() throws Exception {
        // Get the pricePlan
        restPricePlanMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingPricePlan() throws Exception {
        // Initialize the database
        insertedPricePlan = pricePlanRepository.saveAndFlush(pricePlan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pricePlan
        PricePlan updatedPricePlan = pricePlanRepository.findById(pricePlan.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedPricePlan are not directly saved in db
        em.detach(updatedPricePlan);
        updatedPricePlan
            .months(UPDATED_MONTHS)
            .lockedPrice(UPDATED_LOCKED_PRICE)
            .qtyPerMonth(UPDATED_QTY_PER_MONTH)
            .startDate(UPDATED_START_DATE)
            .active(UPDATED_ACTIVE);
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(updatedPricePlan);

        restPricePlanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, pricePlanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(pricePlanDTO))
            )
            .andExpect(status().isOk());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedPricePlanToMatchAllProperties(updatedPricePlan);
    }

    @Test
    @Transactional
    void putNonExistingPricePlan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pricePlan.setId(longCount.incrementAndGet());

        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPricePlanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, pricePlanDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(pricePlanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchPricePlan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pricePlan.setId(longCount.incrementAndGet());

        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPricePlanMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(pricePlanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamPricePlan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pricePlan.setId(longCount.incrementAndGet());

        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPricePlanMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdatePricePlanWithPatch() throws Exception {
        // Initialize the database
        insertedPricePlan = pricePlanRepository.saveAndFlush(pricePlan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pricePlan using partial update
        PricePlan partialUpdatedPricePlan = new PricePlan();
        partialUpdatedPricePlan.setId(pricePlan.getId());

        partialUpdatedPricePlan
            .months(UPDATED_MONTHS)
            .lockedPrice(UPDATED_LOCKED_PRICE)
            .qtyPerMonth(UPDATED_QTY_PER_MONTH)
            .startDate(UPDATED_START_DATE);

        restPricePlanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPricePlan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPricePlan))
            )
            .andExpect(status().isOk());

        // Validate the PricePlan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPricePlanUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedPricePlan, pricePlan),
            getPersistedPricePlan(pricePlan)
        );
    }

    @Test
    @Transactional
    void fullUpdatePricePlanWithPatch() throws Exception {
        // Initialize the database
        insertedPricePlan = pricePlanRepository.saveAndFlush(pricePlan);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the pricePlan using partial update
        PricePlan partialUpdatedPricePlan = new PricePlan();
        partialUpdatedPricePlan.setId(pricePlan.getId());

        partialUpdatedPricePlan
            .months(UPDATED_MONTHS)
            .lockedPrice(UPDATED_LOCKED_PRICE)
            .qtyPerMonth(UPDATED_QTY_PER_MONTH)
            .startDate(UPDATED_START_DATE)
            .active(UPDATED_ACTIVE);

        restPricePlanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedPricePlan.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedPricePlan))
            )
            .andExpect(status().isOk());

        // Validate the PricePlan in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPricePlanUpdatableFieldsEquals(partialUpdatedPricePlan, getPersistedPricePlan(partialUpdatedPricePlan));
    }

    @Test
    @Transactional
    void patchNonExistingPricePlan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pricePlan.setId(longCount.incrementAndGet());

        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restPricePlanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, pricePlanDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(pricePlanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchPricePlan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pricePlan.setId(longCount.incrementAndGet());

        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPricePlanMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(pricePlanDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamPricePlan() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        pricePlan.setId(longCount.incrementAndGet());

        // Create the PricePlan
        PricePlanDTO pricePlanDTO = pricePlanMapper.toDto(pricePlan);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restPricePlanMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(pricePlanDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the PricePlan in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deletePricePlan() throws Exception {
        // Initialize the database
        insertedPricePlan = pricePlanRepository.saveAndFlush(pricePlan);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the pricePlan
        restPricePlanMockMvc
            .perform(delete(ENTITY_API_URL_ID, pricePlan.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return pricePlanRepository.count();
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

    protected PricePlan getPersistedPricePlan(PricePlan pricePlan) {
        return pricePlanRepository.findById(pricePlan.getId()).orElseThrow();
    }

    protected void assertPersistedPricePlanToMatchAllProperties(PricePlan expectedPricePlan) {
        assertPricePlanAllPropertiesEquals(expectedPricePlan, getPersistedPricePlan(expectedPricePlan));
    }

    protected void assertPersistedPricePlanToMatchUpdatableProperties(PricePlan expectedPricePlan) {
        assertPricePlanAllUpdatablePropertiesEquals(expectedPricePlan, getPersistedPricePlan(expectedPricePlan));
    }
}
