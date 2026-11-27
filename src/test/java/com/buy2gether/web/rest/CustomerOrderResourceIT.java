package com.buy2gether.web.rest;

import static com.buy2gether.domain.CustomerOrderAsserts.*;
import static com.buy2gether.web.rest.TestUtil.createUpdateProxyForBean;
import static com.buy2gether.web.rest.TestUtil.sameNumber;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.buy2gether.IntegrationTest;
import com.buy2gether.domain.CustomerOrder;
import com.buy2gether.domain.Society;
import com.buy2gether.domain.User;
import com.buy2gether.domain.enumeration.OrderStatus;
import com.buy2gether.domain.enumeration.PaymentStatus;
import com.buy2gether.repository.CustomerOrderRepository;
import com.buy2gether.repository.UserRepository;
import com.buy2gether.service.CustomerOrderService;
import com.buy2gether.service.dto.CustomerOrderDTO;
import com.buy2gether.service.mapper.CustomerOrderMapper;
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
 * Integration tests for the {@link CustomerOrderResource} REST controller.
 */
@IntegrationTest
@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc
@WithMockUser
class CustomerOrderResourceIT {

    private static final String DEFAULT_ORDER_CODE = "AAAAAAAAAA";
    private static final String UPDATED_ORDER_CODE = "BBBBBBBBBB";

    private static final BigDecimal DEFAULT_SUBTOTAL = new BigDecimal(1);
    private static final BigDecimal UPDATED_SUBTOTAL = new BigDecimal(2);
    private static final BigDecimal SMALLER_SUBTOTAL = new BigDecimal(1 - 1);

    private static final BigDecimal DEFAULT_DELIVERY_FEE = new BigDecimal(1);
    private static final BigDecimal UPDATED_DELIVERY_FEE = new BigDecimal(2);
    private static final BigDecimal SMALLER_DELIVERY_FEE = new BigDecimal(1 - 1);

    private static final BigDecimal DEFAULT_GST_AMOUNT = new BigDecimal(1);
    private static final BigDecimal UPDATED_GST_AMOUNT = new BigDecimal(2);
    private static final BigDecimal SMALLER_GST_AMOUNT = new BigDecimal(1 - 1);

    private static final BigDecimal DEFAULT_TOTAL = new BigDecimal(1);
    private static final BigDecimal UPDATED_TOTAL = new BigDecimal(2);
    private static final BigDecimal SMALLER_TOTAL = new BigDecimal(1 - 1);

    private static final BigDecimal DEFAULT_SAVINGS = new BigDecimal(1);
    private static final BigDecimal UPDATED_SAVINGS = new BigDecimal(2);
    private static final BigDecimal SMALLER_SAVINGS = new BigDecimal(1 - 1);

    private static final OrderStatus DEFAULT_STATUS = OrderStatus.PLACED;
    private static final OrderStatus UPDATED_STATUS = OrderStatus.PACKED;

    private static final PaymentStatus DEFAULT_PAYMENT_STATUS = PaymentStatus.PENDING;
    private static final PaymentStatus UPDATED_PAYMENT_STATUS = PaymentStatus.PAID;

    private static final String DEFAULT_PAYMENT_REF = "AAAAAAAAAA";
    private static final String UPDATED_PAYMENT_REF = "BBBBBBBBBB";

    private static final String DEFAULT_SLOT = "AAAAAAAAAA";
    private static final String UPDATED_SLOT = "BBBBBBBBBB";

    private static final Instant DEFAULT_PLACED_AT = Instant.ofEpochMilli(0L);
    private static final Instant UPDATED_PLACED_AT = Instant.now().truncatedTo(ChronoUnit.MILLIS);

    private static final String ENTITY_API_URL = "/api/customer-orders";
    private static final String ENTITY_API_URL_ID = ENTITY_API_URL + "/{id}";

    private static Random random = new Random();
    private static AtomicLong longCount = new AtomicLong(random.nextInt() + (2 * Integer.MAX_VALUE));

    @Autowired
    private ObjectMapper om;

    @Autowired
    private CustomerOrderRepository customerOrderRepository;

    @Autowired
    private UserRepository userRepository;

    @Mock
    private CustomerOrderRepository customerOrderRepositoryMock;

    @Autowired
    private CustomerOrderMapper customerOrderMapper;

    @Mock
    private CustomerOrderService customerOrderServiceMock;

    @Autowired
    private EntityManager em;

    @Autowired
    private MockMvc restCustomerOrderMockMvc;

    private CustomerOrder customerOrder;

    private CustomerOrder insertedCustomerOrder;

    /**
     * Create an entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CustomerOrder createEntity(EntityManager em) {
        CustomerOrder customerOrder = new CustomerOrder()
            .orderCode(DEFAULT_ORDER_CODE)
            .subtotal(DEFAULT_SUBTOTAL)
            .deliveryFee(DEFAULT_DELIVERY_FEE)
            .gstAmount(DEFAULT_GST_AMOUNT)
            .total(DEFAULT_TOTAL)
            .savings(DEFAULT_SAVINGS)
            .status(DEFAULT_STATUS)
            .paymentStatus(DEFAULT_PAYMENT_STATUS)
            .paymentRef(DEFAULT_PAYMENT_REF)
            .slot(DEFAULT_SLOT)
            .placedAt(DEFAULT_PLACED_AT);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        customerOrder.setUser(user);
        return customerOrder;
    }

    /**
     * Create an updated entity for this test.
     *
     * This is a static method, as tests for other entities might also need it,
     * if they test an entity which requires the current entity.
     */
    public static CustomerOrder createUpdatedEntity(EntityManager em) {
        CustomerOrder updatedCustomerOrder = new CustomerOrder()
            .orderCode(UPDATED_ORDER_CODE)
            .subtotal(UPDATED_SUBTOTAL)
            .deliveryFee(UPDATED_DELIVERY_FEE)
            .gstAmount(UPDATED_GST_AMOUNT)
            .total(UPDATED_TOTAL)
            .savings(UPDATED_SAVINGS)
            .status(UPDATED_STATUS)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .paymentRef(UPDATED_PAYMENT_REF)
            .slot(UPDATED_SLOT)
            .placedAt(UPDATED_PLACED_AT);
        // Add required entity
        User user = UserResourceIT.createEntity();
        em.persist(user);
        em.flush();
        updatedCustomerOrder.setUser(user);
        return updatedCustomerOrder;
    }

    @BeforeEach
    void initTest() {
        customerOrder = createEntity(em);
    }

    @AfterEach
    void cleanup() {
        if (insertedCustomerOrder != null) {
            customerOrderRepository.delete(insertedCustomerOrder);
            insertedCustomerOrder = null;
        }
    }

    @Test
    @Transactional
    void createCustomerOrder() throws Exception {
        long databaseSizeBeforeCreate = getRepositoryCount();
        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);
        var returnedCustomerOrderDTO = om.readValue(
            restCustomerOrderMockMvc
                .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            CustomerOrderDTO.class
        );

        // Validate the CustomerOrder in the database
        assertIncrementedRepositoryCount(databaseSizeBeforeCreate);
        var returnedCustomerOrder = customerOrderMapper.toEntity(returnedCustomerOrderDTO);
        assertCustomerOrderUpdatableFieldsEquals(returnedCustomerOrder, getPersistedCustomerOrder(returnedCustomerOrder));

        insertedCustomerOrder = returnedCustomerOrder;
    }

    @Test
    @Transactional
    void createCustomerOrderWithExistingId() throws Exception {
        // Create the CustomerOrder with an existing ID
        customerOrder.setId(1L);
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        long databaseSizeBeforeCreate = getRepositoryCount();

        // An entity with an existing ID cannot be created, so this API call must fail
        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeCreate);
    }

    @Test
    @Transactional
    void checkOrderCodeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setOrderCode(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkSubtotalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setSubtotal(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkDeliveryFeeIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setDeliveryFee(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkTotalIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setTotal(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setStatus(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPaymentStatusIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setPaymentStatus(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void checkPlacedAtIsRequired() throws Exception {
        long databaseSizeBeforeTest = getRepositoryCount();
        // set the field null
        customerOrder.setPlacedAt(null);

        // Create the CustomerOrder, which fails.
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        restCustomerOrderMockMvc
            .perform(post(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isBadRequest());

        assertSameRepositoryCount(databaseSizeBeforeTest);
    }

    @Test
    @Transactional
    void getAllCustomerOrders() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList
        restCustomerOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc"))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(customerOrder.getId().intValue())))
            .andExpect(jsonPath("$.[*].orderCode").value(hasItem(DEFAULT_ORDER_CODE)))
            .andExpect(jsonPath("$.[*].subtotal").value(hasItem(sameNumber(DEFAULT_SUBTOTAL))))
            .andExpect(jsonPath("$.[*].deliveryFee").value(hasItem(sameNumber(DEFAULT_DELIVERY_FEE))))
            .andExpect(jsonPath("$.[*].gstAmount").value(hasItem(sameNumber(DEFAULT_GST_AMOUNT))))
            .andExpect(jsonPath("$.[*].total").value(hasItem(sameNumber(DEFAULT_TOTAL))))
            .andExpect(jsonPath("$.[*].savings").value(hasItem(sameNumber(DEFAULT_SAVINGS))))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentStatus").value(hasItem(DEFAULT_PAYMENT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentRef").value(hasItem(DEFAULT_PAYMENT_REF)))
            .andExpect(jsonPath("$.[*].slot").value(hasItem(DEFAULT_SLOT)))
            .andExpect(jsonPath("$.[*].placedAt").value(hasItem(DEFAULT_PLACED_AT.toString())));
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCustomerOrdersWithEagerRelationshipsIsEnabled() throws Exception {
        when(customerOrderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCustomerOrderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=true")).andExpect(status().isOk());

        verify(customerOrderServiceMock, times(1)).findAllWithEagerRelationships(any());
    }

    @SuppressWarnings({ "unchecked" })
    void getAllCustomerOrdersWithEagerRelationshipsIsNotEnabled() throws Exception {
        when(customerOrderServiceMock.findAllWithEagerRelationships(any())).thenReturn(new PageImpl(new ArrayList<>()));

        restCustomerOrderMockMvc.perform(get(ENTITY_API_URL + "?eagerload=false")).andExpect(status().isOk());
        verify(customerOrderRepositoryMock, times(1)).findAll(any(Pageable.class));
    }

    @Test
    @Transactional
    void getCustomerOrder() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get the customerOrder
        restCustomerOrderMockMvc
            .perform(get(ENTITY_API_URL_ID, customerOrder.getId()))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.id").value(customerOrder.getId().intValue()))
            .andExpect(jsonPath("$.orderCode").value(DEFAULT_ORDER_CODE))
            .andExpect(jsonPath("$.subtotal").value(sameNumber(DEFAULT_SUBTOTAL)))
            .andExpect(jsonPath("$.deliveryFee").value(sameNumber(DEFAULT_DELIVERY_FEE)))
            .andExpect(jsonPath("$.gstAmount").value(sameNumber(DEFAULT_GST_AMOUNT)))
            .andExpect(jsonPath("$.total").value(sameNumber(DEFAULT_TOTAL)))
            .andExpect(jsonPath("$.savings").value(sameNumber(DEFAULT_SAVINGS)))
            .andExpect(jsonPath("$.status").value(DEFAULT_STATUS.toString()))
            .andExpect(jsonPath("$.paymentStatus").value(DEFAULT_PAYMENT_STATUS.toString()))
            .andExpect(jsonPath("$.paymentRef").value(DEFAULT_PAYMENT_REF))
            .andExpect(jsonPath("$.slot").value(DEFAULT_SLOT))
            .andExpect(jsonPath("$.placedAt").value(DEFAULT_PLACED_AT.toString()));
    }

    @Test
    @Transactional
    void getCustomerOrdersByIdFiltering() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        Long id = customerOrder.getId();

        defaultCustomerOrderFiltering("id.equals=" + id, "id.notEquals=" + id);

        defaultCustomerOrderFiltering("id.greaterThanOrEqual=" + id, "id.greaterThan=" + id);

        defaultCustomerOrderFiltering("id.lessThanOrEqual=" + id, "id.lessThan=" + id);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByOrderCodeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where orderCode equals to
        defaultCustomerOrderFiltering("orderCode.equals=" + DEFAULT_ORDER_CODE, "orderCode.equals=" + UPDATED_ORDER_CODE);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByOrderCodeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where orderCode in
        defaultCustomerOrderFiltering(
            "orderCode.in=" + DEFAULT_ORDER_CODE + "," + UPDATED_ORDER_CODE,
            "orderCode.in=" + UPDATED_ORDER_CODE
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByOrderCodeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where orderCode is not null
        defaultCustomerOrderFiltering("orderCode.specified=true", "orderCode.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByOrderCodeContainsSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where orderCode contains
        defaultCustomerOrderFiltering("orderCode.contains=" + DEFAULT_ORDER_CODE, "orderCode.contains=" + UPDATED_ORDER_CODE);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByOrderCodeNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where orderCode does not contain
        defaultCustomerOrderFiltering("orderCode.doesNotContain=" + UPDATED_ORDER_CODE, "orderCode.doesNotContain=" + DEFAULT_ORDER_CODE);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal equals to
        defaultCustomerOrderFiltering("subtotal.equals=" + DEFAULT_SUBTOTAL, "subtotal.equals=" + UPDATED_SUBTOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal in
        defaultCustomerOrderFiltering("subtotal.in=" + DEFAULT_SUBTOTAL + "," + UPDATED_SUBTOTAL, "subtotal.in=" + UPDATED_SUBTOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal is not null
        defaultCustomerOrderFiltering("subtotal.specified=true", "subtotal.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal is greater than or equal to
        defaultCustomerOrderFiltering("subtotal.greaterThanOrEqual=" + DEFAULT_SUBTOTAL, "subtotal.greaterThanOrEqual=" + UPDATED_SUBTOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal is less than or equal to
        defaultCustomerOrderFiltering("subtotal.lessThanOrEqual=" + DEFAULT_SUBTOTAL, "subtotal.lessThanOrEqual=" + SMALLER_SUBTOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal is less than
        defaultCustomerOrderFiltering("subtotal.lessThan=" + UPDATED_SUBTOTAL, "subtotal.lessThan=" + DEFAULT_SUBTOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySubtotalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where subtotal is greater than
        defaultCustomerOrderFiltering("subtotal.greaterThan=" + SMALLER_SUBTOTAL, "subtotal.greaterThan=" + DEFAULT_SUBTOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee equals to
        defaultCustomerOrderFiltering("deliveryFee.equals=" + DEFAULT_DELIVERY_FEE, "deliveryFee.equals=" + UPDATED_DELIVERY_FEE);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee in
        defaultCustomerOrderFiltering(
            "deliveryFee.in=" + DEFAULT_DELIVERY_FEE + "," + UPDATED_DELIVERY_FEE,
            "deliveryFee.in=" + UPDATED_DELIVERY_FEE
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee is not null
        defaultCustomerOrderFiltering("deliveryFee.specified=true", "deliveryFee.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee is greater than or equal to
        defaultCustomerOrderFiltering(
            "deliveryFee.greaterThanOrEqual=" + DEFAULT_DELIVERY_FEE,
            "deliveryFee.greaterThanOrEqual=" + UPDATED_DELIVERY_FEE
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee is less than or equal to
        defaultCustomerOrderFiltering(
            "deliveryFee.lessThanOrEqual=" + DEFAULT_DELIVERY_FEE,
            "deliveryFee.lessThanOrEqual=" + SMALLER_DELIVERY_FEE
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee is less than
        defaultCustomerOrderFiltering("deliveryFee.lessThan=" + UPDATED_DELIVERY_FEE, "deliveryFee.lessThan=" + DEFAULT_DELIVERY_FEE);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByDeliveryFeeIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where deliveryFee is greater than
        defaultCustomerOrderFiltering("deliveryFee.greaterThan=" + SMALLER_DELIVERY_FEE, "deliveryFee.greaterThan=" + DEFAULT_DELIVERY_FEE);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount equals to
        defaultCustomerOrderFiltering("gstAmount.equals=" + DEFAULT_GST_AMOUNT, "gstAmount.equals=" + UPDATED_GST_AMOUNT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount in
        defaultCustomerOrderFiltering(
            "gstAmount.in=" + DEFAULT_GST_AMOUNT + "," + UPDATED_GST_AMOUNT,
            "gstAmount.in=" + UPDATED_GST_AMOUNT
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount is not null
        defaultCustomerOrderFiltering("gstAmount.specified=true", "gstAmount.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount is greater than or equal to
        defaultCustomerOrderFiltering(
            "gstAmount.greaterThanOrEqual=" + DEFAULT_GST_AMOUNT,
            "gstAmount.greaterThanOrEqual=" + UPDATED_GST_AMOUNT
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount is less than or equal to
        defaultCustomerOrderFiltering("gstAmount.lessThanOrEqual=" + DEFAULT_GST_AMOUNT, "gstAmount.lessThanOrEqual=" + SMALLER_GST_AMOUNT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount is less than
        defaultCustomerOrderFiltering("gstAmount.lessThan=" + UPDATED_GST_AMOUNT, "gstAmount.lessThan=" + DEFAULT_GST_AMOUNT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByGstAmountIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where gstAmount is greater than
        defaultCustomerOrderFiltering("gstAmount.greaterThan=" + SMALLER_GST_AMOUNT, "gstAmount.greaterThan=" + DEFAULT_GST_AMOUNT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total equals to
        defaultCustomerOrderFiltering("total.equals=" + DEFAULT_TOTAL, "total.equals=" + UPDATED_TOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total in
        defaultCustomerOrderFiltering("total.in=" + DEFAULT_TOTAL + "," + UPDATED_TOTAL, "total.in=" + UPDATED_TOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total is not null
        defaultCustomerOrderFiltering("total.specified=true", "total.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total is greater than or equal to
        defaultCustomerOrderFiltering("total.greaterThanOrEqual=" + DEFAULT_TOTAL, "total.greaterThanOrEqual=" + UPDATED_TOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total is less than or equal to
        defaultCustomerOrderFiltering("total.lessThanOrEqual=" + DEFAULT_TOTAL, "total.lessThanOrEqual=" + SMALLER_TOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total is less than
        defaultCustomerOrderFiltering("total.lessThan=" + UPDATED_TOTAL, "total.lessThan=" + DEFAULT_TOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByTotalIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where total is greater than
        defaultCustomerOrderFiltering("total.greaterThan=" + SMALLER_TOTAL, "total.greaterThan=" + DEFAULT_TOTAL);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings equals to
        defaultCustomerOrderFiltering("savings.equals=" + DEFAULT_SAVINGS, "savings.equals=" + UPDATED_SAVINGS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings in
        defaultCustomerOrderFiltering("savings.in=" + DEFAULT_SAVINGS + "," + UPDATED_SAVINGS, "savings.in=" + UPDATED_SAVINGS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings is not null
        defaultCustomerOrderFiltering("savings.specified=true", "savings.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsGreaterThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings is greater than or equal to
        defaultCustomerOrderFiltering("savings.greaterThanOrEqual=" + DEFAULT_SAVINGS, "savings.greaterThanOrEqual=" + UPDATED_SAVINGS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsLessThanOrEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings is less than or equal to
        defaultCustomerOrderFiltering("savings.lessThanOrEqual=" + DEFAULT_SAVINGS, "savings.lessThanOrEqual=" + SMALLER_SAVINGS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsLessThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings is less than
        defaultCustomerOrderFiltering("savings.lessThan=" + UPDATED_SAVINGS, "savings.lessThan=" + DEFAULT_SAVINGS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySavingsIsGreaterThanSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where savings is greater than
        defaultCustomerOrderFiltering("savings.greaterThan=" + SMALLER_SAVINGS, "savings.greaterThan=" + DEFAULT_SAVINGS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where status equals to
        defaultCustomerOrderFiltering("status.equals=" + DEFAULT_STATUS, "status.equals=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where status in
        defaultCustomerOrderFiltering("status.in=" + DEFAULT_STATUS + "," + UPDATED_STATUS, "status.in=" + UPDATED_STATUS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where status is not null
        defaultCustomerOrderFiltering("status.specified=true", "status.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentStatusIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentStatus equals to
        defaultCustomerOrderFiltering("paymentStatus.equals=" + DEFAULT_PAYMENT_STATUS, "paymentStatus.equals=" + UPDATED_PAYMENT_STATUS);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentStatusIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentStatus in
        defaultCustomerOrderFiltering(
            "paymentStatus.in=" + DEFAULT_PAYMENT_STATUS + "," + UPDATED_PAYMENT_STATUS,
            "paymentStatus.in=" + UPDATED_PAYMENT_STATUS
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentStatusIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentStatus is not null
        defaultCustomerOrderFiltering("paymentStatus.specified=true", "paymentStatus.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentRefIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentRef equals to
        defaultCustomerOrderFiltering("paymentRef.equals=" + DEFAULT_PAYMENT_REF, "paymentRef.equals=" + UPDATED_PAYMENT_REF);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentRefIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentRef in
        defaultCustomerOrderFiltering(
            "paymentRef.in=" + DEFAULT_PAYMENT_REF + "," + UPDATED_PAYMENT_REF,
            "paymentRef.in=" + UPDATED_PAYMENT_REF
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentRefIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentRef is not null
        defaultCustomerOrderFiltering("paymentRef.specified=true", "paymentRef.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentRefContainsSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentRef contains
        defaultCustomerOrderFiltering("paymentRef.contains=" + DEFAULT_PAYMENT_REF, "paymentRef.contains=" + UPDATED_PAYMENT_REF);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPaymentRefNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where paymentRef does not contain
        defaultCustomerOrderFiltering(
            "paymentRef.doesNotContain=" + UPDATED_PAYMENT_REF,
            "paymentRef.doesNotContain=" + DEFAULT_PAYMENT_REF
        );
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySlotIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where slot equals to
        defaultCustomerOrderFiltering("slot.equals=" + DEFAULT_SLOT, "slot.equals=" + UPDATED_SLOT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySlotIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where slot in
        defaultCustomerOrderFiltering("slot.in=" + DEFAULT_SLOT + "," + UPDATED_SLOT, "slot.in=" + UPDATED_SLOT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySlotIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where slot is not null
        defaultCustomerOrderFiltering("slot.specified=true", "slot.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySlotContainsSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where slot contains
        defaultCustomerOrderFiltering("slot.contains=" + DEFAULT_SLOT, "slot.contains=" + UPDATED_SLOT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySlotNotContainsSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where slot does not contain
        defaultCustomerOrderFiltering("slot.doesNotContain=" + UPDATED_SLOT, "slot.doesNotContain=" + DEFAULT_SLOT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPlacedAtIsEqualToSomething() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where placedAt equals to
        defaultCustomerOrderFiltering("placedAt.equals=" + DEFAULT_PLACED_AT, "placedAt.equals=" + UPDATED_PLACED_AT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPlacedAtIsInShouldWork() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where placedAt in
        defaultCustomerOrderFiltering("placedAt.in=" + DEFAULT_PLACED_AT + "," + UPDATED_PLACED_AT, "placedAt.in=" + UPDATED_PLACED_AT);
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByPlacedAtIsNullOrNotNull() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        // Get all the customerOrderList where placedAt is not null
        defaultCustomerOrderFiltering("placedAt.specified=true", "placedAt.specified=false");
    }

    @Test
    @Transactional
    void getAllCustomerOrdersByUserIsEqualToSomething() throws Exception {
        User user;
        if (TestUtil.findAll(em, User.class).isEmpty()) {
            customerOrderRepository.saveAndFlush(customerOrder);
            user = UserResourceIT.createEntity();
        } else {
            user = TestUtil.findAll(em, User.class).get(0);
        }
        em.persist(user);
        em.flush();
        customerOrder.setUser(user);
        customerOrderRepository.saveAndFlush(customerOrder);
        Long userId = user.getId();
        // Get all the customerOrderList where user equals to userId
        defaultCustomerOrderShouldBeFound("userId.equals=" + userId);

        // Get all the customerOrderList where user equals to (userId + 1)
        defaultCustomerOrderShouldNotBeFound("userId.equals=" + (userId + 1));
    }

    @Test
    @Transactional
    void getAllCustomerOrdersBySocietyIsEqualToSomething() throws Exception {
        Society society;
        if (TestUtil.findAll(em, Society.class).isEmpty()) {
            customerOrderRepository.saveAndFlush(customerOrder);
            society = SocietyResourceIT.createEntity();
        } else {
            society = TestUtil.findAll(em, Society.class).get(0);
        }
        em.persist(society);
        em.flush();
        customerOrder.setSociety(society);
        customerOrderRepository.saveAndFlush(customerOrder);
        Long societyId = society.getId();
        // Get all the customerOrderList where society equals to societyId
        defaultCustomerOrderShouldBeFound("societyId.equals=" + societyId);

        // Get all the customerOrderList where society equals to (societyId + 1)
        defaultCustomerOrderShouldNotBeFound("societyId.equals=" + (societyId + 1));
    }

    private void defaultCustomerOrderFiltering(String shouldBeFound, String shouldNotBeFound) throws Exception {
        defaultCustomerOrderShouldBeFound(shouldBeFound);
        defaultCustomerOrderShouldNotBeFound(shouldNotBeFound);
    }

    /**
     * Executes the search, and checks that the default entity is returned.
     */
    private void defaultCustomerOrderShouldBeFound(String filter) throws Exception {
        restCustomerOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$.[*].id").value(hasItem(customerOrder.getId().intValue())))
            .andExpect(jsonPath("$.[*].orderCode").value(hasItem(DEFAULT_ORDER_CODE)))
            .andExpect(jsonPath("$.[*].subtotal").value(hasItem(sameNumber(DEFAULT_SUBTOTAL))))
            .andExpect(jsonPath("$.[*].deliveryFee").value(hasItem(sameNumber(DEFAULT_DELIVERY_FEE))))
            .andExpect(jsonPath("$.[*].gstAmount").value(hasItem(sameNumber(DEFAULT_GST_AMOUNT))))
            .andExpect(jsonPath("$.[*].total").value(hasItem(sameNumber(DEFAULT_TOTAL))))
            .andExpect(jsonPath("$.[*].savings").value(hasItem(sameNumber(DEFAULT_SAVINGS))))
            .andExpect(jsonPath("$.[*].status").value(hasItem(DEFAULT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentStatus").value(hasItem(DEFAULT_PAYMENT_STATUS.toString())))
            .andExpect(jsonPath("$.[*].paymentRef").value(hasItem(DEFAULT_PAYMENT_REF)))
            .andExpect(jsonPath("$.[*].slot").value(hasItem(DEFAULT_SLOT)))
            .andExpect(jsonPath("$.[*].placedAt").value(hasItem(DEFAULT_PLACED_AT.toString())));

        // Check, that the count call also returns 1
        restCustomerOrderMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("1"));
    }

    /**
     * Executes the search, and checks that the default entity is not returned.
     */
    private void defaultCustomerOrderShouldNotBeFound(String filter) throws Exception {
        restCustomerOrderMockMvc
            .perform(get(ENTITY_API_URL + "?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$").isEmpty());

        // Check, that the count call also returns 0
        restCustomerOrderMockMvc
            .perform(get(ENTITY_API_URL + "/count?sort=id,desc&" + filter))
            .andExpect(status().isOk())
            .andExpect(content().contentType(MediaType.APPLICATION_JSON_VALUE))
            .andExpect(content().string("0"));
    }

    @Test
    @Transactional
    void getNonExistingCustomerOrder() throws Exception {
        // Get the customerOrder
        restCustomerOrderMockMvc.perform(get(ENTITY_API_URL_ID, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    @Test
    @Transactional
    void putExistingCustomerOrder() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the customerOrder
        CustomerOrder updatedCustomerOrder = customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
        // Disconnect from session so that the updates on updatedCustomerOrder are not directly saved in db
        em.detach(updatedCustomerOrder);
        updatedCustomerOrder
            .orderCode(UPDATED_ORDER_CODE)
            .subtotal(UPDATED_SUBTOTAL)
            .deliveryFee(UPDATED_DELIVERY_FEE)
            .gstAmount(UPDATED_GST_AMOUNT)
            .total(UPDATED_TOTAL)
            .savings(UPDATED_SAVINGS)
            .status(UPDATED_STATUS)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .paymentRef(UPDATED_PAYMENT_REF)
            .slot(UPDATED_SLOT)
            .placedAt(UPDATED_PLACED_AT);
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(updatedCustomerOrder);

        restCustomerOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, customerOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(customerOrderDTO))
            )
            .andExpect(status().isOk());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertPersistedCustomerOrderToMatchAllProperties(updatedCustomerOrder);
    }

    @Test
    @Transactional
    void putNonExistingCustomerOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        customerOrder.setId(longCount.incrementAndGet());

        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCustomerOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, customerOrderDTO.getId())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(customerOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithIdMismatchCustomerOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        customerOrder.setId(longCount.incrementAndGet());

        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCustomerOrderMockMvc
            .perform(
                put(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(om.writeValueAsBytes(customerOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void putWithMissingIdPathParamCustomerOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        customerOrder.setId(longCount.incrementAndGet());

        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCustomerOrderMockMvc
            .perform(put(ENTITY_API_URL).contentType(MediaType.APPLICATION_JSON).content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void partialUpdateCustomerOrderWithPatch() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the customerOrder using partial update
        CustomerOrder partialUpdatedCustomerOrder = new CustomerOrder();
        partialUpdatedCustomerOrder.setId(customerOrder.getId());

        partialUpdatedCustomerOrder
            .orderCode(UPDATED_ORDER_CODE)
            .deliveryFee(UPDATED_DELIVERY_FEE)
            .gstAmount(UPDATED_GST_AMOUNT)
            .total(UPDATED_TOTAL)
            .savings(UPDATED_SAVINGS)
            .placedAt(UPDATED_PLACED_AT);

        restCustomerOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCustomerOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCustomerOrder))
            )
            .andExpect(status().isOk());

        // Validate the CustomerOrder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCustomerOrderUpdatableFieldsEquals(
            createUpdateProxyForBean(partialUpdatedCustomerOrder, customerOrder),
            getPersistedCustomerOrder(customerOrder)
        );
    }

    @Test
    @Transactional
    void fullUpdateCustomerOrderWithPatch() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        long databaseSizeBeforeUpdate = getRepositoryCount();

        // Update the customerOrder using partial update
        CustomerOrder partialUpdatedCustomerOrder = new CustomerOrder();
        partialUpdatedCustomerOrder.setId(customerOrder.getId());

        partialUpdatedCustomerOrder
            .orderCode(UPDATED_ORDER_CODE)
            .subtotal(UPDATED_SUBTOTAL)
            .deliveryFee(UPDATED_DELIVERY_FEE)
            .gstAmount(UPDATED_GST_AMOUNT)
            .total(UPDATED_TOTAL)
            .savings(UPDATED_SAVINGS)
            .status(UPDATED_STATUS)
            .paymentStatus(UPDATED_PAYMENT_STATUS)
            .paymentRef(UPDATED_PAYMENT_REF)
            .slot(UPDATED_SLOT)
            .placedAt(UPDATED_PLACED_AT);

        restCustomerOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, partialUpdatedCustomerOrder.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(partialUpdatedCustomerOrder))
            )
            .andExpect(status().isOk());

        // Validate the CustomerOrder in the database

        assertSameRepositoryCount(databaseSizeBeforeUpdate);
        assertCustomerOrderUpdatableFieldsEquals(partialUpdatedCustomerOrder, getPersistedCustomerOrder(partialUpdatedCustomerOrder));
    }

    @Test
    @Transactional
    void patchNonExistingCustomerOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        customerOrder.setId(longCount.incrementAndGet());

        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        // If the entity doesn't have an ID, it will throw BadRequestAlertException
        restCustomerOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, customerOrderDTO.getId())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(customerOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithIdMismatchCustomerOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        customerOrder.setId(longCount.incrementAndGet());

        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCustomerOrderMockMvc
            .perform(
                patch(ENTITY_API_URL_ID, longCount.incrementAndGet())
                    .contentType("application/merge-patch+json")
                    .content(om.writeValueAsBytes(customerOrderDTO))
            )
            .andExpect(status().isBadRequest());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void patchWithMissingIdPathParamCustomerOrder() throws Exception {
        long databaseSizeBeforeUpdate = getRepositoryCount();
        customerOrder.setId(longCount.incrementAndGet());

        // Create the CustomerOrder
        CustomerOrderDTO customerOrderDTO = customerOrderMapper.toDto(customerOrder);

        // If url ID doesn't match entity ID, it will throw BadRequestAlertException
        restCustomerOrderMockMvc
            .perform(patch(ENTITY_API_URL).contentType("application/merge-patch+json").content(om.writeValueAsBytes(customerOrderDTO)))
            .andExpect(status().isMethodNotAllowed());

        // Validate the CustomerOrder in the database
        assertSameRepositoryCount(databaseSizeBeforeUpdate);
    }

    @Test
    @Transactional
    void deleteCustomerOrder() throws Exception {
        // Initialize the database
        insertedCustomerOrder = customerOrderRepository.saveAndFlush(customerOrder);

        long databaseSizeBeforeDelete = getRepositoryCount();

        // Delete the customerOrder
        restCustomerOrderMockMvc
            .perform(delete(ENTITY_API_URL_ID, customerOrder.getId()).accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isNoContent());

        // Validate the database contains one less item
        assertDecrementedRepositoryCount(databaseSizeBeforeDelete);
    }

    protected long getRepositoryCount() {
        return customerOrderRepository.count();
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

    protected CustomerOrder getPersistedCustomerOrder(CustomerOrder customerOrder) {
        return customerOrderRepository.findById(customerOrder.getId()).orElseThrow();
    }

    protected void assertPersistedCustomerOrderToMatchAllProperties(CustomerOrder expectedCustomerOrder) {
        assertCustomerOrderAllPropertiesEquals(expectedCustomerOrder, getPersistedCustomerOrder(expectedCustomerOrder));
    }

    protected void assertPersistedCustomerOrderToMatchUpdatableProperties(CustomerOrder expectedCustomerOrder) {
        assertCustomerOrderAllUpdatablePropertiesEquals(expectedCustomerOrder, getPersistedCustomerOrder(expectedCustomerOrder));
    }
}
