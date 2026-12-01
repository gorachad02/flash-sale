package com.ecommerce.sale.cart;


import static com.ecommerce.sale.cart.exceptions.CartNotFoundException.notFoundException;

import com.ecommerce.sale.cart.api.CartApi;
import com.ecommerce.sale.cart.api.CartSnap;
import com.ecommerce.sale.cart.dto.CartRequest;
import com.ecommerce.sale.cart.dto.CartResponse;
import com.ecommerce.sale.cart.exceptions.CartException;
import com.ecommerce.sale.cart.exceptions.CartExpiredException;
import com.ecommerce.sale.cart.exceptions.CartLimitExceedException;
import com.ecommerce.sale.common.UserContext;
import com.ecommerce.sale.common.exceptions.DomainException;
import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.Quantity;
import com.ecommerce.sale.common.vo.UserId;
import com.ecommerce.sale.flashSale.api.SaleApi;
import com.ecommerce.sale.inventory.api.InventoryApi;
import com.ecommerce.sale.orders.domain.events.OrderPlacedEvent;
import com.ecommerce.sale.orders.domain.events.OrderSuccessfulEvent;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.modulith.events.ApplicationModuleListener;
import org.springframework.stereotype.Service;

@Service
class CartService implements CartApi {

    private static final Logger log = LoggerFactory.getLogger(CartService.class);
    private static final long CART_TTL_MINUTES = 5;
    private final CartRepository cartRepository;
    private final InventoryApi inventoryApi;
    private final SaleApi saleApi;
    private final UserContext userContext;

    public CartService(CartRepository cartRepository, InventoryApi inventoryApi, SaleApi saleApi, UserContext userContext) {
        this.cartRepository = cartRepository;
        this.inventoryApi = inventoryApi;
        this.saleApi = saleApi;
        this.userContext = userContext;
    }

    CartResponse findCart(Long cartId){
        return cartRepository.findById(cartId).map(CartService::toCartResponse)
                             .orElseThrow(() -> notFoundException("cartId", cartId));
    }

    @Override
    public int activeCartCount(Long flashSaleID) {
        return cartRepository.countByFlashSaleId(flashSaleID);
    }

    @Override
    public List<CartSnap> getActiveCarts(ProductSku productSku) {
        return cartRepository.findByProductSku(productSku.value()).stream().map(CartService::toCartSnap).toList();
    }

    @Override
    public CartSnap getBookingCart(Long flashSaleId, UserId userId) {
        return cartRepository.findByFlashSaleIdAndUserId(flashSaleId, userId.value())
                             .map(CartService::toCartSnap)
                             .orElseThrow(() -> new CartExpiredException("Cart expired"));
    }

    public CartResponse addCart(CartRequest request){

        var saleSnap = saleApi.getSaleItemDetail(request.flashSaleId());

        if (!saleSnap.isLive())
            throw new DomainException("Cannot create cart for incoming request. Reason flash sale is not live");

        var inventorySnap = inventoryApi.getInventorySnap(request.flashSaleId());

        if (request.quantity() > saleSnap.orderLimit().value())
            throw new CartLimitExceedException("Cart limit exceeds for request");

        var savedCart = cartRepository.findByFlashSaleIdAndUserId(request.flashSaleId(), userContext.getCurrentUserId());

        if (savedCart.isPresent()){
            var updatedCart = savedCart.get().updateQuanity(request.quantity());

            if (updatedCart.quantity() > saleSnap.orderLimit().value())
                throw new CartLimitExceedException("Cart "+ updatedCart.id() + " exceeds maximum allowed orders for flashSale " + saleSnap.saleId());

            return toCartResponse(cartRepository.save(updatedCart));
        }

        if (request.quantity() > (inventorySnap.total().value() - inventorySnap.sold().value() - activeCartCount(saleSnap.saleId())))
            throw new CartException("Insufficient stock for incoming cart request");

        var cart = Cart.create(saleSnap.saleId(),
                               request.productSku(),
                               userContext.getCurrentUserId(),
                               request.quantity(),
                               Instant.now(),
                               CART_TTL_MINUTES);

        return toCartResponse(cartRepository.save(cart));
    }

    @ApplicationModuleListener
    public void cartListener(OrderPlacedEvent event) {

        var inventoryId = inventoryApi.getInventoryId(event.flashSaleId());

        var cart = Cart.create(inventoryId,
                                      event.flashSaleId(),
                                      event.userId().value(),
                                      event.qty().value(),
                                      Instant.now(),
                               CART_TTL_MINUTES);

        cartRepository.save(cart);
    }

    @ApplicationModuleListener
    public void removeSuccessfulPaymentOrderCart(OrderSuccessfulEvent event) {
        cartRepository.findByFlashSaleIdAndUserId(event.flashSaleId(), event.userId().value())
                      .ifPresent(cart -> cartRepository.deleteById(cart.id()));
    }

    private static CartSnap toCartSnap(Cart cart) {
        return new CartSnap(new ProductSku(cart.productSku()),
                            new UserId(cart.userId()),
                            new Quantity(cart.quantity()),
                            cart.timestamp());
    }

    private static CartResponse toCartResponse(Cart cart) {
        return new CartResponse(cart.id(),
                                cart.flashSaleId(),
                                cart.productSku(),
                                cart.userId(),
                                cart.quantity(),
                                cart.timestamp());
    }

}
