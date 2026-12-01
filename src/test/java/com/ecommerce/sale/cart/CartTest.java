package com.ecommerce.sale.cart;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.flashSale.api.FlashSaleSnap;
import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.inventory.api.InventoryApi;
import com.ecommerce.sale.inventory.api.InventorySnap;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;


@AutoConfigureMockMvc
@Import(TestContainerConfiguration.class)
@ApplicationModuleTest(extraIncludes = {"config", "common"})
public class CartTest {


    private static final long ACTIVE_ID = 741928365012345601L;
    private static final long ACTIVE_SKU = 5839201746L;

    private static final long SCHEDULED_ID    = 741928365012345603L;
    private static final long SCHEDULED_SKU   = 4168273950L;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private CartRepository cartRepository;

    @MockitoBean
    private InventoryApi inventoryApi;

    @MockitoBean
    private SaleApi saleApi;

    private final UUID user1 = UUID.randomUUID();
    private final UUID user2 = UUID.randomUUID();

    @BeforeEach
    void beforeAll() {

        when((saleApi.getSaleItemDetail(ACTIVE_ID))).thenReturn(new FlashSaleSnap(ACTIVE_ID,
                                                                                  true,
                                                                                  new ProductSku(ACTIVE_SKU),
                                                                                  new Money(new BigDecimal(300)),
                                                                                  new Quantity(800),
                                                                                  new Quantity(2)));

        when(inventoryApi.getInventorySnap(ACTIVE_ID)).thenReturn(new InventorySnap(824731928374651909L,
                                                                                    ACTIVE_ID,
                                                                                    new Quantity(800),
                                                                                    new Quantity(50)));

        when((saleApi.getSaleItemDetail(SCHEDULED_ID))).thenReturn(new FlashSaleSnap(SCHEDULED_ID,
                                                                                  false,
                                                                                  new ProductSku(SCHEDULED_SKU),
                                                                                  new Money(new BigDecimal(300)),
                                                                                  new Quantity(800),
                                                                                  new Quantity(2)));

        when(inventoryApi.getInventorySnap(SCHEDULED_ID)).thenReturn(new InventorySnap(824731928374651910L,
                                                                                    SCHEDULED_SKU,
                                                                                    new Quantity(800),
                                                                                    new Quantity(50)));

        var carts = List.of(
                new Cart(358924865563L, ACTIVE_ID, ACTIVE_SKU, user1, 2, Instant.now(), 3L),
                new Cart(358641285564L, ACTIVE_ID, ACTIVE_SKU, user2, 2, Instant.now(), 3L));

        cartRepository.saveAll(carts);


    }

    @AfterEach
    void tearDown() {
        cartRepository.deleteAll();

    }


    @Test
    void getCartTest() throws Exception {

        mockMvc.perform(get("/api/v1/cart/{cartId}", 358924865563L)
                                .with(jwt().jwt(jwt -> jwt.subject(user1.toString())))
                                .contentType(MediaType.APPLICATION_JSON))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.cartId").value(358924865563L))
               .andExpect(jsonPath("$.flashSaleId").value(ACTIVE_ID))
               .andExpect(jsonPath("$.productSku").value(ACTIVE_SKU))
               .andExpect(jsonPath("$.userId").value(user1.toString()))
               .andExpect(jsonPath("$.quantity").value(2));
    }

    @Test
    void addCart() throws Exception {

        var request = Map.of(
                "flashSaleId", ACTIVE_ID,
                "productSku", ACTIVE_SKU,
                "quantity", 2
        );

        var userId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/cart")
                                .with(jwt().jwt(jwt -> jwt.subject(userId)))
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.flashSaleId").value(ACTIVE_ID))
               .andExpect(jsonPath("$.productSku").value(ACTIVE_SKU))
               .andExpect(jsonPath("$.userId").value(userId))
               .andExpect(jsonPath("$.quantity").value(2));

    }

    @Test
    void checkCartLimit() throws Exception {
        var request = Map.of(
                "flashSaleId", ACTIVE_ID,
                "productSku", ACTIVE_SKU,
                "quantity", 3
        );

        var userId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/cart").with(jwt().jwt(jwt -> jwt.subject(userId)))
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isConflict())
               .andExpect(jsonPath("$.error").value("CART_LIMIT_EXCEEDED"));
    }

    @Test
    void addCartForNotLiveSale() throws Exception {

        var request = Map.of(
                "flashSaleId", SCHEDULED_ID,
                "productSku", SCHEDULED_SKU,
                "quantity", 2
        );

        var userId = UUID.randomUUID().toString();

        mockMvc.perform(post("/api/v1/cart").with(jwt().jwt(jwt -> jwt.subject(userId)))
                                            .contentType(MediaType.APPLICATION_JSON)
                                            .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
               .andExpect(jsonPath("$.message").value(
                       "Cannot create cart for incoming request. Reason flash sale is not live"));
    }

}