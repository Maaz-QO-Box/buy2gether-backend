package com.buy2gether.web.rest;

import static com.buy2gether.domain.ProductAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.Category;
import com.buy2gether.domain.Product;
import com.buy2gether.domain.SupplierProfile;
import com.buy2gether.domain.enumeration.Unit;
import com.buy2gether.repository.ProductRepository;
import com.buy2gether.service.ProductService;
import com.buy2gether.service.dto.ProductDTO;
import com.buy2gether.service.mapper.ProductMapper;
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
 * Integration tests for the {@link ProductResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class ProductResourceIT {

    private static final String DEFAULT_NAME = "AAAAAAAAAA";
    private static final String UPDATED_NAME = "BBBBBBBBBB";

    private static final String DEFAULT_NAME_TE = "AAAAAAAAAA";
    private static final String UPDATED_NAME_TE = "BBBBBBBBBB";

    private static final String DEFAULT_NAME_HI = "AAAAAAAAAA";
    private static final String UPDATED_NAME_HI = "BBBBBBBBBB";

    private static final String DEFAULT_NAME_KN = "AAAAAAAAAA";
    private static final String UPDATED_NAME_KN = "BBBBBBBBBB";

    private static final String DEFAULT_NAME_TA = "AAAAAAAAAA";
    private static final String UPDATED_NAME_TA = "BBBBBBBBBB";

    private static final Unit DEFAULT_UNIT = Unit.KG;
    private static final Unit UPDATED_UNIT = Unit.LITRE;

    private static final BigDecimal DEFAULT_REGULAR_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_REGULAR_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_REGULAR_PRICE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_FLOOR_PRICE = new BigDecimal(0);
    private static final BigDecimal UPDATED_FLOOR_PRICE = new BigDecimal(1);
    private static final BigDecimal SMALLER_FLOOR_PRICE = new BigDecimal(0 - 1);

    private static final BigDecimal DEFAULT_GST_RATE = new BigDecimal(0);
    private static final BigDecimal UPDATED_GST_RATE = new BigDecimal(1);
    private static final BigDecimal SMALLER_GST_RATE = new BigDecimal(0 - 1);

    private static final String DEFAULT_HSN_CODE = "AAAAAAAAAA";
    private static final String UPDATED_HSN_CODE = "BBBBBBBBBB";

    private static final String DEFAULT_IMAGE_KEY = "AAAAAAAAAA";
    private static final String UPDATED_IMAGE_KEY = "BBBBBBBBBB";

    private static final String DEFAULT_KEYWORDS = "AAAAAAAAAA";
    private static final String UPDATED_KEYWORDS = "BBBBBBBBBB";

    private static final Boolean DEFAULT_FRESH = false;
    private static final Boolean UPDATED_FRESH = true;

    private static final Boolean DEFAULT_ACTIVE = false;
    private static final Boolean UPDATED_ACTIVE = true;

    private static final BigDecimal DEFAULT_STOCK = new BigDecimal(0);
    private static final BigDecimal UPDATED_STOCK = new BigDecimal(1);
    private static final BigDecimal SMALLER_STOCK = new BigDecimal(0 - 1);

    private static final Instant DEFAULT_CLOSES_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_CLOSES_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/products";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private ProductRepository productRepository;

    @Mock
    private ProductRepository productRepositoryMock;

    @Autowired
    private ProductMapper productMapper;

    @Mock
    private ProductService productServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restProductMockMvc;

    private Product product;

    private Product insertedProduct;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Product createEntity(EntityManager em) {
        Product product = new Product()
            .name(DEFAULT_NAME)
            .nameTe(DEFAULT_NAME_TE)
            .nameHi(DEFAULT_NAME_HI)
            .nameKn(DEFAULT_NAME_KN)
            .nameTa(DEFAULT_NAME_TA)
            .unit(DEFAULT_UNIT)
            .regularPrice(DEFAULT_REGULAR_PRICE)
            .floorPrice(DEFAULT_FLOOR_PRICE)
            .gstRate(DEFAULT_GST_RATE)
            .hsnCode(DEFAULT_HSN_CODE)
            .imageKey(DEFAULT_IMAGE_KEY)
            .keywords(DEFAULT_KEYWORDS)
            .fresh(DEFAULT_FRESH)
            .active(DEFAULT_ACTIVE)
            .stock(DEFAULT_STOCK)
            .closesAt(DEFAULT_CLOSES_AT);
        // Add required entity
        Category category;
        if (TestUtil.findAll(em, Category.class).isEmpty()) {
            category = CategoryResourceIT.createEntity();
            em.persist(category);
            em.flush();
        } else {
            category = TestUtil.findAll(em, Category.class).get(0);
        }
        product.setCategory(category);
        // Add required entity
        SupplierProfile supplierProfile;
        if (TestUtil.findAll(em, SupplierProfile.class).isEmpty()) {
            supplierProfile = SupplierProfileResourceIT.createEntity(em);
            em.persist(supplierProfile);
            em.flush();
        } else {
            supplierProfile = TestUtil.findAll(em, SupplierProfile.class).get(0);
        }
        product.setSupplier(supplierProfile);
        return product;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static Product createUpdatedEntity(EntityManager em) {
        Product updatedProduct = new Product()
            .name(UPDATED_NAME)
            .nameTe(UPDATED_NAME_TE)
            .nameHi(UPDATED_NAME_HI)
            .nameKn(UPDATED_NAME_KN)
            .nameTa(UPDATED_NAME_TA)
            .unit(UPDATED_UNIT)
            .regularPrice(UPDATED_REGULAR_PRICE)
            .floorPrice(UPDATED_FLOOR_PRICE)
            .gstRate(UPDATED_GST_RATE)
            .hsnCode(UPDATED_HSN_CODE)
            .imageKey(UPDATED_IMAGE_KEY)
            .keywords(UPDATED_KEYWORDS)
            .fresh(UPDATED_FRESH)
            .active(UPDATED_ACTIVE)
            .stock(UPDATED_STOCK)
            .closesAt(UPDATED_CLOSES_AT);
        // Add required entity
        Category category;
        if (TestUtil.findAll(em, Category.class).isEmpty()) {
            category = CategoryResourceIT.createUpdatedEntity();
            em.persist(category);
            em.flush();
        } else {
            category = TestUtil.findAll(em, Category.class).get(0);
        }
        updatedProduct.setCategory(category);
        // Add required entity
        SupplierProfile supplierProfile;
        if (TestUtil.findAll(em, SupplierProfile.class).isEmpty()) {
            supplierProfile = SupplierProfileResourceIT.createUpdatedEntity(em);
            em.persist(supplierProfile);
            em.flush();
        } else {
            supplierProfile = TestUtil.findAll(em, SupplierProfile.class).get(0);
        }
        updatedProduct.setSupplier(supplierProfile);
        return updatedProduct;
    }

    @BeforeEach
    void initTest() {
        product = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedProduct != null) {
            productRepository.delete(insertedProduct);
            insertedProduct = null;
        }
    }

    @Test
    @Transactional
    void createProduct() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);
        var returnedProductDTO = om.readValue(
            restProductMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            ProductDTO.class
        );

        // Validate the Product in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedProduct = productMapper.toEntity(returnedProductDTO);
        assertProductUpdatableFieldsEquals(returnedProduct, getPersistedProduct(returnedProduct));

        insertedProduct = returnedProduct;
    }

    @Test
    @Transactional
    void createProductWithExistingId() throws Exception {
        // Create the Product with an existing ID
        product.setId(1L);
        ProductDTO productDTO = productMapper.toDto(product);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkNameIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        product.setName(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkUnitIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        product.setUnit(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkRegularPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        product.setRegularPrice(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkFloorPriceIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        product.setFloorPrice(null);

        // Create the Product, which fails.
        ProductDTO productDTO = productMapper.toDto(product);

        restProductMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllProducts() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(product.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].nameTe").value(hasItem(DEFAULT_NAME_TE)))
            .andExpect(jsonPath("$.[*].nameHi").value(hasItem(DEFAULT_NAME_HI)))
            .andExpect(jsonPath("$.[*].nameKn").value(hasItem(DEFAULT_NAME_KN)))
            .andExpect(jsonPath("$.[*].nameTa").value(hasItem(DEFAULT_NAME_TA)))
            .andExpect(jsonPath("$.[*].unit").value(hasItem(DEFAULT_UNIT.toString())))
            .andExpect(jsonPath("$.[*].regularPrice").value(hasItem(sameNumber(DEFAULT_REGULAR_PRICE))))
            .andExpect(jsonPath("$.[*].floorPrice").value(hasItem(sameNumber(DEFAULT_FLOOR_PRICE))))
            .andExpect(jsonPath("$.[*].gstRate").value(hasItem(sameNumber(DEFAULT_GST_RATE))))
            .andExpect(jsonPath("$.[*].hsnCode").value(hasItem(DEFAULT_HSN_CODE)))
            .andExpect(jsonPath("$.[*].imageKey").value(hasItem(DEFAULT_IMAGE_KEY)))
            .andExpect(jsonPath("$.[*].keywords").value(hasItem(DEFAULT_KEYWORDS)))
            .andExpect(jsonPath("$.[*].fresh").value(hasItem(DEFAULT_FRESH)))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)))
            .andExpect(jsonPath("$.[*].stock").value(hasItem(sameNumber(DEFAULT_STOCK))))
            .andExpect(jsonPath("$.[*].closesAt").value(hasItem(DEFAULT_CLOSES_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProductsWithEagerRelationshipsIsEnabled() throws Exception {
        when(productServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restProductMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(productServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllProductsWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(productServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restProductMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(productRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getProduct() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get the product
        restProductMockMvc
            .perform(get(ENTITY_API_URL_ID, product.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(product.getId().intValue()))
            .andExpect(jsonPath("$.name").value(DEFAULT_NAME))
            .andExpect(jsonPath("$.nameTe").value(DEFAULT_NAME_TE))
            .andExpect(jsonPath("$.nameHi").value(DEFAULT_NAME_HI))
            .andExpect(jsonPath("$.nameKn").value(DEFAULT_NAME_KN))
            .andExpect(jsonPath("$.nameTa").value(DEFAULT_NAME_TA))
            .andExpect(jsonPath("$.unit").value(DEFAULT_UNIT.toString()))
            .andExpect(jsonPath("$.regularPrice").value(sameNumber(DEFAULT_REGULAR_PRICE)))
            .andExpect(jsonPath("$.floorPrice").value(sameNumber(DEFAULT_FLOOR_PRICE)))
            .andExpect(jsonPath("$.gstRate").value(sameNumber(DEFAULT_GST_RATE)))
            .andExpect(jsonPath("$.hsnCode").value(DEFAULT_HSN_CODE))
            .andExpect(jsonPath("$.imageKey").value(DEFAULT_IMAGE_KEY))
            .andExpect(jsonPath("$.keywords").value(DEFAULT_KEYWORDS))
            .andExpect(jsonPath("$.fresh").value(DEFAULT_FRESH))
            .andExpect(jsonPath("$.active").value(DEFAULT_ACTIVE))
            .andExpect(jsonPath("$.stock").value(sameNumber(DEFAULT_STOCK)))
            .andExpect(jsonPath("$.closesAt").value(DEFAULT_CLOSES_AT.toString()));
    }

    @Test
    @Transactional
    void getProductsByIdFiltering() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        Long id = product.getId();

        defaultProductFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultProductFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultProductFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllProductsByNameIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where name equals to
        defaultProductFiltering("name.equals=" + DEFAULT_NAME, "name.equals=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where name in
        defaultProductFiltering("name.in=" + DEFAULT_NAME + "," + UPDATED_NAME, "name.in=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where name is not null
        defaultProductFiltering("name.specified=true", "name.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByNameContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where name contains
        defaultProductFiltering("name.contains=" + DEFAULT_NAME, "name.contains=" + UPDATED_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where name does not contain
        defaultProductFiltering("name.doesNotContain=" + UPDATED_NAME, "name.doesNotContain=" + DEFAULT_NAME);
    }

    @Test
    @Transactional
    void getAllProductsByNameTeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTe equals to
        defaultProductFiltering("nameTe.equals=" + DEFAULT_NAME_TE, "nameTe.equals=" + UPDATED_NAME_TE);
    }

    @Test
    @Transactional
    void getAllProductsByNameTeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTe in
        defaultProductFiltering("nameTe.in=" + DEFAULT_NAME_TE + "," + UPDATED_NAME_TE, "nameTe.in=" + UPDATED_NAME_TE);
    }

    @Test
    @Transactional
    void getAllProductsByNameTeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTe is not null
        defaultProductFiltering("nameTe.specified=true", "nameTe.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByNameTeContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTe contains
        defaultProductFiltering("nameTe.contains=" + DEFAULT_NAME_TE, "nameTe.contains=" + UPDATED_NAME_TE);
    }

    @Test
    @Transactional
    void getAllProductsByNameTeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTe does not contain
        defaultProductFiltering("nameTe.doesNotContain=" + UPDATED_NAME_TE, "nameTe.doesNotContain=" + DEFAULT_NAME_TE);
    }

    @Test
    @Transactional
    void getAllProductsByNameHiIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameHi equals to
        defaultProductFiltering("nameHi.equals=" + DEFAULT_NAME_HI, "nameHi.equals=" + UPDATED_NAME_HI);
    }

    @Test
    @Transactional
    void getAllProductsByNameHiIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameHi in
        defaultProductFiltering("nameHi.in=" + DEFAULT_NAME_HI + "," + UPDATED_NAME_HI, "nameHi.in=" + UPDATED_NAME_HI);
    }

    @Test
    @Transactional
    void getAllProductsByNameHiIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameHi is not null
        defaultProductFiltering("nameHi.specified=true", "nameHi.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByNameHiContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameHi contains
        defaultProductFiltering("nameHi.contains=" + DEFAULT_NAME_HI, "nameHi.contains=" + UPDATED_NAME_HI);
    }

    @Test
    @Transactional
    void getAllProductsByNameHiNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameHi does not contain
        defaultProductFiltering("nameHi.doesNotContain=" + UPDATED_NAME_HI, "nameHi.doesNotContain=" + DEFAULT_NAME_HI);
    }

    @Test
    @Transactional
    void getAllProductsByNameKnIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameKn equals to
        defaultProductFiltering("nameKn.equals=" + DEFAULT_NAME_KN, "nameKn.equals=" + UPDATED_NAME_KN);
    }

    @Test
    @Transactional
    void getAllProductsByNameKnIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameKn in
        defaultProductFiltering("nameKn.in=" + DEFAULT_NAME_KN + "," + UPDATED_NAME_KN, "nameKn.in=" + UPDATED_NAME_KN);
    }

    @Test
    @Transactional
    void getAllProductsByNameKnIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameKn is not null
        defaultProductFiltering("nameKn.specified=true", "nameKn.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByNameKnContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameKn contains
        defaultProductFiltering("nameKn.contains=" + DEFAULT_NAME_KN, "nameKn.contains=" + UPDATED_NAME_KN);
    }

    @Test
    @Transactional
    void getAllProductsByNameKnNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameKn does not contain
        defaultProductFiltering("nameKn.doesNotContain=" + UPDATED_NAME_KN, "nameKn.doesNotContain=" + DEFAULT_NAME_KN);
    }

    @Test
    @Transactional
    void getAllProductsByNameTaIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTa equals to
        defaultProductFiltering("nameTa.equals=" + DEFAULT_NAME_TA, "nameTa.equals=" + UPDATED_NAME_TA);
    }

    @Test
    @Transactional
    void getAllProductsByNameTaIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTa in
        defaultProductFiltering("nameTa.in=" + DEFAULT_NAME_TA + "," + UPDATED_NAME_TA, "nameTa.in=" + UPDATED_NAME_TA);
    }

    @Test
    @Transactional
    void getAllProductsByNameTaIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTa is not null
        defaultProductFiltering("nameTa.specified=true", "nameTa.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByNameTaContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTa contains
        defaultProductFiltering("nameTa.contains=" + DEFAULT_NAME_TA, "nameTa.contains=" + UPDATED_NAME_TA);
    }

    @Test
    @Transactional
    void getAllProductsByNameTaNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where nameTa does not contain
        defaultProductFiltering("nameTa.doesNotContain=" + UPDATED_NAME_TA, "nameTa.doesNotContain=" + DEFAULT_NAME_TA);
    }

    @Test
    @Transactional
    void getAllProductsByUnitIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where unit equals to
        defaultProductFiltering("unit.equals=" + DEFAULT_UNIT, "unit.equals=" + UPDATED_UNIT);
    }

    @Test
    @Transactional
    void getAllProductsByUnitIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where unit in
        defaultProductFiltering("unit.in=" + DEFAULT_UNIT + "," + UPDATED_UNIT, "unit.in=" + UPDATED_UNIT);
    }

    @Test
    @Transactional
    void getAllProductsByUnitIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where unit is not null
        defaultProductFiltering("unit.specified=true", "unit.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice equals to
        defaultProductFiltering("regularPrice.equals=" + DEFAULT_REGULAR_PRICE, "regularPrice.equals=" + UPDATED_REGULAR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice in
        defaultProductFiltering(
            "regularPrice.in=" + DEFAULT_REGULAR_PRICE + "," + UPDATED_REGULAR_PRICE,
            "regularPrice.in=" + UPDATED_REGULAR_PRICE
        );
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice is not null
        defaultProductFiltering("regularPrice.specified=true", "regularPrice.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice is greater than or equal to
        defaultProductFiltering(
            "regularPrice.greaterThanOrEqual=" + DEFAULT_REGULAR_PRICE,
            "regularPrice.greaterThanOrEqual=" + UPDATED_REGULAR_PRICE
        );
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice is less than or equal to
        defaultProductFiltering(
            "regularPrice.lessThanOrEqual=" + DEFAULT_REGULAR_PRICE,
            "regularPrice.lessThanOrEqual=" + SMALLER_REGULAR_PRICE
        );
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice is less than
        defaultProductFiltering("regularPrice.lessThan=" + UPDATED_REGULAR_PRICE, "regularPrice.lessThan=" + DEFAULT_REGULAR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByRegularPriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where regularPrice is greater than
        defaultProductFiltering("regularPrice.greaterThan=" + SMALLER_REGULAR_PRICE, "regularPrice.greaterThan=" + DEFAULT_REGULAR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice equals to
        defaultProductFiltering("floorPrice.equals=" + DEFAULT_FLOOR_PRICE, "floorPrice.equals=" + UPDATED_FLOOR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice in
        defaultProductFiltering("floorPrice.in=" + DEFAULT_FLOOR_PRICE + "," + UPDATED_FLOOR_PRICE, "floorPrice.in=" + UPDATED_FLOOR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice is not null
        defaultProductFiltering("floorPrice.specified=true", "floorPrice.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice is greater than or equal to
        defaultProductFiltering(
            "floorPrice.greaterThanOrEqual=" + DEFAULT_FLOOR_PRICE,
            "floorPrice.greaterThanOrEqual=" + UPDATED_FLOOR_PRICE
        );
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice is less than or equal to
        defaultProductFiltering("floorPrice.lessThanOrEqual=" + DEFAULT_FLOOR_PRICE, "floorPrice.lessThanOrEqual=" + SMALLER_FLOOR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice is less than
        defaultProductFiltering("floorPrice.lessThan=" + UPDATED_FLOOR_PRICE, "floorPrice.lessThan=" + DEFAULT_FLOOR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByFloorPriceIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where floorPrice is greater than
        defaultProductFiltering("floorPrice.greaterThan=" + SMALLER_FLOOR_PRICE, "floorPrice.greaterThan=" + DEFAULT_FLOOR_PRICE);
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate equals to
        defaultProductFiltering("gstRate.equals=" + DEFAULT_GST_RATE, "gstRate.equals=" + UPDATED_GST_RATE);
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate in
        defaultProductFiltering("gstRate.in=" + DEFAULT_GST_RATE + "," + UPDATED_GST_RATE, "gstRate.in=" + UPDATED_GST_RATE);
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate is not null
        defaultProductFiltering("gstRate.specified=true", "gstRate.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate is greater than or equal to
        defaultProductFiltering(
            "gstRate.greaterThanOrEqual=" + DEFAULT_GST_RATE,
            "gstRate.greaterThanOrEqual=" + (DEFAULT_GST_RATE.add(BigDecimal.ONE))
        );
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate is less than or equal to
        defaultProductFiltering("gstRate.lessThanOrEqual=" + DEFAULT_GST_RATE, "gstRate.lessThanOrEqual=" + SMALLER_GST_RATE);
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate is less than
        defaultProductFiltering("gstRate.lessThan=" + (DEFAULT_GST_RATE.add(BigDecimal.ONE)), "gstRate.lessThan=" + DEFAULT_GST_RATE);
    }

    @Test
    @Transactional
    void getAllProductsByGstRateIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where gstRate is greater than
        defaultProductFiltering("gstRate.greaterThan=" + SMALLER_GST_RATE, "gstRate.greaterThan=" + DEFAULT_GST_RATE);
    }

    @Test
    @Transactional
    void getAllProductsByHsnCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where hsnCode equals to
        defaultProductFiltering("hsnCode.equals=" + DEFAULT_HSN_CODE, "hsnCode.equals=" + UPDATED_HSN_CODE);
    }

    @Test
    @Transactional
    void getAllProductsByHsnCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where hsnCode in
        defaultProductFiltering("hsnCode.in=" + DEFAULT_HSN_CODE + "," + UPDATED_HSN_CODE, "hsnCode.in=" + UPDATED_HSN_CODE);
    }

    @Test
    @Transactional
    void getAllProductsByHsnCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where hsnCode is not null
        defaultProductFiltering("hsnCode.specified=true", "hsnCode.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByHsnCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where hsnCode contains
        defaultProductFiltering("hsnCode.contains=" + DEFAULT_HSN_CODE, "hsnCode.contains=" + UPDATED_HSN_CODE);
    }

    @Test
    @Transactional
    void getAllProductsByHsnCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where hsnCode does not contain
        defaultProductFiltering("hsnCode.doesNotContain=" + UPDATED_HSN_CODE, "hsnCode.doesNotContain=" + DEFAULT_HSN_CODE);
    }

    @Test
    @Transactional
    void getAllProductsByImageKeyIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where imageKey equals to
        defaultProductFiltering("imageKey.equals=" + DEFAULT_IMAGE_KEY, "imageKey.equals=" + UPDATED_IMAGE_KEY);
    }

    @Test
    @Transactional
    void getAllProductsByImageKeyIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where imageKey in
        defaultProductFiltering("imageKey.in=" + DEFAULT_IMAGE_KEY + "," + UPDATED_IMAGE_KEY, "imageKey.in=" + UPDATED_IMAGE_KEY);
    }

    @Test
    @Transactional
    void getAllProductsByImageKeyIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where imageKey is not null
        defaultProductFiltering("imageKey.specified=true", "imageKey.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByImageKeyContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where imageKey contains
        defaultProductFiltering("imageKey.contains=" + DEFAULT_IMAGE_KEY, "imageKey.contains=" + UPDATED_IMAGE_KEY);
    }

    @Test
    @Transactional
    void getAllProductsByImageKeyNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where imageKey does not contain
        defaultProductFiltering("imageKey.doesNotContain=" + UPDATED_IMAGE_KEY, "imageKey.doesNotContain=" + DEFAULT_IMAGE_KEY);
    }

    @Test
    @Transactional
    void getAllProductsByKeywordsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where keywords equals to
        defaultProductFiltering("keywords.equals=" + DEFAULT_KEYWORDS, "keywords.equals=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByKeywordsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where keywords in
        defaultProductFiltering("keywords.in=" + DEFAULT_KEYWORDS + "," + UPDATED_KEYWORDS, "keywords.in=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByKeywordsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where keywords is not null
        defaultProductFiltering("keywords.specified=true", "keywords.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByKeywordsContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where keywords contains
        defaultProductFiltering("keywords.contains=" + DEFAULT_KEYWORDS, "keywords.contains=" + UPDATED_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByKeywordsNotContainsSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where keywords does not contain
        defaultProductFiltering("keywords.doesNotContain=" + UPDATED_KEYWORDS, "keywords.doesNotContain=" + DEFAULT_KEYWORDS);
    }

    @Test
    @Transactional
    void getAllProductsByFreshIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where fresh equals to
        defaultProductFiltering("fresh.equals=" + DEFAULT_FRESH, "fresh.equals=" + UPDATED_FRESH);
    }

    @Test
    @Transactional
    void getAllProductsByFreshIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where fresh in
        defaultProductFiltering("fresh.in=" + DEFAULT_FRESH + "," + UPDATED_FRESH, "fresh.in=" + UPDATED_FRESH);
    }

    @Test
    @Transactional
    void getAllProductsByFreshIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where fresh is not null
        defaultProductFiltering("fresh.specified=true", "fresh.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByActiveIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where active equals to
        defaultProductFiltering("active.equals=" + DEFAULT_ACTIVE, "active.equals=" + UPDATED_ACTIVE);
    }

    @Test
    @Transactional
    void getAllProductsByActiveIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where active in
        defaultProductFiltering("active.in=" + DEFAULT_ACTIVE + "," + UPDATED_ACTIVE, "active.in=" + UPDATED_ACTIVE);
    }

    @Test
    @Transactional
    void getAllProductsByActiveIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where active is not null
        defaultProductFiltering("active.specified=true", "active.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByStockIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock equals to
        defaultProductFiltering("stock.equals=" + DEFAULT_STOCK, "stock.equals=" + UPDATED_STOCK);
    }

    @Test
    @Transactional
    void getAllProductsByStockIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock in
        defaultProductFiltering("stock.in=" + DEFAULT_STOCK + "," + UPDATED_STOCK, "stock.in=" + UPDATED_STOCK);
    }

    @Test
    @Transactional
    void getAllProductsByStockIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock is not null
        defaultProductFiltering("stock.specified=true", "stock.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByStockIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock is greater than or equal to
        defaultProductFiltering("stock.greaterThanOrEqual=" + DEFAULT_STOCK, "stock.greaterThanOrEqual=" + UPDATED_STOCK);
    }

    @Test
    @Transactional
    void getAllProductsByStockIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock is less than or equal to
        defaultProductFiltering("stock.lessThanOrEqual=" + DEFAULT_STOCK, "stock.lessThanOrEqual=" + SMALLER_STOCK);
    }

    @Test
    @Transactional
    void getAllProductsByStockIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock is less than
        defaultProductFiltering("stock.lessThan=" + UPDATED_STOCK, "stock.lessThan=" + DEFAULT_STOCK);
    }

    @Test
    @Transactional
    void getAllProductsByStockIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where stock is greater than
        defaultProductFiltering("stock.greaterThan=" + SMALLER_STOCK, "stock.greaterThan=" + DEFAULT_STOCK);
    }

    @Test
    @Transactional
    void getAllProductsByClosesAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where closesAt equals to
        defaultProductFiltering("closesAt.equals=" + DEFAULT_CLOSES_AT, "closesAt.equals=" + UPDATED_CLOSES_AT);
    }

    @Test
    @Transactional
    void getAllProductsByClosesAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where closesAt in
        defaultProductFiltering("closesAt.in=" + DEFAULT_CLOSES_AT + "," + UPDATED_CLOSES_AT, "closesAt.in=" + UPDATED_CLOSES_AT);
    }

    @Test
    @Transactional
    void getAllProductsByClosesAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        // Get all the productList where closesAt is not null
        defaultProductFiltering("closesAt.specified=true", "closesAt.specified=false");
    }

    @Test
    @Transactional
    void getAllProductsByCategoryIsEqualToSomething() throws Exception {
        Category category;
        if (TestUtil.findAll(em, Category.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            category = CategoryResourceIT.createEntity();
        } else {
            category = TestUtil.findAll(em, Category.class).get(0);
        }
        em.persist(category);
        em.flush();
        product.setCategory(category);
        productRepository.saveAndFlush(product);
        Long categoryId = category.getId();
        // Get all the productList where category equals to categoryId
        defaultProductShouldBeFound("categoryId.equals=" + categoryId);

        // Get all the productList where category equals to (categoryId + 1)
        defaultProductShouldNotBeFound("categoryId.equals=" + (categoryId + 1));
    }

    @Test
    @Transactional
    void getAllProductsBySupplierIsEqualToSomething() throws Exception {
        SupplierProfile supplier;
        if (TestUtil.findAll(em, SupplierProfile.class).isEmpty()) {
            productRepository.saveAndFlush(product);
            supplier = SupplierProfileResourceIT.createEntity(em);
        } else {
            supplier = TestUtil.findAll(em, SupplierProfile.class).get(0);
        }
        em.persist(supplier);
        em.flush();
        product.setSupplier(supplier);
        productRepository.saveAndFlush(product);
        Long supplierId = supplier.getId();
        // Get all the productList where supplier equals to supplierId
        defaultProductShouldBeFound("supplierId.equals=" + supplierId);

        // Get all the productList where supplier equals to (supplierId + 1)
        defaultProductShouldNotBeFound("supplierId.equals=" + (supplierId + 1));
    }

    private void defaultProductFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultProductShouldBeFound(shouldBeFound);
        defaultProductShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultProductShouldBeFound(String filter) throws Exception {
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(product.getId().intValue())))
            .andExpect(jsonPath("$.[*].name").value(hasItem(DEFAULT_NAME)))
            .andExpect(jsonPath("$.[*].nameTe").value(hasItem(DEFAULT_NAME_TE)))
            .andExpect(jsonPath("$.[*].nameHi").value(hasItem(DEFAULT_NAME_HI)))
            .andExpect(jsonPath("$.[*].nameKn").value(hasItem(DEFAULT_NAME_KN)))
            .andExpect(jsonPath("$.[*].nameTa").value(hasItem(DEFAULT_NAME_TA)))
            .andExpect(jsonPath("$.[*].unit").value(hasItem(DEFAULT_UNIT.toString())))
            .andExpect(jsonPath("$.[*].regularPrice").value(hasItem(sameNumber(DEFAULT_REGULAR_PRICE))))
            .andExpect(jsonPath("$.[*].floorPrice").value(hasItem(sameNumber(DEFAULT_FLOOR_PRICE))))
            .andExpect(jsonPath("$.[*].gstRate").value(hasItem(sameNumber(DEFAULT_GST_RATE))))
            .andExpect(jsonPath("$.[*].hsnCode").value(hasItem(DEFAULT_HSN_CODE)))
            .andExpect(jsonPath("$.[*].imageKey").value(hasItem(DEFAULT_IMAGE_KEY)))
            .andExpect(jsonPath("$.[*].keywords").value(hasItem(DEFAULT_KEYWORDS)))
            .andExpect(jsonPath("$.[*].fresh").value(hasItem(DEFAULT_FRESH)))
            .andExpect(jsonPath("$.[*].active").value(hasItem(DEFAULT_ACTIVE)))
            .andExpect(jsonPath("$.[*].stock").value(hasItem(sameNumber(DEFAULT_STOCK))))
            .andExpect(jsonPath("$.[*].closesAt").value(hasItem(DEFAULT_CLOSES_AT.toString())));

        // Check, that the count call also returns 1
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultProductShouldNotBeFound(String filter) throws Exception {
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restProductMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingProduct() throws Exception {
        // Get the product
        restProductMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingProduct() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the product
        Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedProduct are not directly saved in db
        em.detach(updatedProduct);
        updatedProduct
            .name(UPDATED_NAME)
            .nameTe(UPDATED_NAME_TE)
            .nameHi(UPDATED_NAME_HI)
            .nameKn(UPDATED_NAME_KN)
            .nameTa(UPDATED_NAME_TA)
            .unit(UPDATED_UNIT)
            .regularPrice(UPDATED_REGULAR_PRICE)
            .floorPrice(UPDATED_FLOOR_PRICE)
            .gstRate(UPDATED_GST_RATE)
            .hsnCode(UPDATED_HSN_CODE)
            .imageKey(UPDATED_IMAGE_KEY)
            .keywords(UPDATED_KEYWORDS)
            .fresh(UPDATED_FRESH)
            .active(UPDATED_ACTIVE)
            .stock(UPDATED_STOCK)
            .closesAt(UPDATED_CLOSES_AT);
        ProductDTO productDTO = productMapper.toDto(updatedProduct);

        restProductMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO))
            )
            .andExpect(status().isOk());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedProductToMatchAllProperties(updatedProduct);
    }

    @Test
    @Transactional
    void putNonExistingProduct() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        product.setId(longCount.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                put(ENTITY_API_URL_ID, productDTO.getId()).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchProduct() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        product.setId(longCount.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamProduct() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        product.setId(longCount.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateProductWithPatch() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the product using partial update
        Product partialUpdatedProduct = new Product();
        partialUpdatedProduct.setId(product.getId());

        partialUpdatedProduct
            .name(UPDATED_NAME)
            .nameTe(UPDATED_NAME_TE)
            .nameTa(UPDATED_NAME_TA)
            .unit(UPDATED_UNIT)
            .regularPrice(UPDATED_REGULAR_PRICE)
            .floorPrice(UPDATED_FLOOR_PRICE)
            .imageKey(UPDATED_IMAGE_KEY)
            .active(UPDATED_ACTIVE);

        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProduct.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProduct))
            )
            .andExpect(status().isOk());

        // Validate the Product in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProductUpdatableFieldsEquals(createUpdateProxyForBean(partialUpdatedProduct, product), getPersistedProduct(product));
    }

    @Test
    @Transactional
    void fullUpdateProductWithPatch() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the product using partial update
        Product partialUpdatedProduct = new Product();
        partialUpdatedProduct.setId(product.getId());

        partialUpdatedProduct
            .name(UPDATED_NAME)
            .nameTe(UPDATED_NAME_TE)
            .nameHi(UPDATED_NAME_HI)
            .nameKn(UPDATED_NAME_KN)
            .nameTa(UPDATED_NAME_TA)
            .unit(UPDATED_UNIT)
            .regularPrice(UPDATED_REGULAR_PRICE)
            .floorPrice(UPDATED_FLOOR_PRICE)
            .gstRate(UPDATED_GST_RATE)
            .hsnCode(UPDATED_HSN_CODE)
            .imageKey(UPDATED_IMAGE_KEY)
            .keywords(UPDATED_KEYWORDS)
            .fresh(UPDATED_FRESH)
            .active(UPDATED_ACTIVE)
            .stock(UPDATED_STOCK)
            .closesAt(UPDATED_CLOSES_AT);

        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedProduct.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedProduct))
            )
            .andExpect(status().isOk());

        // Validate the Product in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertProductUpdatableFieldsEquals(partialUpdatedProduct, getPersistedProduct(partialUpdatedProduct));
    }

    @Test
    @Transactional
    void patchNonExistingProduct() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        product.setId(longCount.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, productDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchProduct() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        product.setId(longCount.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(productDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamProduct() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        product.setId(longCount.incrementAndGet());

        // Create the Product
        ProductDTO productDTO = productMapper.toDto(product);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restProductMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(productDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the Product in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteProduct() throws Exception {
        // Initialize the database
        insertedProduct = productRepository.saveAndFlush(product);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the product
        restProductMockMvc
            .perform(delete(ENTITY_API_URL_ID, product.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return productRepository.count();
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

    protected Product getPersistedProduct(Product product) {
        return productRepository.findById(product.getId()).orElseThrow();
    }

    protected void assertPersistedProductToMatchAllProperties(Product expectedProduct) {
        assertProductAllPropertiesEquals(expectedProduct, getPersistedProduct(expectedProduct));
    }

    protected void assertPersistedProductToMatchUpdatableProperties(Product expectedProduct) {
        assertProductAllUpdatablePropertiesEquals(expectedProduct, getPersistedProduct(expectedProduct));
    }
}
