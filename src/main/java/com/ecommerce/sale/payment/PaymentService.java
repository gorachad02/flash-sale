package com.ecommerce.sale.payment;

import static com.ecommerce.sale.common.Validator.nullCheck;

import com.ecommerce.sale.common.UserContext;
import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.orders.api.OrderApi;
import com.ecommerce.sale.payment.events.PaymentEvent;
import java.time.Instant;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
class PaymentService {

    private final IdempotencyKeyManager keyManager;
    private final ApplicationEventPublisher eventPublisher;
    private final UserContext userContext;
    private final PaymentClient paymentApi;
    private final OrderApi orderApi;


    PaymentService(IdempotencyKeyManager keyManager, ApplicationEventPublisher eventPublisher, UserContext userContext,
            PaymentClient paymentApi, OrderApi orderApi) {
        this.keyManager = keyManager;
        this.eventPublisher = eventPublisher;
        this.userContext = userContext;
        this.paymentApi = paymentApi;
        this.orderApi = orderApi;
    }


    @Transactional
    public PaymentResponse handlePayment(PaymentRequest request) {

        var userId = userContext.getCurrentUserId();
        nullCheck("User id", userId);

        var paymentRequest = new PaymentApiRequest(keyManager.genAndSaveIdempotencyKey(userId, request.flashSaleId(), request.orderId()),
                                                   userId,
                                                   request.orderId(),
                                                   request.flashSaleId(),
                                                   orderApi.getOrderSnap(request.orderId(), new UserId(userId)).finalPrice().value(),
                                                   Instant.now());

        var paymentResponse = paymentApi.callPaymentApi(paymentRequest);

        eventPublisher.publishEvent(new PaymentEvent(request.flashSaleId(), request.orderId(), paymentResponse.status()));

        return paymentResponse;
    }


}
