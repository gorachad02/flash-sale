package com.ecommerce.sale.flashSale;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.flashSale.domain.FlashSale;
import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import com.ecommerce.sale.flashSale.domain.FlashSaleId;
import com.ecommerce.sale.flashSale.domain.TimeWindow;
import com.ecommerce.sale.flashSale.dto.FlashSaleResponse;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Import;

@TestInstance(Lifecycle.PER_CLASS)
@Import(TestContainerConfiguration.class)
@SpringBootTest(value = "spring.profiles.default=dev")
class FlashSaleServiceTest {

    @Autowired
    private FlashSaleService flashSaleService;

    @Autowired
    private FlashSaleRepository flashSaleRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeAll
    void setupData(){
        LocalTime start = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        Instant now = Instant.now();
        FlashSale flashSale = new FlashSale(new FlashSaleId(6549464894149893L),
                                            new ProductSku(54648485156L),
                                            now,
                                            true,
                                            new TimeWindow(LocalDate.now(), start, start.plusMinutes(20)),
                                            new Quantity(200),
                                            FlashSaleStatus.SCHEDULED,
                                            new Quantity(2),
                                            new Money(BigDecimal.valueOf(200L)),
                                            now,
                                            null
        );

       flashSaleRepository.save(flashSale);
    }

    @Test
    void checkTimeAndLaunchFlashSale() {

        flashSaleService.checkTimeAndLaunchFlashSale();

        var updated = flashSaleRepository.findById(new FlashSaleId(6549464894149893L));

        assertThat(updated).isPresent();
        assertEquals(FlashSaleStatus.ACTIVE, updated.get().getStatus());
    }

    @Test
    void testResponseCache() throws InterruptedException {

        var flashSaleResponse = flashSaleService.viewFlashSale(6549464894149893L);

        TimeUnit.SECONDS.sleep(2);
        var flashSaleResponseCache = cacheManager.getCache("flash_sale_response")
                                       .get(flashSaleResponse.flashSaleId(), FlashSaleResponse.class);

        assertNotNull(flashSaleResponseCache);
        assertThat(flashSaleResponse).isEqualTo(flashSaleResponseCache);
    }

}