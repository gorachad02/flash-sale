package com.ecommerce.sale.orders;


import com.ecommerce.sale.orders.dto.OrderResponse;
import com.ecommerce.sale.orders.dto.OrderResult;
import com.ecommerce.sale.common.vo.UserId;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
class OrderController {

    private final OrderService orderService;

    OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("order/{orderId}")
    @ResponseStatus(HttpStatus.OK)
    public OrderResponse getOrder(@PathVariable @NotNull long orderId) {
        return orderService.getOrderDetails(orderId);
    }

    @PostMapping("/{flashSaleId}/user/{userId}/order")
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse placeOrder(@PathVariable Long flashSaleId, @PathVariable UUID userId) {
        return orderService.placeOrder(flashSaleId, new UserId(userId));
    }

    @PutMapping("order/{orderId}/cancel")
    @ResponseStatus(HttpStatus.OK)
    public OrderResult cancelOrder(@PathVariable long orderId){
        return orderService.cancelOrder(orderId);
    }

}
