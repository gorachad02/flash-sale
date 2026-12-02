package com.ecommerce.sale.payment;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;

import com.ecommerce.sale.TestContainerConfiguration;
import com.ecommerce.sale.common.UserContext;
import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.orders.api.OrderApi;
import com.ecommerce.sale.orders.api.OrderSnap;
import com.ecommerce.sale.payment.events.PaymentEvent;
import com.ecommerce.sale.payment.events.PaymentStatus;
import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.modulith.test.ApplicationModuleTest;
import org.springframework.modulith.test.Scenario;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.shaded.com.fasterxml.jackson.databind.ObjectMapper;

@AutoConfigureMockMvc
@Import(TestContainerConfiguration.class)
@ApplicationModuleTest(extraIncludes = {"common", "config"})
class PaymentServiceTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrderApi orderApi;

    @MockitoBean
    private UserContext userContext;

    @Test
    void handlePayment(Scenario scenario) {

        long orderId = 1986698708586L;
        long flashSaleId = 194813383156L;
        var userId = UUID.randomUUID();

        when(orderApi.getOrderSnap(orderId, new UserId(userId)))
                .thenReturn(new OrderSnap(orderId,
                                          new UserId(userId),
                                          new Money(BigDecimal.valueOf(1200))));

        when(userContext.getCurrentUserId()).thenReturn(userId);

        var paymentRequest = Map.of(
                "orderId", orderId,
                "flashSaleId", flashSaleId
        );

        scenario.stimulate(() -> {
                    try {
                        mockMvc.perform(post("/api/v1/payment")
                                                .with(jwt().jwt(jwt -> jwt.subject(userId.toString())))
                                                .contentType(MediaType.APPLICATION_JSON)
                                                .content(objectMapper.writeValueAsString(paymentRequest)))
                               .andExpect(status().isCreated())
                               .andExpect(jsonPath("$.userId").value(userId.toString()))
                               .andExpect(jsonPath("$.orderId").value(orderId))
                               .andExpect(jsonPath("$.saleId").value(flashSaleId))
                               .andExpect(jsonPath("$.amount").value(1200.00))
                               .andExpect(jsonPath("$.status").value(PaymentStatus.SUCCESSFUL.name()));

                    } catch (Exception e) {
                        throw new RuntimeException(e);
                    }

                })
                .forEventOfType(PaymentEvent.class)
                .toArriveAndVerify(event -> assertThat(event).isNotNull()
                                                             .satisfies( event1 -> {
                                                                 assertThat(event1.orderId()).isEqualTo(orderId);
                                                                 assertThat(event1.flashSaleId()).isEqualTo(flashSaleId);
                                                                 assertThat(event1.status()).isEqualTo(PaymentStatus.SUCCESSFUL);
                                                             }

                ));

    }
}