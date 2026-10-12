package com.ecommerce.sale.flashSale;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import com.ecommerce.sale.flashSale.dto.FlashSaleResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@TestInstance(Lifecycle.PER_CLASS)
@WebMvcTest(FlashSaleController.class)
class FlashSaleControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FlashSaleService flashSaleService;

    @BeforeAll
    void before(){

        LocalTime now = LocalTime.now();
        FlashSaleResponse flashSale = new FlashSaleResponse(6549464894149893L,
                                                            54648485156L,
                                                            FlashSaleStatus.SCHEDULED,
                                                            true,
                                                            BigDecimal.valueOf(200L),
                                                            LocalDate.now(),
                                                            now,
                                                            now.plusMinutes(
                                                                    20),
                                                            2000,
                                                            1);


        when(flashSaleService.viewFlashSale(6549464894149893L)).thenReturn(flashSale);
    }


    @Test
    void catalogApi() throws Exception {
        this.mockMvc.perform(get("/api/v1/flashsale/6549464894149893")).andExpect(status().isOk());
    }
}