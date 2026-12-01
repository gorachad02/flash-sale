package com.ecommerce.sale.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.orders.domain.Order;
import com.ecommerce.sale.orders.domain.OrderId;
import com.ecommerce.sale.orders.domain.OrderStatus;
import com.ecommerce.sale.orders.dto.OrderResponse;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@Import(TestContainerConfiguration.class)
@TestInstance(Lifecycle.PER_CLASS)
@SpringBootTest
class OrderResponseCacheTest {

    @MockitoBean
    private OrderRepository orderRepository;

    @Autowired
    private OrderCacheManager orderCache;

    @Autowired
    private CacheManager cacheManager;

    private final OrderId orderId = OrderId.generate();
    private final UserId userId = new UserId(UUID.randomUUID());

    @BeforeAll
    void data() {

        var order = new Order(orderId,
                              65494648941556093L,
                              userId,
                              Instant.now(),
                              OrderStatus.CONFIRMED,
                              new Quantity(1),
                              new Money(BigDecimal.valueOf(25000)),
                              null);

        when(orderRepository.findByIdAndUserId(orderId, userId)).thenReturn(Optional.of(order));
    }


    @Test
    void cacheTest() throws InterruptedException {
        var orderResponse = orderCache.findByOrderIdAndUserId(orderId, userId).get();

        TimeUnit.SECONDS.sleep(2);

        var key = orderId.value() + ":" + userId.value();
        var cachedResponse = cacheManager.getCache("orderResponse").get(key, OrderResponse.class);

        assertThat(cachedResponse).isNotNull();
        assertThat(orderResponse).isEqualTo(cachedResponse);
    }

}