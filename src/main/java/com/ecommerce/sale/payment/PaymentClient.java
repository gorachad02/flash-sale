package com.ecommerce.sale.payment;

import com.ecommerce.sale.payment.exceptions.PaymentException;
import java.net.http.HttpClient;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

@Component
class PaymentClient {

    private final String paymentGatewayUrl;
    private final RestClient restClient;

    PaymentClient(@Value("${payment.gateway.url}") String paymentGatewayUrl, RestClient.Builder builder) {
        this.paymentGatewayUrl = paymentGatewayUrl;
        this.restClient = builder.baseUrl(paymentGatewayUrl)
                                 .requestFactory(new JdkClientHttpRequestFactory(
                                         HttpClient.newBuilder().version(HttpClient.Version.HTTP_1_1).build()))
                                 .build();
    }

    @Nullable PaymentResponse callPaymentApi(PaymentApiRequest paymentRequest) {
        return restClient.post()
                         .uri("/payments")
                         .contentType(MediaType.APPLICATION_JSON)
                         .body(paymentRequest)
                         .retrieve()
                         .onStatus(HttpStatusCode::isError, ((request, response) -> {
                             throw new PaymentException("Payment failed with status code " + response.getStatusCode());
                         }))
                         .body(PaymentResponse.class);
    }

}
