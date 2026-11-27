package com.buy2gether.web.rest;

import static com.buy2gether.domain.SupplierProfileAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.domain.User;
import com.buy2gether.repository.SupplierProfileRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.service.SupplierProfileService;
import com.buy2gether.service.dto.SupplierProfileDTO;
import com.buy2gether.service.mapper.SupplierProfileMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityManager;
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
 * Integration tests for the {@link SupplierProfileResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class SupplierProfileResourceIT {

    private static final String DEFAULT_COMPANY_NAME = "AAAAAAAAAA";
    private static final String UPDATED_COMPANY_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_GSTIN = "AAAAAAAAAA";
    private static final String UPDATED_GSTIN = "BBBBBBBBBB";

    private static final String DEFAULT_PAN = "AAAAAAAAAA";
    private static final String UPDATED_PAN = "BBBBBBBBBB";

    private static final String DEFAULT_ADDRESS = "AAAAAAAAAA";
    private static final String UPDATED_ADDRESS = "BBBBBBBBBB";

    private static final String DEFAULT_CITY = "AAAAAAAAAA";
    private static final String UPDATED_CITY = "BBBBBBBBBB";

    private static final String DEFAULT_STATE = "AAAAAAAAAA";
    private static final String UPDATED_STATE = "BBBBBBBBBB";

    private static final String DEFAULT_PINCODE = "AAAAAAAAAA";
    private static final String UPDATED_PINCODE = "BBBBBBBBBB";

    private static final String DEFAULT_INVOICE_PREFIX = "AAAAAAAAAA";
    private static final String UPDATED_INVOICE_PREFIX = "BBBBBBBBBB";

    private static final Long DEFAULT_NEXT_INVOICE_NO = 1L;
    private static final Long UPDATED_NEXT_INVOICE_NO = 2L;

    private static final Boolean DEFAULT_GST_REGISTERED = false;
    private static final Boolean UPDATED_GST_REGISTERED = true;

    private static final String ENTITY_API_URL = "/api/supplier-profiles";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private SupplierProfileRepository supplierProfileRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private SupplierProfileRepository supplierProfileRepositoryMock;

    @Autowired
    private SupplierProfileMapper supplierProfileMapper;

    @Mock
    private SupplierProfileService supplierProfileServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restSupplierProfileMockMvc;

    private SupplierProfile supplierProfile;

    private SupplierProfile insertedSupplierProfile;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupplierProfile createEntity(EntityManager em) {
        SupplierProfile supplierProfile = new SupplierProfile()
            .companyName(DEFAULT_COMPANY_NAME)
            .gstin(DEFAULT_GSTIN)
            .pan(DEFAULT_PAN)
            .address(DEFAULT_ADDRESS)
            .city(DEFAULT_CITY)
            .state(DEFAULT_STATE)
            .pincode(DEFAULT_PINCODE)
            .invoicePrefix(DEFAULT_INVOICE_PREFIX)
            .nextInvoiceNo(DEFAULT_NEXT_INVOICE_NO)
            .gstRegistered(DEFAULT_GST_REGISTERED);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        supplierProfile.setUser(user);
        return supplierProfile;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static SupplierProfile createUpdatedEntity(EntityManager em) {
        SupplierProfile updatedSupplierProfile = new SupplierProfile()
            .companyName(UPDATED_COMPANY_NAME)
            .gstin(UPDATED_GSTIN)
            .pan(UPDATED_PAN)
            .address(UPDATED_ADDRESS)
            .city(UPDATED_CITY)
            .state(UPDATED_STATE)
            .pincode(UPDATED_PINCODE)
            .invoicePrefix(UPDATED_INVOICE_PREFIX)
            .nextInvoiceNo(UPDATED_NEXT_INVOICE_NO)
            .gstRegistered(UPDATED_GST_REGISTERED);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedSupplierProfile.setUser(user);
        return updatedSupplierProfile;
    }

    @BeforeEach
    void initTest() {
        supplierProfile = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedSupplierProfile != null) {
            supplierProfileRepository.delete(insertedSupplierProfile);
            insertedSupplierProfile = null;
        }
    }

    @Test
    @Transactional
    void createSupplierProfile() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);
        var returnedSupplierProfileDTO = om.readValue(
            restSupplierProfileMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supplierProfileDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            SupplierProfileDTO.class
        );

        // Validate the SupplierProfile in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedSupplierProfile = supplierProfileMapper.toEntity(returnedSupplierProfileDTO);
        assertSupplierProfileUpdatableFieldsEquals(returnedSupplierProfile, getPersistedSupplierProfile(returnedSupplierProfile));

        insertedSupplierProfile = returnedSupplierProfile;
    }

    @Test
    @Transactional
    void createSupplierProfileWithExistingId() throws Exception {
        // Create the SupplierProfile with an existing ID
        supplierProfile.setId(1L);
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restSupplierProfileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supplierProfileDTO)))
            .andExpect(status().isBadRequest());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkCompanyNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        supplierProfile.setCompanyName(null);

        // Create the SupplierProfile, which fails.
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        restSupplierProfileMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supplierProfileDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllSupplierProfiles() throws Exception {
        // Initialize the database
        insertedSupplierProfile = supplierProfileRepository.saveAndFlush(supplierProfile);

        // Get all the supplierProfileList
        restSupplierProfileMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(supplierProfile.getId().intValue())))
            .andExpect(jsonPath("$.[*].companyName").value(hasItem(DEFAULT_COMPANY_NAME)))
            .andExpect(jsonPath("$.[*].gstin").value(hasItem(DEFAULT_GSTIN)))
            .andExpect(jsonPath("$.[*].pan").value(hasItem(DEFAULT_PAN)))
            .andExpect(jsonPath("$.[*].address").value(hasItem(DEFAULT_ADDRESS)))
            .andExpect(jsonPath("$.[*].city").value(hasItem(DEFAULT_CITY)))
            .andExpect(jsonPath("$.[*].state").value(hasItem(DEFAULT_STATE)))
            .andExpect(jsonPath("$.[*].pincode").value(hasItem(DEFAULT_PINCODE)))
            .andExpect(jsonPath("$.[*].invoicePrefix").value(hasItem(DEFAULT_INVOICE_PREFIX)))
            .andExpect(jsonPath("$.[*].nextInvoiceNo").value(hasItem(DEFAULT_NEXT_INVOICE_NO.intValue())))
            .andExpect(jsonPath("$.[*].gstRegistered").value(hasItem(DEFAULT_GST_REGISTERED)));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSupplierProfilesWithEagerRelationshipsIsEnabled() throws Exception {
        when(supplierProfileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSupplierProfileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(supplierProfileServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllSupplierProfilesWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(supplierProfileServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restSupplierProfileMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(supplierProfileRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getSupplierProfile() throws Exception {
        // Initialize the database
        insertedSupplierProfile = supplierProfileRepository.saveAndFlush(supplierProfile);

        // Get the supplierProfile
        restSupplierProfileMockMvc
            .perform(get(ENTITY_API_URL_ID, supplierProfile.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(supplierProfile.getId().intValue()))
            .andExpect(jsonPath("$.companyName").value(DEFAULT_COMPANY_NAME))
            .andExpect(jsonPath("$.gstin").value(DEFAULT_GSTIN))
            .andExpect(jsonPath("$.pan").value(DEFAULT_PAN))
            .andExpect(jsonPath("$.address").value(DEFAULT_ADDRESS))
            .andExpect(jsonPath("$.city").value(DEFAULT_CITY))
            .andExpect(jsonPath("$.state").value(DEFAULT_STATE))
            .andExpect(jsonPath("$.pincode").value(DEFAULT_PINCODE))
            .andExpect(jsonPath("$.invoicePrefix").value(DEFAULT_INVOICE_PREFIX))
            .andExpect(jsonPath("$.nextInvoiceNo").value(DEFAULT_NEXT_INVOICE_NO.intValue()))
            .andExpect(jsonPath("$.gstRegistered").value(DEFAULT_GST_REGISTERED));
    }

    @Test
    @Transactional
    void getNonExistingSupplierProfile() throws Exception {
        // Get the supplierProfile
        restSupplierProfileMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingSupplierProfile() throws Exception {
        // Initialize the database
        insertedSupplierProfile = supplierProfileRepository.saveAndFlush(supplierProfile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the supplierProfile
        SupplierProfile updatedSupplierProfile = supplierProfileRepository.findById(supplierProfile.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedSupplierProfile are not directly saved in db
        em.detach(updatedSupplierProfile);
        updatedSupplierProfile
            .companyName(UPDATED_COMPANY_NAME)
            .gstin(UPDATED_GSTIN)
            .pan(UPDATED_PAN)
            .address(UPDATED_ADDRESS)
            .city(UPDATED_CITY)
            .state(UPDATED_STATE)
            .pincode(UPDATED_PINCODE)
            .invoicePrefix(UPDATED_INVOICE_PREFIX)
            .nextInvoiceNo(UPDATED_NEXT_INVOICE_NO)
            .gstRegistered(UPDATED_GST_REGISTERED);
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(updatedSupplierProfile);

        restSupplierProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supplierProfileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(supplierProfileDTO))
            )
            .andExpect(status().isOk());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedSupplierProfileToMatchAllProperties(updatedSupplierProfile);
    }

    @Test
    @Transactional
    void putNonExistingSupplierProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supplierProfile.setId(longCount.incrementAndGet());

        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupplierProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, supplierProfileDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(supplierProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchSupplierProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supplierProfile.setId(longCount.incrementAndGet());

        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupplierProfileMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(supplierProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamSupplierProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supplierProfile.setId(longCount.incrementAndGet());

        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupplierProfileMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(supplierProfileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateSupplierProfileWithPatch() throws Exception {
        // Initialize the database
        insertedSupplierProfile = supplierProfileRepository.saveAndFlush(supplierProfile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the supplierProfile using partial update
        SupplierProfile partialUpdatedSupplierProfile = new SupplierProfile();
        partialUpdatedSupplierProfile.setId(supplierProfile.getId());

        partialUpdatedSupplierProfile
            .companyName(UPDATED_COMPANY_NAME)
            .address(UPDATED_ADDRESS)
            .state(UPDATED_STATE)
            .gstRegistered(UPDATED_GST_REGISTERED);

        restSupplierProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupplierProfile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSupplierProfile))
            )
            .andExpect(status().isOk());

        // Validate the SupplierProfile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSupplierProfileUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedSupplierProfile, supplierProfile),
            getPersistedSupplierProfile(supplierProfile)
        );
    }

    @Test
    @Transactional
    void fullUpdateSupplierProfileWithPatch() throws Exception {
        // Initialize the database
        insertedSupplierProfile = supplierProfileRepository.saveAndFlush(supplierProfile);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the supplierProfile using partial update
        SupplierProfile partialUpdatedSupplierProfile = new SupplierProfile();
        partialUpdatedSupplierProfile.setId(supplierProfile.getId());

        partialUpdatedSupplierProfile
            .companyName(UPDATED_COMPANY_NAME)
            .gstin(UPDATED_GSTIN)
            .pan(UPDATED_PAN)
            .address(UPDATED_ADDRESS)
            .city(UPDATED_CITY)
            .state(UPDATED_STATE)
            .pincode(UPDATED_PINCODE)
            .invoicePrefix(UPDATED_INVOICE_PREFIX)
            .nextInvoiceNo(UPDATED_NEXT_INVOICE_NO)
            .gstRegistered(UPDATED_GST_REGISTERED);

        restSupplierProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedSupplierProfile.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedSupplierProfile))
            )
            .andExpect(status().isOk());

        // Validate the SupplierProfile in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertSupplierProfileUpdatableFieldsEquals(
            partialUpdatedSupplierProfile,
            getPersistedSupplierProfile(partialUpdatedSupplierProfile)
        );
    }

    @Test
    @Transactional
    void patchNonExistingSupplierProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supplierProfile.setId(longCount.incrementAndGet());

        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restSupplierProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, supplierProfileDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(supplierProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchSupplierProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supplierProfile.setId(longCount.incrementAndGet());

        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupplierProfileMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(supplierProfileDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamSupplierProfile() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        supplierProfile.setId(longCount.incrementAndGet());

        // Create the SupplierProfile
        SupplierProfileDTO supplierProfileDTO = supplierProfileMapper.toDto(supplierProfile);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restSupplierProfileMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(supplierProfileDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the SupplierProfile in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteSupplierProfile() throws Exception {
        // Initialize the database
        insertedSupplierProfile = supplierProfileRepository.saveAndFlush(supplierProfile);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the supplierProfile
        restSupplierProfileMockMvc
            .perform(delete(ENTITY_API_URL_ID, supplierProfile.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return supplierProfileRepository.count();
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

    protected SupplierProfile getPersistedSupplierProfile(SupplierProfile supplierProfile) {
        return supplierProfileRepository.findById(supplierProfile.getId()).orElseThrow();
    }

    protected void assertPersistedSupplierProfileToMatchAllProperties(SupplierProfile expectedSupplierProfile) {
        assertSupplierProfileAllPropertiesEquals(expectedSupplierProfile, getPersistedSupplierProfile(expectedSupplierProfile));
    }

    protected void assertPersistedSupplierProfileToMatchUpdatableProperties(SupplierProfile expectedSupplierProfile) {
        assertSupplierProfileAllUpdatablePropertiesEquals(expectedSupplierProfile, getPersistedSupplierProfile(expectedSupplierProfile));
    }
}
