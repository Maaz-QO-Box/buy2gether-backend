package com.buy2gether.web.rest;

import static com.buy2gether.domain.CampaignAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.Campaign;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.Society;
import com.buy2gether.domain.enumeration.CampaignStatus;
import com.buy2gether.domain.enumeration.FulfilStatus;
import com.buy2gether.repository.CampaignRepository;
import com.buy2gether.service.CampaignService;
import com.buy2gether.service.dto.CampaignDTO;
import com.buy2gether.service.mapper.CampaignMapper;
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
 * Integration tests for the {@link CampaignResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CampaignResourceIT {

    private static final BigDecimal DEFAULT_CONFIRMED_QTY = new BigDecimal(0);
    private static final BigDecimal UPDATED_CONFIRMED_QTY = new BigDecimal(1);
    private static final BigDecimal SMALLER_CONFIRMED_QTY = new BigDecimal(0 - 1);

    private static final Integer DEFAULT_HOUSEHOLDS = 0;
    private static final Integer UPDATED_HOUSEHOLDS = 1;
    private static final Integer SMALLER_HOUSEHOLDS = 0 - 1;

    private static final CampaignStatus DEFAULT_STATUS = CampaignStatus.OPEN;
    private static final CampaignStatus UPDATED_STATUS = CampaignStatus.PAUSED;

    private static final FulfilStatus DEFAULT_FULFIL_STATUS = FulfilStatus.AWAITING;
    private static final FulfilStatus UPDATED_FULFIL_STATUS = FulfilStatus.PACKED;

    private static final Instant DEFAULT_CLOSES_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CLOSES_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/campaigns";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CampaignRepository campaignRepository;

    @Mock
    private CampaignRepository campaignRepositoryMock;

    @Autowired
    private CampaignMapper campaignMapper;

    @Mock
    private CampaignService campaignServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCampaignMockMvc;

    private Campaign campaign;

    private Campaign insertedCampaign;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Campaign createEntity(EntityManager em) {
        Campaign campaign = new Campaign()
            .confirmedQty(DEFAULT_CONFIRMED_QTY)
            .households(DEFAULT_HOUSEHOLDS)
            .status(DEFAULT_STATUS)
            .fulfilStatus(DEFAULT_FULFIL_STATUS)
            .closesAt(DEFAULT_CLOSES_AT);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        campaign.setProduct(product);
        // Add required entity
        Society society;
        if (TestUtil.findAll(em, Society.class).isEmpty()) {
            society = SocietyResourceIT.createEntity();
            em.persist(society);
            em.flush();
        } else {
            society = TestUtil.findAll(em, Society.class).get(0);
        }
        campaign.setSociety(society);
        return campaign;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Campaign createUpdatedEntity(EntityManager em) {
        Campaign updatedCampaign = new Campaign()
            .confirmedQty(UPDATED_CONFIRMED_QTY)
            .households(UPDATED_HOUSEHOLDS)
            .status(UPDATED_STATUS)
            .fulfilStatus(UPDATED_FULFIL_STATUS)
            .closesAt(UPDATED_CLOSES_AT);
        // Add required entity
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            product = ProductResourceIT.createUpdatedEntity(em);
            em.persist(product);
            em.flush();
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        updatedCampaign.setProduct(product);
        // Add required entity
        Society society;
        if (TestUtil.findAll(em, Society.class).isEmpty()) {
            society = SocietyResourceIT.createUpdatedEntity();
            em.persist(society);
            em.flush();
        } else {
            society = TestUtil.findAll(em, Society.class).get(0);
        }
        updatedCampaign.setSociety(society);
        return updatedCampaign;
    }

    @BeforeEach
    void initTest() {
        campaign = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCampaign != null) {
            campaignRepository.delete(insertedCampaign);
            insertedCampaign = null;
        }
    }

    @Test
    @Transactional
    void createCampaign() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);
        var returnedCampaignDTO = om.readValue(
            restCampaignMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CampaignDTO.class
        );

        // Validate the Campaign in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCampaign = campaignMapper.toEntity(returnedCampaignDTO);
        assertCampaignUpdatableFieldsEquals(returnedCampaign, getPersistedCampaign(returnedCampaign));

        insertedCampaign = returnedCampaign;
    }

    @Test
    @Transactional
    void createCampaignWithExistingId() throws Exception {
        // Create the Campaign with an existing ID
        campaign.setId(1L);
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCampaignMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkConfirmedQtyIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        campaign.setConfirmedQty(null);

        // Create the Campaign, which fails.
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        restCampaignMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkHouseholdsIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        campaign.setHouseholds(null);

        // Create the Campaign, which fails.
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        restCampaignMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        campaign.setStatus(null);

        // Create the Campaign, which fails.
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        restCampaignMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFulfilStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        campaign.setFulfilStatus(null);

        // Create the Campaign, which fails.
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        restCampaignMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCampaigns() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList
        restCampaignMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(campaign.getId().intValue())))
            .andExpect(jsonPath("$.[*].confirmedQty").value(hasItem(sameNumber(DEFAULT_CONFIRMED_QTY))))
            .andExpect(jsonPath("$.[*].households").value(hasItem(DEFAULT_HOUSEHOLDS)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].fulfilStatus").value(hasItem(DEFAULT_FULFIL_STATUS.toString())))
            .andExpect(jsonPath("$.[*].closesAt").value(hasItem(DEFAULT_CLOSES_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCampaignsWithEagerRelationshipsIsEnabled() throws Exception {
        when(campaignServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCampaignMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(campaignServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCampaignsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(campaignServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCampaignMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(campaignRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCampaign() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get the campaign
        restCampaignMockMvc
            .perform(get(ENTITY_API_URL_ID, campaign.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(campaign.getId().intValue()))
            .andExpect(jsonPath("$.confirmedQty").value(sameNumber(DEFAULT_CONFIRMED_QTY)))
            .andExpect(jsonPath("$.households").value(DEFAULT_HOUSEHOLDS))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.fulfilStatus").value(DEFAULT_FULFIL_STATUS.toString()))
            .andExpect(jsonPath("$.closesAt").value(DEFAULT_CLOSES_AT.toString()));
    }

    @Test
    @Transactional
    void getCampaignsByIdFiltering() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        Long id = campaign.getId();

        defaultCampaignFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCampaignFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCampaignFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty equals to
        defaultCampaignFiltering("confirmedQty.equals=" + DEFAULT_CONFIRMED_QTY, "confirmedQty.equals=" + UPDATED_CONFIRMED_QTY);
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty in
        defaultCampaignFiltering(
            "confirmedQty.in=" + DEFAULT_CONFIRMED_QTY + "," + UPDATED_CONFIRMED_QTY,
            "confirmedQty.in=" + UPDATED_CONFIRMED_QTY
        );
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty is not null
        defaultCampaignFiltering("confirmedQty.specified=true", "confirmedQty.specified=false");
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty is greater than or equal to
        defaultCampaignFiltering(
            "confirmedQty.greaterThanOrEqual=" + DEFAULT_CONFIRMED_QTY,
            "confirmedQty.greaterThanOrEqual=" + UPDATED_CONFIRMED_QTY
        );
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty is less than or equal to
        defaultCampaignFiltering(
            "confirmedQty.lessThanOrEqual=" + DEFAULT_CONFIRMED_QTY,
            "confirmedQty.lessThanOrEqual=" + SMALLER_CONFIRMED_QTY
        );
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty is less than
        defaultCampaignFiltering("confirmedQty.lessThan=" + UPDATED_CONFIRMED_QTY, "confirmedQty.lessThan=" + DEFAULT_CONFIRMED_QTY);
    }

    @Test
    @Transactional
    void getAllCampaignsByConfirmedQtyIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where confirmedQty is greater than
        defaultCampaignFiltering("confirmedQty.greaterThan=" + SMALLER_CONFIRMED_QTY, "confirmedQty.greaterThan=" + DEFAULT_CONFIRMED_QTY);
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households equals to
        defaultCampaignFiltering("households.equals=" + DEFAULT_HOUSEHOLDS, "households.equals=" + UPDATED_HOUSEHOLDS);
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households in
        defaultCampaignFiltering("households.in=" + DEFAULT_HOUSEHOLDS + "," + UPDATED_HOUSEHOLDS, "households.in=" + UPDATED_HOUSEHOLDS);
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households is not null
        defaultCampaignFiltering("households.specified=true", "households.specified=false");
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households is greater than or equal to
        defaultCampaignFiltering(
            "households.greaterThanOrEqual=" + DEFAULT_HOUSEHOLDS,
            "households.greaterThanOrEqual=" + UPDATED_HOUSEHOLDS
        );
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households is less than or equal to
        defaultCampaignFiltering("households.lessThanOrEqual=" + DEFAULT_HOUSEHOLDS, "households.lessThanOrEqual=" + SMALLER_HOUSEHOLDS);
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households is less than
        defaultCampaignFiltering("households.lessThan=" + UPDATED_HOUSEHOLDS, "households.lessThan=" + DEFAULT_HOUSEHOLDS);
    }

    @Test
    @Transactional
    void getAllCampaignsByHouseholdsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where households is greater than
        defaultCampaignFiltering("households.greaterThan=" + SMALLER_HOUSEHOLDS, "households.greaterThan=" + DEFAULT_HOUSEHOLDS);
    }

    @Test
    @Transactional
    void getAllCampaignsByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where status equals to
        defaultCampaignFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllCampaignsByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where status in
        defaultCampaignFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllCampaignsByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where status is not null
        defaultCampaignFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllCampaignsByFulfilStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where fulfilStatus equals to
        defaultCampaignFiltering("fulfilStatus.equals=" + DEFAULT_FULFIL_STATUS, "fulfilStatus.equals=" + UPDATED_FULFIL_STATUS);
    }

    @Test
    @Transactional
    void getAllCampaignsByFulfilStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where fulfilStatus in
        defaultCampaignFiltering(
            "fulfilStatus.in=" + DEFAULT_FULFIL_STATUS + "," + UPDATED_FULFIL_STATUS,
            "fulfilStatus.in=" + UPDATED_FULFIL_STATUS
        );
    }

    @Test
    @Transactional
    void getAllCampaignsByFulfilStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where fulfilStatus is not null
        defaultCampaignFiltering("fulfilStatus.specified=true", "fulfilStatus.specified=false");
    }

    @Test
    @Transactional
    void getAllCampaignsByClosesAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where closesAt equals to
        defaultCampaignFiltering("closesAt.equals=" + DEFAULT_CLOSES_AT, "closesAt.equals=" + UPDATED_CLOSES_AT);
    }

    @Test
    @Transactional
    void getAllCampaignsByClosesAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where closesAt in
        defaultCampaignFiltering("closesAt.in=" + DEFAULT_CLOSES_AT + "," + UPDATED_CLOSES_AT, "closesAt.in=" + UPDATED_CLOSES_AT);
    }

    @Test
    @Transactional
    void getAllCampaignsByClosesAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        // Get all the campaignList where closesAt is not null
        defaultCampaignFiltering("closesAt.specified=true", "closesAt.specified=false");
    }

    @Test
    @Transactional
    void getAllCampaignsByProductIsEqualToSomething() throws Exception {
        Product product;
        if (TestUtil.findAll(em, Product.class).isEmpty()) {
            campaignRepository.saveAndFlush(campaign);
            product = ProductResourceIT.createEntity(em);
        } else {
            product = TestUtil.findAll(em, Product.class).get(0);
        }
        em.persist(product);
        em.flush();
        campaign.setProduct(product);
        campaignRepository.saveAndFlush(campaign);
        Long productId = product.getId();
        // Get all the campaignList where product equals to productId
        defaultCampaignShouldBeFound("productId.equals=" + productId);

        // Get all the campaignList where product equals to (productId + 1)
        defaultCampaignShouldNotBeFound("productId.equals=" + (productId + 1));
    }

    @Test
    @Transactional
    void getAllCampaignsBySocietyIsEqualToSomething() throws Exception {
        Society society;
        if (TestUtil.findAll(em, Society.class).isEmpty()) {
            campaignRepository.saveAndFlush(campaign);
            society = SocietyResourceIT.createEntity();
        } else {
            society = TestUtil.findAll(em, Society.class).get(0);
        }
        em.persist(society);
        em.flush();
        campaign.setSociety(society);
        campaignRepository.saveAndFlush(campaign);
        Long societyId = society.getId();
        // Get all the campaignList where society equals to societyId
        defaultCampaignShouldBeFound("societyId.equals=" + societyId);

        // Get all the campaignList where society equals to (societyId + 1)
        defaultCampaignShouldNotBeFound("societyId.equals=" + (societyId + 1));
    }

    private void defaultCampaignFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCampaignShouldBeFound(shouldBeFound);
        defaultCampaignShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCampaignShouldBeFound(String filter) throws Exception {
        restCampaignMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(campaign.getId().intValue())))
            .andExpect(jsonPath("$.[*].confirmedQty").value(hasItem(sameNumber(DEFAULT_CONFIRMED_QTY))))
            .andExpect(jsonPath("$.[*].households").value(hasItem(DEFAULT_HOUSEHOLDS)))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].fulfilStatus").value(hasItem(DEFAULT_FULFIL_STATUS.toString())))
            .andExpect(jsonPath("$.[*].closesAt").value(hasItem(DEFAULT_CLOSES_AT.toString())));

        // Check, that the count call also returns 1
        restCampaignMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCampaignShouldNotBeFound(String filter) throws Exception {
        restCampaignMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCampaignMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCampaign() throws Exception {
        // Get the campaign
        restCampaignMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCampaign() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the campaign
        Campaign updatedCampaign = campaignRepository.findById(campaign.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCampaign are not directly saved in db
        em.detach(updatedCampaign);
        updatedCampaign
            .confirmedQty(UPDATED_CONFIRMED_QTY)
            .households(UPDATED_HOUSEHOLDS)
            .status(UPDATED_STATUS)
            .fulfilStatus(UPDATED_FULFIL_STATUS)
            .closesAt(UPDATED_CLOSES_AT);
        CampaignDTO campaignDTO = campaignMapper.toDto(updatedCampaign);

        restCampaignMockMvc
            .perform(
                put(ENTITY_API_URL_ID, campaignDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(campaignDTO))
            )
            .andExpect(status().isOk());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCampaignToMatchAllProperties(updatedCampaign);
    }

    @Test
    @Transactional
    void putNonExistingCampaign() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        campaign.setId(longCount.incrementAndGet());

        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCampaignMockMvc
            .perform(
                put(ENTITY_API_URL_ID, campaignDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(campaignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCampaign() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        campaign.setId(longCount.incrementAndGet());

        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCampaignMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(campaignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCampaign() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        campaign.setId(longCount.incrementAndGet());

        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCampaignMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCampaignWithPatch() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the campaign using partial update
        Campaign partialUpdatedCampaign = new Campaign();
        partialUpdatedCampaign.setId(campaign.getId());

        partialUpdatedCampaign.status(UPDATED_STATUS).fulfilStatus(UPDATED_FULFIL_STATUS).closesAt(UPDATED_CLOSES_AT);

        restCampaignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCampaign.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCampaign))
            )
            .andExpect(status().isOk());

        // Validate the Campaign in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCampaignUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedCampaign, campaign), getPersistedCampaign(campaign));
    }

    @Test
    @Transactional
    void fullUpdateCampaignWithPatch() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the campaign using partial update
        Campaign partialUpdatedCampaign = new Campaign();
        partialUpdatedCampaign.setId(campaign.getId());

        partialUpdatedCampaign
            .confirmedQty(UPDATED_CONFIRMED_QTY)
            .households(UPDATED_HOUSEHOLDS)
            .status(UPDATED_STATUS)
            .fulfilStatus(UPDATED_FULFIL_STATUS)
            .closesAt(UPDATED_CLOSES_AT);

        restCampaignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCampaign.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCampaign))
            )
            .andExpect(status().isOk());

        // Validate the Campaign in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCampaignUpdatableFieldsEquals(partialUpdatedCampaign, getPersistedCampaign(partialUpdatedCampaign));
    }

    @Test
    @Transactional
    void patchNonExistingCampaign() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        campaign.setId(longCount.incrementAndGet());

        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCampaignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, campaignDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(campaignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCampaign() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        campaign.setId(longCount.incrementAndGet());

        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCampaignMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(campaignDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCampaign() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        campaign.setId(longCount.incrementAndGet());

        // Create the Campaign
        CampaignDTO campaignDTO = campaignMapper.toDto(campaign);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCampaignMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(campaignDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Campaign in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCampaign() throws Exception {
        // Initialize the database
        insertedCampaign = campaignRepository.saveAndFlush(campaign);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the campaign
        restCampaignMockMvc
            .perform(delete(ENTITY_API_URL_ID, campaign.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return campaignRepository.count();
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

    protected Campaign getPersistedCampaign(Campaign campaign) {
        return campaignRepository.findById(campaign.getId()).orElseThrow();
    }

    protected void assertPersistedCampaignToMatchAllProperties(Campaign expectedCampaign) {
        assertCampaignAllPropertiesEquals(expectedCampaign, getPersistedCampaign(expectedCampaign));
    }

    protected void assertPersistedCampaignToMatchUpdatableProperties(Campaign expectedCampaign) {
        assertCampaignAllUpdatablePropertiesEquals(expectedCampaign, getPersistedCampaign(expectedCampaign));
    }
}
