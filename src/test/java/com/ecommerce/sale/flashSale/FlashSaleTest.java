package com.ecommerce.sale.flashSale;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.anonymous;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.flashSale.domain.FlashSale;
import com.ecommerce.sale.flashSale.domain.FlashSaleId;
import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import com.ecommerce.sale.flashSale.domain.TimeWindow;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;


@AutoConfigureMockMvc
@Import(TestContainerConfiguration.class)
@ApplicationModuleTest(extraIncludes = {"config", "common"})
class FlashSaleTest {

    private static final long SCHEDULED_ID    = 741928365012345603L;
    private static final long SCHEDULED_SKU   = 4168273950L;
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private FlashSaleRepository flashSaleRepository;

    @BeforeEach
    void beforeAll() {

        Instant timestamp = Instant.now().minus(2, ChronoUnit.DAYS);
        var saleTimeWindow = TimeWindow.create(
                LocalDate.now().plusDays(1),
                LocalTime.of(10,30,34),
                LocalTime.of(14,0,0));

        var scheduledUnpublishedSale = new FlashSale(new FlashSaleId(SCHEDULED_ID),
                                            new ProductSku(SCHEDULED_SKU),
                                            timestamp,
                                            false,
                                            saleTimeWindow,
                                            new Quantity(500),
                                            FlashSaleStatus.SCHEDULED,
                                            new Quantity(1),
                                            new Money(BigDecimal.valueOf(1200)),
                                            timestamp,
                                            null);

        flashSaleRepository.save(scheduledUnpublishedSale);
    }

    @AfterEach
    void tearDown() {
        flashSaleRepository.deleteAll();
    }

    @Test
    void getFlashSale() throws Exception {
        mockMvc.perform(get("/api/v1/flashsale/{id}", SCHEDULED_ID))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.flashSaleId").value(SCHEDULED_ID))
               .andExpect(jsonPath("$.productSku").value(SCHEDULED_SKU))
               .andExpect(jsonPath("$.status").value("SCHEDULED"))
               .andExpect(jsonPath("$.published").value(false))
               .andExpect(jsonPath("$.price").value(1200.00))
               .andExpect(jsonPath("$.date").value(LocalDate.now().plusDays(1).toString()))
               .andExpect(jsonPath("$.startTime").value("10:30:00"))
               .andExpect(jsonPath("$.endTime").value("14:00:00"))
               .andExpect(jsonPath("$.quantity").value(500))
               .andExpect(jsonPath("$.orderLimit").value(1));
    }

    @Test
    void createFlashSale() throws Exception {

        var saleDate = LocalDate.now().plusDays(2).toString();

        var request = Map.of(
                "productSku", "12345678009",
                "date",saleDate ,
                "startTime", "09:00:30",
                "endTime", "12:00:10",
                "amount", "99.99",
                "quantity", "800",
                "orderLimit", "2"
        );

        mockMvc.perform(post("/api/v1/flashsale").with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                                                 .contentType(MediaType.APPLICATION_JSON)
                                                 .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isCreated())
               .andExpect(jsonPath("$.productSku").value(12345678009L))
               .andExpect(jsonPath("$.status").value("SCHEDULED"))
               .andExpect(jsonPath("$.published").value(false))
               .andExpect(jsonPath("$.price").value(99.99))
               .andExpect(jsonPath("$.date").value(saleDate))
               .andExpect(jsonPath("$.startTime").value("09:00:00"))
               .andExpect(jsonPath("$.endTime").value("12:00:00"))
               .andExpect(jsonPath("$.quantity").value(800))
               .andExpect(jsonPath("$.orderLimit").value(2));
    }

    @Test
    void withAnonymous() throws Exception {
        var request = """
                      {
                         "quantity": 500
                      }
                      """;

        mockMvc.perform(put("/api/v1/flashsale/{flashSaleId}", SCHEDULED_ID)
                                .with(anonymous())
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request))
               .andExpect(status().isUnauthorized());
    }

    @Test
    void updateFlashSaleData() throws Exception {
        var saleDate = LocalDate.now().plusDays(2).toString();
        var request = Map.of(
                "date", saleDate,
                "startTime", "12:00:30",
                "endTime", "14:00:30",
                "pricePerUnit", "109.99",
                "quantity", "1000",
                "orderLimit", "5"
        );

        mockMvc.perform(put("/api/v1/flashsale/{flashSaleId}",
                            SCHEDULED_ID).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                                                           .contentType(MediaType.APPLICATION_JSON)
                                                           .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.flashSaleId").value(SCHEDULED_ID))
               .andExpect(jsonPath("$.date").value(saleDate))
               .andExpect(jsonPath("$.startTime").value("12:00:00"))
               .andExpect(jsonPath("$.endTime").value("14:00:00"))
               .andExpect(jsonPath("$.price").value(109.99))
               .andExpect(jsonPath("$.quantity").value(1000))
               .andExpect(jsonPath("$.orderLimit").value(5));

    }

    @Test
    void updateWithWrongTime() throws Exception {
        var request = Map.of(
                "date", LocalDate.now().plusDays(2),
                "startTime", "12:00:30",
                "endTime", "10:00:30",
                "pricePerUnit", "109.99",
                "quantity", "100",
                "orderLimit", "10"
        );

        mockMvc.perform(put("/api/v1/flashsale/{flashSaleId}",
                            SCHEDULED_ID).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN")))
                                                           .contentType(MediaType.APPLICATION_JSON)
                                                           .content(objectMapper.writeValueAsString(request)))
               .andExpect(status().isBadRequest())
               .andExpect(jsonPath("$.error").value("VALIDATION_FAILED"))
               .andExpect(jsonPath("$.message").value("Sale end time: 10:00 can not be before sale starting time: 12:00"));

    }


    @Test
    void publishFlashSale() throws Exception {
        mockMvc.perform(patch("/api/v1/flashsale/private/{id}",
                              SCHEDULED_ID).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
               .andExpect(status().isOk())
               .andExpect(jsonPath("$.published").value(true));
    }

    @Test
    void deleteFlashSale() throws Exception {

        mockMvc.perform(delete("/api/v1/flashsale/{id}",
                               SCHEDULED_ID).with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
               .andExpect(status().isNoContent());
    }

}
