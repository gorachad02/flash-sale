package com.ecommerce.sale.orders;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.orders.domain.Order;
import com.ecommerce.sale.orders.domain.OrderId;
import com.ecommerce.sale.orders.domain.OrderStatus;
import com.ecommerce.sale.orders.dto.OrderResponse;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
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

    @BeforeAll
    void data() {

        var order = new Order(new OrderId(6549464894149893L),
                              65494648941556093L,
                              new UserId("01a0bd8a-4df5-77e3-ba7f-b196da340e9f"),
                              Instant.now(),
                              OrderStatus.CONFIRMED,
                              new Quantity(1),
                              new Money(BigDecimal.valueOf(25000)),
                              null);

        when(orderRepository.findById(new OrderId(6549464894149893L))).thenReturn(Optional.of(order));
    }


    @Test
    void cacheTest() throws InterruptedException {
        var orderResponse = orderCache.findByOrderId(6549464894149893L).get();

        TimeUnit.SECONDS.sleep(2);
        var cachedResponse = cacheManager.getCache("orderResponse").get(6549464894149893L, OrderResponse.class);

        assertThat(cachedResponse).isNotNull();
        assertThat(orderResponse).isEqualTo(cachedResponse);
    }

}