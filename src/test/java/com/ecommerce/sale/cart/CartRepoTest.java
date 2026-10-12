package com.ecommerce.sale.cart;

import static org.assertj.core.api.Assertions.assertThat;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.config.RedisDbConfig;
import io.hypersistence.tsid.TSID;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.redis.test.autoconfigure.DataRedisTest;
import org.springframework.context.annotation.Import;


@TestInstance(Lifecycle.PER_CLASS)
@DataRedisTest
@Import({RedisDbConfig.class,TestContainerConfiguration.class})
class CartRepoTest {

    @Autowired
    private CartRepository cartRepository;


    @BeforeAll
    void loadData() {

        var data = List.of(
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L , UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L),
                new Cart(TSID.Factory.getTsid().toLong(), 354948654643L, 54496443449L, UUID.randomUUID(), 2, Instant.now(), 3L)
        );

        cartRepository.saveAll(data);

    }

    @Test
    void activeReservationCountTest() {
        assertThat(cartRepository.countByFlashSaleId(354948654643L)).isEqualTo(9);
    }

}