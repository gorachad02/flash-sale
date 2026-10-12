package com.ecommerce.sale.flashSale.api;

import com.ecommerce.sale.common.vo.Money;
import com.ecommerce.sale.common.vo.Quantity;
import java.util.List;
import org.jspecify.annotations.NullMarked;

@NullMarked
public interface SaleApi {

    Quantity orderPerUserLimit(Long flashSaleId);
    Money getProductPrice(Long flashSaleId);
    FlashSaleSnap getSaleItemDetail(Long flashSaleId);
    Boolean isLive(Long flashSaleId);
    List<FlashSaleSnap> getActiveFlashSales();
}
