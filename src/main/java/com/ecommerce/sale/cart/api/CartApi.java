package com.ecommerce.sale.cart.api;

import com.ecommerce.sale.common.vo.ProductSku;
import com.ecommerce.sale.common.vo.UserId;
import java.util.List;


public interface CartApi {

    int activeCartCount(Long flashSaleID);
    List<CartSnap> getActiveCarts(ProductSku productSku);
    CartSnap getBookingCart(Long flashSaleId, UserId userId);
}