package com.ecommerce.sale.flashSale;

import com.ecommerce.sale.flashSale.api.FlashSaleSnap;
import com.ecommerce.sale.flashSale.domain.FlashSale;
import com.ecommerce.sale.flashSale.domain.FlashSaleStatus;
import com.ecommerce.sale.flashSale.dto.FlashSaleResponse;

class FlashSaleMapper {

    static FlashSaleSnap toFlashSaleSnap(FlashSale flashSale){
        return new FlashSaleSnap(flashSale.getId().value(),
                                 flashSale.getStatus().equals(FlashSaleStatus.ACTIVE),
                                 flashSale.getProductSku(),
                                 flashSale.getSalePricePerUnit(),
                                 flashSale.getTotalQuantity(),
                                 flashSale.getOrderLimit());
    }

    static FlashSaleResponse toFlashSaleResponse(FlashSale flashSale) {
        return new FlashSaleResponse(flashSale.getId().value(),
                                     flashSale.getProductSku().value(),
                                     flashSale.getStatus(),
                                     flashSale.isPublished(),
                                     flashSale.getSalePricePerUnit().value(),
                                     flashSale.getTimeWindow().saleDate(),
                                     flashSale.getTimeWindow().startTime(),
                                     flashSale.getTimeWindow().endTime(),
                                     flashSale.getTotalQuantity().value(),
                                     flashSale.getOrderLimit().value());
    }
}
