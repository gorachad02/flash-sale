package com.ecommerce.sale.orders;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.cart.api.CartApi;
import com.ecommerce.sale.cart.api.CartSnap;
import com.ecommerce.sale.cart.exceptions.CartExpiredException;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.orders.domain.Order;
import com.ecommerce.sale.orders.domain.OrderId;
import com.ecommerce.sale.orders.domain.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;

@AutoConfigureMockMvc
@Import(TestContainerConfiguration.class)
@ApplicationModuleTest(extraIncludes = {"config", "common"})
class OrderTest {

    private static final long ACTIVE_ID = 741928365012345601L;
    private static final long ACTIVE_SKU = 5839201746L;
    
    private final UUID userId = UUID.randomUUID();
    private final UUID userIdWithExpiredCart = UUID.randomUUID();

    @Autowired
    private MockMvc mockMvc;

    @MockitoSpyBean
    private OrderRepository orderRepository;

    @MockitoBean
    private SaleApi saleApi;

    @MockitoBean
    private CartApi cartApi;

    @BeforeEach
    void setUp() {
        when((saleApi.getProductPrice(ACTIVE_ID))).thenReturn(new Money(new BigDecimal(300)));
        when(cartApi.getBookingCart(ACTIVE_ID, new UserId(userId))).thenReturn(new CartSnap(new ProductSku(ACTIVE_SKU),
                                                                                            new UserId(userId),
                                                                                            new Quantity(2),
                                                                                            Instant.now()));
    }

    @Test
    void getOrder() throws Exception {

        var orderId = 824731928374651905L;
        var orderedAt = Instant.now();
        var order = new Order(new OrderId(orderId),
                              ACTIVE_ID,
                              new UserId(userId),
                              orderedAt,
                              OrderStatus.CONFIRMED,
                              new Quantity(1),
                              new Money(BigDecimal.valueOf(600)),
                              0L);

        when(orderRepository.findByIdAndUserId(new OrderId(orderId), new UserId(userId))).thenReturn(Optional.of(order));

        mockMvc.perform(get("/api/v1/order/{orderId}", orderId)
                                .with(jwt().jwt(jwt -> jwt.subject(userId.toString()))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.orderId").value(orderId))
               .andExpect(jsonPath("$.productId").value(ACTIVE_ID))
               .andExpect(jsonPath("$.userId").value(userId.toString()))
               .andExpect(jsonPath("$.quantity").value(1))
               .andExpect(jsonPath("$.orderedAt").value(orderedAt.toString()))
               .andExpect(jsonPath("$.finalPrice").value(600));

    }

    @Test
    void placeOrder() throws Exception {
        mockMvc.perform(post("/api/v1/order/{flashSaleId}", ACTIVE_ID)
                                .with(jwt().jwt(jwt -> jwt.subject(userId.toString()))))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.userId").value(userId.toString()))
               .andExpect(jsonPath("$.productId").value(ACTIVE_ID))
               .andExpect(jsonPath("$.quantity").value(2))
               .andExpect(jsonPath("$.finalPrice").value(600));
    }

    @Test
    void placeOrderForExpiredCart() throws Exception {

        when(cartApi.getBookingCart(ACTIVE_ID, new UserId(userIdWithExpiredCart))).thenThrow(CartExpiredException.class);

        mockMvc.perform(post("/api/v1/order/{flashSaleId}", ACTIVE_ID)
                                .with(jwt().jwt(jwt -> jwt.subject(userIdWithExpiredCart.toString()))))
               .andExpect(status().isConflict())
               .andExpect(jsonPath("$.error").value("CART_EXPIRED"))
               .andExpect(jsonPath("$.message").value("Cart expired"));

    }

}
