package com.ecommerce.sale.flashSale;

import com.ecommerce.sale.flashSale.domain.FlashSaleId;
import org.springframework.core.convert.converter.Converter;
import org.springframework.data.convert.ReadingConverter;
import org.springframework.stereotype.Component;

@Component
@ReadingConverter
class FlashSaleIdReader implements Converter<Long, FlashSaleId> {

    @Override
    public FlashSaleId convert(Long source) {
        return new FlashSaleId(source);
    }
}
