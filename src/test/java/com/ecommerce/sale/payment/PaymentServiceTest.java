package com.ecommerce.sale.payment;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

import com.ecommerce.sale.payment.events.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;


@RestClientTest(PaymentClient.class)
class PaymentServiceTest {

    @Autowired
    private PaymentClient paymentApi;

    @Test
    void testPaymentApi() {

        var paymentRequest = new PaymentApiRequest(
                UUID.randomUUID().toString(),
                UUID.randomUUID(),
                6549464894149893L,
                65494648941556093L,
                BigDecimal.valueOf(5000),
                Instant.now()
        );

        var paymentResponse = paymentApi.callPaymentApi(paymentRequest);

        assertThat(paymentResponse.orderId()).isEqualTo(6549464894149893L);
        assertThat(paymentResponse.status()).isEqualTo(PaymentStatus.SUCCESSFUL);

    }
}