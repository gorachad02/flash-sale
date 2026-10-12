package com.ecommerce.sale.orders;

import static com.ecommerce.sale.orders.OrderCacheManager.toOrderResponse;
import static com.ecommerce.sale.orders.domain.OrderNotFoundException.orderNotFound;

import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.orders.domain.Order;
import com.ecommerce.sale.orders.domain.OrderId;
import com.ecommerce.sale.orders.domain.events.OrderCancelledEvent;
import com.ecommerce.sale.orders.domain.events.OrderSuccessfulEvent;
import com.ecommerce.sale.orders.dto.OrderResponse;
import com.ecommerce.sale.orders.dto.OrderResult;
import com.ecommerce.sale.orders.dto.OrderResult.Accepted;
import com.ecommerce.sale.cart.api.CartApi;
import com.ecommerce.sale.common.events.PaymentFailureEvent;
import com.ecommerce.sale.common.events.PaymentStatus;
import com.ecommerce.sale.common.events.SuccessfulPaymentEvent;
import com.ecommerce.sale.common.vo.UserId;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.resilience.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private final OrderRepository orderRepository;
    private final OrderCacheManager cacheManager;
    private final SaleApi saleApi;
    private final CartApi cartApi;
    private final ApplicationEventPublisher eventPublisher;

    OrderService(OrderRepository OrderRepository, OrderCacheManager cacheManager, SaleApi saleApi, CartApi cartApi,
            ApplicationEventPublisher eventPublisher) {
        this.orderRepository = OrderRepository;
        this.cacheManager = cacheManager;
        this.saleApi = saleApi;
        this.cartApi = cartApi;
        this.eventPublisher = eventPublisher;
    }


    OrderResponse placeOrder(Long flashSaleId, UserId userId){
        var cartSnap = cartApi.getBookingCart(flashSaleId, userId);

        Order newOrder = Order.create(flashSaleId,
                                      userId,
                                      cartSnap.qty(),
                                      saleApi.getProductPrice(flashSaleId));
        
        return toOrderResponse(orderRepository.save(newOrder));
    }

    public OrderResponse getOrderDetails(Long orderId) {
        return cacheManager.findByOrderId(orderId).orElseThrow(() -> orderNotFound("order id", orderId));
    }

    
    @ApplicationModuleListener
    public void successfulPayment(SuccessfulPaymentEvent paymentEvent) {

        var orderId = new OrderId(paymentEvent.orderId());

        if (paymentEvent.paymentStatus() != PaymentStatus.SUCCESSFUL) {
            return;
        }

        Order order = orderRepository.findById(orderId)
                                     .orElseThrow(() -> orderNotFound("order id", orderId.value()));

        order.confirmOrder();
        orderRepository.save(order);
        eventPublisher.publishEvent(new OrderSuccessfulEvent(order.getId().value(),
                                                             order.getUserId(),
                                                             order.getFlashSaleId(),
                                                             Instant.now(),
                                                             order.getQuantity(),
                                                             order.getFinalPrice(),
                                                             "Order successful"));

    }

    @ApplicationModuleListener
    public void cancelForPaymentFailure(PaymentFailureEvent paymentEvent) {

        var orderId = new OrderId(paymentEvent.orderId());

        Order order = orderRepository.findById(orderId).orElseThrow(() -> orderNotFound(
                "order id", orderId.value()));

        if (paymentEvent.paymentStatus() == PaymentStatus.EXPIRED)
            order.expire();
        else
            order.cancel();

        orderRepository.save(order);
        eventPublisher.publishEvent(OrderCancelledEvent.create((orderId.value())));
    }

    OrderResult cancelOrder(long orderId) {

        var savedOrder = orderRepository.findById(new OrderId(orderId))
                                        .orElseThrow(() -> orderNotFound("savedOrder id", orderId));

        savedOrder.cancel();
        eventPublisher.publishEvent(new OrderStateChanged(savedOrder.getId().value(), savedOrder.getUserId(),Instant.now()));
        orderRepository.save(savedOrder);
        return new Accepted(orderId);
    }

    record OrderStateChanged(Long orderId,UserId userId ,Instant instant){}
}
